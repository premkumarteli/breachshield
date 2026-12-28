package com.osint.breachshield.gateway.ui.landing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osint.breachshield.gateway.data.api.*
import com.osint.breachshield.gateway.data.prefs.PreferenceManager
import com.osint.breachshield.gateway.util.NetworkErrorParser
import com.osint.breachshield.gateway.util.ParsedPairingPayload
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CitizenSearchStep {
    TARGET_INPUT,
    OTP_VERIFY,
    SCAN_RESULTS
}

@HiltViewModel
class LandingViewModel @Inject constructor(
    private val api: BreachShieldApi,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _currentStep = MutableStateFlow(CitizenSearchStep.TARGET_INPUT)
    val currentStep = _currentStep.asStateFlow()

    private val _identifierType = MutableStateFlow("EMAIL")
    val identifierType = _identifierType.asStateFlow()

    private val _targetInput = MutableStateFlow("")
    val targetInput = _targetInput.asStateFlow()

    private val _otpInput = MutableStateFlow("")
    val otpInput = _otpInput.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val _pingLatency = MutableStateFlow<Long?>(null)
    val pingLatency = _pingLatency.asStateFlow()

    private val _verifiedToken = MutableStateFlow<String?>(null)
    val verifiedToken = _verifiedToken.asStateFlow()

    private val _scanResult = MutableStateFlow<CitizenSearchResultData?>(null)
    val scanResult = _scanResult.asStateFlow()

    private val _serverUrl = MutableStateFlow(preferenceManager.getServerUrl())
    val serverUrl = _serverUrl.asStateFlow()

    init {
        testServerPing()
    }

    fun setIdentifierType(type: String) {
        _identifierType.value = type
        _errorMessage.value = null
        _statusMessage.value = null
    }

    fun setTargetInput(input: String) {
        _targetInput.value = input
        _errorMessage.value = null
    }

    fun setOtpInput(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(6)
        _otpInput.value = digitsOnly
        _errorMessage.value = null
    }

    fun updateServerFromPairing(payload: ParsedPairingPayload) {
        preferenceManager.setServerUrl(payload.serverUrl)
        _serverUrl.value = preferenceManager.getServerUrl()
        _errorMessage.value = null
        _statusMessage.value = "Connected to ${payload.serverUrl}"
        testServerPing()
    }

    fun testServerPing() {
        viewModelScope.launch {
            try {
                val t0 = System.currentTimeMillis()
                val res = api.ping()
                val delta = System.currentTimeMillis() - t0
                if (res.status.equals("ok", ignoreCase = true)) {
                    _pingLatency.value = delta
                }
            } catch (e: Exception) {
                _pingLatency.value = null
            }
        }
    }

    fun generateOtp() {
        val rawTarget = _targetInput.value.trim()
        if (rawTarget.isBlank()) {
            _errorMessage.value = if (_identifierType.value == "EMAIL") {
                "Please enter a valid email address."
            } else {
                "Please enter a valid phone number with country code."
            }
            return
        }

        val target = if (_identifierType.value == "EMAIL") {
            rawTarget.lowercase()
        } else {
            rawTarget.replace(Regex("[\\s-]"), "")
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _statusMessage.value = null
            try {
                val req = if (_identifierType.value == "EMAIL") {
                    CitizenSendOtpRequest(email = target, target = target)
                } else {
                    CitizenSendOtpRequest(phone = target, target = target)
                }

                val res = api.sendCitizenOtp(req)
                if (res.success) {
                    _currentStep.value = CitizenSearchStep.OTP_VERIFY
                    _otpInput.value = ""
                    _statusMessage.value = res.message ?: "Verification token dispatched to $target via GSM Relay!"
                } else {
                    _errorMessage.value = res.error ?: res.message ?: "Could not dispatch verification token."
                }
            } catch (e: Exception) {
                _errorMessage.value = NetworkErrorParser.parse(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun verifyOtpAndScan() {
        val otp = _otpInput.value.trim()
        if (otp.length != 6) {
            _errorMessage.value = "Please enter the complete 6-digit OTP code."
            return
        }

        val rawTarget = _targetInput.value.trim()
        val target = if (_identifierType.value == "EMAIL") {
            rawTarget.lowercase()
        } else {
            rawTarget.replace(Regex("[\\s-]"), "")
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _statusMessage.value = null
            try {
                val verifyReq = CitizenVerifyOtpRequest(
                    target = target,
                    email = if (_identifierType.value == "EMAIL") target else null,
                    phone = if (_identifierType.value == "PHONE") target else null,
                    otp = otp
                )

                val verifyRes = api.verifyCitizenOtp(verifyReq)
                if (verifyRes.success && !verifyRes.token.isNullOrBlank()) {
                    val token = verifyRes.token
                    _verifiedToken.value = token

                    // Automatically execute breach scan with the token
                    try {
                        val searchReq = CitizenSearchRequest(
                            query = target,
                            token = token
                        )
                        val searchRes = api.searchBreaches(
                            authHeader = "Bearer $token",
                            request = searchReq
                        )

                        if (searchRes.success && searchRes.data != null) {
                            _scanResult.value = searchRes.data
                            _currentStep.value = CitizenSearchStep.SCAN_RESULTS
                            _statusMessage.value = "Lookup completed for the verified identifier."
                        } else {
                            // A missing or rejected result is not evidence that no breach exists.
                            _errorMessage.value = searchRes.error
                                ?: "Verification succeeded, but the breach lookup returned no usable result. No conclusion can be made."
                        }
                    } catch (searchEx: Exception) {
                        // Never turn a network failure into a clean breach report.
                        _errorMessage.value = "Verification succeeded, but the breach lookup failed: ${NetworkErrorParser.parse(searchEx)}"
                    }
                } else {
                    _errorMessage.value = verifyRes.error ?: verifyRes.message ?: "Invalid OTP verification code."
                }
            } catch (e: Exception) {
                _errorMessage.value = NetworkErrorParser.parse(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resendOtp() {
        generateOtp()
    }

    fun resetToTargetInput() {
        _currentStep.value = CitizenSearchStep.TARGET_INPUT
        _otpInput.value = ""
        _errorMessage.value = null
        _statusMessage.value = null
    }

    fun resetSearch() {
        _currentStep.value = CitizenSearchStep.TARGET_INPUT
        _targetInput.value = ""
        _otpInput.value = ""
        _scanResult.value = null
        _verifiedToken.value = null
        _errorMessage.value = null
        _statusMessage.value = null
    }

    fun clearMessages() {
        _statusMessage.value = null
        _errorMessage.value = null
    }
}

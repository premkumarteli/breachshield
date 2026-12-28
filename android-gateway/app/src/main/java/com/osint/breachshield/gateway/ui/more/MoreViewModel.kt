package com.osint.breachshield.gateway.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osint.breachshield.gateway.data.api.*
import com.osint.breachshield.gateway.data.prefs.PreferenceManager
import android.content.Context
import com.osint.breachshield.gateway.util.DeviceUtils
import com.osint.breachshield.gateway.util.NetworkErrorParser
import com.osint.breachshield.gateway.util.ParsedPairingPayload
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoreViewModel @Inject constructor(
    private val api: BreachShieldApi,
    private val preferenceManager: PreferenceManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _alerts = MutableStateFlow<List<AlertItem>>(emptyList())
    val alerts = _alerts.asStateFlow()

    private val _activity = MutableStateFlow<List<ActivityItem>>(emptyList())
    val activity = _activity.asStateFlow()

    private val _breachData = MutableStateFlow<BreachesResponse?>(null)
    val breachData = _breachData.asStateFlow()

    private val _settings = MutableStateFlow<AppSettingsDto?>(null)
    val settings = _settings.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _pingResult = MutableStateFlow<String?>(null)
    val pingResult = _pingResult.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    private val _pairingQr = MutableStateFlow<PairingQrResponse?>(null)
    val pairingQr = _pairingQr.asStateFlow()

    fun getStoredServerUrl(): String = preferenceManager.getServerUrl()

    init {
        loadAll()
    }

    fun loadAll() {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val alertsRes = api.getAlerts("Bearer $token")
                if (alertsRes.success) _alerts.value = alertsRes.alerts

                val actRes = api.getActivity("Bearer $token")
                if (actRes.success) _activity.value = actRes.activity

                val breachRes = api.getBreaches("Bearer $token")
                if (breachRes.success) _breachData.value = breachRes

                val setRes = api.getSettings("Bearer $token")
                if (setRes.success) _settings.value = setRes.settings
            } catch (e: Exception) {
                _statusMessage.value = "Refresh note: ${NetworkErrorParser.parse(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSetting(
        enableTelegramScraper: Boolean? = null,
        fallbackToEmail: Boolean? = null,
        maintenanceMode: Boolean? = null,
        otpExpiryMinutes: Int? = null,
        sessionTimeoutMin: Int? = null,
        heartbeatIntervalSec: Int? = null,
        smsOtpTemplate: String? = null
    ) {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value = null
            try {
                val req = UpdateSettingsRequest(
                    enableTelegramScraper = enableTelegramScraper,
                    fallbackToEmail = fallbackToEmail,
                    maintenanceMode = maintenanceMode,
                    otpExpiryMinutes = otpExpiryMinutes,
                    sessionTimeoutMin = sessionTimeoutMin,
                    heartbeatIntervalSec = heartbeatIntervalSec,
                    smsOtpTemplate = smsOtpTemplate
                )
                val res = api.updateSettings("Bearer $token", req)
                if (res.success) {
                    if (res.settings != null) {
                        _settings.value = res.settings
                    } else {
                        loadAll()
                    }
                    _statusMessage.value = "Settings updated successfully!"
                } else {
                    _statusMessage.value = res.message ?: "Failed to update settings."
                }
            } catch (e: Exception) {
                _statusMessage.value = "Failed: ${NetworkErrorParser.parse(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _pingResult.value = "Testing latency..."
            val start = System.currentTimeMillis()
            try {
                val res = api.ping()
                val latency = System.currentTimeMillis() - start
                if (res.success) {
                    _pingResult.value = "● Connected! Latency: ${latency}ms (Uptime: ${res.uptime}s)"
                } else {
                    _pingResult.value = "Server returned error."
                }
            } catch (e: Exception) {
                _pingResult.value = "Failed to connect: ${NetworkErrorParser.parse(e)}"
            }
        }
    }

    fun resolveAlert(alertId: String) {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            try {
                val res = api.resolveAlert("Bearer $token", alertId)
                if (res.success) {
                    loadAll()
                }
            } catch (e: Exception) {
                _statusMessage.value = "Failed to resolve alert: ${NetworkErrorParser.parse(e)}"
            }
        }
    }

    fun resolveAllAlerts() {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = api.resolveAllAlerts("Bearer $token")
                if (res.success) {
                    _statusMessage.value = res.message ?: "Resolved ${res.resolvedCount} alerts."
                    loadAll()
                } else {
                    _statusMessage.value = res.error ?: "Failed to resolve all alerts."
                }
            } catch (e: Exception) {
                _statusMessage.value = "Failed to resolve alerts: ${NetworkErrorParser.parse(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun triggerBreachSync() {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            _statusMessage.value = "Synchronizing breach datasets..."
            try {
                val res = api.syncBreaches("Bearer $token")
                if (res.success) {
                    _statusMessage.value = res.message ?: "Index synchronized successfully."
                    loadAll()
                }
            } catch (e: Exception) {
                _statusMessage.value = "Sync failed: ${NetworkErrorParser.parse(e)}"
            }
        }
    }

    fun saveServerUrl(url: String) {
        preferenceManager.setServerUrl(url.trim())
        _statusMessage.value = "Server URL saved."
    }

    fun applyScannedServer(payload: ParsedPairingPayload) {
        preferenceManager.setServerUrl(payload.serverUrl)
        viewModelScope.launch {
            if (!payload.pairCode.isNullOrBlank()) {
                try {
                    val res = api.pairDevice(
                        PairRequest(
                            pairCode = payload.pairCode,
                            deviceId = preferenceManager.getDeviceId(),
                            deviceName = "${DeviceUtils.getManufacturer()} ${DeviceUtils.getModel()}",
                            manufacturer = DeviceUtils.getManufacturer(),
                            model = DeviceUtils.getModel(),
                            androidVersion = DeviceUtils.getAndroidVersion(),
                            androidId = DeviceUtils.getAndroidId(context),
                            simReady = DeviceUtils.isSimReady(context)
                        )
                    )
                    if (res.success && !res.gatewayToken.isNullOrBlank()) {
                        preferenceManager.saveRegistrationData(payload.serverUrl, res.gatewayToken)
                        _statusMessage.value = "Paired relay & updated server URL."
                    }
                } catch (e: Exception) {
                    _statusMessage.value = "Server URL updated (QR code pairing note: ${NetworkErrorParser.parse(e)})"
                }
            } else {
                _statusMessage.value = "Server URL updated to ${payload.serverUrl}."
            }
            testConnection()
        }
    }

    fun fetchAdminPairingQr() {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            try {
                val res = api.getAdminPairingQr("Bearer $token")
                if (res.success) {
                    _pairingQr.value = res
                } else {
                    _statusMessage.value = res.error ?: "Unable to generate pairing QR."
                }
            } catch (e: Exception) {
                _statusMessage.value = "QR generation failed: ${NetworkErrorParser.parse(e)}"
            }
        }
    }

    fun clearPairingQr() {
        _pairingQr.value = null
    }

    fun logout(onLogoutSuccess: () -> Unit) {
        preferenceManager.clearAdminAuth()
        onLogoutSuccess()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}

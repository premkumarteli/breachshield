package com.osint.breachshield.gateway.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osint.breachshield.gateway.data.api.BreachShieldApi
import com.osint.breachshield.gateway.data.api.OverviewData
import com.osint.breachshield.gateway.data.api.PairRequest
import com.osint.breachshield.gateway.data.prefs.PreferenceManager
import com.osint.breachshield.gateway.util.DeviceUtils
import com.osint.breachshield.gateway.util.NetworkErrorParser
import com.osint.breachshield.gateway.util.ParsedPairingPayload
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val api: BreachShieldApi,
    private val preferenceManager: PreferenceManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _overview = MutableStateFlow<OverviewData?>(null)
    val overview = _overview.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    fun getAdminEmail(): String = preferenceManager.getAdminEmail() ?: "Admin"

    init {
        fetchOverview()
        startPeriodicRefresh()
    }

    fun fetchOverview() {
        val token = preferenceManager.getAdminToken() ?: return
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            try {
                val res = api.getOverview("Bearer $token")
                if (res.success) {
                    _overview.value = res.data
                }
            } catch (e: Exception) {
                _errorMessage.value = NetworkErrorParser.parse(e)
            } finally {
                _isRefreshing.value = false
            }
        }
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
                    }
                } catch (_: Exception) {
                }
            }
            fetchOverview()
        }
    }

    private fun startPeriodicRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(15000)
                val token = preferenceManager.getAdminToken()
                if (!token.isNullOrBlank()) {
                    try {
                        val res = api.getOverview("Bearer $token")
                        if (res.success) {
                            _overview.value = res.data
                        }
                    } catch (e: Exception) {}
                }
            }
        }
    }
}

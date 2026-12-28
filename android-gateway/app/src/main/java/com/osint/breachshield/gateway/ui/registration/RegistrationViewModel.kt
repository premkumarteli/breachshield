package com.osint.breachshield.gateway.ui.registration

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osint.breachshield.gateway.data.api.BreachShieldApi
import com.osint.breachshield.gateway.data.api.PairRequest
import com.osint.breachshield.gateway.data.api.RegistrationRequest
import com.osint.breachshield.gateway.data.prefs.PreferenceManager
import com.osint.breachshield.gateway.util.DeviceUtils
import com.osint.breachshield.gateway.util.ParsedPairingPayload
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegistrationUiState>(RegistrationUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun getServerUrl(): String = preferenceManager.getServerUrl()

    private fun buildTempApi(rawUrl: String): Pair<String, BreachShieldApi> {
        val trimmedUrl = rawUrl.trim()
        val serverUrl = if (!trimmedUrl.startsWith("http")) "http://$trimmedUrl" else trimmedUrl
        val uri = try {
            java.net.URI(serverUrl)
        } catch (_: Exception) {
            throw IllegalArgumentException("Invalid Server URL format")
        }
        if (uri.host == null) throw IllegalArgumentException("Server URL missing host")
        val baseUrl = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"

        val logging = okhttp3.logging.HttpLoggingInterceptor { message ->
            android.util.Log.d("RegistrationAPI", message)
        }.apply {
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
        }

        val client = okhttp3.OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        val tempApi = retrofit2.Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(BreachShieldApi::class.java)

        return serverUrl to tempApi
    }

    fun pairWithQr(payload: ParsedPairingPayload, deviceName: String) {
        if (payload.pairCode.isNullOrBlank()) {
            register(payload.serverUrl, deviceName)
            return
        }
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading
            try {
                val (serverUrl, tempApi) = buildTempApi(payload.serverUrl)
                val req = PairRequest(
                    pairCode = payload.pairCode,
                    deviceId = preferenceManager.getDeviceId(),
                    deviceName = deviceName,
                    manufacturer = DeviceUtils.getManufacturer(),
                    model = DeviceUtils.getModel(),
                    androidVersion = DeviceUtils.getAndroidVersion(),
                    androidId = DeviceUtils.getAndroidId(context),
                    simReady = DeviceUtils.isSimReady(context)
                )
                val response = tempApi.pairDevice(req)
                if (response.success && !response.gatewayToken.isNullOrBlank()) {
                    preferenceManager.saveRegistrationData(serverUrl, response.gatewayToken)
                    _uiState.value = RegistrationUiState.Success
                } else {
                    _uiState.value = RegistrationUiState.Error(response.error ?: response.message ?: "QR pairing rejected by server")
                }
            } catch (e: retrofit2.HttpException) {
                val errorBody = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
                _uiState.value = RegistrationUiState.Error("Pairing Error (${e.code()}): ${errorBody ?: e.message()}")
            } catch (e: Throwable) {
                _uiState.value = RegistrationUiState.Error(e.localizedMessage ?: "QR pairing failed")
            }
        }
    }

    fun register(serverUrlInput: String, deviceName: String) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading

            try {
                val (serverUrl, tempApi) = buildTempApi(serverUrlInput)

                val request = RegistrationRequest(
                    deviceId = preferenceManager.getDeviceId(),
                    deviceName = deviceName,
                    manufacturer = DeviceUtils.getManufacturer(),
                    model = DeviceUtils.getModel(),
                    androidVersion = DeviceUtils.getAndroidVersion(),
                    androidId = DeviceUtils.getAndroidId(context),
                    simReady = DeviceUtils.isSimReady(context)
                )

                val response = tempApi.registerDevice(request)
                android.util.Log.d("Registration", "Response received: $response")

                if (response.success && response.gatewayToken != null) {
                    android.util.Log.d("Registration", "Registration SUCCESS. Saving data...")
                    preferenceManager.saveRegistrationData(serverUrl, response.gatewayToken)
                    _uiState.value = RegistrationUiState.Success
                } else {
                    val errorMsg = response.message ?: "Registration rejected by server"
                    android.util.Log.w("Registration", "Registration FAILED: $errorMsg")
                    _uiState.value = RegistrationUiState.Error(errorMsg)
                }
            } catch (e: retrofit2.HttpException) {
                val errorBody = try { e.response()?.errorBody()?.string() } catch(ex: Exception) { null }
                android.util.Log.e("Registration", "HTTP Error ${e.code()}: $errorBody", e)
                _uiState.value = RegistrationUiState.Error("Server Error (${e.code()}): ${errorBody ?: e.message()}")
            } catch (e: java.net.UnknownHostException) {
                android.util.Log.e("Registration", "DNS Error: Unknown Host", e)
                _uiState.value = RegistrationUiState.Error("Cannot find server. Check URL and Network.")
            } catch (e: java.net.ConnectException) {
                android.util.Log.e("Registration", "Connection Refused", e)
                _uiState.value = RegistrationUiState.Error("Connection refused. Check if server is running.")
            } catch (e: Throwable) {
                android.util.Log.e("Registration", "Unexpected error during registration", e)
                _uiState.value = RegistrationUiState.Error("${e.javaClass.simpleName}: ${e.localizedMessage}")
            }
        }
    }
}

sealed class RegistrationUiState {
    object Idle : RegistrationUiState()
    object Loading : RegistrationUiState()
    object Success : RegistrationUiState()
    data class Error(val message: String) : RegistrationUiState()
}

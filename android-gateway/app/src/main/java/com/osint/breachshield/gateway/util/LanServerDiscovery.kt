package com.osint.breachshield.gateway.util

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.Inet4Address

data class DiscoveredLanServer(
    val serviceName: String,
    val hostAddress: String,
    val port: Int,
    val url: String = "http://$hostAddress:$port"
)

/**
 * Discovers BreachShield backends broadcasting `_breachshield._tcp.` on the active Wi-Fi LAN
 * using Android's built-in NsdManager (no external dependencies required).
 */
class LanServerDiscovery(private val context: Context) {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private var multicastLock: WifiManager.MulticastLock? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null

    private val _servers = MutableStateFlow<List<DiscoveredLanServer>>(emptyList())
    val servers = _servers.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    fun start() {
        if (nsdManager == null || discoveryListener != null) return

        try {
            multicastLock = wifiManager?.createMulticastLock("breachshield_nsd_lock")?.apply {
                setReferenceCounted(true)
                acquire()
            }
        } catch (e: Exception) {
            Log.w(TAG, "MulticastLock unavailable: ${e.message}")
        }

        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {
                _isScanning.value = true
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                if (!serviceInfo.serviceType.contains("_breachshield._tcp", ignoreCase = true)) return
                @Suppress("DEPRECATION")
                nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
                        Log.w(TAG, "NSD resolve failed ($errorCode) for ${info.serviceName}")
                    }

                    override fun onServiceResolved(resolved: NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        val host = resolved.host
                        val hostIp = (host as? Inet4Address)?.hostAddress ?: host?.hostAddress ?: return
                        val port = resolved.port
                        if (port <= 0) return

                        val item = DiscoveredLanServer(
                            serviceName = resolved.serviceName,
                            hostAddress = hostIp,
                            port = port
                        )
                        val current = _servers.value.filterNot { it.url == item.url }
                        _servers.value = current + item
                    }
                })
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                _servers.value = _servers.value.filterNot { it.serviceName == serviceInfo.serviceName }
            }

            override fun onDiscoveryStopped(serviceType: String) {
                _isScanning.value = false
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                _isScanning.value = false
                stop()
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                _isScanning.value = false
            }
        }

        discoveryListener = listener
        try {
            nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (e: Exception) {
            Log.w(TAG, "Could not start NSD discovery: ${e.message}")
            discoveryListener = null
            _isScanning.value = false
        }
    }

    fun stop() {
        val listener = discoveryListener
        discoveryListener = null
        _isScanning.value = false
        if (listener != null) {
            try {
                nsdManager?.stopServiceDiscovery(listener)
            } catch (_: Exception) {
            }
        }
        try {
            if (multicastLock?.isHeld == true) {
                multicastLock?.release()
            }
        } catch (_: Exception) {
        } finally {
            multicastLock = null
        }
    }

    companion object {
        private const val TAG = "LanServerDiscovery"
        private const val SERVICE_TYPE = "_breachshield._tcp."
    }
}

package com.osint.breachshield.gateway

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.osint.breachshield.gateway.data.prefs.PreferenceManager
import com.osint.breachshield.gateway.service.GatewayForegroundService
import com.osint.breachshield.gateway.ui.navigation.AppNavigation
import com.osint.breachshield.gateway.ui.theme.BreachShieldTheme
import com.osint.breachshield.gateway.ui.theme.LocalHazeState
import dagger.hilt.android.AndroidEntryPoint
import dev.chrisbanes.haze.rememberHazeState
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var preferenceManager: PreferenceManager

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val smsGranted = results[Manifest.permission.SEND_SMS] == true || hasSmsPermission()
        if (preferenceManager.isRegistered() && smsGranted) {
            startGatewayService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestPermissions()

        // Do not start the SMS relay until Android has granted SEND_SMS.
        if (preferenceManager.isRegistered() && hasSmsPermission()) {
            startGatewayService()
        }

        setContent {
            val appearancePrefs = remember { getSharedPreferences("breachshield_appearance", MODE_PRIVATE) }
            var darkTheme by remember { mutableStateOf(appearancePrefs.getBoolean("dark_theme", true)) }
            var onboardingSeen by remember { mutableStateOf(appearancePrefs.getBoolean("onboarding_seen", false)) }
            var biometricLockEnabled by remember { mutableStateOf(appearancePrefs.getBoolean("biometric_lock_enabled", false)) }
            val navController = rememberNavController()
            val hazeState = rememberHazeState()
            val view = LocalView.current

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
                onDispose {}
            }

            BreachShieldTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalHazeState provides hazeState) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val isAdminLoggedIn by preferenceManager.adminAuthStatus.collectAsState()

                        AppNavigation(
                            navController = navController,
                            isLoggedIn = isAdminLoggedIn,
                            darkTheme = darkTheme,
                            onboardingSeen = onboardingSeen,
                            biometricLockEnabled = biometricLockEnabled,
                            onCompleteOnboarding = {
                                onboardingSeen = true
                                appearancePrefs.edit().putBoolean("onboarding_seen", true).apply()
                            },
                            onToggleTheme = {
                                darkTheme = !darkTheme
                                appearancePrefs.edit().putBoolean("dark_theme", darkTheme).apply()
                            },
                            onToggleBiometricLock = { enabled ->
                                biometricLockEnabled = enabled
                                appearancePrefs.edit().putBoolean("biometric_lock_enabled", enabled).apply()
                            },
                            onLogout = {
                                preferenceManager.clearAdminAuth()
                            }
                        )
                    }
                }
            }
        }
    }

    private fun startGatewayService() {
        val intent = Intent(this, GatewayForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun hasSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_PHONE_STATE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            requestPermissionsLauncher.launch(needed.toTypedArray())
        }
    }
}

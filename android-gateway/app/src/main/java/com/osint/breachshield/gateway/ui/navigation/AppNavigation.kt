package com.osint.breachshield.gateway.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.osint.breachshield.gateway.ui.theme.BreachMotion
import com.osint.breachshield.gateway.ui.theme.LocalReducedMotion
import com.osint.breachshield.gateway.ui.theme.chromeHazeSource
import com.osint.breachshield.gateway.ui.auth.AdminLoginScreen
import com.osint.breachshield.gateway.ui.components.FloatingBottomBar
import com.osint.breachshield.gateway.ui.components.ShieldAssistant
import com.osint.breachshield.gateway.ui.dashboard.DashboardScreen
import com.osint.breachshield.gateway.ui.gateways.GatewayDetailScreen
import com.osint.breachshield.gateway.ui.gateways.GatewaysScreen
import com.osint.breachshield.gateway.ui.home.HomeScreen
import com.osint.breachshield.gateway.ui.intro.IntroSplashScreen
import com.osint.breachshield.gateway.ui.intro.OnboardingScreen
import com.osint.breachshield.gateway.ui.more.ActivityScreen
import com.osint.breachshield.gateway.ui.more.AlertsScreen
import com.osint.breachshield.gateway.ui.more.BreachIntelligenceScreen
import com.osint.breachshield.gateway.ui.more.MoreScreen
import com.osint.breachshield.gateway.ui.more.SettingsScreen
import com.osint.breachshield.gateway.ui.users.UsersScreen
import kotlin.math.hypot

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavigation(
    navController: NavHostController,
    isLoggedIn: Boolean,
    darkTheme: Boolean,
    onboardingSeen: Boolean,
    biometricLockEnabled: Boolean,
    onCompleteOnboarding: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleBiometricLock: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var themeToggleOrigin by remember { mutableStateOf<Offset?>(null) }

    val isMainTab = currentRoute in listOf(
        NavRoutes.HOME,
        NavRoutes.USERS,
        NavRoutes.GATEWAYS,
        NavRoutes.MORE
    )

    Box(modifier = Modifier.fillMaxSize()) {
        SharedTransitionLayout {
            NavHost(
                navController = navController,
                startDestination = NavRoutes.INTRO,
                enterTransition = { fadeIn(tween(240)) },
                exitTransition = { fadeOut(tween(200)) },
                modifier = Modifier
                    .fillMaxSize()
                    .chromeHazeSource()
            ) {
                composable(NavRoutes.INTRO) {
                    IntroSplashScreen(
                        onFinished = {
                            val next = when {
                                !onboardingSeen -> NavRoutes.ONBOARDING
                                isLoggedIn && !biometricLockEnabled -> NavRoutes.HOME
                                else -> NavRoutes.AUTH
                            }
                            navController.navigate(next) {
                                popUpTo(NavRoutes.INTRO) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(NavRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onComplete = {
                            onCompleteOnboarding()
                            val next = if (isLoggedIn && !biometricLockEnabled) NavRoutes.HOME else NavRoutes.AUTH
                            navController.navigate(next) {
                                popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(NavRoutes.AUTH) {
                    AdminLoginScreen(
                        isExistingSession = isLoggedIn,
                        biometricLockEnabled = biometricLockEnabled,
                        onAuthSuccess = {
                            navController.navigate(NavRoutes.HOME) {
                                popUpTo(NavRoutes.AUTH) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onClearSession = onLogout
                    )
                }

                composable(NavRoutes.HOME) {
                    HomeScreen(
                        onNavigateToUsers = { navController.navigate(NavRoutes.USERS) },
                        onNavigateToGateways = { navController.navigate(NavRoutes.GATEWAYS) },
                        onNavigateToAlerts = { navController.navigate(NavRoutes.ALERTS) },
                        darkTheme = darkTheme,
                        onToggleTheme = onToggleTheme,
                        onThemeButtonPositioned = { origin -> themeToggleOrigin = origin }
                    )
                }

                composable(NavRoutes.USERS) {
                    UsersScreen()
                }

                composable(NavRoutes.GATEWAYS) {
                    GatewaysScreen(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                        onSelectGateway = { deviceId ->
                            navController.navigate(NavRoutes.gatewayDetail(deviceId))
                        },
                        onNavigateToConsole = {
                            navController.navigate(NavRoutes.GATEWAY_CONSOLE)
                        }
                    )
                }

                composable(
                    route = NavRoutes.GATEWAY_DETAIL,
                    arguments = listOf(navArgument("deviceId") { type = NavType.StringType })
                ) { backStack ->
                    val deviceId = backStack.arguments?.getString("deviceId") ?: ""
                    GatewayDetailScreen(
                        deviceId = deviceId,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.GATEWAY_CONSOLE) {
                    DashboardScreen(
                        onBack = { navController.popBackStack() },
                        onLogout = {
                            onLogout()
                            navController.navigate(NavRoutes.AUTH) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoutes.MORE) {
                    MoreScreen(
                        onNavigateToAlerts = { navController.navigate(NavRoutes.ALERTS) },
                        onNavigateToActivity = { navController.navigate(NavRoutes.ACTIVITY) },
                        onNavigateToBreaches = { navController.navigate(NavRoutes.BREACHES) },
                        onNavigateToSettings = { navController.navigate(NavRoutes.SETTINGS) },
                        onNavigateToGatewayConsole = { navController.navigate(NavRoutes.GATEWAY_CONSOLE) },
                        onReplayOnboarding = { navController.navigate(NavRoutes.ONBOARDING) },
                        onLogout = {
                            onLogout()
                            navController.navigate(NavRoutes.AUTH) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(NavRoutes.ALERTS) {
                    AlertsScreen(onBack = { navController.popBackStack() })
                }

                composable(NavRoutes.ACTIVITY) {
                    ActivityScreen(onBack = { navController.popBackStack() })
                }

                composable(NavRoutes.BREACHES) {
                    BreachIntelligenceScreen(onBack = { navController.popBackStack() })
                }

                composable(NavRoutes.SETTINGS) {
                    SettingsScreen(
                        biometricLockEnabled = biometricLockEnabled,
                        onToggleBiometricLock = onToggleBiometricLock,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        if (isMainTab) {
            ShieldAssistant(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 22.dp, bottom = 92.dp)
            )
            FloatingBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(NavRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        ThemeRevealOverlay(darkTheme = darkTheme, toggleOrigin = themeToggleOrigin)
    }
}

@Composable
private fun ThemeRevealOverlay(
    darkTheme: Boolean,
    toggleOrigin: Offset?
) {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return

    val progress = remember { Animatable(0f) }
    var initialized by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(darkTheme) {
        if (!initialized) {
            initialized = true
        } else {
            visible = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = BreachMotion.StandardMs, easing = BreachMotion.StandardEasing)
            )
            visible = false
        }
    }

    if (visible) {
        Canvas(Modifier.fillMaxSize()) {
            val p = progress.value
            val maxRadius = hypot(size.width, size.height)
            val radius = (maxRadius * p).coerceAtLeast(1f)
            val origin = toggleOrigin ?: Offset(size.width - 80.dp.toPx(), 96.dp.toPx())
            val waveAlpha = (1f - p) * 0.16f
            val baseTone = if (darkTheme) Color(0xFF000000) else Color(0xFFF6F6F7)
            val rimTone = if (darkTheme) Color(0xFFFFFFFF) else Color(0xFF09090B)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        baseTone.copy(alpha = waveAlpha * 0.65f),
                        rimTone.copy(alpha = waveAlpha * 0.7f),
                        Color.Transparent
                    ),
                    center = origin,
                    radius = radius
                ),
                radius = radius,
                center = origin
            )
            drawCircle(
                color = rimTone.copy(alpha = (1f - p) * 0.32f),
                radius = radius * 0.94f,
                center = origin,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

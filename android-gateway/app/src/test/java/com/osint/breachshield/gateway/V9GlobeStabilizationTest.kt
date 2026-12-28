package com.osint.breachshield.gateway

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.osint.breachshield.gateway.ui.navigation.NavRoutes
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.CyberTypography
import com.osint.breachshield.gateway.ui.theme.LiquidGlassColorScheme
import com.osint.breachshield.gateway.ui.theme.PearlColorScheme
import com.osint.breachshield.gateway.util.NetworkErrorParser
import com.osint.breachshield.gateway.util.ServerPairingParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.math.max
import kotlin.math.min

class V9GlobeStabilizationTest {

    private fun wcagContrast(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    @Test
    fun navRoutesAreUniqueAndValid() {
        val routes = listOf(
            NavRoutes.INTRO,
            NavRoutes.ONBOARDING,
            NavRoutes.AUTH,
            NavRoutes.HOME,
            NavRoutes.USERS,
            NavRoutes.GATEWAYS,
            NavRoutes.GATEWAY_DETAIL,
            NavRoutes.MORE,
            NavRoutes.ALERTS,
            NavRoutes.ACTIVITY,
            NavRoutes.BREACHES,
            NavRoutes.SETTINGS,
            NavRoutes.GATEWAY_CONSOLE
        )
        assertTrue(routes.all { it.isNotBlank() })
        assertEquals(routes.size, routes.toSet().size)
        assertEquals("admin_gateway_detail/node-01", NavRoutes.gatewayDetail("node-01"))
    }

    @Test
    fun obsidianAndPearlThemesMeetWcagAaContrast() {
        // Dark theme (Obsidian)
        assertTrue(wcagContrast(LiquidGlassColorScheme.onBackground, LiquidGlassColorScheme.background) >= 4.5)
        assertTrue(wcagContrast(LiquidGlassColorScheme.onSurface, LiquidGlassColorScheme.surface) >= 4.5)
        assertTrue(wcagContrast(LiquidGlassColorScheme.onSurfaceVariant, LiquidGlassColorScheme.surface) >= 4.5)
        assertTrue(wcagContrast(LiquidGlassColorScheme.outline, LiquidGlassColorScheme.surface) >= 4.5)

        // Light theme (Pearl)
        assertTrue(wcagContrast(PearlColorScheme.onBackground, PearlColorScheme.background) >= 4.5)
        assertTrue(wcagContrast(PearlColorScheme.onSurface, PearlColorScheme.surface) >= 4.5)
        assertTrue(wcagContrast(PearlColorScheme.onSurfaceVariant, PearlColorScheme.surface) >= 4.5)
        assertTrue(wcagContrast(PearlColorScheme.outline, PearlColorScheme.surface) >= 4.5)

        assertNotEquals(LiquidGlassColorScheme.background, PearlColorScheme.background)
        assertNotEquals(LiquidGlassColorScheme.onSurface, PearlColorScheme.onSurface)
    }

    @Test
    fun designSystemSpacingRadiiAndTypographyAreConsistent() {
        assertEquals(0f, BreachSpacing.xs.value % 4f, 0.01f)
        assertEquals(0f, BreachSpacing.md.value % 8f, 0.01f)
        assertEquals(0f, BreachSpacing.lg.value % 8f, 0.01f)
        assertEquals(0f, BreachSpacing.xl.value % 8f, 0.01f)
        assertTrue(BreachSpacing.minTouchTarget.value >= 48f)

        assertTrue(BreachRadii.sm < BreachRadii.md && BreachRadii.md < BreachRadii.lg)
        assertTrue(CyberTypography.displayLarge.fontSize.value >= 28f)
        assertTrue(CyberTypography.labelSmall.fontSize.value >= 11f)
    }

    @Test
    fun networkErrorParserFormatsConnectivityErrors() {
        assertTrue(NetworkErrorParser.parse(UnknownHostException("bad.host")).contains("resolve", ignoreCase = true))
        assertTrue(NetworkErrorParser.parse(ConnectException("refused")).contains("refused", ignoreCase = true))
        assertTrue(NetworkErrorParser.parse(SocketTimeoutException("timeout")).contains("timed out", ignoreCase = true))
    }

    @Test
    fun serverPairingParserHandlesDeepLinkJsonAndUrls() {
        val deepLink = ServerPairingParser.parse(
            "breachshield://pair?url=http%3A%2F%2F192.168.1.42%3A5000&code=ABCD-1234&exp=1900000000"
        )
        assertEquals("http://192.168.1.42:5000", deepLink?.serverUrl)
        assertEquals("ABCD-1234", deepLink?.pairCode)
        assertEquals(1900000000L, deepLink?.expiresAt)

        val jsonPayload = ServerPairingParser.parse(
            """{"url":"https://10.0.0.5:5000/","code":"WXYZ-9876","exp":1950000000}"""
        )
        assertEquals("https://10.0.0.5:5000", jsonPayload?.serverUrl)
        assertEquals("WXYZ-9876", jsonPayload?.pairCode)
        assertEquals(1950000000L, jsonPayload?.expiresAt)

        val plainUrl = ServerPairingParser.parse("192.168.0.10:5000/")
        assertEquals("http://192.168.0.10:5000", plainUrl?.serverUrl)
        assertNull(plainUrl?.pairCode)

        assertNull(ServerPairingParser.parse(""))
        assertNull(ServerPairingParser.parse("breachshield://pair?code=ONLYCODE"))
    }
}

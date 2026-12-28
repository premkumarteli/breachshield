package com.osint.breachshield.gateway

import androidx.compose.ui.graphics.luminance
import com.osint.breachshield.gateway.ui.navigation.NavRoutes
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

class V9GlobeStabilizationTest {

    @Test
    fun navRoutesAreUniqueAndValid() {
        val routes = listOf(
            NavRoutes.INTRO,
            NavRoutes.ONBOARDING,
            NavRoutes.LANDING,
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
    fun obsidianAndPearlThemesHaveReadableContrast() {
        assertTrue(LiquidGlassColorScheme.background.luminance() < 0.05f)
        assertTrue(LiquidGlassColorScheme.onSurface.luminance() > 0.70f)

        assertTrue(PearlColorScheme.background.luminance() > 0.75f)
        assertTrue(PearlColorScheme.surface.luminance() > 0.90f)
        assertTrue(PearlColorScheme.onSurface.luminance() < 0.05f)

        assertNotEquals(LiquidGlassColorScheme.background, PearlColorScheme.background)
        assertNotEquals(LiquidGlassColorScheme.onSurface, PearlColorScheme.onSurface)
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

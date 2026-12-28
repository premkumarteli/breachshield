package com.osint.breachshield.gateway.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * BreachShield Static Monochrome Black & White Theme:
 * - Pure Black (#000000) dark and Crisp White (#F8F8F8 / #FFFFFF) light surfaces.
 * - Icons, headings, borders, and dock stay pure Black & White monochrome.
 * - Understated hardware LED tones are reserved strictly for live status indicators
 *   and destructive actions (no blue, cyan, or purple tints).
 */
val ObsidianBg = Color(0xFF000000)
val ObsidianSurface = Color(0xFF0B0B0C)
val GlassSurfaceColor = Color(0x0DFFFFFF)
val GlassBorderColor = Color(0x1FFFFFFF)
val GlassBorderFocused = Color(0xFFFFFFFF)

// Monochrome aliases + muted hardware LED tones for real telemetry states
val AccentCyan = Color(0xFFE4E4E7)
val AccentBlue = Color(0xFFA1A1AA)
val MatrixGreen = Color(0xFF58B376)
val WarningAmber = Color(0xFFD1A04B)
val CriticalRed = Color(0xFFD96060)
val AccentViolet = Color(0xFFA1A1AA)

val SlateTextPrimary = Color(0xFFFFFFFF)
val SlateTextSecondary = Color(0xFF9E9EA6)
val SlateTextMuted = Color(0xFF71717A)

val AmbientCyan = Color(0x14FFFFFF)
val AmbientCobalt = Color(0x0AFFFFFF)

@Immutable
data class BreachSemanticColors(
    val success: Color,
    val warning: Color,
    val critical: Color,
    val accentCyan: Color,
    val accentIndigo: Color,
    val hairline: Color,
    val subtleFill: Color,
    val glassFill: Color,
    val glassBlurTint: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color
)

private val DarkSemanticColors = BreachSemanticColors(
    success = Color(0xFF58B376),
    warning = Color(0xFFD1A04B),
    critical = Color(0xFFD96060),
    accentCyan = Color(0xFFE4E4E7),
    accentIndigo = Color(0xFFA1A1AA),
    hairline = Color(0x1FFFFFFF),
    subtleFill = Color(0xFF141416),
    glassFill = Color(0xFF0B0B0C),
    glassBlurTint = Color(0xA6121214),
    glassBorderTop = Color(0x33FFFFFF),
    glassBorderBottom = Color(0x1AFFFFFF)
)

private val LightSemanticColors = BreachSemanticColors(
    success = Color(0xFF1E6F3E),
    warning = Color(0xFF8E6319),
    critical = Color(0xFF9B2C2C),
    accentCyan = Color(0xFF18181B),
    accentIndigo = Color(0xFF52525B),
    hairline = Color(0x14000000),
    subtleFill = Color(0xFFF0F0F2),
    glassFill = Color(0xFFFFFFFF),
    glassBlurTint = Color(0xC0FFFFFF),
    glassBorderTop = Color(0x22000000),
    glassBorderBottom = Color(0x14000000)
)

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }

val LiquidGlassColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF18181B),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF58B376),
    onSecondary = Color(0xFF000000),
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = Color(0xFF161618),
    onSurfaceVariant = SlateTextSecondary,
    error = CriticalRed,
    onError = Color.White,
    outline = SlateTextMuted,
    outlineVariant = Color(0x26FFFFFF)
)

val PearlColorScheme = lightColorScheme(
    primary = Color(0xFF09090B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF09090B),
    secondary = Color(0xFF1E6F3E),
    onSecondary = Color.White,
    background = Color(0xFFF8F8F8),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFEEEEF0),
    onSurfaceVariant = Color(0xFF5C5C64),
    error = Color(0xFF9B2C2C),
    onError = Color.White,
    outline = Color(0xFF71717A),
    outlineVariant = Color(0x18000000)
)

private val Editorial = FontFamily.SansSerif
private val DataFace = FontFamily.Monospace

val CyberTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = (-0.35).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    titleMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DataFace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DataFace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun BreachShieldTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val target = if (darkTheme) LiquidGlassColorScheme else PearlColorScheme
    val targetSemantic = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalSemanticColors provides targetSemantic
    ) {
        MaterialTheme(
            colorScheme = target,
            typography = CyberTypography,
            content = content
        )
    }
}

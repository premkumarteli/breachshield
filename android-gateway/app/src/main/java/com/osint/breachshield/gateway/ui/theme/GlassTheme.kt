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
 * - Pure Obsidian Black (#000000) dark and Crisp White (#F6F6F7 / #FFFFFF) light surfaces.
 * - Semantic color tokens are reserved strictly for functional icon & status accents.
 */
val ObsidianBg = Color(0xFF000000)
val ObsidianSurface = Color(0xFF0D0E11)
val GlassSurfaceColor = Color(0x0DFFFFFF)
val GlassBorderColor = Color(0x1FFFFFFF)
val GlassBorderFocused = Color(0xFFFFFFFF)

// Functional icon & status accents (kept off surfaces/backgrounds)
val AccentCyan = Color(0xFF3B82F6)
val AccentBlue = Color(0xFF2563EB)
val MatrixGreen = Color(0xFF22C55E)
val WarningAmber = Color(0xFFF59E0B)
val CriticalRed = Color(0xFFEF4444)
val AccentViolet = Color(0xFF8B5CF6)

val SlateTextPrimary = Color(0xFFFFFFFF)
val SlateTextSecondary = Color(0xFFA1A1AA)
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
    success = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
    critical = Color(0xFFEF4444),
    accentCyan = Color(0xFF60A5FA),
    accentIndigo = Color(0xFFA78BFA),
    hairline = Color(0x2EFFFFFF),
    subtleFill = Color(0xFF141519),
    glassFill = Color(0x47121418),
    glassBlurTint = Color(0x4216181E),
    glassBorderTop = Color(0x4DFFFFFF),
    glassBorderBottom = Color(0x1CFFFFFF)
)

private val LightSemanticColors = BreachSemanticColors(
    success = Color(0xFF16A34A),
    warning = Color(0xFFD97706),
    critical = Color(0xFFDC2626),
    accentCyan = Color(0xFF2563EB),
    accentIndigo = Color(0xFF7C3AED),
    hairline = Color(0x1D000000),
    subtleFill = Color(0xFFECECEF),
    glassFill = Color(0x78FFFFFF),
    glassBlurTint = Color(0x42FFFFFF),
    glassBorderTop = Color(0xE6FFFFFF),
    glassBorderBottom = Color(0x22000000)
)

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }

val LiquidGlassColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1A1B1F),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF22C55E),
    onSecondary = Color(0xFF000000),
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = Color(0xFF17181C),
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
    secondary = Color(0xFF16A34A),
    onSecondary = Color.White,
    background = Color(0xFFF6F6F7),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFECECEF),
    onSurfaceVariant = Color(0xFF52525B),
    error = Color(0xFFDC2626),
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

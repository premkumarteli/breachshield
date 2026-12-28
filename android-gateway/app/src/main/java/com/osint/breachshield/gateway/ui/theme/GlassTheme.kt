package com.osint.breachshield.gateway.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * BreachShield 8dp Spatial Spacing Grid
 */
object BreachSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
    val minTouchTarget = 48.dp
}

/**
 * BreachShield Surface & Control Corner Radii
 */
object BreachRadii {
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val pill = 32.dp
}

/**
 * Coherent Motion Curves & Controlled Durations
 */
object BreachMotion {
    val StandardEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val DockEasing = CubicBezierEasing(0.20f, 0.80f, 0.20f, 1.0f)
    const val FastMs = 180
    const val StandardMs = 280
    const val SlowMs = 460
    const val GlobeOrbitMs = 42_000
}

/**
 * OKLCH-calibrated Obsidian (Dark) & Pearl (Light) Palette:
 * - Obsidian: Pure black OLED base (#000000), charcoal surfaces (#0B0C0F / #14161B),
 *   WCAG 2.2 AA+ monochrome ink hierarchy.
 * - Pearl: Cool architectural pearl (#F4F5F7), crystal white elevated panels (#FFFFFF),
 *   high-legibility graphite text (#0A0B0E / #474D59 / #5A606E).
 * - Functional chromatic color strictly scoped to icons, status badges, trend lines, and destructive CTAs.
 */
val ObsidianBg = Color(0xFF000000)
val ObsidianSurface = Color(0xFF0B0C0F)
val GlassSurfaceColor = Color(0x14FFFFFF)
val GlassBorderColor = Color(0x26FFFFFF)
val GlassBorderFocused = Color(0xFFFFFFFF)

val AccentCyan = Color(0xFF60A5FA)
val AccentBlue = Color(0xFF2563EB)
val MatrixGreen = Color(0xFF22C55E)
val WarningAmber = Color(0xFFF59E0B)
val CriticalRed = Color(0xFFEF4444)
val AccentViolet = Color(0xFFA78BFA)

val SlateTextPrimary = Color(0xFFF5F6F8)
val SlateTextSecondary = Color(0xFFA8ADB8)
val SlateTextMuted = Color(0xFF8B929E)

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
    val glassBorderBottom: Color,
    val globeWire: Color,
    val globeAtmosphere: Color
)

private val DarkSemanticColors = BreachSemanticColors(
    success = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
    critical = Color(0xFFEF4444),
    accentCyan = Color(0xFF60A5FA),
    accentIndigo = Color(0xFFA78BFA),
    hairline = Color(0x2EFFFFFF),
    subtleFill = Color(0xFF14161B),
    glassFill = Color(0x4712151B),
    glassBlurTint = Color(0x42161920),
    glassBorderTop = Color(0x52FFFFFF),
    glassBorderBottom = Color(0x1CFFFFFF),
    globeWire = Color(0xFFD9DDE4),
    globeAtmosphere = Color(0x28FFFFFF)
)

private val LightSemanticColors = BreachSemanticColors(
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    critical = Color(0xFFB91C1C),
    accentCyan = Color(0xFF1D4ED8),
    accentIndigo = Color(0xFF6D28D9),
    hairline = Color(0x20000000),
    subtleFill = Color(0xFFE8EAEF),
    glassFill = Color(0x88FFFFFF),
    glassBlurTint = Color(0x44FFFFFF),
    glassBorderTop = Color(0xF5FFFFFF),
    glassBorderBottom = Color(0x22000000),
    globeWire = Color(0xFF474D59),
    globeAtmosphere = Color(0x246C7380)
)

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }
val LocalReducedMotion = staticCompositionLocalOf { false }

val LiquidGlassColorScheme = darkColorScheme(
    primary = Color(0xFFF5F6F8),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1A1D24),
    onPrimaryContainer = Color(0xFFF5F6F8),
    secondary = Color(0xFF22C55E),
    onSecondary = Color(0xFF000000),
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = Color(0xFF14161B),
    onSurfaceVariant = SlateTextSecondary,
    error = CriticalRed,
    onError = Color.White,
    outline = SlateTextMuted,
    outlineVariant = Color(0x29FFFFFF)
)

val PearlColorScheme = lightColorScheme(
    primary = Color(0xFF0A0B0E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E6EB),
    onPrimaryContainer = Color(0xFF0A0B0E),
    secondary = Color(0xFF15803D),
    onSecondary = Color.White,
    background = Color(0xFFF4F5F7),
    onBackground = Color(0xFF0A0B0E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0A0B0E),
    surfaceVariant = Color(0xFFE8EAEF),
    onSurfaceVariant = Color(0xFF474D59),
    error = Color(0xFFB91C1C),
    onError = Color.White,
    outline = Color(0xFF5A606E),
    outlineVariant = Color(0x1F000000)
)

private val Editorial = FontFamily.SansSerif
private val DataFace = FontFamily.Monospace

/**
 * 4-Size Primary Typography Hierarchy:
 * 1. Display (28sp) — Hero titles & primary KPIs
 * 2. Title (18sp)   — Card & section headlines
 * 3. Body (14sp)    — Primary reading & controls
 * 4. Label (11sp)   — Monospace eyebrows, badges & metadata (minimum readable AA scale)
 */
val CyberTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.7).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.35).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = Editorial,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DataFace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DataFace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun BreachShieldTheme(
    darkTheme: Boolean,
    reducedMotion: Boolean = rememberReducedMotion(),
    content: @Composable () -> Unit
) {
    val target = if (darkTheme) LiquidGlassColorScheme else PearlColorScheme
    val targetSemantic = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalSemanticColors provides targetSemantic,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = target,
            typography = CyberTypography,
            content = content
        )
    }
}

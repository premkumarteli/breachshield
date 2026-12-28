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
 * BreachShield Tactical Obsidian & Pearl design tokens.
 * High-contrast dark surfaces paired with electric cyan/emerald telemetry signals,
 * plus an accessible Pearl light appearance with readable contrast.
 */
val ObsidianBg = Color(0xFF06090F)
val ObsidianSurface = Color(0xFF0D131D)
val GlassSurfaceColor = Color(0xB30F1725)
val GlassBorderColor = Color(0x2694A3B8)
val GlassBorderFocused = Color(0x9922D3EE)

// Legacy aliases preserved for internal semantic consistency
val AccentCyan = Color(0xFF22D3EE)
val AccentBlue = Color(0xFF38BDF8)
val MatrixGreen = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val CriticalRed = Color(0xFFF43F5E)
val AccentViolet = Color(0xFF818CF8)

val SlateTextPrimary = Color(0xFFF1F5F9)
val SlateTextSecondary = Color(0xFF94A3B8)
val SlateTextMuted = Color(0xFF64748B)

val AmbientCyan = Color(0x1A22D3EE)
val AmbientCobalt = Color(0x1410B981)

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
    success = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    critical = Color(0xFFF43F5E),
    accentCyan = Color(0xFF22D3EE),
    accentIndigo = Color(0xFF818CF8),
    hairline = Color(0x2494A3B8),
    subtleFill = Color(0xFF151E2C),
    glassFill = Color(0xB80E1522),
    glassBlurTint = Color(0x8A0B111C),
    glassBorderTop = Color(0x3DFFFFFF),
    glassBorderBottom = Color(0x1F22D3EE)
)

private val LightSemanticColors = BreachSemanticColors(
    success = Color(0xFF059669),
    warning = Color(0xFFB45309),
    critical = Color(0xFFE11D48),
    accentCyan = Color(0xFF0284C7),
    accentIndigo = Color(0xFF4F46E5),
    hairline = Color(0x1F0F172A),
    subtleFill = Color(0xFFE6ECF4),
    glassFill = Color(0xD9FFFFFF),
    glassBlurTint = Color(0xB8F8FAFC),
    glassBorderTop = Color(0x380F172A),
    glassBorderBottom = Color(0x1C0284C7)
)

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }

val LiquidGlassColorScheme = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF041018),
    primaryContainer = Color(0xFF0F2938),
    onPrimaryContainer = Color(0xFFE0F7FA),
    secondary = Color(0xFF10B981),
    onSecondary = Color(0xFF03150E),
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = Color(0xFF151E2C),
    onSurfaceVariant = SlateTextSecondary,
    error = CriticalRed,
    onError = Color.White,
    outline = SlateTextMuted,
    outlineVariant = Color(0x2494A3B8)
)

val PearlColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6ECF4),
    onSurfaceVariant = Color(0xFF475569),
    error = Color(0xFFE11D48),
    onError = Color.White,
    outline = Color(0xFF64748B),
    outlineVariant = Color(0x1F0F172A)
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
    val animSpec = tween<Color>(420)

    val background by animateColorAsState(target.background, animSpec, label = "themeBackground")
    val surface by animateColorAsState(target.surface, animSpec, label = "themeSurface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, animSpec, label = "themeSurfaceVariant")
    val primary by animateColorAsState(target.primary, animSpec, label = "themePrimary")
    val primaryContainer by animateColorAsState(target.primaryContainer, animSpec, label = "themePrimaryContainer")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, animSpec, label = "themeOnPrimaryContainer")
    val secondary by animateColorAsState(target.secondary, animSpec, label = "themeSecondary")
    val onSurface by animateColorAsState(target.onSurface, animSpec, label = "themeText")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, animSpec, label = "themeSecondaryText")
    val outline by animateColorAsState(target.outline, animSpec, label = "themeOutline")
    val outlineVariant by animateColorAsState(target.outlineVariant, animSpec, label = "themeOutlineVariant")
    val error by animateColorAsState(target.error, animSpec, label = "themeError")

    val success by animateColorAsState(targetSemantic.success, animSpec, label = "semSuccess")
    val warning by animateColorAsState(targetSemantic.warning, animSpec, label = "semWarning")
    val critical by animateColorAsState(targetSemantic.critical, animSpec, label = "semCritical")
    val accentCyan by animateColorAsState(targetSemantic.accentCyan, animSpec, label = "semCyan")
    val accentIndigo by animateColorAsState(targetSemantic.accentIndigo, animSpec, label = "semIndigo")
    val hairline by animateColorAsState(targetSemantic.hairline, animSpec, label = "semHairline")
    val subtleFill by animateColorAsState(targetSemantic.subtleFill, animSpec, label = "semSubtle")
    val glassFill by animateColorAsState(targetSemantic.glassFill, animSpec, label = "semGlass")
    val glassBlurTint by animateColorAsState(targetSemantic.glassBlurTint, animSpec, label = "semBlurTint")
    val glassBorderTop by animateColorAsState(targetSemantic.glassBorderTop, animSpec, label = "semGlassTop")
    val glassBorderBottom by animateColorAsState(targetSemantic.glassBorderBottom, animSpec, label = "semGlassBot")

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalSemanticColors provides BreachSemanticColors(
            success = success,
            warning = warning,
            critical = critical,
            accentCyan = accentCyan,
            accentIndigo = accentIndigo,
            hairline = hairline,
            subtleFill = subtleFill,
            glassFill = glassFill,
            glassBlurTint = glassBlurTint,
            glassBorderTop = glassBorderTop,
            glassBorderBottom = glassBorderBottom
        )
    ) {
        MaterialTheme(
            colorScheme = target.copy(
                background = background,
                surface = surface,
                surfaceVariant = surfaceVariant,
                primary = primary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSurface = onSurface,
                onSurfaceVariant = onSurfaceVariant,
                outline = outline,
                outlineVariant = outlineVariant,
                error = error
            ),
            typography = CyberTypography,
            content = content
        )
    }
}

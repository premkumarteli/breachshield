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
 * BreachShield V10 Contextual Glass design tokens.
 * Monochrome Obsidian Black dark & Pearl White light palette:
 * - Content cards stay quiet flat hairline surfaces.
 * - Live Haze glass is reserved for navigation dock and transient icon controls.
 */
val ObsidianBg = Color(0xFF050607)
val ObsidianSurface = Color(0xFF0D0F12)
val GlassSurfaceColor = Color(0x0AFFFFFF)
val GlassBorderColor = Color(0x1ADCE0E4)
val GlassBorderFocused = Color(0x66F4F2EC)

// Monochrome accent aliases matching v10 CSS tokens
val AccentCyan = Color(0xFFE7E4DC)
val AccentBlue = Color(0xFFC9CDD1)
val MatrixGreen = Color(0xFFD8D8D2)
val WarningAmber = Color(0xFFD4C4A4)
val CriticalRed = Color(0xFFD7A7A7)
val AccentViolet = Color(0xFFC9CDD1)

val SlateTextPrimary = Color(0xFFF0F0ED)
val SlateTextSecondary = Color(0xFFA9ACAE)
val SlateTextMuted = Color(0xFF858783)

val AmbientCyan = Color(0x14E7E4DC)
val AmbientCobalt = Color(0x10C9CDD1)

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
    success = Color(0xFFD8D8D2),
    warning = Color(0xFFD4C4A4),
    critical = Color(0xFFD7A7A7),
    accentCyan = Color(0xFFE7E4DC),
    accentIndigo = Color(0xFFC9CDD1),
    hairline = Color(0x1ADCE0E4),
    subtleFill = Color(0xFF13161A),
    glassFill = Color(0x0AFFFFFF),
    glassBlurTint = Color(0x4D1E2125),
    glassBorderTop = Color(0x47E6EAEE),
    glassBorderBottom = Color(0x1FDCE0E4)
)

private val LightSemanticColors = BreachSemanticColors(
    success = Color(0xFF44484B),
    warning = Color(0xFF8A7656),
    critical = Color(0xFF985D5D),
    accentCyan = Color(0xFF55595D),
    accentIndigo = Color(0xFF666A6D),
    hairline = Color(0x17191C1E),
    subtleFill = Color(0xFFE5E4DF),
    glassFill = Color(0x75FFFFFF),
    glassBlurTint = Color(0x6EFAFAF7),
    glassBorderTop = Color(0xD1FFFFFF),
    glassBorderBottom = Color(0x241E2226)
)

val LocalDarkTheme = staticCompositionLocalOf { true }
val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }

val LiquidGlassColorScheme = darkColorScheme(
    primary = Color(0xFFF4F2EC),
    onPrimary = Color(0xFF050607),
    primaryContainer = Color(0xFF1A1D22),
    onPrimaryContainer = Color(0xFFF0F0ED),
    secondary = Color(0xFFD8D8D2),
    onSecondary = Color(0xFF050607),
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = Color(0xFF15181C),
    onSurfaceVariant = SlateTextSecondary,
    error = CriticalRed,
    onError = Color(0xFF140909),
    outline = SlateTextMuted,
    outlineVariant = Color(0x29DCE0E4)
)

val PearlColorScheme = lightColorScheme(
    primary = Color(0xFF111315),
    onPrimary = Color(0xFFF1F0EB),
    primaryContainer = Color(0xFFE5E4DF),
    onPrimaryContainer = Color(0xFF17191B),
    secondary = Color(0xFF44484B),
    onSecondary = Color(0xFFF1F0EB),
    background = Color(0xFFF1F0EB),
    onBackground = Color(0xFF17191B),
    surface = Color(0xFFFBFAF6),
    onSurface = Color(0xFF17191B),
    surfaceVariant = Color(0xFFE6E4DE),
    onSurfaceVariant = Color(0xFF666A6D),
    error = Color(0xFF985D5D),
    onError = Color.White,
    outline = Color(0xFF77797B),
    outlineVariant = Color(0x241E2226)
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

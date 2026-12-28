package com.osint.breachshield.gateway.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

/** Root chrome HazeState blurring scrolling pages + backdrop under the floating dock & FAB. */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/** Spatial backdrop HazeState blurring only the background canvas under content GlassCards. */
val LocalBackdropHazeState = compositionLocalOf<HazeState?> { null }

val LiquidGlassSpecularBorder = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.36f),
        Color.White.copy(alpha = 0.08f),
        Color.White.copy(alpha = 0.16f)
    )
)

/**
 * Marks a backdrop canvas (spatial relief / wireframe globe) as the live blur source for content GlassCards.
 */
fun Modifier.hazeBackdropSource(): Modifier = composed {
    val backdropHaze = LocalBackdropHazeState.current ?: LocalHazeState.current
    if (backdropHaze != null) {
        this.hazeSource(state = backdropHaze)
    } else {
        this
    }
}

/**
 * Marks the scrolling NavHost viewport as the live blur source for FloatingBottomBar & ShieldAssistant.
 */
fun Modifier.chromeHazeSource(): Modifier = composed {
    val chromeHaze = LocalHazeState.current
    if (chromeHaze != null) {
        this.hazeSource(state = chromeHaze)
    } else {
        this
    }
}

/**
 * True Dual-Layer Liquid Glass material using Haze:
 * - Content cards sample LocalBackdropHazeState so they blur the monochrome spatial backdrop behind them.
 * - Floating dock/FAB/controls sample LocalHazeState (chrome) so they blur scrolling cards & charts beneath them.
 * - Selective blur: call sites for dense lists or inner rows use subtleFill instead of double-blurring.
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(BreachRadii.lg),
    fillColor: Color = Color.Unspecified,
    borderBrush: Brush? = null,
    borderWidth: Dp = 1.dp,
    @Suppress("UNUSED_PARAMETER") elevation: Dp = 0.dp,
    hasSheen: Boolean = true,
    useLiveBlur: Boolean = true,
    useChromeBlur: Boolean = false,
    blurRadius: Dp = 22.dp
): Modifier = composed {
    val darkTheme = LocalDarkTheme.current
    val semantic = LocalSemanticColors.current
    val hazeState = if (useChromeBlur) {
        LocalHazeState.current
    } else {
        LocalBackdropHazeState.current ?: LocalHazeState.current
    }

    val resolvedFill = if (fillColor == Color.Unspecified) {
        semantic.glassFill
    } else {
        fillColor
    }
    val resolvedBorder = borderBrush ?: Brush.verticalGradient(
        colors = listOf(
            semantic.glassBorderTop,
            semantic.glassBorderBottom
        )
    )

    val blurModifier = if (useLiveBlur && hazeState != null) {
        val style = remember(resolvedFill, semantic.glassBlurTint, blurRadius, darkTheme) {
            HazeStyle(
                backgroundColor = resolvedFill,
                tint = HazeTint(semantic.glassBlurTint),
                blurRadius = blurRadius,
                noiseFactor = if (darkTheme) 0.025f else 0.015f,
                fallbackTint = HazeTint(resolvedFill.copy(alpha = (resolvedFill.alpha + 0.30f).coerceAtMost(0.92f)))
            )
        }
        Modifier.hazeEffect(state = hazeState, style = style)
    } else {
        Modifier.background(resolvedFill)
    }

    this
        .clip(shape)
        .then(blurModifier)
        .then(
            if (hasSheen) {
                Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (darkTheme) 0.08f else 0.32f),
                            Color.Transparent,
                            Color.White.copy(alpha = if (darkTheme) 0.02f else 0.12f)
                        )
                    )
                )
            } else {
                Modifier
            }
        )
        .border(borderWidth, resolvedBorder, shape)
}

/**
 * Tactile spring press with subtle haptic confirmation and reduced-motion compliance.
 */
fun Modifier.tactilePress(
    enabled: Boolean = true,
    hapticFeedback: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) 0.97f else 1f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "tactilePressScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) {
            if (hapticFeedback) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        }
}

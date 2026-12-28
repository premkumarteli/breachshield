package com.osint.breachshield.gateway.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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

val LocalHazeState = compositionLocalOf<HazeState?> { null }

val LiquidGlassSpecularBorder = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.24f),
        Color.White.copy(alpha = 0.08f),
        Color(0xFF22D3EE).copy(alpha = 0.14f)
    )
)

/**
 * Marks a container (backdrop + scrollable content) as the live source for Haze blur layers.
 */
fun Modifier.hazeBackdropSource(): Modifier = composed {
    val hazeState = LocalHazeState.current
    if (hazeState != null) {
        this.hazeSource(state = hazeState)
    } else {
        this
    }
}

/**
 * Tactical Glass material:
 * - Uses live Haze backdrop blurring when a HazeState is active in the composition tree
 *   (with Haze's built-in fallback tint on older Android API levels).
 * - Preserves crisp 1px specular border hairlines and theme-adaptive contrast.
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(22.dp),
    fillColor: Color = Color.Unspecified,
    borderBrush: Brush? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 4.dp,
    hasSheen: Boolean = true,
    useLiveBlur: Boolean = false,
    blurRadius: Dp = 22.dp
): Modifier = composed {
    val darkTheme = LocalDarkTheme.current
    val semantic = LocalSemanticColors.current
    val hazeState = LocalHazeState.current

    val resolvedFill = if (fillColor == Color.Unspecified) {
        semantic.glassFill
    } else {
        fillColor
    }
    val resolvedBorder = borderBrush ?: Brush.verticalGradient(
        colors = listOf(
            semantic.glassBorderTop,
            semantic.glassBorderBottom,
            semantic.glassBorderTop.copy(alpha = semantic.glassBorderTop.alpha * 0.35f)
        )
    )

    val blurModifier = if (useLiveBlur && hazeState != null) {
        val style = remember(resolvedFill, semantic.glassBlurTint, blurRadius, darkTheme) {
            HazeStyle(
                backgroundColor = resolvedFill,
                tint = HazeTint(semantic.glassBlurTint),
                blurRadius = blurRadius,
                noiseFactor = if (darkTheme) 0.035f else 0.015f,
                fallbackTint = HazeTint(resolvedFill.copy(alpha = 0.92f))
            )
        }
        Modifier.hazeEffect(state = hazeState, style = style)
    } else {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    resolvedFill.copy(alpha = (resolvedFill.alpha + 0.05f).coerceAtMost(0.98f)),
                    resolvedFill
                )
            )
        )
    }

    this
        .graphicsLayer {
            shadowElevation = elevation.toPx()
            this.shape = shape
            clip = false
        }
        .clip(shape)
        .then(blurModifier)
        .then(
            if (hasSheen) {
                Modifier.background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = if (darkTheme) 0.045f else 0.025f),
                            Color.Transparent
                        ),
                        radius = 520f
                    )
                )
            } else {
                Modifier
            }
        )
        .border(borderWidth, resolvedBorder, shape)
}

/**
 * Tactile spring press with subtle haptic confirmation and preserved Compose click semantics.
 */
fun Modifier.tactilePress(
    enabled: Boolean = true,
    hapticFeedback: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tactilePressScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                if (hapticFeedback) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
        )
}

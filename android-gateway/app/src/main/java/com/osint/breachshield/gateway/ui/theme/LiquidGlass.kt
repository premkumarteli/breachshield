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
        Color.White.copy(alpha = 0.06f),
        Color(0xFFDCE0E4).copy(alpha = 0.14f)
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
    shape: Shape = RoundedCornerShape(23.dp),
    fillColor: Color = Color.Unspecified,
    borderBrush: Brush? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    hasSheen: Boolean = false,
    useLiveBlur: Boolean = false,
    blurRadius: Dp = 26.dp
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
            if (useLiveBlur) semantic.glassBorderTop else semantic.hairline,
            if (useLiveBlur) semantic.glassBorderBottom else semantic.hairline
        )
    )

    val blurModifier = if (useLiveBlur && hazeState != null) {
        val style = remember(resolvedFill, semantic.glassBlurTint, blurRadius, darkTheme) {
            HazeStyle(
                backgroundColor = resolvedFill,
                tint = HazeTint(semantic.glassBlurTint),
                blurRadius = blurRadius,
                noiseFactor = if (darkTheme) 0.025f else 0.01f,
                fallbackTint = HazeTint(resolvedFill.copy(alpha = 0.90f))
            )
        }
        Modifier.hazeEffect(state = hazeState, style = style)
    } else {
        Modifier.background(resolvedFill)
    }

    this
        .then(
            if (elevation > 0.dp) {
                Modifier.graphicsLayer {
                    shadowElevation = elevation.toPx()
                    this.shape = shape
                    clip = false
                }
            } else {
                Modifier
            }
        )
        .clip(shape)
        .then(blurModifier)
        .then(
            if (hasSheen) {
                Modifier.background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = if (darkTheme) 0.03f else 0.02f),
                            Color.Transparent
                        ),
                        radius = 480f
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

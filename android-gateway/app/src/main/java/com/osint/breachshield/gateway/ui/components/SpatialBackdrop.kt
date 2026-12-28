package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.osint.breachshield.gateway.ui.theme.LocalBackdropHazeState
import com.osint.breachshield.gateway.ui.theme.LocalDarkTheme
import com.osint.breachshield.gateway.ui.theme.LocalReducedMotion
import com.osint.breachshield.gateway.ui.theme.hazeBackdropSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Pure Monochrome Spatial Backdrop:
 * - Deep Obsidian (#000000) dark or Crisp Pearl (#F4F5F7) light base.
 * - Restrained atmospheric depth orbs & optional fingerprint contour relief registered inside
 *   LocalBackdropHazeState so sibling GlassCards blur live geometry & gradients behind them.
 * - Honors LocalReducedMotion and supports optional backdropOverlay (such as the revolving
 *   silver wireframe Earth on HomeScreen).
 */
@Composable
fun AmbientCyberCanvas(
    modifier: Modifier = Modifier,
    includeHazeSource: Boolean = true,
    showRidgeRelief: Boolean = false,
    backdropOverlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val dark = LocalDarkTheme.current
    val reducedMotion = LocalReducedMotion.current
    val backdropHaze = rememberHazeState()

    val driftY: Float
    val tiltDeg: Float
    if (reducedMotion || !showRidgeRelief) {
        driftY = -4f
        tiltDeg = -7f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "spatialRidgeMotion")
        val animDrift by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = -10f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ridgeDriftY"
        )
        val animTilt by infiniteTransition.animateFloat(
            initialValue = -8f,
            targetValue = -5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ridgeTiltDeg"
        )
        driftY = animDrift
        tiltDeg = animTilt
    }

    CompositionLocalProvider(LocalBackdropHazeState provides backdropHaze) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (includeHazeSource) Modifier.hazeBackdropSource() else Modifier)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cx = w * 0.50f
                    val cy = h * 0.85f + driftY.dp.toPx()

                    // Monochrome atmospheric key & fill light orbs for genuine glass refraction
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (dark) Color(0x1EFFFFFF) else Color(0xFFFFFFFF),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.84f, h * 0.14f),
                            radius = w * 0.72f
                        ),
                        radius = w * 0.72f,
                        center = Offset(w * 0.84f, h * 0.14f)
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (dark) Color(0x14FFFFFF) else Color(0x14000000),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.16f, h * 0.48f),
                            radius = w * 0.64f
                        ),
                        radius = w * 0.64f,
                        center = Offset(w * 0.16f, h * 0.48f)
                    )

                    if (showRidgeRelief) {
                        val haloColor = if (dark) Color(0x14FFFFFF) else Color(0x0E000000)
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(haloColor, Color.Transparent),
                                center = Offset(cx, h * 0.84f),
                                radius = w * 0.55f
                            ),
                            topLeft = Offset(cx - w * 0.45f, h * 0.64f),
                            size = Size(w * 0.90f, h * 0.34f)
                        )

                        val ridgeBase = if (dark) Color(0xFFFFFFFF) else Color(0xFF000000)
                        val strokePx = 1.1.dp.toPx()
                        val ringCount = 22
                        val baseStep = w * 0.036f

                        rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
                            for (i in 1..ringCount) {
                                val fraction = i.toFloat() / ringCount.toFloat()
                                val edgeFade = when {
                                    fraction < 0.25f -> 0.55f + fraction * 1.8f
                                    fraction < 0.55f -> 1.0f
                                    else -> ((1f - fraction) / 0.45f).coerceIn(0f, 1f)
                                }
                                val baseAlpha = if (dark) 0.18f else 0.11f
                                val alpha = baseAlpha * edgeFade
                                if (alpha <= 0.005f) continue

                                val rx = i * baseStep * 1.18f
                                val ry = i * baseStep * 0.46f
                                drawOval(
                                    color = ridgeBase.copy(alpha = alpha),
                                    topLeft = Offset(cx - rx, cy - ry),
                                    size = Size(rx * 2f, ry * 2f),
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }
                }

                backdropOverlay()
            }

            content()
        }
    }
}

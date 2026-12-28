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
import com.osint.breachshield.gateway.ui.theme.LocalDarkTheme
import com.osint.breachshield.gateway.ui.theme.hazeBackdropSource

/**
 * V10 Contextual Spatial Backdrop:
 * - Pure Obsidian Black (#050607) or Pearl Parchment (#F1F0EB) base.
 * - Single perspective-tilted concentric fingerprint topographic relief anchored in the lower half,
 *   giving the live Haze-blurred dock and floating icon controls meaningful texture to refract.
 */
@Composable
fun AmbientCyberCanvas(
    modifier: Modifier = Modifier,
    includeHazeSource: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = LocalDarkTheme.current
    val infiniteTransition = rememberInfiniteTransition(label = "v10RidgeReliefMotion")

    val driftY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ridgeDriftY"
    )

    val tiltDeg by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ridgeTiltDeg"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(if (includeHazeSource) Modifier.hazeBackdropSource() else Modifier)
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val cy = h * 0.85f + driftY.dp.toPx()

            // Soft neutral luminance floor beneath the fingerprint ridges
            val haloColor = if (dark) {
                Color(0x16CDD6DE)
            } else {
                Color(0x14464E56)
            }
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor, Color.Transparent),
                    center = Offset(cx, h * 0.84f),
                    radius = w * 0.52f
                ),
                topLeft = Offset(cx - w * 0.45f, h * 0.64f),
                size = Size(w * 0.90f, h * 0.34f)
            )

            // Concentric perspective-tilted fingerprint ridge relief
            val ridgeBase = if (dark) Color(0xFFE1E6EB) else Color(0xFF363D44)
            val strokePx = 1.05.dp.toPx()
            val ringCount = 26
            val baseStep = w * 0.033f

            rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
                for (i in 1..ringCount) {
                    val fraction = i.toFloat() / ringCount.toFloat()
                    // Radial vignette attenuation matching the CSS mask fade
                    val edgeFade = when {
                        fraction < 0.25f -> 0.55f + fraction * 1.8f
                        fraction < 0.55f -> 1.0f
                        else -> ((1f - fraction) / 0.45f).coerceIn(0f, 1f)
                    }
                    val baseAlpha = if (dark) 0.14f else 0.11f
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

        content()
    }
}

package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.osint.breachshield.gateway.ui.theme.LocalDarkTheme
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.hazeBackdropSource
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private data class GlobeArc(
    val startLat: Double,
    val startLon: Double,
    val endLat: Double,
    val endLon: Double,
    val isEmerald: Boolean
)

private val TelemetryArcs = listOf(
    GlobeArc(37.7, -122.4, 51.5, -0.1, false),
    GlobeArc(28.6, 77.2, 1.35, 103.8, true),
    GlobeArc(52.5, 13.4, 40.7, -74.0, false),
    GlobeArc(35.6, 139.7, 22.3, 114.2, true),
    GlobeArc(-23.5, -46.6, 48.8, 2.35, false)
)

/**
 * Tactical Spatial Backdrop featuring:
 * - Atmospheric obsidian/pearl radial glow mesh
 * - Centered, slowly revolving 3D-projected silver wireframe Earth
 * - Live animated telemetry/relay arcs & node beacons over visible hemispheres
 * - Automatically registered as a Haze live-blur source for floating bars & cards
 */
@Composable
fun AmbientCyberCanvas(
    modifier: Modifier = Modifier,
    includeHazeSource: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val dark = LocalDarkTheme.current
    val semantic = LocalSemanticColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "tacticalGlobeMotion")

    val lonRotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globeRotationDeg"
    )

    val arcPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arcPulse"
    )

    val reusablePath = remember { Path() }
    val arcPath = remember { Path() }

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
            val cy = h * 0.48f
            val radius = min(w * 0.45f, h * 0.29f)
            val center = Offset(cx, cy)

            // Tactical atmospheric glow mesh (upper-right cyan + lower-left emerald)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        semantic.accentCyan.copy(alpha = if (dark) 0.14f else 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f, h * 0.12f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.85f, h * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        semantic.success.copy(alpha = if (dark) 0.10f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.14f, h * 0.82f),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(w * 0.14f, h * 0.82f)
            )

            // Sphere volume shadow & limb lighting
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (dark) {
                        listOf(Color(0x283B4B62), Color(0x18131A26), Color.Transparent)
                    } else {
                        listOf(Color(0x38FFFFFF), Color(0x1C94A3B8), Color.Transparent)
                    },
                    center = Offset(cx - radius * 0.30f, cy - radius * 0.36f),
                    radius = radius * 1.45f
                ),
                radius = radius,
                center = center
            )

            val wireframeColor = if (dark) Color(0xFFCBD5E1) else Color(0xFF475569)
            val strokePx = maxOf(0.8f, w / 680f)

            // Latitude wireframe rings (front hemisphere)
            for (latDeg in -75..75 step 15) {
                val lat = Math.toRadians(latDeg.toDouble())
                val cosLat = cos(lat)
                val sinLat = sin(lat)
                reusablePath.reset()
                var started = false
                for (step in 0..72) {
                    val lon = Math.toRadians(step * 5.0)
                    val z = cosLat * cos(lon)
                    if (z > -0.02) {
                        val px = cx + (cosLat * sin(lon) * radius).toFloat()
                        val py = cy - (sinLat * radius).toFloat()
                        if (!started) {
                            reusablePath.moveTo(px, py)
                            started = true
                        } else {
                            reusablePath.lineTo(px, py)
                        }
                    } else {
                        started = false
                    }
                }
                val alpha = ((if (dark) 0.11f else 0.10f) + (15 - abs(latDeg) / 6) / 300f).coerceIn(0.05f, 0.28f)
                drawPath(
                    path = reusablePath,
                    color = wireframeColor.copy(alpha = alpha),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Revolving meridians
            val rotDeg = lonRotationDeg.toDouble()
            for (lonIdx in 0 until 24) {
                val lon = Math.toRadians(lonIdx * 15.0 + rotDeg)
                val sinLon = sin(lon)
                val cosLon = cos(lon)
                reusablePath.reset()
                var started = false
                for (step in 0..36) {
                    val lat = Math.toRadians(-90.0 + step * 5.0)
                    val cosLat = cos(lat)
                    val z = cosLat * cosLon
                    if (z > -0.02) {
                        val px = cx + (cosLat * sinLon * radius).toFloat()
                        val py = cy - (sin(lat) * radius).toFloat()
                        if (!started) {
                            reusablePath.moveTo(px, py)
                            started = true
                        } else {
                            reusablePath.lineTo(px, py)
                        }
                    } else {
                        started = false
                    }
                }
                drawPath(
                    path = reusablePath,
                    color = wireframeColor.copy(alpha = if (dark) 0.15f else 0.13f),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Bright sphere limb & tilted orbital satellite ring
            drawCircle(
                color = wireframeColor.copy(alpha = if (dark) 0.26f else 0.22f),
                radius = radius,
                center = center,
                style = Stroke(width = maxOf(1f, w / 460f))
            )

            rotate(degrees = -19f, pivot = center) {
                drawOval(
                    color = semantic.accentCyan.copy(alpha = if (dark) 0.18f else 0.14f),
                    topLeft = Offset(cx - radius * 1.38f, cy - radius * 0.38f),
                    size = Size(radius * 2.76f, radius * 0.76f),
                    style = Stroke(width = maxOf(0.85f, w / 620f))
                )
            }

            // Live animated telemetry / relay arcs on visible hemisphere
            fun projectPoint(latDeg: Double, lonDeg: Double, altitude: Float = 1f): Triple<Float, Float, Double> {
                val lat = Math.toRadians(latDeg)
                val lon = Math.toRadians(lonDeg + rotDeg)
                val x = cos(lat) * sin(lon)
                val y = sin(lat)
                val z = cos(lat) * cos(lon)
                return Triple(
                    cx + (x * radius * altitude).toFloat(),
                    cy - (y * radius * altitude).toFloat(),
                    z
                )
            }

            TelemetryArcs.forEachIndexed { idx, arc ->
                val tone = if (arc.isEmerald) semantic.success else semantic.accentCyan
                val pStart = projectPoint(arc.startLat, arc.startLon)
                val pEnd = projectPoint(arc.endLat, arc.endLon)
                if (pStart.third > 0.08 && pEnd.third > 0.08) {
                    val midLat = (arc.startLat + arc.endLat) / 2.0
                    val midLon = (arc.startLon + arc.endLon) / 2.0
                    val pMid = projectPoint(midLat, midLon, altitude = 1.16f)

                    arcPath.reset()
                    arcPath.moveTo(pStart.first, pStart.second)
                    arcPath.quadraticTo(pMid.first, pMid.second, pEnd.first, pEnd.second)

                    drawPath(
                        path = arcPath,
                        color = tone.copy(alpha = if (dark) 0.28f else 0.22f),
                        style = Stroke(width = 1.25f, cap = StrokeCap.Round)
                    )

                    // Node beacons
                    val localPulse = (arcPulse + idx * 0.19f) % 1f
                    val beaconAlpha = (1f - localPulse) * 0.55f
                    drawCircle(color = tone.copy(alpha = 0.72f), radius = 2.6f, center = Offset(pStart.first, pStart.second))
                    drawCircle(color = tone.copy(alpha = 0.72f), radius = 2.6f, center = Offset(pEnd.first, pEnd.second))
                    drawCircle(
                        color = tone.copy(alpha = beaconAlpha),
                        radius = 3f + localPulse * 9f,
                        center = Offset(pEnd.first, pEnd.second),
                        style = Stroke(width = 1.1f)
                    )
                }
            }

            // Subtle tactical reticle ticks on outer corners
            val tickAlpha = if (dark) 0.14f else 0.12f
            val stars = listOf(0.11f to 0.18f, 0.86f to 0.26f, 0.16f to 0.64f, 0.88f to 0.72f, 0.26f to 0.89f, 0.76f to 0.88f)
            stars.forEachIndexed { i, pair ->
                drawCircle(
                    color = wireframeColor.copy(alpha = tickAlpha + (i % 2) * 0.05f),
                    radius = maxOf(1.1f, w / 480f),
                    center = Offset(w * pair.first, h * pair.second)
                )
            }
        }

        // Scrollable / foreground screen content sits inside the same hazeSource region or on top
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (includeHazeSource) Modifier.hazeBackdropSource() else Modifier)
        ) {
            content()
        }
    }
}

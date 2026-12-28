package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.osint.breachshield.gateway.ui.theme.BreachMotion
import com.osint.breachshield.gateway.ui.theme.LocalDarkTheme
import com.osint.breachshield.gateway.ui.theme.LocalReducedMotion
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature V9 Revolving Silver Wireframe Earth — GPU-friendly Canvas renderer.
 *
 * Preserves V9 geometry & identity:
 * - Latitude contours (-75°..75° step 15°) with front-hemisphere visibility culling (z > -0.025)
 * - Revolving 15° meridians around the tilted polar axis
 * - Upper-left pearl specular lighting tapering into a shadowed silver terminator
 * - Crisp planetary limb and -19° inclined orbital ring
 * - Zero per-frame object allocations in trigonometric tables; honors LocalReducedMotion
 */
@Composable
fun RevolvingWireframeGlobe(
    modifier: Modifier = Modifier,
    postureColor: Color? = null,
    showOrbitalRing: Boolean = true
) {
    val dark = LocalDarkTheme.current
    val semantic = LocalSemanticColors.current
    val reducedMotion = LocalReducedMotion.current

    val rotationPhaseDeg: Float = if (reducedMotion) {
        24f
    } else {
        val transition = rememberInfiniteTransition(label = "revolvingWireframeEarth")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = BreachMotion.GlobeOrbitMs, easing = LinearEasing)
            ),
            label = "globeLonPhase"
        )
        phase
    }

    // Precompute trigonometric tables & reusable Path once per composition (zero GC churn)
    val tables = remember { GlobeTrigTables() }
    val reusablePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = (minOf(w, h) * 0.37f).coerceAtLeast(24f)
        val cx = w * 0.5f
        val cy = h * 0.5f

        // 1. Atmospheric outer pearl/graphite bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (dark) {
                    listOf(
                        Color(0x2EFFFFFF),
                        Color(0x10B4BCC8),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0x66FFFFFF),
                        Color(0x1E808896),
                        Color.Transparent
                    )
                },
                center = Offset(cx - radius * 0.24f, cy - radius * 0.30f),
                radius = radius * 1.55f
            ),
            radius = radius * 1.55f,
            center = Offset(cx, cy)
        )

        // 2. Sphere volume: pearl-lit upper-left hemisphere falling into a silver terminator
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (dark) {
                    listOf(
                        Color(0x3058606E),
                        Color(0x1C1E222A),
                        Color(0x08000000)
                    )
                } else {
                    listOf(
                        Color(0x90FFFFFF),
                        Color(0x288C94A2),
                        Color(0x10474D59)
                    )
                },
                center = Offset(cx - radius * 0.34f, cy - radius * 0.38f),
                radius = radius * 1.42f
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        val wireColor = semantic.globeWire
        val strokeWidthPx = maxOf(0.85.dp.toPx(), radius / 115f)
        val phaseRad = rotationPhaseDeg * (PI / 180.0)
        val tiltCos = tables.axialTiltCos
        val tiltSin = tables.axialTiltSin

        // Project sphere point with subtle 11° axial tilt for natural 3D depth
        fun projectX(cosLat: Double, sinLat: Double, lonRad: Double): Float {
            val x0 = cosLat * sin(lonRad)
            return cx + (x0 * radius).toFloat()
        }

        fun projectY(cosLat: Double, sinLat: Double, lonRad: Double): Float {
            val y0 = sinLat * tiltCos - (cosLat * cos(lonRad)) * tiltSin
            return cy - (y0 * radius).toFloat()
        }

        fun projectZ(cosLat: Double, sinLat: Double, lonRad: Double): Double {
            return sinLat * tiltSin + (cosLat * cos(lonRad)) * tiltCos
        }

        // 3. Latitude parallels (-75°..75° step 15°) with front-hemisphere culling
        for (i in tables.latCos.indices) {
            val cosLat = tables.latCos[i]
            val sinLat = tables.latSin[i]
            val latDeg = tables.latDegs[i]
            reusablePath.reset()
            var started = false

            for (s in tables.latStepsRad.indices) {
                val lonRad = tables.latStepsRad[s] + phaseRad
                val z = projectZ(cosLat, sinLat, lonRad)
                if (z > -0.025) {
                    val px = projectX(cosLat, sinLat, lonRad)
                    val py = projectY(cosLat, sinLat, lonRad)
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

            val equatorWeight = if (latDeg == 0) 0.44f else (0.14f + (1f - abs(latDeg) / 90f) * 0.16f)
            val baseAlpha = if (dark) equatorWeight else equatorWeight * 1.08f
            drawPath(
                path = reusablePath,
                color = wireColor.copy(alpha = baseAlpha.coerceIn(0.10f, 0.56f)),
                style = Stroke(width = if (latDeg == 0) strokeWidthPx * 1.35f else strokeWidthPx, cap = StrokeCap.Round)
            )
        }

        // 4. Revolving meridians (every 15° around 360°)
        for (lonDeg in 0 until 360 step 15) {
            val lonRad = lonDeg * (PI / 180.0) + phaseRad
            reusablePath.reset()
            var started = false
            var frontSamples = 0

            for (s in tables.meridianCos.indices) {
                val cosLat = tables.meridianCos[s]
                val sinLat = tables.meridianSin[s]
                val z = projectZ(cosLat, sinLat, lonRad)
                if (z > -0.02) {
                    frontSamples++
                    val px = projectX(cosLat, sinLat, lonRad)
                    val py = projectY(cosLat, sinLat, lonRad)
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

            if (frontSamples > 1) {
                val isPrime = lonDeg % 90 == 0
                val alpha = if (isPrime) {
                    if (dark) 0.34f else 0.32f
                } else {
                    if (dark) 0.21f else 0.19f
                }
                drawPath(
                    path = reusablePath,
                    color = wireColor.copy(alpha = alpha),
                    style = Stroke(width = if (isPrime) strokeWidthPx * 1.25f else strokeWidthPx, cap = StrokeCap.Round)
                )
            }
        }

        // 5. Crisp planetary limb & subtle Fresnel specular rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    wireColor.copy(alpha = if (dark) 0.54f else 0.46f),
                    wireColor.copy(alpha = if (dark) 0.14f else 0.12f),
                    wireColor.copy(alpha = if (dark) 0.34f else 0.26f)
                ),
                start = Offset(cx - radius, cy - radius),
                end = Offset(cx + radius, cy + radius)
            ),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = maxOf(1.1.dp.toPx(), strokeWidthPx * 1.4f))
        )

        // 6. Tilted -19° orbital plane + subtle posture telemetry node
        if (showOrbitalRing) {
            val rx = radius * 1.36f
            val ry = radius * 0.36f
            rotate(degrees = -19f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = wireColor.copy(alpha = if (dark) 0.22f else 0.20f),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = strokeWidthPx * 1.1f)
                )

                // Single orbital telemetry beacon riding the inclination ring
                val beaconRad = phaseRad * 1.5
                val bx = cx + (cos(beaconRad) * rx).toFloat()
                val by = cy + (sin(beaconRad) * ry).toFloat()
                val beaconColor = postureColor ?: wireColor
                drawCircle(
                    color = beaconColor.copy(alpha = 0.26f),
                    radius = 5.5.dp.toPx(),
                    center = Offset(bx, by)
                )
                drawCircle(
                    color = beaconColor,
                    radius = 2.6.dp.toPx(),
                    center = Offset(bx, by)
                )
            }
        }
    }
}

private class GlobeTrigTables {
    val axialTiltCos = cos(11.0 * (PI / 180.0))
    val axialTiltSin = sin(11.0 * (PI / 180.0))

    val latDegs = (-75..75 step 15).toList()
    val latCos = DoubleArray(latDegs.size) { cos(latDegs[it] * (PI / 180.0)) }
    val latSin = DoubleArray(latDegs.size) { sin(latDegs[it] * (PI / 180.0)) }

    val latStepsRad = DoubleArray(121) { step -> (step * 3.0) * (PI / 180.0) }

    val meridianCos = DoubleArray(61) { step -> cos((-90.0 + step * 3.0) * (PI / 180.0)) }
    val meridianSin = DoubleArray(61) { step -> sin((-90.0 + step * 3.0) * (PI / 180.0)) }
}

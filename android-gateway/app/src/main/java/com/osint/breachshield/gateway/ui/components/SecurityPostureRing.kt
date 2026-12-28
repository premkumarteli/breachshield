package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import kotlin.math.cos
import kotlin.math.sin

enum class PostureState {
    AWAITING,
    OPERATIONAL,
    ATTENTION,
    DEGRADED
}

/**
 * Animated 270-degree Tactical Security Posture Ring hero card.
 * Displays real server-reported operational posture without inventing synthetic scores.
 */
@Composable
fun SecurityPostureHeroCard(
    postureState: PostureState,
    statusTitle: String,
    statusSubtitle: String,
    badgeText: String,
    ringFraction: Float?,
    centerLabel: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val tone = when (postureState) {
        PostureState.OPERATIONAL -> semantic.success
        PostureState.ATTENTION -> semantic.warning
        PostureState.DEGRADED -> semantic.critical
        PostureState.AWAITING -> MaterialTheme.colorScheme.outline
    }

    val targetFraction = (ringFraction ?: 0.14f).coerceIn(0.08f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 270f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "postureSweep"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "posturePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "postureGlowAlpha"
    )

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        borderColor = if (postureState == PostureState.AWAITING) null else tone.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(tone)
                    )
                    Text(
                        text = badgeText.uppercase(),
                        color = tone,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = statusTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 25.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = statusSubtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            // 270-degree Tactical Gauge
            val outlineColor = MaterialTheme.colorScheme.outline
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 7.dp.toPx()
                    val inset = strokePx / 2f + 4.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)
                    val startAngle = 135f

                    // Track
                    drawArc(
                        color = tone.copy(alpha = 0.14f),
                        startAngle = startAngle,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Segmented outer ticks
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val tickOuter = size.minDimension / 2f
                    val tickInner = tickOuter - 3.dp.toPx()
                    for (step in 0..12) {
                        val deg = 135f + step * (270f / 12f)
                        val rad = Math.toRadians(deg.toDouble())
                        val active = (step / 12f) * 270f <= animatedSweep
                        drawLine(
                            color = (if (active) tone else outlineColor).copy(alpha = if (active) 0.65f else 0.20f),
                            start = Offset(
                                center.x + (cos(rad) * tickInner).toFloat(),
                                center.y + (sin(rad) * tickInner).toFloat()
                            ),
                            end = Offset(
                                center.x + (cos(rad) * tickOuter).toFloat(),
                                center.y + (sin(rad) * tickOuter).toFloat()
                            ),
                            strokeWidth = 1.3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Active gradient sweep
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                tone.copy(alpha = 0.65f),
                                semantic.accentCyan,
                                tone
                            )
                        ),
                        startAngle = startAngle,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Inner glow halo
                    if (postureState == PostureState.OPERATIONAL) {
                        drawCircle(
                            color = tone.copy(alpha = pulse * 0.14f),
                            radius = arcSize.width * 0.34f,
                            center = center
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppIcon(
                        icon = when (postureState) {
                            PostureState.OPERATIONAL -> AppIconType.ShieldCheck
                            PostureState.DEGRADED, PostureState.ATTENTION -> AppIconType.ShieldLock
                            PostureState.AWAITING -> AppIconType.Shield
                        },
                        modifier = Modifier.size(20.dp),
                        tint = tone
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = centerLabel,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachMotion
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalReducedMotion
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.tactilePress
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
 * Displays real server-reported operational posture plus a primary action trigger.
 */
@Composable
fun SecurityPostureHeroCard(
    postureState: PostureState,
    statusTitle: String,
    statusSubtitle: String,
    badgeText: String,
    ringFraction: Float?,
    centerLabel: String,
    modifier: Modifier = Modifier,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null
) {
    val semantic = LocalSemanticColors.current
    val reducedMotion = LocalReducedMotion.current
    val tone = when (postureState) {
        PostureState.OPERATIONAL -> semantic.success
        PostureState.ATTENTION -> semantic.warning
        PostureState.DEGRADED -> semantic.critical
        PostureState.AWAITING -> MaterialTheme.colorScheme.outline
    }

    val targetFraction = (ringFraction ?: 0.14f).coerceIn(0.08f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 270f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 820, easing = BreachMotion.StandardEasing),
        label = "postureSweep"
    )

    val pulse: Float = if (reducedMotion || postureState != PostureState.OPERATIONAL) {
        0.35f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "posturePulse")
        val p by infiniteTransition.animateFloat(
            initialValue = 0.20f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = BreachMotion.StandardEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "postureGlowAlpha"
        )
        p
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreachRadii.lg),
        borderColor = if (postureState == PostureState.AWAITING) null else tone.copy(alpha = 0.42f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.sm)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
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
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(BreachSpacing.xs))

                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(BreachSpacing.xxs))
                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (primaryActionLabel != null && onPrimaryAction != null) {
                    Spacer(modifier = Modifier.height(BreachSpacing.sm))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(BreachRadii.sm))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .border(1.dp, semantic.hairline, RoundedCornerShape(BreachRadii.sm))
                            .tactilePress(onClick = onPrimaryAction)
                            .padding(horizontal = BreachSpacing.sm, vertical = BreachSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = primaryActionLabel,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        AppIcon(
                            icon = AppIconType.ChevronRight,
                            modifier = Modifier.size(14.dp),
                            tint = tone
                        )
                    }
                }
            }

            // 270-degree Tactical Gauge
            val outlineColor = MaterialTheme.colorScheme.outline
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 6.5.dp.toPx()
                    val inset = strokePx / 2f + 4.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)
                    val startAngle = 135f

                    drawArc(
                        color = tone.copy(alpha = 0.15f),
                        startAngle = startAngle,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    val center = Offset(size.width / 2f, size.height / 2f)
                    val tickOuter = size.minDimension / 2f
                    val tickInner = tickOuter - 3.dp.toPx()
                    for (step in 0..12) {
                        val deg = 135f + step * (270f / 12f)
                        val rad = Math.toRadians(deg.toDouble())
                        val active = (step / 12f) * 270f <= animatedSweep
                        drawLine(
                            color = (if (active) tone else outlineColor).copy(alpha = if (active) 0.65f else 0.22f),
                            start = Offset(
                                center.x + (cos(rad) * tickInner).toFloat(),
                                center.y + (sin(rad) * tickInner).toFloat()
                            ),
                            end = Offset(
                                center.x + (cos(rad) * tickOuter).toFloat(),
                                center.y + (sin(rad) * tickOuter).toFloat()
                            ),
                            strokeWidth = 1.25.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                tone.copy(alpha = 0.60f),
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
                        modifier = Modifier.size(19.dp),
                        tint = tone
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = centerLabel,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

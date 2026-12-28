package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val upper = status.uppercase()
    val isLive = upper in listOf(
        "ALL_SYSTEMS_OPERATIONAL", "OPERATIONAL", "HEALTHY", "ONLINE", "DELIVERED", "SUCCESS"
    )

    val (dotColor, bgColor, textColor, label) = when (upper) {
        "ALL_SYSTEMS_OPERATIONAL", "OPERATIONAL", "HEALTHY", "ONLINE", "DELIVERED", "SUCCESS" ->
            Tuple4(
                semantic.success,
                semantic.success.copy(alpha = 0.14f),
                semantic.success,
                if (upper == "ALL_SYSTEMS_OPERATIONAL") "OPERATIONAL" else status
            )

        "IDLE", "ATTENTION_REQUIRED", "WARNING", "STANDBY" ->
            Tuple4(semantic.warning, semantic.warning.copy(alpha = 0.14f), semantic.warning, status)

        "CRITICAL", "HIGH", "OFFLINE", "FAILED", "GATEWAYS_DEGRADED" ->
            Tuple4(semantic.critical, semantic.critical.copy(alpha = 0.14f), semantic.critical, status)

        else ->
            Tuple4(
                MaterialTheme.colorScheme.onSurfaceVariant,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
                MaterialTheme.colorScheme.onSurfaceVariant,
                status
            )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "badgePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isLive) 2.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (isLive) 0.55f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                        dotColor.copy(alpha = 0.45f)
                    )
                ),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isLive) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(dotColor.copy(alpha = pulseAlpha))
                )
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.4.sp
        )
    }
}

private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.osint.breachshield.gateway.R

/**
 * V10 Monochrome Brand App Bar matching the HTML reference:
 * Direct fingerprint mark (white on Obsidian, charcoal on Pearl) + stacked BREACHSHIELD wordmark
 * and optional right-hand floating glass action buttons.
 */
@Composable
fun FigmaBrandBar(
    avatarInitials: String = "AD",
    subtitle: String = "PRIVACY INTELLIGENCE · ADMIN",
    onAvatarClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailingActions: (@Composable RowScope.() -> Unit)? = null
) {
    var brandRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { brandRevealed = true }
    val brandReveal by animateFloatAsState(
        targetValue = if (brandRevealed) 1f else 0.78f,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "fingerprintReveal"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_breachshield_logo),
            contentDescription = "BreachShield fingerprint mark",
            modifier = Modifier
                .size(34.dp)
                .graphicsLayer {
                    scaleX = brandReveal
                    scaleY = brandReveal
                    alpha = brandReveal
                },
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "BREACHSHIELD",
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.4.sp
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(top = 1.dp)
            )
        }

        if (trailingActions != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailingActions
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(enabled = onAvatarClick != null) { onAvatarClick?.invoke() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarInitials,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

/**
 * Smooth tabular-numeral counter for telemetry KPIs.
 */
@Composable
fun AnimatedMetricCounter(
    value: Int?,
    color: Color,
    fontSize: TextUnit = 22.sp,
    modifier: Modifier = Modifier
) {
    val animated by animateIntAsState(
        targetValue = value ?: 0,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "metricCounter"
    )
    Text(
        text = if (value == null) "—" else animated.toString(),
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.SemiBold,
        style = TextStyle(fontFeatureSettings = "tnum"),
        modifier = modifier
    )
}

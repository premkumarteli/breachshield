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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.R

/**
 * Top tactical brand header bar with animated fingerprint shield mark and administrator avatar.
 */
@Composable
fun FigmaBrandBar(
    avatarInitials: String = "AD",
    onAvatarClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var brandRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { brandRevealed = true }
    val brandReveal by animateFloatAsState(
        targetValue = if (brandRevealed) 1f else 0.72f,
        animationSpec = tween(560, easing = FastOutSlowInEasing),
        label = "fingerprintReveal"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_breachshield_logo),
                contentDescription = "BreachShield fingerprint mark",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = brandReveal
                        scaleY = brandReveal
                        alpha = brandReveal
                        rotationZ = (1f - brandReveal) * -8f
                    },
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                    append("BREACH")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                    append("SHIELD")
                }
            },
            fontFamily = FontFamily.SansSerif,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.4.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape)
                .clickable(enabled = onAvatarClick != null) { onAvatarClick?.invoke() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = avatarInitials,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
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
        fontWeight = FontWeight.Bold,
        style = TextStyle(fontFeatureSettings = "tnum"),
        modifier = modifier
    )
}

package com.osint.breachshield.gateway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress

/**
 * Shared floating translucent navigation header for secondary & detail destinations.
 * Enforces 48dp minimum touch targets and consistent 8dp rhythm.
 */
@Composable
fun GlassTopBar(
    eyebrow: String,
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailingActions: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = BreachSpacing.md, vertical = BreachSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(BreachSpacing.minTouchTarget)
                    .semantics { contentDescription = "Navigate back" }
                    .tactilePress(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .liquidGlass(
                            shape = CircleShape,
                            elevation = 0.dp,
                            hasSheen = true,
                            useLiveBlur = true
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        icon = AppIconType.ArrowLeft,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                maxLines = 1
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }

        if (trailingActions != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                content = trailingActions
            )
        }
    }
}

/**
 * Reusable 40dp glass circle button inside a 48dp accessible hit target.
 */
@Composable
fun GlassIconAction(
    icon: AppIconType,
    contentDescription: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(BreachSpacing.minTouchTarget)
            .semantics { this.contentDescription = contentDescription }
            .tactilePress(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .liquidGlass(
                    shape = CircleShape,
                    elevation = 0.dp,
                    hasSheen = true,
                    useLiveBlur = true
                ),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                icon = icon,
                modifier = iconModifier.size(17.dp),
                tint = tint
            )
        }
    }
}

enum class PanelState { LOADING, EMPTY, ERROR, OFFLINE, STANDBY }

/**
 * Structured multi-state feedback container replacing ad-hoc single-line empty/error messages.
 */
@Composable
fun StatePanel(
    state: PanelState,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: AppIconType? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val semantic = LocalSemanticColors.current
    val resolvedTint = when (state) {
        PanelState.ERROR, PanelState.OFFLINE -> semantic.critical
        PanelState.STANDBY -> semantic.success
        PanelState.LOADING, PanelState.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val resolvedIcon = icon ?: when (state) {
        PanelState.ERROR, PanelState.OFFLINE -> AppIconType.Warning
        PanelState.STANDBY -> AppIconType.ShieldCheck
        PanelState.LOADING -> AppIconType.Refresh
        PanelState.EMPTY -> AppIconType.Shield
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreachRadii.lg),
        borderColor = if (state == PanelState.ERROR || state == PanelState.OFFLINE) {
            semantic.critical.copy(alpha = 0.45f)
        } else {
            null
        },
        padding = PaddingValues(BreachSpacing.lg)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(resolvedTint.copy(alpha = 0.12f))
                    .border(1.dp, resolvedTint.copy(alpha = 0.32f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (state == PanelState.LOADING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        strokeWidth = 2.dp
                    )
                } else {
                    AppIcon(
                        icon = resolvedIcon,
                        modifier = Modifier.size(20.dp),
                        tint = resolvedTint
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (state == PanelState.ERROR || state == PanelState.OFFLINE) semantic.critical else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(BreachSpacing.xxs))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(BreachRadii.sm),
                    modifier = Modifier.height(BreachSpacing.minTouchTarget)
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
    }
}

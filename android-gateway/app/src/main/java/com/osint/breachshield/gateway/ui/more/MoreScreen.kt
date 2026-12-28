package com.osint.breachshield.gateway.ui.more

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.tactilePress

@Composable
fun MoreScreen(
    onNavigateToAlerts: () -> Unit,
    onNavigateToActivity: () -> Unit,
    onNavigateToBreaches: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToGatewayConsole: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onLogout: () -> Unit,
    viewModel: MoreViewModel = hiltViewModel()
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val alerts by viewModel.alerts.collectAsState()
    val unresolvedCount = alerts.count { !it.acknowledged }
    val semantic = LocalSemanticColors.current

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                ) {
                    AppIcon(AppIconType.Logout, Modifier.size(20.dp), semantic.critical)
                    Text("Sign Out Administrator", style = MaterialTheme.typography.titleLarge, color = semantic.critical)
                }
            },
            text = {
                Text(
                    "End this administrative SOC session? Local hardware SIM relays will continue operating in background daemon mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .height(BreachSpacing.minTouchTarget - 4.dp)
                        .clip(RoundedCornerShape(BreachRadii.sm))
                        .background(semantic.critical)
                        .tactilePress {
                            showLogoutDialog = false
                            viewModel.logout(onLogout)
                        }
                        .padding(horizontal = BreachSpacing.md),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Logout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.height(BreachSpacing.minTouchTarget)
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(BreachRadii.lg)
        )
    }

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BreachSpacing.md, vertical = BreachSpacing.sm)
            ) {
                Text(
                    text = "CONTROL CENTER",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    text = "System Hub",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = BreachSpacing.md),
                contentPadding = PaddingValues(top = BreachSpacing.xs, bottom = 148.dp),
                verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
            ) {

                item {
                    SectionTitle("PERIMETER SECURITY")
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(vertical = BreachSpacing.xxs, horizontal = BreachSpacing.sm)
                    ) {
                        LiquidMenuItem(
                            icon = AppIconType.Alerts,
                            iconTint = semantic.warning,
                            iconBg = semantic.warning.copy(alpha = 0.14f),
                            title = "Security Alerts",
                            subtitle = if (unresolvedCount > 0) "$unresolvedCount unresolved perimeter alert(s)" else "Real-time threat vectors & intrusion warnings",
                            onClick = onNavigateToAlerts
                        )
                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(start = 52.dp))
                        LiquidMenuItem(
                            icon = AppIconType.Activity,
                            iconTint = semantic.accentCyan,
                            iconBg = semantic.accentCyan.copy(alpha = 0.14f),
                            title = "Audit Activity",
                            subtitle = "Chronological administrative & gateway ledger",
                            onClick = onNavigateToActivity
                        )
                    }
                }

                item {
                    SectionTitle("THREAT INTELLIGENCE")
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(vertical = BreachSpacing.xxs, horizontal = BreachSpacing.sm)
                    ) {
                        LiquidMenuItem(
                            icon = AppIconType.Database,
                            iconTint = semantic.accentIndigo,
                            iconBg = semantic.accentIndigo.copy(alpha = 0.14f),
                            title = "Breach Intelligence",
                            subtitle = "Indexed catalogs, partition status & leak feeds",
                            onClick = onNavigateToBreaches
                        )
                    }
                }

                item {
                    SectionTitle("GATEWAY & HARDWARE RELAY")
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(vertical = BreachSpacing.xxs, horizontal = BreachSpacing.sm)
                    ) {
                        LiquidMenuItem(
                            icon = AppIconType.SimCard,
                            iconTint = semantic.success,
                            iconBg = semantic.success.copy(alpha = 0.14f),
                            title = "Hardware SIM Relay Console",
                            subtitle = "Live WebSocket link & local SIM dispatch stream",
                            onClick = onNavigateToGatewayConsole
                        )
                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(start = 52.dp))
                        LiquidMenuItem(
                            icon = AppIconType.Settings,
                            iconTint = MaterialTheme.colorScheme.onSurface,
                            iconBg = MaterialTheme.colorScheme.surfaceVariant,
                            title = "System Settings",
                            subtitle = "Backend endpoints, biometric lock & OTP settings",
                            onClick = onNavigateToSettings
                        )
                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(start = 52.dp))
                        LiquidMenuItem(
                            icon = AppIconType.World,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            title = "Replay Intro Walkthrough",
                            subtitle = "Review the BreachShield architecture tour",
                            onClick = onReplayOnboarding
                        )
                    }
                }

                item {
                    SectionTitle("ADMINISTRATIVE ACCESS")
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = semantic.critical.copy(alpha = 0.4f),
                        padding = PaddingValues(vertical = BreachSpacing.xxs, horizontal = BreachSpacing.sm)
                    ) {
                        LiquidMenuItem(
                            icon = AppIconType.Logout,
                            iconTint = semantic.critical,
                            iconBg = semantic.critical.copy(alpha = 0.14f),
                            title = "Terminate Admin Session",
                            subtitle = "Sign out and lock administrative SOC control",
                            onClick = { showLogoutDialog = true },
                            isDestructive = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(start = 6.dp, bottom = BreachSpacing.xs)
    )
}

@Composable
private fun LiquidMenuItem(
    icon: AppIconType,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val semantic = LocalSemanticColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactilePress(onClick = onClick)
            .padding(vertical = BreachSpacing.sm, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(BreachRadii.sm))
                .background(iconBg)
                .border(1.dp, iconTint.copy(alpha = 0.35f), RoundedCornerShape(BreachRadii.sm)),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(icon = icon, modifier = Modifier.size(20.dp), tint = iconTint)
        }

        Spacer(modifier = Modifier.width(BreachSpacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDestructive) semantic.critical else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AppIcon(
            icon = AppIconType.ChevronRight,
            modifier = Modifier.size(16.dp),
            tint = if (isDestructive) semantic.critical.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
        )
    }
}

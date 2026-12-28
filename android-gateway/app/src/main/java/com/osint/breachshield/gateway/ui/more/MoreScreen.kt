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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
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
    val semantic = LocalSemanticColors.current

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIcon(AppIconType.Logout, Modifier.size(20.dp), semantic.critical)
                    Text("LOGOUT ADMINISTRATOR", color = semantic.critical, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                }
            },
            text = {
                Text(
                    "Are you sure you want to end this administrative session? Local hardware relays will continue operating in background daemon mode.",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.critical)
                        .tactilePress {
                            showLogoutDialog = false
                            viewModel.logout(onLogout)
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Logout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    AmbientCyberCanvas {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "CONTROL CENTER",
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = "System Hub",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.8).sp
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 158.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

            item {
                SectionTitle("PERIMETER SECURITY")
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = PaddingValues(vertical = 4.dp, horizontal = 12.dp)
                ) {
                    LiquidMenuItem(
                        icon = AppIconType.Alerts,
                        iconTint = semantic.warning,
                        iconBg = semantic.warning.copy(alpha = 0.14f),
                        title = "Security Alerts",
                        subtitle = "Real-time threat vectors & intrusion warnings",
                        onClick = onNavigateToAlerts
                    )
                    HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(start = 52.dp))
                    LiquidMenuItem(
                        icon = AppIconType.Activity,
                        iconTint = semantic.accentCyan,
                        iconBg = semantic.accentCyan.copy(alpha = 0.14f),
                        title = "Audit Activity",
                        subtitle = "Immutable cryptographic activity ledger",
                        onClick = onNavigateToActivity
                    )
                }
            }

            item {
                SectionTitle("THREAT INTELLIGENCE")
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = PaddingValues(vertical = 4.dp, horizontal = 12.dp)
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
                    padding = PaddingValues(vertical = 4.dp, horizontal = 12.dp)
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
                    padding = PaddingValues(vertical = 4.dp, horizontal = 12.dp)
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
        color = MaterialTheme.colorScheme.outline,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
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
            .padding(vertical = 12.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg)
                .border(1.dp, iconTint.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(icon = icon, modifier = Modifier.size(20.dp), tint = iconTint)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (isDestructive) semantic.critical else MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        AppIcon(
            icon = AppIconType.ChevronRight,
            modifier = Modifier.size(15.dp),
            tint = if (isDestructive) semantic.critical.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
        )
    }
}

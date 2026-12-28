package com.osint.breachshield.gateway.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.data.db.SmsLog
import com.osint.breachshield.gateway.data.ws.ConnectionStatus
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.GlassTopBar
import com.osint.breachshield.gateway.ui.components.PanelState
import com.osint.breachshield.gateway.ui.components.StatePanel
import com.osint.breachshield.gateway.ui.components.StatusBadge
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onBack: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val recentLogs by viewModel.recentSmsLogs.collectAsState()
    val sentToday by viewModel.sentCountToday.collectAsState()
    val failedToday by viewModel.failedCountToday.collectAsState()
    val semantic = LocalSemanticColors.current

    LaunchedEffect(Unit) {
        viewModel.reconnect()
    }

    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    "Reset Hardware Node",
                    style = MaterialTheme.typography.titleLarge,
                    color = semantic.critical
                )
            },
            text = {
                Text(
                    "Reset this hardware node registration and re-establish the relay link to the backend?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        viewModel.logout()
                        onLogout?.invoke()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.critical),
                    modifier = Modifier.height(BreachSpacing.minTouchTarget - 4.dp)
                ) {
                    Text("Confirm Reset", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.height(BreachSpacing.minTouchTarget)
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(BreachRadii.lg)
        )
    }

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(
                eyebrow = "HARDWARE DAEMON",
                title = "Relay Console",
                onBack = onBack,
                trailingActions = {
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.critical.copy(alpha = 0.12f),
                            contentColor = semantic.critical
                        ),
                        border = BorderStroke(1.dp, semantic.critical.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(BreachRadii.sm),
                        modifier = Modifier.height(40.dp),
                        contentPadding = PaddingValues(horizontal = BreachSpacing.sm)
                    ) {
                        Text("RESET", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = BreachSpacing.md),
                contentPadding = PaddingValues(top = BreachSpacing.sm, bottom = BreachSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
            ) {
                item {
                    StatusCard(
                        status = connectionStatus,
                        deviceId = viewModel.deviceId,
                        serverUrl = viewModel.serverUrl,
                        onReconnect = { viewModel.reconnect() }
                    )
                }

                item {
                    StatsGrid(sentToday, failedToday)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INBOUND TELEMETRY STREAM",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${recentLogs.size} EVENTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = BreachSpacing.xs, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (recentLogs.isEmpty()) {
                    item {
                        StatePanel(
                            state = PanelState.STANDBY,
                            title = "Active relay standby",
                            message = "Physical device is listening for OTP SMS commands dispatched from BreachShield backend via WebSocket channel.",
                            icon = AppIconType.SimCard
                        )
                    }
                } else {
                    items(recentLogs) { log ->
                        SmsLogItem(log)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusCard(
    status: ConnectionStatus,
    deviceId: String,
    serverUrl: String,
    onReconnect: () -> Unit = {}
) {
    val semantic = LocalSemanticColors.current
    val statusText = when (status) {
        ConnectionStatus.CONNECTED -> "ONLINE"
        ConnectionStatus.CONNECTING -> "STANDBY"
        ConnectionStatus.DISCONNECTED -> "OFFLINE"
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                Text(
                    text = "HARDWARE NODE STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (status == ConnectionStatus.CONNECTED) "WebSocket Channel Active" else "Re-establishing Relay Link",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            StatusBadge(status = statusText)
        }

        Spacer(modifier = Modifier.height(BreachSpacing.sm))
        HorizontalDivider(color = semantic.hairline)
        Spacer(modifier = Modifier.height(BreachSpacing.sm))

        TelemetryRow("NODE ID", deviceId)
        Spacer(modifier = Modifier.height(6.dp))
        TelemetryRow("SERVER", serverUrl)

        if (status != ConnectionStatus.CONNECTED) {
            Spacer(modifier = Modifier.height(BreachSpacing.sm))
            Button(
                onClick = onReconnect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(BreachRadii.sm),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BreachSpacing.minTouchTarget)
            ) {
                Text(
                    text = "Tap to Connect / Retry Link",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun StatsGrid(sent: Int, failed: Int) {
    val semantic = LocalSemanticColors.current
    val total = sent + failed
    val successRate = if (total > 0) "${((sent.toDouble() / total) * 100).toInt()}%" else "—"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
    ) {
        StatBox("DISPATCHED", "$sent", semantic.success, Modifier.weight(1f))
        StatBox("FAILED", "$failed", if (failed > 0) semantic.critical else MaterialTheme.colorScheme.outline, Modifier.weight(1f))
        StatBox("SUCCESS", successRate, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
    }
}

@Composable
fun StatBox(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(BreachSpacing.xxs))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.merge(TextStyle(fontFeatureSettings = "tnum")),
                fontWeight = FontWeight.Black,
                color = accentColor
            )
        }
    }
}

@Composable
fun SmsLogItem(log: SmsLog) {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val time = sdf.format(Date(log.timestamp))

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                Text(
                    text = "TARGET: ${log.phoneNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = log.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusBadge(status = log.status)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

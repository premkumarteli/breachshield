package com.osint.breachshield.gateway.ui.gateways

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.GlassTopBar
import com.osint.breachshield.gateway.ui.components.StatusBadge
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun GatewayDetailScreen(
    deviceId: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    viewModel: GatewayViewModel = hiltViewModel()
) {
    val gateways by viewModel.gateways.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val gateway = gateways.find { it.deviceId == deviceId }
    val semantic = LocalSemanticColors.current

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(
                eyebrow = "NODE DIAGNOSTICS",
                title = gateway?.gatewayId ?: "Gateway Details",
                onBack = onBack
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
                    with(sharedTransitionScope) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sharedBounds(
                                    sharedContentState = rememberSharedContentState(key = "gw-card-$deviceId"),
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                                    Text(
                                        text = gateway?.deviceName ?: "Hardware Node",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.sharedElement(
                                            sharedContentState = rememberSharedContentState(key = "gw-title-$deviceId"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        )
                                    )
                                    Text(
                                        text = "Device ID: $deviceId",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                StatusBadge(status = gateway?.status ?: "UNKNOWN")
                            }
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "HARDWARE & OS DIAGNOSTICS",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(BreachSpacing.sm))

                        DetailRow("Manufacturer", gateway?.manufacturer?.takeIf { it.isNotBlank() } ?: "—")
                        DetailRow("Device Model", gateway?.model?.takeIf { it.isNotBlank() } ?: "—")
                        DetailRow("Android Version", gateway?.androidVersion?.takeIf { it.isNotBlank() }?.let { "Android $it" } ?: "—")
                        DetailRow("App Version", gateway?.appVersion?.takeIf { it.isNotBlank() } ?: "—")
                        DetailRow("Battery Level", gateway?.battery?.let { "$it%" } ?: "—")
                        DetailRow("Network / Signal", gateway?.signal?.takeIf { it.isNotBlank() } ?: "—")
                        DetailRow("SIM Card Status", gateway?.simState?.takeIf { it.isNotBlank() } ?: "—")
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "CONNECTION & THROUGHPUT",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(BreachSpacing.sm))

                        DetailRow("Gateway ID", gateway?.gatewayId ?: "—")
                        DetailRow("Last Heartbeat", gateway?.lastSeenSecondsAgo?.let { "$it seconds ago" } ?: "—")
                        DetailRow("SMS Relayed Today", gateway?.smsSentCount?.toString() ?: "—")
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(BreachSpacing.xs)) {
                        Button(
                            onClick = { viewModel.sendAction(deviceId, "PING") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(BreachRadii.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(BreachSpacing.minTouchTarget)
                        ) {
                            Text("Send Ping Test Command", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        if (actionMessage != null) {
                            Text(
                                text = actionMessage ?: "",
                                color = semantic.success,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

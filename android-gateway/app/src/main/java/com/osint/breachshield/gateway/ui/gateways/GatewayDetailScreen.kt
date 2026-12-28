package com.osint.breachshield.gateway.ui.gateways

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.StatusBadge
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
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

    AmbientCyberCanvas(includeHazeSource = false) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        with(sharedTransitionScope) {
                            Text(
                                text = gateway?.gatewayId ?: "Gateway Diagnostics",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "gw-title-$deviceId"),
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            AppIcon(AppIconType.ArrowLeft, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                    )
                )
            },
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = gateway?.deviceName ?: "Hardware Node",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Device ID: $deviceId",
                                        color = MaterialTheme.colorScheme.outline,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(12.dp))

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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        DetailRow("Gateway ID", gateway?.gatewayId ?: "—")
                        DetailRow("Last Heartbeat", gateway?.lastSeenSecondsAgo?.let { "$it seconds ago" } ?: "—")
                        DetailRow("SMS Relayed Today", gateway?.smsSentCount?.toString() ?: "—")
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.sendAction(deviceId, "PING") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Send Ping Test Command", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }

                        if (actionMessage != null) {
                            Text(
                                text = actionMessage ?: "",
                                color = semantic.success,
                                fontSize = 12.sp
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
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

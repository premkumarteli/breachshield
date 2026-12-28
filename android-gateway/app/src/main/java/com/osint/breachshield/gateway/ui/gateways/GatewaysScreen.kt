package com.osint.breachshield.gateway.ui.gateways

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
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
import com.osint.breachshield.gateway.ui.theme.tactilePress

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun GatewaysScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onSelectGateway: (String) -> Unit,
    onNavigateToConsole: () -> Unit = {},
    viewModel: GatewayViewModel = hiltViewModel()
) {
    val gateways by viewModel.gateways.collectAsState()
    val smsMetrics by viewModel.smsMetrics.collectAsState()
    val recentSmsLogs by viewModel.recentSmsLogs.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isRegistered by viewModel.isThisDeviceRegistered.collectAsState()
    val isRegistering by viewModel.isRegisteringDevice.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val semantic = LocalSemanticColors.current

    var showTestSmsDialog by remember { mutableStateOf(false) }
    var testPhoneInput by remember { mutableStateOf("") }
    var testMessageInput by remember { mutableStateOf("BreachShield Test SMS verification via physical SIM.") }

    val localOnline = if (isRegistered) 1 else 0
    val totalOnline = gateways.count { it.status == "ONLINE" } + localOnline
    val totalGateways = gateways.size + localOnline

    if (showTestSmsDialog) {
        AlertDialog(
            onDismissRequest = { showTestSmsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIcon(AppIconType.SimCard, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
                    Text(
                        "DISPATCH TEST SMS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Target Phone Number", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    OutlinedTextField(
                        value = testPhoneInput,
                        onValueChange = { testPhoneInput = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = semantic.hairline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("+91 98765 43210", color = MaterialTheme.colorScheme.outline) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("SMS Body Content", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    OutlinedTextField(
                        value = testMessageInput,
                        onValueChange = { testMessageInput = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = semantic.hairline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .tactilePress {
                            viewModel.sendTestSms(testPhoneInput, testMessageInput)
                            showTestSmsDialog = false
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Dispatch SMS", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTestSmsDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HARDWARE RELAYS",
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "GSM Gateways",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.8).sp
                    )
                }

                val onlineColor = if (totalOnline > 0) semantic.success else semantic.critical
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(onlineColor.copy(alpha = 0.14f))
                        .border(1.dp, onlineColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$totalOnline Online / $totalGateways Total",
                        color = onlineColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = viewModel::refreshAll,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 158.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(semantic.success.copy(alpha = 0.14f))
                                    .border(1.dp, semantic.success.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(AppIconType.SimCard, Modifier.size(18.dp), semantic.success)
                            }
                            Column {
                                Text(
                                    text = "This Device (Local SIM Relay)",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isRegistered) "Active GSM Relay Service" else "Tap to link physical SIM to backend",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        StatusBadge(status = if (isRegistered) "ONLINE" else "STANDBY")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isRegistered) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .tactilePress(enabled = !isRegistering) { viewModel.registerThisDeviceAsGateway() }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Activate Device", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, semantic.success.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .tactilePress { showTestSmsDialog = true }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppIcon(AppIconType.SimCard, Modifier.size(14.dp), semantic.success)
                                Text("Dispatch Test SMS", color = semantic.success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .tactilePress { onNavigateToConsole() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppIcon(AppIconType.Console, Modifier.size(14.dp), MaterialTheme.colorScheme.primary)
                            Text(
                                "Inspect Hardware Relay Console",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            AppIcon(AppIconType.ChevronRight, Modifier.size(13.dp), MaterialTheme.colorScheme.primary)
                        }
                    }

                    if (actionMessage != null) {
                        Text(
                            text = actionMessage ?: "",
                            color = semantic.success,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            if (gateways.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No remote SMS gateway hardware devices registered.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            } else {
                items(gateways, key = { it.deviceId }) { gw ->
                    val isOnline = gw.status == "ONLINE"
                    with(sharedTransitionScope) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sharedBounds(
                                    sharedContentState = rememberSharedContentState(key = "gw-card-${gw.deviceId}"),
                                    animatedVisibilityScope = animatedVisibilityScope
                                ),
                            onClick = { onSelectGateway(gw.deviceId) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (isOnline) semantic.success else semantic.critical)
                                        )
                                        Text(
                                            text = gw.gatewayId,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            modifier = Modifier.sharedElement(
                                                sharedContentState = rememberSharedContentState(key = "gw-title-${gw.deviceId}"),
                                                animatedVisibilityScope = animatedVisibilityScope
                                            )
                                        )
                                    }
                                    Text(
                                        text = "${gw.deviceName} (${gw.model})",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                StatusBadge(status = gw.status)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = semantic.hairline)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Service Status", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text(if (isOnline) "ONLINE" else "STOPPED", color = if (isOnline) semantic.success else semantic.critical, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("Heartbeat", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text("${gw.lastSeenSecondsAgo}s ago", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                                }
                                Column {
                                    Text("SMS Sent", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text("${gw.smsSentCount}", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SMS Telemetry",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(smsMetrics?.totalSent?.toString() ?: "—", color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp, fontWeight = FontWeight.Bold, style = TextStyle(fontFeatureSettings = "tnum"))
                            Text("Sent Today", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(smsMetrics?.delivered?.toString() ?: "—", color = semantic.success, fontSize = 22.sp, fontWeight = FontWeight.Bold, style = TextStyle(fontFeatureSettings = "tnum"))
                            Text("Delivered", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(smsMetrics?.failed?.toString() ?: "—", color = semantic.critical, fontSize = 22.sp, fontWeight = FontWeight.Bold, style = TextStyle(fontFeatureSettings = "tnum"))
                            Text("Failed", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Message Events",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (recentSmsLogs.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No SMS messages dispatched today.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                }
            } else {
                items(recentSmsLogs) { log ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppIcon(AppIconType.SimCard, Modifier.size(16.dp), MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("OTP → ${log.phone}", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(log.gatewayId, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                }
                            }
                            StatusBadge(status = log.status)
                        }
                    }
                }
            }
            }
        }
        }
    }
}

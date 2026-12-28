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
import com.osint.breachshield.gateway.ui.components.GlassIconAction
import com.osint.breachshield.gateway.ui.components.PanelState
import com.osint.breachshield.gateway.ui.components.StatePanel
import com.osint.breachshield.gateway.ui.components.StatusBadge
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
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
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                ) {
                    AppIcon(AppIconType.SimCard, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
                    Text(
                        "Dispatch Test SMS",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(BreachSpacing.sm)) {
                    Text("Target Phone Number", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        shape = RoundedCornerShape(BreachRadii.sm),
                        placeholder = { Text("+91 98765 43210", color = MaterialTheme.colorScheme.outline) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("SMS Body Content", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = testMessageInput,
                        onValueChange = { testMessageInput = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = semantic.hairline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(BreachRadii.sm),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .height(BreachSpacing.minTouchTarget - 4.dp)
                        .clip(RoundedCornerShape(BreachRadii.sm))
                        .background(MaterialTheme.colorScheme.primary)
                        .tactilePress {
                            viewModel.sendTestSms(testPhoneInput, testMessageInput)
                            showTestSmsDialog = false
                        }
                        .padding(horizontal = BreachSpacing.md),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Dispatch SMS", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTestSmsDialog = false },
                    modifier = Modifier.height(BreachSpacing.minTouchTarget)
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(BreachRadii.lg)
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
                    .padding(horizontal = BreachSpacing.md, vertical = BreachSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HARDWARE RELAYS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "GSM Gateways",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                ) {
                    GlassIconAction(
                        icon = AppIconType.Refresh,
                        contentDescription = "Refresh gateways",
                        enabled = !isLoading,
                        onClick = viewModel::refreshAll
                    )
                    val onlineColor = if (totalOnline > 0) semantic.success else semantic.critical
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(BreachRadii.sm))
                            .background(onlineColor.copy(alpha = 0.14f))
                            .border(1.dp, onlineColor.copy(alpha = 0.35f), RoundedCornerShape(BreachRadii.sm))
                            .padding(horizontal = BreachSpacing.sm, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$totalOnline/$totalGateways Online",
                            color = onlineColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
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
                        .padding(horizontal = BreachSpacing.md),
                    contentPadding = PaddingValues(top = BreachSpacing.xs, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
                ) {

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(BreachRadii.sm))
                                            .background(semantic.success.copy(alpha = 0.14f))
                                            .border(1.dp, semantic.success.copy(alpha = 0.35f), RoundedCornerShape(BreachRadii.sm)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIcon(AppIconType.SimCard, Modifier.size(18.dp), semantic.success)
                                    }
                                    Column {
                                        Text(
                                            text = "This Device (Local SIM Relay)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isRegistered) "Active GSM Relay Service" else "Tap below to link physical SIM to backend",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                StatusBadge(status = if (isRegistered) "ONLINE" else "STANDBY")
                            }

                            Spacer(modifier = Modifier.height(BreachSpacing.sm))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                            ) {
                                if (!isRegistered) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(BreachSpacing.minTouchTarget - 4.dp)
                                            .clip(RoundedCornerShape(BreachRadii.sm))
                                            .background(MaterialTheme.colorScheme.primary)
                                            .tactilePress(enabled = !isRegistering) { viewModel.registerThisDeviceAsGateway() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Activate Device", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(BreachSpacing.minTouchTarget - 4.dp)
                                        .clip(RoundedCornerShape(BreachRadii.sm))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(1.dp, semantic.success.copy(alpha = 0.45f), RoundedCornerShape(BreachRadii.sm))
                                        .tactilePress { showTestSmsDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppIcon(AppIconType.SimCard, Modifier.size(15.dp), semantic.success)
                                        Text("Dispatch Test SMS", color = semantic.success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(BreachSpacing.xs))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(BreachSpacing.minTouchTarget - 4.dp)
                                    .clip(RoundedCornerShape(BreachRadii.sm))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f), RoundedCornerShape(BreachRadii.sm))
                                    .tactilePress { onNavigateToConsole() },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppIcon(AppIconType.Console, Modifier.size(15.dp), MaterialTheme.colorScheme.primary)
                                    Text(
                                        "Inspect Hardware Relay Console",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                    AppIcon(AppIconType.ChevronRight, Modifier.size(14.dp), MaterialTheme.colorScheme.primary)
                                }
                            }

                            if (actionMessage != null) {
                                Text(
                                    text = actionMessage ?: "",
                                    color = semantic.success,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = BreachSpacing.xs)
                                )
                            }
                        }
                    }

                    if (isLoading && gateways.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.LOADING,
                                title = "Loading gateway fleet",
                                message = "Querying connected Android GSM relay nodes…"
                            )
                        }
                    } else if (gateways.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.EMPTY,
                                title = "No remote gateways registered",
                                message = "Pair additional Android devices via QR code in Home or Settings to distribute OTP delivery.",
                                icon = AppIconType.Gateways
                            )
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
                                        Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isOnline) semantic.success else semantic.critical)
                                                )
                                                Text(
                                                    text = gw.gatewayId,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.sharedElement(
                                                        sharedContentState = rememberSharedContentState(key = "gw-title-${gw.deviceId}"),
                                                        animatedVisibilityScope = animatedVisibilityScope
                                                    )
                                                )
                                            }
                                            Text(
                                                text = "${gw.deviceName} (${gw.model})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                        StatusBadge(status = gw.status)
                                    }

                                    Spacer(modifier = Modifier.height(BreachSpacing.sm))
                                    HorizontalDivider(color = semantic.hairline)
                                    Spacer(modifier = Modifier.height(BreachSpacing.xs))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Service", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                            Text(if (isOnline) "ONLINE" else "STOPPED", color = if (isOnline) semantic.success else semantic.critical, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text("Heartbeat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                            Text("${gw.lastSeenSecondsAgo}s ago", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                        }
                                        Column {
                                            Text("SMS Sent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                            Text("${gw.smsSentCount}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "SMS Telemetry",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = BreachSpacing.xxs)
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
                                    Text("Sent Today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(smsMetrics?.delivered?.toString() ?: "—", color = semantic.success, fontSize = 22.sp, fontWeight = FontWeight.Bold, style = TextStyle(fontFeatureSettings = "tnum"))
                                    Text("Delivered", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(smsMetrics?.failed?.toString() ?: "—", color = semantic.critical, fontSize = 22.sp, fontWeight = FontWeight.Bold, style = TextStyle(fontFeatureSettings = "tnum"))
                                    Text("Failed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Recent Message Events",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (recentSmsLogs.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.EMPTY,
                                title = "No SMS messages today",
                                message = "OTP dispatch events relayed through connected hardware nodes will stream here.",
                                icon = AppIconType.SimCard
                            )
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
                                        modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                                    ) {
                                        AppIcon(AppIconType.SimCard, Modifier.size(16.dp), MaterialTheme.colorScheme.primary)
                                        Column {
                                            Text("OTP → ${log.phone}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                            Text(log.gatewayId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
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

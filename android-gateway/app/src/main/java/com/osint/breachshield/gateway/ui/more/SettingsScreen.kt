package com.osint.breachshield.gateway.ui.more

import androidx.biometric.BiometricManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AdminPairingQrDialog
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.GlassTopBar
import com.osint.breachshield.gateway.ui.components.ServerConnectDialog
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    biometricLockEnabled: Boolean = false,
    onToggleBiometricLock: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    viewModel: MoreViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val pingResult by viewModel.pingResult.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val pairingQr by viewModel.pairingQr.collectAsState()
    val semantic = LocalSemanticColors.current
    val context = LocalContext.current
    var showQrScanner by remember { mutableStateOf(false) }
    val hasBiometricHardware = remember(context) {
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    var serverUrlInput by remember(settings?.serverUrl) {
        mutableStateOf(settings?.serverUrl ?: viewModel.getStoredServerUrl())
    }
    var smsTemplateInput by remember(settings?.smsOtpTemplate) { mutableStateOf(settings?.smsOtpTemplate ?: "Your BreachShield OTP is {OTP}. Valid for 5 minutes.") }

    if (showQrScanner) {
        ServerConnectDialog(
            onDismiss = { showQrScanner = false },
            onPaired = { payload ->
                showQrScanner = false
                serverUrlInput = payload.serverUrl
                viewModel.applyScannedServer(payload)
            }
        )
    }

    pairingQr?.let { qr ->
        AdminPairingQrDialog(
            serverUrl = qr.serverUrl ?: serverUrlInput,
            code = qr.code ?: "",
            dataUrl = qr.dataUrl,
            onDismiss = { viewModel.clearPairingQr() }
        )
    }

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(
                eyebrow = "SYSTEM CONFIGURATION",
                title = "Settings & Control",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = BreachSpacing.md),
                contentPadding = PaddingValues(top = BreachSpacing.sm, bottom = BreachSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
            ) {
                if (statusMessage != null) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = statusMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                item {
                    SectionHeader("DEVICE SECURITY")
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        ToggleRow(
                            title = "Biometric SOC Lock",
                            subtitle = if (hasBiometricHardware) {
                                "Require fingerprint or face unlock before opening saved admin sessions"
                            } else {
                                "No enrolled biometric credentials detected on this device"
                            },
                            checked = biometricLockEnabled && hasBiometricHardware,
                            enabled = hasBiometricHardware,
                            onCheckedChange = onToggleBiometricLock
                        )
                    }
                }

                item {
                    SectionHeader("LIVE SYSTEM TOGGLES")
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        ToggleRow(
                            title = "Telegram Threat Scraper",
                            subtitle = "Enable live Telegram OSINT scraper feeds",
                            checked = settings?.enableTelegramScraper ?: true,
                            onCheckedChange = { checked ->
                                viewModel.updateSetting(enableTelegramScraper = checked)
                            }
                        )

                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(vertical = BreachSpacing.xs))

                        ToggleRow(
                            title = "SMS Email Fallback",
                            subtitle = "Fallback to Gmail SMTP if SIM gateway is offline",
                            checked = settings?.fallbackToEmail ?: true,
                            onCheckedChange = { checked ->
                                viewModel.updateSetting(fallbackToEmail = checked)
                            }
                        )

                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(vertical = BreachSpacing.xs))

                        ToggleRow(
                            title = "Platform Maintenance Mode",
                            subtitle = "Temporarily block public breach lookups",
                            checked = settings?.maintenanceMode ?: false,
                            onCheckedChange = { checked ->
                                viewModel.updateSetting(maintenanceMode = checked)
                            }
                        )
                    }
                }

                item {
                    SectionHeader("SECURITY PARAMETERS")
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("OTP Expiry Duration", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Time before an authentication OTP expires", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(BreachSpacing.xs))

                        val currentExpiry = settings?.otpExpiryMinutes ?: 5
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                        ) {
                            listOf(2, 5, 10, 15).forEach { minutes ->
                                val isSelected = currentExpiry == minutes
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(BreachSpacing.minTouchTarget - 4.dp)
                                        .clip(RoundedCornerShape(BreachRadii.sm))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.updateSetting(otpExpiryMinutes = minutes) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${minutes}m",
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(BreachSpacing.md))
                        HorizontalDivider(color = semantic.hairline)
                        Spacer(modifier = Modifier.height(BreachSpacing.md))

                        Text("Session Timeout Threshold", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Inactivity period before website sessions expire", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(BreachSpacing.xs))

                        val currentTimeout = settings?.sessionTimeoutMin ?: 15
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                        ) {
                            listOf(5, 15, 30, 60).forEach { minutes ->
                                val isSelected = currentTimeout == minutes
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(BreachSpacing.minTouchTarget - 4.dp)
                                        .clip(RoundedCornerShape(BreachRadii.sm))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.updateSetting(sessionTimeoutMin = minutes) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${minutes}m",
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader("SMS OTP TEMPLATE")
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Custom Message Format", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Use {OTP} placeholder where the 6-digit code will appear", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(BreachSpacing.sm))

                        OutlinedTextField(
                            value = smsTemplateInput,
                            onValueChange = { smsTemplateInput = it },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = semantic.hairline,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(BreachRadii.sm),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(BreachSpacing.sm))
                        Button(
                            onClick = { viewModel.updateSetting(smsOtpTemplate = smsTemplateInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(BreachRadii.sm),
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(BreachSpacing.minTouchTarget - 4.dp)
                        ) {
                            Text("Save Template", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                item {
                    SectionHeader("BACKEND CONNECTION & DIAGNOSTICS")
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = serverUrlInput,
                            onValueChange = { serverUrlInput = it },
                            label = { Text("Backend Server URL") },
                            placeholder = { Text("https://gateway.example.com", color = MaterialTheme.colorScheme.outline) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = semantic.hairline,
                                focusedTextColor = MaterialTheme.colorScheme.primary,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(BreachRadii.sm),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(BreachSpacing.sm))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                        ) {
                            Button(
                                onClick = { viewModel.saveServerUrl(serverUrlInput) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(BreachRadii.sm),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BreachSpacing.minTouchTarget - 4.dp)
                            ) {
                                Text("Save URL", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = viewModel::testConnection,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(BreachRadii.sm),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BreachSpacing.minTouchTarget - 4.dp)
                            ) {
                                Text("Ping Latency", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (pingResult != null) {
                            Text(
                                text = pingResult ?: "",
                                color = if (pingResult?.startsWith("●") == true) semantic.success else semantic.critical,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = BreachSpacing.xs)
                            )
                        }

                        Spacer(modifier = Modifier.height(BreachSpacing.sm))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                        ) {
                            OutlinedButton(
                                onClick = { showQrScanner = true },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(BreachRadii.sm),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BreachSpacing.minTouchTarget - 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppIcon(AppIconType.Scan, Modifier.size(15.dp), MaterialTheme.colorScheme.primary)
                                    Text("Scan QR / Wi-Fi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            OutlinedButton(
                                onClick = { viewModel.fetchAdminPairingQr() },
                                border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(BreachRadii.sm),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BreachSpacing.minTouchTarget - 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppIcon(AppIconType.QrCode, Modifier.size(15.dp), semantic.success)
                                    Text("Pair Device QR", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(bottom = BreachSpacing.xs)
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val semantic = LocalSemanticColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.sm)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = semantic.success,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

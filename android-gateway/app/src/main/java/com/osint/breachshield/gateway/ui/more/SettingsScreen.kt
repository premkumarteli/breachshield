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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AdminPairingQrDialog
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.ServerConnectDialog
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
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

    AmbientCyberCanvas(includeHazeSource = false) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Settings & Control", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            AppIcon(AppIconType.ArrowLeft, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (statusMessage != null) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = statusMessage ?: "",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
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

                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(vertical = 10.dp))

                        ToggleRow(
                            title = "SMS Email Fallback",
                            subtitle = "Fallback to Gmail SMTP if SIM gateway is offline",
                            checked = settings?.fallbackToEmail ?: true,
                            onCheckedChange = { checked ->
                                viewModel.updateSetting(fallbackToEmail = checked)
                            }
                        )

                        HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(vertical = 10.dp))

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
                        Text("OTP Expiry Duration", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Time before an authentication OTP expires", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        val currentExpiry = settings?.otpExpiryMinutes ?: 5
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(2, 5, 10, 15).forEach { minutes ->
                                val isSelected = currentExpiry == minutes
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.updateSetting(otpExpiryMinutes = minutes) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${minutes}m",
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = semantic.hairline)
                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Session Timeout Threshold", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Inactivity period before website sessions expire", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        val currentTimeout = settings?.sessionTimeoutMin ?: 15
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 15, 30, 60).forEach { minutes ->
                                val isSelected = currentTimeout == minutes
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.updateSetting(sessionTimeoutMin = minutes) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${minutes}m",
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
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
                        Text("Custom Message Format", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Use {OTP} placeholder where the 6-digit code will appear", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = smsTemplateInput,
                            onValueChange = { smsTemplateInput = it },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = semantic.hairline,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.updateSetting(smsOtpTemplate = smsTemplateInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.End)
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.saveServerUrl(serverUrlInput) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save URL", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = viewModel::testConnection,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Ping Latency", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (pingResult != null) {
                            Text(
                                text = pingResult ?: "",
                                color = if (pingResult?.startsWith("●") == true) semantic.success else semantic.critical,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showQrScanner = true },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppIcon(AppIconType.Scan, Modifier.size(15.dp), MaterialTheme.colorScheme.primary)
                                    Text("Scan QR / Wi-Fi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            OutlinedButton(
                                onClick = { viewModel.fetchAdminPairingQr() },
                                border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppIcon(AppIconType.QrCode, Modifier.size(15.dp), semantic.success)
                                    Text("Pair Device QR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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
        color = MaterialTheme.colorScheme.outline,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 6.dp)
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
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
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

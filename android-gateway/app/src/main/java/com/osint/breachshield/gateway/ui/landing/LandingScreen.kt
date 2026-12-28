package com.osint.breachshield.gateway.ui.landing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.R
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.OtpCodeInput
import com.osint.breachshield.gateway.ui.components.ServerConnectDialog
import com.osint.breachshield.gateway.ui.components.StatusBadge
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress

@Composable
fun LandingScreen(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onThemeButtonPositioned: (Offset) -> Unit = {},
    onNavigateToAdminAuth: () -> Unit,
    viewModel: LandingViewModel = hiltViewModel()
) {
    val currentStep by viewModel.currentStep.collectAsState()
    val identifierType by viewModel.identifierType.collectAsState()
    val targetInput by viewModel.targetInput.collectAsState()
    val otpInput by viewModel.otpInput.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val pingLatency by viewModel.pingLatency.collectAsState()
    val scanResult by viewModel.scanResult.collectAsState()

    val focusManager = LocalFocusManager.current
    val semantic = LocalSemanticColors.current
    var showServerDialog by remember { mutableStateOf(false) }

    if (showServerDialog) {
        ServerConnectDialog(
            onDismiss = { showServerDialog = false },
            onPaired = { payload ->
                showServerDialog = false
                viewModel.updateServerFromPairing(payload)
            }
        )
    }

    val themeRotation by animateFloatAsState(
        targetValue = if (darkTheme) 0f else 180f,
        animationSpec = tween(420),
        label = "landingThemeRotation"
    )

    AmbientCyberCanvas {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_breachshield_logo),
                                contentDescription = "BreachShield fingerprint mark",
                                modifier = Modifier.fillMaxSize(),
                                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                            )
                        }
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) { append("BREACH") }
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append("SHIELD") }
                            },
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .liquidGlass(shape = CircleShape, elevation = 2.dp, hasSheen = false, useLiveBlur = true)
                                .semantics { contentDescription = "Scan server QR or connect on Wi-Fi" }
                                .tactilePress { showServerDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                icon = AppIconType.QrCode,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    onThemeButtonPositioned(
                                        Offset(
                                            pos.x + coords.size.width / 2f,
                                            pos.y + coords.size.height / 2f
                                        )
                                    )
                                }
                                .liquidGlass(shape = CircleShape, elevation = 2.dp, hasSheen = false, useLiveBlur = true)
                                .semantics {
                                    contentDescription = if (darkTheme) "Switch to Pearl light theme" else "Switch to Obsidian dark theme"
                                }
                                .tactilePress { onToggleTheme() },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                icon = if (darkTheme) AppIconType.ThemeSun else AppIconType.ThemeMoon,
                                modifier = Modifier.size(16.dp).rotate(themeRotation),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = onNavigateToAdminAuth,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                AppIcon(AppIconType.ShieldLock, Modifier.size(14.dp), MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Admin SOC",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(status = if (pingLatency != null) "ONLINE" else "STANDBY")
                    if (pingLatency != null) {
                        Text(
                            text = "Latency ${pingLatency}ms",
                            color = MaterialTheme.colorScheme.outline,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "OSINT BREACH INTELLIGENCE",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "Detect, Verify & Mitigate Breaches",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        lineHeight = 31.sp
                    )
                    Text(
                        text = "Check an email address or phone number against the breach sources currently available to BreachShield. Verification is required before a lookup.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    useLiveBlur = true
                ) {
                    when (currentStep) {
                        CitizenSearchStep.TARGET_INPUT -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(semantic.subtleFill)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("EMAIL" to "Email Address", "PHONE" to "Phone Number").forEach { (type, label) ->
                                    val isSelected = identifierType == type
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                            .border(
                                                width = if (isSelected) 1.dp else 0.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { viewModel.setIdentifierType(type) }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = targetInput,
                                onValueChange = viewModel::setTargetInput,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        text = if (identifierType == "EMAIL") "e.g. user@company.com" else "e.g. +91 98722 61198",
                                        color = MaterialTheme.colorScheme.outline,
                                        fontSize = 13.sp
                                    )
                                },
                                leadingIcon = {
                                    AppIcon(
                                        icon = if (identifierType == "EMAIL") AppIconType.Search else AppIconType.SimCard,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = semantic.hairline,
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    cursorColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = if (identifierType == "EMAIL") KeyboardType.Email else KeyboardType.Phone,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = {
                                    focusManager.clearFocus()
                                    viewModel.generateOtp()
                                })
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.generateOtp()
                                },
                                enabled = !isLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Text(
                                        text = "GENERATE VERIFICATION OTP",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        letterSpacing = 0.8.sp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        CitizenSearchStep.OTP_VERIFY -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "VERIFYING IDENTIFIER",
                                            color = MaterialTheme.colorScheme.outline,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = targetInput,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(
                                        onClick = viewModel::resetToTargetInput,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Change", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "Enter the 6-digit OTP sent via GSM SMS / Email to authorize lookup:",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                OtpCodeInput(
                                    value = otpInput,
                                    onValueChange = viewModel::setOtpInput,
                                    onComplete = {
                                        focusManager.clearFocus()
                                        viewModel.verifyOtpAndScan()
                                    }
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.verifyOtpAndScan()
                                    },
                                    enabled = !isLoading && otpInput.length == 6,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = semantic.success,
                                        contentColor = Color.White,
                                        disabledContainerColor = semantic.success.copy(alpha = 0.3f),
                                        disabledContentColor = Color.White.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = Color.White,
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Text(
                                            text = "VERIFY OTP & SCAN BREACHES",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.8.sp,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = viewModel::resendOtp, enabled = !isLoading) {
                                        Text("Resend code", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = viewModel::resetToTargetInput) {
                                        Text("Cancel", color = MaterialTheme.colorScheme.outline, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        CitizenSearchStep.SCAN_RESULTS -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                val records = scanResult?.records ?: emptyList()
                                val breachCount = (scanResult?.totalBreaches ?: 0).takeIf { it > 0 } ?: records.size
                                val isCompromised = breachCount > 0
                                val riskScore = scanResult?.riskScore
                                val tone = if (isCompromised) semantic.critical else semantic.success

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tone.copy(alpha = 0.14f))
                                        .border(1.dp, tone.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AppIcon(
                                            icon = if (isCompromised) AppIconType.Warning else AppIconType.ShieldCheck,
                                            modifier = Modifier.size(22.dp),
                                            tint = tone
                                        )
                                        Column {
                                            Text(
                                                text = if (isCompromised) "EXPOSURE FOUND" else "NO MATCHING RECORDS",
                                                color = tone,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(
                                                text = if (isCompromised) "$breachCount matching breach records returned" else "No matching records in the sources queried",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("SCANNED TARGET", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        Text(targetInput, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("RISK SCORE", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        Text(
                                            text = riskScore?.let { "$it / 100" } ?: "Not provided",
                                            color = when {
                                                riskScore == null -> MaterialTheme.colorScheme.outline
                                                riskScore > 50 -> semantic.critical
                                                else -> semantic.success
                                            },
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                if (records.isNotEmpty()) {
                                    Text(
                                        text = "EXPOSED THREAT SPILLS",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    records.take(5).forEach { rec ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(semantic.subtleFill)
                                                .border(1.dp, semantic.hairline, RoundedCornerShape(10.dp))
                                                .padding(10.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = rec.title ?: rec.source ?: "Untitled record",
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = rec.year ?: "Year not reported",
                                                        color = MaterialTheme.colorScheme.outline,
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                }
                                                if (!rec.details.isNullOrBlank()) {
                                                    Text(
                                                        text = rec.details,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                val tags = rec.dataClasses ?: emptyList()
                                                if (tags.isNotEmpty()) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        modifier = Modifier.padding(top = 4.dp)
                                                    ) {
                                                        tags.take(3).forEach { tag ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(4.dp))
                                                                    .background(semantic.warning.copy(alpha = 0.15f))
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = tag,
                                                                    color = semantic.warning,
                                                                    fontSize = 9.sp,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(semantic.subtleFill)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = if (breachCount > 0) {
                                                "The server reported $breachCount matching records, but did not return record details."
                                            } else {
                                                "No matching records were returned by the sources queried. This does not prove the identifier has never been exposed."
                                            },
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = viewModel::resetSearch,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = "SCAN ANOTHER TARGET",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = statusMessage != null) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(semantic.success.copy(alpha = 0.12f))
                                    .border(1.dp, semantic.success.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppIcon(AppIconType.Check, Modifier.size(16.dp), semantic.success)
                                    Text(
                                        text = statusMessage ?: "",
                                        color = semantic.success,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = errorMessage != null) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(semantic.critical.copy(alpha = 0.12f))
                                    .border(1.dp, semantic.critical.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppIcon(AppIconType.Warning, Modifier.size(16.dp), semantic.critical)
                                    Text(
                                        text = errorMessage ?: "",
                                        color = semantic.critical,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "HOW BREACHSHIELD WORKS",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FeatureTile(
                            icon = AppIconType.Database,
                            title = "Source-backed",
                            subtitle = "Matches from queried sources",
                            tint = semantic.accentCyan,
                            modifier = Modifier.weight(1f)
                        )
                        FeatureTile(
                            icon = AppIconType.SimCard,
                            title = "SIM relay",
                            subtitle = "OTP delivery via physical GSM",
                            tint = semantic.success,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FeatureTile(
                            icon = AppIconType.Key,
                            title = "Hash-prefix",
                            subtitle = "Privacy-preserving lookup",
                            tint = semantic.warning,
                            modifier = Modifier.weight(1f)
                        )
                        FeatureTile(
                            icon = AppIconType.ShieldCheck,
                            title = "Risk context",
                            subtitle = "Findings with source details",
                            tint = semantic.accentIndigo,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Results reflect the sources queried at scan time.",
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureTile(
    icon: AppIconType,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        padding = PaddingValues(14.dp),
        hasSheen = false
    ) {
        AppIcon(icon = icon, modifier = Modifier.size(18.dp), tint = tint)
        Spacer(Modifier.height(8.dp))
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, color = MaterialTheme.colorScheme.outline, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

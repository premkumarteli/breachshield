package com.osint.breachshield.gateway.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.AnimatedMetricCounter
import com.osint.breachshield.gateway.ui.components.FigmaBrandBar
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.PostureState
import com.osint.breachshield.gateway.ui.components.SecurityPostureHeroCard
import com.osint.breachshield.gateway.ui.components.ServerConnectDialog
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.DividerProperties
import ir.ehsannarmani.compose_charts.models.DotProperties
import ir.ehsannarmani.compose_charts.models.DrawStyle
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.PopupProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToUsers: () -> Unit,
    onNavigateToGateways: () -> Unit,
    onNavigateToAlerts: () -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onThemeButtonPositioned: (Offset) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val overview by viewModel.overview.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val metrics = overview?.metrics
    val semantic = LocalSemanticColors.current
    var showQrConnect by remember { mutableStateOf(false) }

    if (showQrConnect) {
        ServerConnectDialog(
            onDismiss = { showQrConnect = false },
            onPaired = { payload ->
                showQrConnect = false
                viewModel.applyScannedServer(payload)
            }
        )
    }

    val adminName = viewModel.getAdminEmail().substringBefore("@").ifBlank { "Admin" }
    val initials = adminName.take(2).uppercase().ifBlank { "AD" }
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    val themeRotation by animateFloatAsState(
        targetValue = if (darkTheme) 0f else 180f,
        animationSpec = tween(420),
        label = "themeIconRotation"
    )

    val refreshRotation by animateFloatAsState(
        targetValue = if (isRefreshing) 360f else 0f,
        animationSpec = if (isRefreshing) tween(900, easing = LinearEasing) else snap(),
        label = "refreshRotation"
    )

    val serverStatus = overview?.systemStatus?.uppercase()
    val serverReportsHealthy = serverStatus == "ALL_SYSTEMS_OPERATIONAL" ||
        serverStatus == "OPERATIONAL" ||
        serverStatus == "HEALTHY"
    val activeAlerts = metrics?.activeAlertsCount

    val postureState = when {
        overview == null -> PostureState.AWAITING
        (activeAlerts ?: 0) > 0 -> PostureState.ATTENTION
        !serverReportsHealthy -> PostureState.DEGRADED
        else -> PostureState.OPERATIONAL
    }
    val postureBadge = when (postureState) {
        PostureState.OPERATIONAL -> "Operational"
        PostureState.ATTENTION -> "Attention required"
        PostureState.DEGRADED -> "Degraded state"
        PostureState.AWAITING -> "Awaiting telemetry"
    }
    val postureTitle = when (postureState) {
        PostureState.OPERATIONAL -> "All systems operational"
        PostureState.ATTENTION -> "$activeAlerts unresolved alerts"
        PostureState.DEGRADED -> "Attention required"
        PostureState.AWAITING -> "Connecting to SOC"
    }
    val postureSubtitle = when {
        overview == null -> "Real-time health will render once the backend responds."
        (activeAlerts ?: 0) > 0 -> "Review active security alerts in triage below."
        !serverReportsHealthy -> "Server status: ${overview?.systemStatus ?: "Unknown"}"
        else -> "${metrics?.gatewaysOnline ?: 0}/${metrics?.gatewaysTotal ?: 0} relays online · No active alerts"
    }
    val ringFraction: Float? = if (metrics != null) {
        val relayRatio = if (metrics.gatewaysTotal > 0) {
            metrics.gatewaysOnline.toFloat() / metrics.gatewaysTotal.toFloat()
        } else if (serverReportsHealthy) {
            1f
        } else {
            0.35f
        }
        val alertPenalty = ((metrics.activeAlertsCount).coerceAtMost(5) * 0.12f)
        (relayRatio - alertPenalty).coerceIn(0.18f, 1f)
    } else {
        null
    }
    val centerLabel = when (postureState) {
        PostureState.OPERATIONAL -> "SYNC"
        PostureState.ATTENTION -> "WARN"
        PostureState.DEGRADED -> "ALERT"
        PostureState.AWAITING -> "—"
    }

    AmbientCyberCanvas {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            FigmaBrandBar(
                avatarInitials = initials,
                subtitle = "PRIVACY INTELLIGENCE · ADMIN",
                modifier = Modifier.padding(horizontal = 20.dp),
                trailingActions = {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlass(shape = CircleShape, elevation = 0.dp, hasSheen = true, useLiveBlur = true)
                            .semantics { contentDescription = "Scan server QR or connect on Wi-Fi" }
                            .tactilePress { showQrConnect = true },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            icon = AppIconType.QrCode,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .liquidGlass(shape = CircleShape, elevation = 0.dp, hasSheen = true, useLiveBlur = true)
                            .semantics { contentDescription = "Refresh server overview" }
                            .tactilePress(enabled = !isRefreshing) { viewModel.fetchOverview() },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            icon = AppIconType.Refresh,
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(refreshRotation),
                            tint = MaterialTheme.colorScheme.onSurface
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
                            .liquidGlass(shape = CircleShape, elevation = 0.dp, hasSheen = true, useLiveBlur = true)
                            .semantics {
                                contentDescription = if (darkTheme) "Switch to Pearl light theme" else "Switch to Obsidian dark theme"
                            }
                            .tactilePress { onToggleTheme() },
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            icon = if (darkTheme) AppIconType.ThemeSun else AppIconType.ThemeMoon,
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(themeRotation),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = viewModel::fetchOverview,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 158.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "SECURITY WORKSPACE / OVERVIEW",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.8.sp
                        )
                        Text(
                            text = "Your security,\nin perspective.",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 29.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.9).sp
                        )
                        Text(
                            text = "$greeting, $adminName · A focused view of relay availability and verification activity.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                if (errorMessage != null) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = semantic.critical,
                            elevation = 0.dp,
                            padding = PaddingValues(14.dp)
                        ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppIcon(
                                icon = AppIconType.Warning,
                                modifier = Modifier.size(20.dp),
                                tint = semantic.critical
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Connection unavailable",
                                    color = semantic.critical,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = "Retry",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.fetchOverview() }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }

            item {
                SecurityPostureHeroCard(
                    postureState = postureState,
                    statusTitle = postureTitle,
                    statusSubtitle = postureSubtitle,
                    badgeText = postureBadge,
                    ringFraction = ringFraction,
                    centerLabel = centerLabel
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        title = "Live signals",
                        detail = if (overview == null) "Waiting for server" else "Reported by server"
                    )
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
                        elevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SignalCounterMetric(
                                label = "Sessions",
                                count = metrics?.activeUsersCount,
                                accent = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .tactilePress { onNavigateToUsers() }
                            )
                            MetricDivider()
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .tactilePress { onNavigateToGateways() },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (metrics != null) "${metrics.gatewaysOnline}/${metrics.gatewaysTotal}" else "—",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if ((metrics?.gatewaysOnline ?: 0) > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(semantic.success)
                                        )
                                    }
                                    Text("Relays", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                }
                            }
                            MetricDivider()
                            SignalCounterMetric(
                                label = "Alerts",
                                count = metrics?.activeAlertsCount,
                                accent = MaterialTheme.colorScheme.onSurface,
                                dotColor = if ((metrics?.activeAlertsCount ?: 0) > 0) semantic.warning else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .tactilePress { onNavigateToAlerts() }
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        title = "SMS throughput",
                        detail = metrics?.let { "${it.smsSentToday} dispatched today" } ?: "No telemetry"
                    )
                    BezierActivityCard(
                        values = overview?.activitySparkline.orEmpty(),
                        deliveredValues = overview?.deliveredSparkline.orEmpty(),
                        failedValues = overview?.failedSparkline.orEmpty(),
                        labels = overview?.sparklineLabels.orEmpty(),
                        windowLabel = overview?.sparklineWindow,
                        successRate = metrics?.smsSuccessRate
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(title = "Triage & workspace", detail = "Quick access")
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        elevation = 0.dp
                    ) {
                        WorkspaceAction(
                            icon = AppIconType.Users,
                            title = "Active sessions",
                            subtitle = "Monitor visitor lookups and terminate anomalies",
                            tint = semantic.accentCyan,
                            onClick = onNavigateToUsers
                        )
                        ActionDivider()
                        WorkspaceAction(
                            icon = AppIconType.Gateways,
                            title = "SMS relay nodes",
                            subtitle = "Inspect SIM hardware health and test dispatch",
                            tint = semantic.success,
                            onClick = onNavigateToGateways
                        )
                        ActionDivider()
                        WorkspaceAction(
                            icon = AppIconType.Alerts,
                            title = "Security alerts",
                            subtitle = if ((activeAlerts ?: 0) > 0) "$activeAlerts alerts require review" else "Review unresolved platform alerts",
                            tint = semantic.warning,
                            onClick = onNavigateToAlerts
                        )
                    }
                }
            }
            }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun SignalCounterMetric(
    label: String,
    count: Int?,
    accent: Color,
    dotColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimatedMetricCounter(value = count, color = accent, fontSize = 22.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(label, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(LocalSemanticColors.current.hairline)
    )
}

@Composable
private fun BezierActivityCard(
    values: List<Int>,
    deliveredValues: List<Int>,
    failedValues: List<Int>,
    labels: List<String>,
    windowLabel: String?,
    successRate: String?
) {
    val semantic = LocalSemanticColors.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val doubleValues = remember(values) { values.map { it.toDouble() } }
    val deliveredDoubles = remember(deliveredValues) { deliveredValues.map { it.toDouble() } }
    val hasFailed = remember(failedValues) { failedValues.any { it > 0 } }
    val peakValue = remember(values) { maxOf(1.0, (values.maxOrNull() ?: 1).toDouble() * 1.15) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(16.dp),
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Relay curve", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = windowLabel ?: "Recent activity intervals",
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 10.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = successRate ?: "—",
                    color = semantic.success,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text("Success rate", color = MaterialTheme.colorScheme.outline, fontSize = 9.sp)
            }
        }

        if (values.any { it > 0 }) {
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(color = onSurfaceColor, label = "Total (${values.sum()})")
                if (deliveredValues.isNotEmpty()) {
                    LegendChip(color = semantic.success, label = "Delivered (${deliveredValues.sum()})")
                }
                if (hasFailed) {
                    LegendChip(color = semantic.critical, label = "Failed (${failedValues.sum()})")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (values.isEmpty()) {
            Text(
                text = "Activity history is not available yet.",
                color = MaterialTheme.colorScheme.outline,
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        } else if (values.all { it <= 0 }) {
            Text(
                text = "No SMS activity was recorded in the last 24h.",
                color = MaterialTheme.colorScheme.outline,
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 18.dp)
            )
        } else {
            val chartPoints = if (doubleValues.size == 1) listOf(0.0, doubleValues.first()) else doubleValues
            val deliveredPoints = if (deliveredDoubles.size == 1) listOf(0.0, deliveredDoubles.first()) else deliveredDoubles
            val chartStrokeColor = onSurfaceColor
            val deliveredStrokeColor = semantic.success
            LineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                data = remember(chartPoints, deliveredPoints, chartStrokeColor, deliveredStrokeColor) {
                    buildList {
                        add(
                            Line(
                                label = "Total",
                                values = chartPoints,
                                color = SolidColor(chartStrokeColor),
                                firstGradientFillColor = chartStrokeColor.copy(alpha = 0.16f),
                                secondGradientFillColor = Color.Transparent,
                                strokeAnimationSpec = tween(900),
                                gradientAnimationDelay = 200,
                                drawStyle = DrawStyle.Stroke(width = 2.2.dp),
                                dotProperties = DotProperties(
                                    enabled = true,
                                    radius = 3.dp,
                                    color = SolidColor(chartStrokeColor),
                                    strokeWidth = 1.5.dp,
                                    strokeColor = SolidColor(surfaceColor)
                                )
                            )
                        )
                        if (deliveredPoints.size == chartPoints.size && deliveredPoints.any { it > 0.0 }) {
                            add(
                                Line(
                                    label = "Delivered",
                                    values = deliveredPoints,
                                    color = SolidColor(deliveredStrokeColor),
                                    firstGradientFillColor = deliveredStrokeColor.copy(alpha = 0.10f),
                                    secondGradientFillColor = Color.Transparent,
                                    strokeAnimationSpec = tween(950),
                                    gradientAnimationDelay = 260,
                                    drawStyle = DrawStyle.Stroke(width = 1.8.dp),
                                    dotProperties = DotProperties(
                                        enabled = true,
                                        radius = 2.4.dp,
                                        color = SolidColor(deliveredStrokeColor),
                                        strokeWidth = 1.2.dp,
                                        strokeColor = SolidColor(surfaceColor)
                                    )
                                )
                            )
                        }
                    }
                },
                minValue = 0.0,
                maxValue = peakValue,
                curvedEdges = true,
                animationMode = AnimationMode.Together(delayBuilder = { it * 70L }),
                gridProperties = GridProperties(enabled = false),
                dividerProperties = DividerProperties(enabled = false),
                indicatorProperties = HorizontalIndicatorProperties(enabled = false),
                labelHelperProperties = LabelHelperProperties(enabled = false),
                popupProperties = PopupProperties(
                    enabled = true,
                    containerColor = surfaceColor,
                    textStyle = TextStyle(color = onSurfaceColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                )
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val startLabel = labels.firstOrNull() ?: "Earlier"
                val midLabel = if (labels.size >= 3) labels[labels.size / 2] else null
                val endLabel = labels.lastOrNull() ?: "Now"
                Text(startLabel, color = MaterialTheme.colorScheme.outline, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                if (midLabel != null) {
                    Text(midLabel, color = MaterialTheme.colorScheme.outline, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
                Text(endLabel, color = MaterialTheme.colorScheme.outline, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun WorkspaceAction(
    icon: AppIconType,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .tactilePress(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(icon = icon, modifier = Modifier.size(18.dp), tint = tint)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
        }
        AppIcon(icon = AppIconType.ChevronRight, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun ActionDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalSemanticColors.current.hairline)
    )
}

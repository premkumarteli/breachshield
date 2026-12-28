package com.osint.breachshield.gateway.ui.more

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.osint.breachshield.gateway.ui.components.PanelState
import com.osint.breachshield.gateway.ui.components.StatePanel
import com.osint.breachshield.gateway.ui.components.StatusBadge
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    onBack: () -> Unit,
    viewModel: MoreViewModel = hiltViewModel()
) {
    val alerts by viewModel.alerts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val activeAlerts = alerts.filter { !it.acknowledged }
    val semantic = LocalSemanticColors.current

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(
                eyebrow = "PERIMETER SECURITY",
                title = "System Alerts (${activeAlerts.size})",
                onBack = onBack,
                trailingActions = {
                    if (activeAlerts.isNotEmpty()) {
                        TextButton(
                            onClick = viewModel::resolveAllAlerts,
                            enabled = !isLoading,
                            modifier = Modifier.height(BreachSpacing.minTouchTarget)
                        ) {
                            Text("Resolve All", color = semantic.success, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )

            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = viewModel::loadAll,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = BreachSpacing.md),
                    contentPadding = PaddingValues(top = BreachSpacing.sm, bottom = BreachSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                ) {
                    if (isLoading && alerts.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.LOADING,
                                title = "Loading alerts",
                                message = "Querying active security incidents…"
                            )
                        }
                    } else if (activeAlerts.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.STANDBY,
                                title = "No active alerts",
                                message = "All perimeter signals and SMS gateway channels are operating normally.",
                                icon = AppIconType.ShieldCheck
                            )
                        }
                    } else {
                        items(activeAlerts, key = { it.id }) { alert ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                                        Text(alert.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Spacer(modifier = Modifier.height(BreachSpacing.xxs))
                                        Text(alert.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(BreachSpacing.xs))
                                        Text("Source: ${alert.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    }
                                    StatusBadge(status = alert.severity)
                                }

                                Spacer(modifier = Modifier.height(BreachSpacing.sm))
                                HorizontalDivider(color = semantic.hairline)
                                Spacer(modifier = Modifier.height(BreachSpacing.xs))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { viewModel.resolveAlert(alert.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = semantic.success
                                        ),
                                        shape = RoundedCornerShape(BreachRadii.sm),
                                        modifier = Modifier.height(42.dp),
                                        contentPadding = PaddingValues(horizontal = BreachSpacing.md)
                                    ) {
                                        Text("Acknowledge & Resolve", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

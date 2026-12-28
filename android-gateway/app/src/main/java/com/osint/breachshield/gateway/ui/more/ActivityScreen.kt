package com.osint.breachshield.gateway.ui.more

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.osint.breachshield.gateway.ui.components.GlassTopBar
import com.osint.breachshield.gateway.ui.components.PanelState
import com.osint.breachshield.gateway.ui.components.StatePanel
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    onBack: () -> Unit,
    viewModel: MoreViewModel = hiltViewModel()
) {
    val activity by viewModel.activity.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val semantic = LocalSemanticColors.current

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(
                eyebrow = "AUDIT LEDGER",
                title = "Activity & Audit",
                onBack = onBack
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
                    if (isLoading && activity.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.LOADING,
                                title = "Loading audit trail",
                                message = "Retrieving recorded operator and gateway events…"
                            )
                        }
                    } else if (activity.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.EMPTY,
                                title = "No audit events recorded",
                                message = "Administrative commands, alerts, and session terminations appear here chronologically.",
                                icon = AppIconType.Activity
                            )
                        }
                    } else {
                        items(activity) { act ->
                            val df = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                            val timeStr = df.format(Date(act.timestamp))

                            GlassCard(modifier = Modifier.fillMaxWidth()) {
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
                                            Text(timeStr, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                            Text(act.action, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Spacer(modifier = Modifier.height(BreachSpacing.xxs))
                                        Text("Actor: ${act.actor} · Target: ${act.target}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        act.result,
                                        color = if (act.result == "SUCCESS") semantic.success else semantic.critical,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

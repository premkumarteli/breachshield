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
fun BreachIntelligenceScreen(
    onBack: () -> Unit,
    viewModel: MoreViewModel = hiltViewModel()
) {
    val breachData by viewModel.breachData.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val semantic = LocalSemanticColors.current

    AmbientCyberCanvas(showRidgeRelief = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            GlassTopBar(
                eyebrow = "INDEXED DATASETS",
                title = "Breach Intelligence",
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
                    verticalArrangement = Arrangement.spacedBy(BreachSpacing.md)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                                    Text("INDEX STATUS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = breachData?.indexStatus ?: "Status unavailable",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                StatusBadge(status = breachData?.indexStatus ?: "UNKNOWN")
                            }

                            Spacer(modifier = Modifier.height(BreachSpacing.md))

                            Button(
                                onClick = viewModel::triggerBreachSync,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(BreachRadii.sm),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(BreachSpacing.minTouchTarget)
                            ) {
                                Text("Trigger intelligence re-index", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            if (statusMessage != null) {
                                Text(
                                    text = statusMessage ?: "",
                                    color = semantic.success,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = BreachSpacing.xs)
                                )
                            }
                        }
                    }

                    item {
                        Text("DATASETS & REPOSITORIES", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    val datasets = breachData?.datasets ?: emptyList()
                    if (isLoading && datasets.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.LOADING,
                                title = "Loading index catalogs",
                                message = "Fetching active partition metadata from backend…"
                            )
                        }
                    } else if (datasets.isEmpty()) {
                        item {
                            StatePanel(
                                state = PanelState.EMPTY,
                                title = "No dataset metadata returned",
                                message = "Pull to refresh or trigger a re-index once the server catalog is online.",
                                icon = AppIconType.Database
                            )
                        }
                    } else {
                        items(datasets) { ds ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = BreachSpacing.xs)) {
                                        Text(ds.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Discovery Year: ${ds.year}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (ds.records != null) {
                                            Text("Records: ${ds.records}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    StatusBadge(status = ds.status)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

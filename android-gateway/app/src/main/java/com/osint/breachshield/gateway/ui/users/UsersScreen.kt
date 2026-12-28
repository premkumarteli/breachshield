package com.osint.breachshield.gateway.ui.users

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.data.api.ActiveUserItem
import com.osint.breachshield.gateway.ui.components.AmbientCyberCanvas
import com.osint.breachshield.gateway.ui.components.GlassCard
import com.osint.breachshield.gateway.ui.components.GlassIconAction
import com.osint.breachshield.gateway.ui.components.PanelState
import com.osint.breachshield.gateway.ui.components.StatePanel
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    viewModel: UsersViewModel = hiltViewModel()
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val activeUsers by viewModel.filteredActiveUsers.collectAsState()
    val userHistory by viewModel.filteredUserHistory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val actionFeedback by viewModel.actionFeedback.collectAsState()
    val semantic = LocalSemanticColors.current

    var selectedActiveUser by remember { mutableStateOf<ActiveUserItem?>(null) }

    if (selectedActiveUser != null) {
        val user = selectedActiveUser!!
        AlertDialog(
            onDismissRequest = { selectedActiveUser = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                ) {
                    AppIcon(AppIconType.Users, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
                    Text(
                        "Session Management",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(BreachSpacing.xs)) {
                    Text(
                        text = user.userTarget,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "State: ${user.state}",
                        color = if (user.state == "ONLINE") semantic.success else semantic.warning,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Client: ${user.browser} on ${user.os} (${user.device})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Masked IP: ${user.maskedIp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Page: ${user.currentPage} · ID ${user.sessionId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(BreachSpacing.xs))
                    HorizontalDivider(color = semantic.hairline)
                    Spacer(modifier = Modifier.height(BreachSpacing.xxs))

                    Text(
                        "ENFORCEMENT ACTIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BreachSpacing.minTouchTarget)
                            .clip(RoundedCornerShape(BreachRadii.sm))
                            .background(semantic.critical)
                            .tactilePress {
                                viewModel.terminateSession(user.sessionId)
                                selectedActiveUser = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Terminate Session Immediately", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BreachSpacing.minTouchTarget)
                            .clip(RoundedCornerShape(BreachRadii.sm))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, semantic.warning, RoundedCornerShape(BreachRadii.sm))
                            .tactilePress {
                                viewModel.blacklistTarget(user.userTarget)
                                selectedActiveUser = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Blacklist Target Email / Phone", color = semantic.warning, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedActiveUser = null },
                    modifier = Modifier.height(BreachSpacing.minTouchTarget)
                ) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Column {
                    Text(
                        text = "IDENTITY / SESSIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "Sessions",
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
                        contentDescription = "Refresh sessions",
                        enabled = !isLoading,
                        onClick = viewModel::fetchUsers
                    )
                    if (currentTab == UserTab.ACTIVE) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(BreachRadii.sm))
                                .background(semantic.success.copy(alpha = 0.14f))
                                .border(1.dp, semantic.success.copy(alpha = 0.35f), RoundedCornerShape(BreachRadii.sm))
                                .padding(horizontal = BreachSpacing.sm, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${activeUsers.size} Online",
                                color = semantic.success,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = viewModel::fetchUsers,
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

                    if (actionFeedback != null) {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = actionFeedback ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = viewModel::clearFeedback) {
                                        AppIcon(
                                            icon = AppIconType.Close,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            contentDescription = "Dismiss notification"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    shape = RoundedCornerShape(BreachRadii.md),
                                    hasSheen = true,
                                    useLiveBlur = true
                                )
                                .padding(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                val activeSelected = currentTab == UserTab.ACTIVE
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(BreachSpacing.minTouchTarget - 4.dp)
                                        .clip(RoundedCornerShape(BreachRadii.sm))
                                        .background(if (activeSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
                                        .clickable { viewModel.selectTab(UserTab.ACTIVE) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppIcon(
                                            icon = AppIconType.Users,
                                            modifier = Modifier.size(15.dp),
                                            tint = if (activeSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = "Active (${activeUsers.size})",
                                            color = if (activeSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                val historySelected = currentTab == UserTab.HISTORY
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(BreachSpacing.minTouchTarget - 4.dp)
                                        .clip(RoundedCornerShape(BreachRadii.sm))
                                        .background(if (historySelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
                                        .clickable { viewModel.selectTab(UserTab.HISTORY) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppIcon(
                                            icon = AppIconType.Activity,
                                            modifier = Modifier.size(15.dp),
                                            tint = if (historySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = "History (${userHistory.size})",
                                            color = if (historySelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            placeholder = {
                                Text(
                                    "Filter email, phone, IP, or browser...",
                                    color = MaterialTheme.colorScheme.outline,
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            leadingIcon = {
                                AppIcon(AppIconType.Search, Modifier.size(18.dp), MaterialTheme.colorScheme.outline)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                        AppIcon(
                                            icon = AppIconType.Close,
                                            modifier = Modifier.size(15.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            contentDescription = "Clear search"
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = semantic.hairline,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f)
                            ),
                            shape = RoundedCornerShape(BreachRadii.md),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (currentTab == UserTab.ACTIVE) {
                        if (isLoading && activeUsers.isEmpty()) {
                            item {
                                StatePanel(
                                    state = PanelState.LOADING,
                                    title = "Syncing active sessions",
                                    message = "Fetching connected visitor sessions from backend…"
                                )
                            }
                        } else if (activeUsers.isEmpty()) {
                            item {
                                StatePanel(
                                    state = PanelState.EMPTY,
                                    title = "No active sessions",
                                    message = if (searchQuery.isNotBlank()) {
                                        "No active sessions match \"$searchQuery\"."
                                    } else {
                                        "No visitors are currently authenticating or inspecting breaches."
                                    },
                                    icon = AppIconType.Users
                                )
                            }
                        } else {
                            items(activeUsers, key = { it.sessionId }) { user ->
                                val now = System.currentTimeMillis()
                                val diffSeconds = Math.max(1, (now - user.lastActivity) / 1000)
                                val timeAgoStr = if (diffSeconds < 60) "${diffSeconds}s ago" else "${diffSeconds / 60}m ago"

                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { selectedActiveUser = user }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(if (user.state == "ONLINE") semantic.success else semantic.warning)
                                                )
                                                Text(
                                                    text = user.userTarget,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(BreachSpacing.xxs))
                                            Text(
                                                text = "${user.browser} · ${user.os} (${user.device})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Active $timeAgoStr · IP ${user.maskedIp}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Manage",
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            AppIcon(AppIconType.ChevronRight, Modifier.size(14.dp), MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (isLoading && userHistory.isEmpty()) {
                            item {
                                StatePanel(
                                    state = PanelState.LOADING,
                                    title = "Loading session history",
                                    message = "Retrieving archived verification sessions…"
                                )
                            }
                        } else if (userHistory.isEmpty()) {
                            item {
                                StatePanel(
                                    state = PanelState.EMPTY,
                                    title = "No recorded history",
                                    message = if (searchQuery.isNotBlank()) {
                                        "No archived sessions match \"$searchQuery\"."
                                    } else {
                                        "Completed sessions will appear here once visitors sign out or expire."
                                    },
                                    icon = AppIconType.Activity
                                )
                            }
                        } else {
                            items(userHistory) { item ->
                                val df = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())
                                val dateStr = df.format(Date(item.endTime))

                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = item.userTarget,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Last seen · $dateStr · ${item.durationSeconds / 60} min duration",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${item.browser} / ${item.os} · IP ${item.maskedIp}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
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
    }
}

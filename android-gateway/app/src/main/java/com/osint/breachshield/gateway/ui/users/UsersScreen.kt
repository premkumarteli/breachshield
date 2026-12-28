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
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppIcon(AppIconType.Users, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
                    Text(
                        "USER SESSION MANAGEMENT",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Target: ${user.userTarget}", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(
                        "State: ${user.state}",
                        color = if (user.state == "ONLINE") semantic.success else semantic.warning,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Client: ${user.browser} on ${user.os} (${user.device})", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("Masked IP: ${user.maskedIp}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    Text("Current Page: ${user.currentPage}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Text("Session ID: ${user.sessionId}", color = MaterialTheme.colorScheme.outline, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = semantic.hairline)
                    Spacer(modifier = Modifier.height(4.dp))

                    Text("ADMINISTRATIVE ACTIONS", color = MaterialTheme.colorScheme.outline, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(semantic.critical)
                            .tactilePress {
                                viewModel.terminateSession(user.sessionId)
                                selectedActiveUser = null
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Terminate Session Immediately", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, semantic.warning, RoundedCornerShape(12.dp))
                            .tactilePress {
                                viewModel.blacklistTarget(user.userTarget)
                                selectedActiveUser = null
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Blacklist Target Email/Phone", color = semantic.warning, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedActiveUser = null }) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Column {
                    Text(
                        text = "IDENTITY / SESSIONS",
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "Sessions",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.8).sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = viewModel::fetchUsers) {
                        AppIcon(AppIconType.Refresh, Modifier.size(18.dp), MaterialTheme.colorScheme.onSurface)
                    }
                    if (currentTab == UserTab.ACTIVE) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(semantic.success.copy(alpha = 0.14f))
                                .border(1.dp, semantic.success.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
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
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 158.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
                                actionFeedback ?: "",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = viewModel::clearFeedback) {
                                AppIcon(AppIconType.Close, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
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
                            shape = RoundedCornerShape(20.dp),
                            elevation = 0.dp,
                            hasSheen = false,
                            useLiveBlur = true
                        )
                        .padding(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (currentTab == UserTab.ACTIVE) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable { viewModel.selectTab(UserTab.ACTIVE) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppIcon(
                                    icon = AppIconType.Users,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (currentTab == UserTab.ACTIVE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = "Active (${activeUsers.size})",
                                    color = if (currentTab == UserTab.ACTIVE) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (currentTab == UserTab.HISTORY) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable { viewModel.selectTab(UserTab.HISTORY) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AppIcon(
                                    icon = AppIconType.Activity,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (currentTab == UserTab.HISTORY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = "History (${userHistory.size})",
                                    color = if (currentTab == UserTab.HISTORY) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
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
                    placeholder = { Text("Filter email, phone, IP, or browser...", color = MaterialTheme.colorScheme.outline, fontSize = 12.sp) },
                    singleLine = true,
                    leadingIcon = {
                        AppIcon(AppIconType.Search, Modifier.size(18.dp), MaterialTheme.colorScheme.outline)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                AppIcon(AppIconType.Close, Modifier.size(15.dp), MaterialTheme.colorScheme.onSurfaceVariant)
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
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (currentTab == UserTab.ACTIVE) {
                if (activeUsers.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No visitors actively looking up breaches currently.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    items(activeUsers) { user ->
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(if (user.state == "ONLINE") semantic.success else semantic.warning)
                                        )
                                        Text(
                                            text = user.userTarget,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${user.browser} · ${user.os} (${user.device})",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Active $timeAgoStr · IP ${user.maskedIp}",
                                        color = MaterialTheme.colorScheme.outline,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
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
                if (userHistory.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No historical sessions recorded yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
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
                                Column {
                                    Text(
                                        text = item.userTarget,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Last seen · $dateStr · ${item.durationSeconds / 60} min duration",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "${item.browser} / ${item.os} · IP ${item.maskedIp}",
                                        color = MaterialTheme.colorScheme.outline,
                                        fontSize = 11.sp,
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
    }
}

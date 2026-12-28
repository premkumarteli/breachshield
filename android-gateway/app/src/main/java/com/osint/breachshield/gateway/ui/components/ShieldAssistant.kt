package com.osint.breachshield.gateway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.osint.breachshield.gateway.data.api.ShieldSuggestedAction
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress

private val QuickPrompts = listOf(
    "System overview",
    "Active sessions",
    "Relay health",
    "Maintenance status"
)

/**
 * Floating Shield SOC Copilot control & live telemetry assistant dialog.
 */
@Composable
fun ShieldAssistant(
    modifier: Modifier = Modifier,
    onActionExecuted: () -> Unit = {},
    viewModel: ShieldViewModel = hiltViewModel()
) {
    var open by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    val messages by viewModel.messages.collectAsState()
    val isThinking by viewModel.isThinking.collectAsState()
    val engineLabel by viewModel.engineLabel.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, open) {
        if (open && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun submitQuery(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank() || isThinking) return
        viewModel.sendQuery(clean)
        draft = ""
    }

    val semantic = LocalSemanticColors.current

    Box(
        modifier = modifier
            .size(BreachSpacing.minTouchTarget)
            .liquidGlass(
                shape = RoundedCornerShape(BreachRadii.md),
                hasSheen = true,
                useLiveBlur = true,
                useChromeBlur = true,
                blurRadius = 24.dp
            )
            .semantics { contentDescription = "Open Shield SOC Copilot" }
            .tactilePress { open = true },
        contentAlignment = Alignment.Center
    ) {
        AppIcon(
            icon = AppIconType.ShieldCheck,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }

    if (open) {
        Dialog(
            onDismissRequest = { open = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = BreachSpacing.md)
                    .liquidGlass(
                        shape = RoundedCornerShape(BreachRadii.lg),
                        fillColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        hasSheen = true,
                        useLiveBlur = false
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = BreachSpacing.md, vertical = BreachSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(BreachRadii.sm))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(AppIconType.ShieldCheck, Modifier.size(18.dp), semantic.success)
                        }
                        Spacer(Modifier.width(BreachSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                            ) {
                                Text(
                                    "Shield Copilot",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(semantic.success)
                                    )
                                    Text(
                                        text = engineLabel.take(18),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                "Live SOC telemetry & operator actions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { open = false }) {
                            AppIcon(
                                icon = AppIconType.Close,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                contentDescription = "Close Shield Copilot"
                            )
                        }
                    }

                    HorizontalDivider(color = semantic.hairline)

                    if (isThinking) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = semantic.hairline
                        )
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 300.dp)
                            .padding(horizontal = BreachSpacing.md, vertical = BreachSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(BreachSpacing.sm)
                    ) {
                        items(messages) { msg ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 280.dp)
                                        .clip(RoundedCornerShape(BreachRadii.md))
                                        .background(
                                            if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                                        )
                                        .border(1.dp, semantic.hairline, RoundedCornerShape(BreachRadii.md))
                                        .padding(horizontal = BreachSpacing.sm, vertical = BreachSpacing.xs)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (!msg.isUser && !msg.modelBadge.isNullOrBlank()) {
                                            Text(
                                                text = msg.modelBadge,
                                                color = MaterialTheme.colorScheme.outline,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                if (!msg.isUser && msg.actions.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                                    ) {
                                        items(msg.actions) { action ->
                                            CopilotActionChip(
                                                action = action,
                                                enabled = !isThinking,
                                                onClick = {
                                                    viewModel.executeAction(action, onActionExecuted)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LazyRow(
                        modifier = Modifier.padding(horizontal = BreachSpacing.md, vertical = BreachSpacing.xxs),
                        horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                    ) {
                        items(QuickPrompts) { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(BreachRadii.sm))
                                    .border(1.dp, semantic.hairline, RoundedCornerShape(BreachRadii.sm))
                                    .clickable(enabled = !isThinking) { submitQuery(prompt) }
                                    .padding(horizontal = BreachSpacing.sm, vertical = BreachSpacing.xs)
                            ) {
                                Text(prompt, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(top = BreachSpacing.xs))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(BreachSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(BreachSpacing.xs)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Ask Shield telemetry…", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline) },
                            singleLine = true,
                            enabled = !isThinking,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submitQuery(draft) }),
                            shape = RoundedCornerShape(BreachRadii.sm),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { submitQuery(draft) },
                            enabled = !isThinking && draft.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(BreachRadii.sm),
                            modifier = Modifier.height(50.dp),
                            contentPadding = PaddingValues(horizontal = BreachSpacing.md)
                        ) {
                            Text("↑", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CopilotActionChip(
    action: ShieldSuggestedAction,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val accent = when (action.actionType) {
        "TERMINATE_SESSION", "BLACKLIST_TARGET" -> semantic.critical
        "TOGGLE_MAINTENANCE" -> semantic.warning
        else -> semantic.accentCyan
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(BreachRadii.sm))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(BreachRadii.sm))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = BreachSpacing.sm, vertical = BreachSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = action.label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

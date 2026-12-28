package com.osint.breachshield.gateway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress

private data class ShieldMessage(val text: String, val isUser: Boolean)

private val QuickPrompts = listOf(
    "Relay status",
    "Terminate session",
    "QR pairing"
)

/**
 * V10 Floating Shield Assistant control & interactive workspace guide panel.
 */
@Composable
fun ShieldAssistant(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                ShieldMessage(
                    "Hi. I’m Shield, your BreachShield admin guide. Ask about SIM relays, session termination, QR server pairing, or platform toggles.",
                    isUser = false
                )
            )
        )
    }

    fun replyFor(question: String): String {
        val q = question.lowercase()
        return when {
            "relay" in q || "gateway" in q || "sms" in q ->
                "Relays shows connected Android SIM nodes via WebSocket (/ws/gateway). Tap any node for hardware diagnostics or to send an immediate PING/FLUSH command."
            "session" in q || "terminate" in q || "blacklist" in q || "user" in q ->
                "Terminating or blacklisting a session in Sessions immediately revokes its JWT on the backend and ends the user's active web session on their next heartbeat or request."
            "qr" in q || "pair" in q || "wifi" in q || "server" in q ->
                "Use the QR icon in Home or Settings to scan the startup QR code from run_servers.py, or tap a LAN server discovered via Wi-Fi mDNS (_breachshield._tcp)."
            "setting" in q || "maintenance" in q || "otp" in q ->
                "Changes in Settings (Maintenance Mode, OTP Expiry, Telegram Scraper, Session Timeout) update runtime_settings on the backend right away."
            else ->
                "Ask about SIM relay status, session termination, target blacklisting, QR server pairing, or maintenance mode toggles."
        }
    }

    fun sendQuestion(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank()) return
        messages = messages + ShieldMessage(clean, isUser = true) + ShieldMessage(replyFor(clean), isUser = false)
        draft = ""
    }

    val semantic = LocalSemanticColors.current

    Box(
        modifier = modifier
            .size(48.dp)
            .liquidGlass(
                shape = RoundedCornerShape(18.dp),
                elevation = 8.dp,
                hasSheen = false,
                useLiveBlur = true,
                blurRadius = 22.dp
            )
            .semantics { contentDescription = "Open Shield assistant" }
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
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(25.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(AppIconType.ShieldCheck, Modifier.size(18.dp), MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Shield", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("BreachShield admin guide", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                        }
                        IconButton(onClick = { open = false }) {
                            AppIcon(AppIconType.Close, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    HorizontalDivider(color = semantic.hairline)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 270.dp)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 260.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(
                                            if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                        )
                                        .border(1.dp, semantic.hairline, RoundedCornerShape(15.dp))
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(QuickPrompts) { prompt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, semantic.hairline, RoundedCornerShape(10.dp))
                                    .clickable { sendQuestion(prompt) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(prompt, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = semantic.hairline, modifier = Modifier.padding(top = 8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Ask about BreachShield…", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendQuestion(draft) }),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { sendQuestion(draft) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text("↑", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

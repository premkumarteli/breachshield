package com.osint.breachshield.gateway.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress

/** A local product guide. It does not pretend to be a live AI or backend-connected agent. */
@Composable
fun ShieldAssistant(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(48.dp)
            .liquidGlass(
                shape = CircleShape,
                elevation = 8.dp,
                hasSheen = false,
                useLiveBlur = true,
                blurRadius = 20.dp
            )
            .semantics { contentDescription = "Open Shield guide" }
            .tactilePress { open = true },
        contentAlignment = Alignment.Center
    ) {
        AppIcon(
            icon = AppIconType.ShieldCheck,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }

    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppIcon(AppIconType.ShieldCheck, Modifier.size(22.dp), MaterialTheme.colorScheme.primary)
                    Text("Shield Workspace Guide", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Quick reference for BreachShield SOC & SIM Relay controls.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    GuideSection(
                        "Overview",
                        "Displays real server-reported operational posture, active session counts, and SMS relay throughput. A dash means telemetry has not been received."
                    )
                    GuideSection(
                        "Sessions",
                        "Monitor active citizen breach lookup sessions, client metadata, and terminate or blacklist suspicious targets."
                    )
                    GuideSection(
                        "Relays",
                        "Inspect registered Android SIM relay nodes, check WebSocket connectivity, and dispatch diagnostic SMS tests."
                    )
                    GuideSection(
                        "Breach Intelligence",
                        "Failed or incomplete lookups report inconclusive results and never display synthetic zero-risk scores."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun GuideSection(title: String, body: String) {
    Column {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

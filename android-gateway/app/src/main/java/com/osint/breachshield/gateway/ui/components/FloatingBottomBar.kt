package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.navigation.NavRoutes
import com.osint.breachshield.gateway.ui.theme.AppIcon
import com.osint.breachshield.gateway.ui.theme.AppIconType
import com.osint.breachshield.gateway.ui.theme.BreachMotion
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.LocalDarkTheme
import com.osint.breachshield.gateway.ui.theme.LocalReducedMotion
import com.osint.breachshield.gateway.ui.theme.liquidGlass

private data class BottomNavItem(val route: String, val label: String, val icon: AppIconType)

private val Destinations = listOf(
    BottomNavItem(NavRoutes.HOME, "Home", AppIconType.Home),
    BottomNavItem(NavRoutes.USERS, "Sessions", AppIconType.Users),
    BottomNavItem(NavRoutes.GATEWAYS, "Relays", AppIconType.Gateways),
    BottomNavItem(NavRoutes.MORE, "More", AppIconType.More)
)

/**
 * Detached Floating Liquid Glass Dock:
 * - Centered pill decoupled from screen edge with proper gesture-bar & nav-bar insets.
 * - Live Haze chrome blur refracting scrolling content cards underneath.
 * - Generous 62dp height (> 48dp touch targets), sliding specular lens, reduced-motion aware.
 */
@Composable
fun FloatingBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = LocalDarkTheme.current
    val reducedMotion = LocalReducedMotion.current
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val activeIndex = Destinations.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = BreachSpacing.lg, vertical = BreachSpacing.md),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 324.dp)
                .fillMaxWidth()
                .height(62.dp)
                .liquidGlass(
                    shape = RoundedCornerShape(BreachRadii.pill),
                    hasSheen = true,
                    useLiveBlur = true,
                    useChromeBlur = true,
                    blurRadius = 28.dp
                )
                .padding(5.dp)
        ) {
            val slotWidth = maxWidth / Destinations.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * activeIndex,
                animationSpec = if (reducedMotion) {
                    snap()
                } else {
                    tween(
                        durationMillis = 340,
                        easing = BreachMotion.DockEasing
                    )
                },
                label = "dockIndicatorOffset"
            )

            // Sliding specular glass pill behind active destination
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (dark) Color(0x26FFFFFF) else Color(0x16000000))
                    .border(
                        width = 1.dp,
                        color = if (dark) Color(0x42FFFFFF) else Color(0x26000000),
                        shape = RoundedCornerShape(26.dp)
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Destinations.forEach { item ->
                    val selected = currentRoute == item.route
                    val tint = if (selected) {
                        scheme.onSurface
                    } else {
                        scheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = {
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onNavigate(item.route)
                                    }
                                }
                            )
                            .semantics { contentDescription = item.label },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AppIcon(
                            icon = item.icon,
                            modifier = Modifier.size(19.dp),
                            tint = tint
                        )
                        Text(
                            text = item.label,
                            modifier = Modifier.padding(top = 3.dp),
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

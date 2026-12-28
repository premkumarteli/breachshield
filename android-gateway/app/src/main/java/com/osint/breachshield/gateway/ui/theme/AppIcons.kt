package com.osint.breachshield.gateway.ui.theme

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.Activity
import compose.icons.tablericons.AlertTriangle
import compose.icons.tablericons.AntennaBars5
import compose.icons.tablericons.ArrowLeft
import compose.icons.tablericons.Bell
import compose.icons.tablericons.Camera
import compose.icons.tablericons.Check
import compose.icons.tablericons.ChevronRight
import compose.icons.tablericons.Database
import compose.icons.tablericons.DeviceMobile
import compose.icons.tablericons.Dots
import compose.icons.tablericons.Fingerprint
import compose.icons.tablericons.Home
import compose.icons.tablericons.Key
import compose.icons.tablericons.Lock
import compose.icons.tablericons.Logout
import compose.icons.tablericons.Moon
import compose.icons.tablericons.Qrcode
import compose.icons.tablericons.Refresh
import compose.icons.tablericons.Scan
import compose.icons.tablericons.Search
import compose.icons.tablericons.Settings
import compose.icons.tablericons.Shield
import compose.icons.tablericons.ShieldCheck
import compose.icons.tablericons.ShieldLock
import compose.icons.tablericons.Sun
import compose.icons.tablericons.Terminal2
import compose.icons.tablericons.Users
import compose.icons.tablericons.Wifi
import compose.icons.tablericons.World
import compose.icons.tablericons.X

enum class AppIconType {
    Home,
    Users,
    Gateways,
    More,
    Shield,
    ShieldCheck,
    ShieldLock,
    Fingerprint,
    Database,
    Alerts,
    Activity,
    Console,
    Settings,
    Logout,
    ChevronRight,
    ArrowLeft,
    Close,
    Refresh,
    SimCard,
    Check,
    Warning,
    Search,
    SignalFull,
    ThemeSun,
    ThemeMoon,
    Lock,
    Key,
    World,
    QrCode,
    Scan,
    Wifi,
    Camera
}

fun AppIconType.toTablerVector(): ImageVector = when (this) {
    AppIconType.Home -> TablerIcons.Home
    AppIconType.Users -> TablerIcons.Users
    AppIconType.Gateways -> TablerIcons.AccessPoint
    AppIconType.More -> TablerIcons.Dots
    AppIconType.Shield -> TablerIcons.Shield
    AppIconType.ShieldCheck -> TablerIcons.ShieldCheck
    AppIconType.ShieldLock -> TablerIcons.ShieldLock
    AppIconType.Fingerprint -> TablerIcons.Fingerprint
    AppIconType.Database -> TablerIcons.Database
    AppIconType.Alerts -> TablerIcons.Bell
    AppIconType.Activity -> TablerIcons.Activity
    AppIconType.Console -> TablerIcons.Terminal2
    AppIconType.Settings -> TablerIcons.Settings
    AppIconType.Logout -> TablerIcons.Logout
    AppIconType.ChevronRight -> TablerIcons.ChevronRight
    AppIconType.ArrowLeft -> TablerIcons.ArrowLeft
    AppIconType.Close -> TablerIcons.X
    AppIconType.Refresh -> TablerIcons.Refresh
    AppIconType.SimCard -> TablerIcons.DeviceMobile
    AppIconType.Check -> TablerIcons.Check
    AppIconType.Warning -> TablerIcons.AlertTriangle
    AppIconType.Search -> TablerIcons.Search
    AppIconType.SignalFull -> TablerIcons.AntennaBars5
    AppIconType.ThemeSun -> TablerIcons.Sun
    AppIconType.ThemeMoon -> TablerIcons.Moon
    AppIconType.Lock -> TablerIcons.Lock
    AppIconType.Key -> TablerIcons.Key
    AppIconType.World -> TablerIcons.World
    AppIconType.QrCode -> TablerIcons.Qrcode
    AppIconType.Scan -> TablerIcons.Scan
    AppIconType.Wifi -> TablerIcons.Wifi
    AppIconType.Camera -> TablerIcons.Camera
}

/**
 * Uniform-stroke Tabler vector icon wrapper integrated with BreachShield's theme system.
 */
@Composable
fun AppIcon(
    icon: AppIconType,
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.onSurface,
    @Suppress("UNUSED_PARAMETER") strokeWidth: Dp = 1.8.dp,
    @Suppress("UNUSED_PARAMETER") filled: Boolean = false,
    contentDescription: String? = null
) {
    Icon(
        imageVector = icon.toTablerVector(),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}

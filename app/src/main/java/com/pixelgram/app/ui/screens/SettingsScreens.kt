package com.pixelgram.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.PixelAvatar
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.ActiveSessionItem
import com.pixelgram.app.ui.data.StorageStatsInfo
import com.pixelgram.app.ui.theme.PixelAccent
import com.pixelgram.app.ui.theme.PixelRadii
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SettingsSubRoute(val title: String) {
    ACCOUNT("Account"),
    CHAT_SETTINGS("Chat settings"),
    PRIVACY("Privacy and security"),
    NOTIFICATIONS("Notifications"),
    DATA_STORAGE("Data and storage"),
    CHAT_FOLDERS("Chat folders"),
    POWER_SAVING("Power saving"),
    LANGUAGE("Language")
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "${kb.roundToInt()} KB"
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format("%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format("%.2f GB", gb)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsHubScreen(
    meName: String,
    meInitials: String,
    meSubtitle: String,
    mePhotoPath: String?,
    archivedCount: Int,
    unreadCount: Int,
    selectedLanguage: String,
    onOpenArchived: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenSub: (SettingsSubRoute) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        // M3E surfaceContainer Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.bouncyPress(0.90f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Main Rounded Sheet Surface (28dp top corners)
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop),
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp, start = 14.dp, end = 14.dp)
            ) {
                // Profile hero card
                item(key = "profile_hero") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyPress(0.985f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onOpenSub(SettingsSubRoute.ACCOUNT) },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PixelAvatar(
                                name = meName,
                                initials = meInitials,
                                photoPath = mePhotoPath,
                                size = 60.dp,
                                fontSize = 22.sp,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = meSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                // Quick Actions (all 3 original pixelGram Quick Actions, wired live)
                item(key = "quick_actions") {
                    SettingsSectionHeader("Quick Actions")
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveSettingRow(
                            title = "Archived chats",
                            subtitle = if (archivedCount == 0) "No archived chats" else "$archivedCount archived conversations",
                            icon = Icons.Rounded.Archive,
                            shape = PixelRadii.groupedRowShape(0, 3),
                            trailing = {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = onOpenArchived
                        )
                        ExpressiveSettingRow(
                            title = "Hidden chats",
                            subtitle = "Biometric & privacy lock",
                            icon = Icons.Rounded.Lock,
                            shape = PixelRadii.groupedRowShape(1, 3),
                            trailing = {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = { onOpenSub(SettingsSubRoute.PRIVACY) }
                        )
                        ExpressiveSettingRow(
                            title = "Mark all as read",
                            subtitle = if (unreadCount == 0) "All caught up" else "Clear $unreadCount unread badges",
                            icon = Icons.Rounded.DoneAll,
                            shape = PixelRadii.groupedRowShape(2, 3),
                            onClick = onMarkAllRead
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // All 8 original pixelGram Settings categories
                item(key = "pixelgram_settings") {
                    SettingsSectionHeader("pixelGram Settings")
                    val items = listOf(
                        Triple(SettingsSubRoute.ACCOUNT, "Number, username, bio", Icons.Rounded.Person),
                        Triple(SettingsSubRoute.CHAT_SETTINGS, "Theme, accent, text size, dock", Icons.Rounded.Chat),
                        Triple(SettingsSubRoute.PRIVACY, "Last seen, devices, passkeys", Icons.Rounded.Security),
                        Triple(SettingsSubRoute.NOTIFICATIONS, "Sounds, calls, badges", Icons.Rounded.Notifications),
                        Triple(SettingsSubRoute.DATA_STORAGE, "Live cache & media downloads", Icons.Rounded.Storage),
                        Triple(SettingsSubRoute.CHAT_FOLDERS, "Sort chats into folders", Icons.Rounded.Folder),
                        Triple(SettingsSubRoute.POWER_SAVING, "Battery threshold, animations", Icons.Rounded.Bolt),
                        Triple(SettingsSubRoute.LANGUAGE, selectedLanguage, Icons.Rounded.Language)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items.forEachIndexed { idx, (route, subtitle, icon) ->
                            ExpressiveSettingRow(
                                title = route.title,
                                subtitle = subtitle,
                                icon = icon,
                                shape = PixelRadii.groupedRowShape(idx, items.size),
                                trailing = {
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = { onOpenSub(route) }
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // Sign out
                item(key = "logout_section") {
                    ExpressiveSettingRow(
                        title = "Log out",
                        subtitle = "Disconnect this TDLib session",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        shape = PixelRadii.groupedRowShape(0, 1),
                        titleColor = MaterialTheme.colorScheme.error,
                        iconTint = MaterialTheme.colorScheme.error,
                        onClick = onLogout
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSubScreen(
    sub: SettingsSubRoute,
    meName: String,
    meUsername: String,
    mePhone: String,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit,
    compactDockEnabled: Boolean,
    onToggleCompactDock: () -> Unit,
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    messageFontSizeSp: Float,
    onMessageFontSizeChange: (Float) -> Unit,
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
    folderNames: List<String>,
    onLoadSessions: suspend () -> List<ActiveSessionItem>,
    onTerminateSession: suspend (Long) -> Boolean,
    onLoadStorageStats: suspend () -> StorageStatsInfo?,
    onOptimizeStorage: suspend () -> Boolean,
    onLogout: () -> Unit,
    onToast: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    var sessions by remember { mutableStateOf<List<ActiveSessionItem>>(emptyList()) }
    var loadingSessions by remember { mutableStateOf(false) }

    var storageStats by remember { mutableStateOf<StorageStatsInfo?>(null) }
    var loadingStorage by remember { mutableStateOf(false) }
    var optimizingStorage by remember { mutableStateOf(false) }

    LaunchedEffect(sub) {
        when (sub) {
            SettingsSubRoute.PRIVACY -> {
                loadingSessions = true
                sessions = onLoadSessions()
                loadingSessions = false
            }
            SettingsSubRoute.DATA_STORAGE -> {
                loadingStorage = true
                storageStats = onLoadStorageStats()
                loadingStorage = false
            }
            else -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        // M3E Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.bouncyPress(0.90f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = sub.title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )
            if (sub == SettingsSubRoute.PRIVACY || sub == SettingsSubRoute.DATA_STORAGE) {
                IconButton(
                    onClick = {
                        scope.launch {
                            if (sub == SettingsSubRoute.PRIVACY) {
                                loadingSessions = true
                                sessions = onLoadSessions()
                                loadingSessions = false
                            } else {
                                loadingStorage = true
                                storageStats = onLoadStorageStats()
                                loadingStorage = false
                            }
                        }
                    },
                    modifier = Modifier.bouncyPress(0.90f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Rounded Sheet Surface
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop),
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp, start = 14.dp, end = 14.dp)
            ) {
                item(key = "sub_${sub.name}") {
                    when (sub) {
                        SettingsSubRoute.ACCOUNT -> {
                            SettingsSectionHeader("Profile Info")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = meName,
                                    subtitle = "Display name",
                                    shape = PixelRadii.groupedRowShape(0, 3)
                                )
                                ExpressiveSettingRow(
                                    title = if (meUsername.isNotBlank()) "@$meUsername" else "Not set",
                                    subtitle = "Username",
                                    shape = PixelRadii.groupedRowShape(1, 3)
                                )
                                ExpressiveSettingRow(
                                    title = if (mePhone.isNotBlank()) "+$mePhone" else "Hidden",
                                    subtitle = "Phone number",
                                    shape = PixelRadii.groupedRowShape(2, 3)
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            ExpressiveSettingRow(
                                title = "Log out",
                                subtitle = "Sign out of this TDLib session",
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                shape = PixelRadii.groupedRowShape(0, 1),
                                titleColor = MaterialTheme.colorScheme.error,
                                iconTint = MaterialTheme.colorScheme.error,
                                onClick = onLogout
                            )
                        }

                        SettingsSubRoute.CHAT_SETTINGS -> {
                            SettingsSectionHeader("Appearance & Dock")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Dark OLED Mode",
                                    subtitle = "True OLED pixelGram surface",
                                    shape = PixelRadii.groupedRowShape(0, 3),
                                    trailing = { Switch(checked = isDark, onCheckedChange = { onToggleDark() }) },
                                    onClick = onToggleDark
                                )
                                ExpressiveSettingRow(
                                    title = "Safari-Style Scroll Compact Dock",
                                    subtitle = "0.86× shrink while scrolling chats",
                                    shape = PixelRadii.groupedRowShape(1, 3),
                                    trailing = { Switch(checked = compactDockEnabled, onCheckedChange = { onToggleCompactDock() }) },
                                    onClick = onToggleCompactDock
                                )
                                ExpressiveSettingRow(
                                    title = "Reduced Motion",
                                    subtitle = "Minimize expressive spring animations",
                                    shape = PixelRadii.groupedRowShape(2, 3),
                                    trailing = { Switch(checked = reducedMotion, onCheckedChange = { onToggleReducedMotion() }) },
                                    onClick = onToggleReducedMotion
                                )
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Dynamic Accent")
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    PixelAccent.entries.forEach { opt ->
                                        val selected = opt == accent
                                        Column(
                                            modifier = Modifier
                                                .bouncyPress(0.92f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSelectAccent(opt) }
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(opt.swatch)
                                                    .then(
                                                        if (selected) {
                                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = opt.label.split(" ").last(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Message Text Size · ${messageFontSizeSp.roundToInt()}sp")
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Slider(
                                        value = messageFontSizeSp,
                                        onValueChange = onMessageFontSizeChange,
                                        valueRange = 12f..17f,
                                        steps = 4
                                    )
                                }
                            }
                        }

                        SettingsSubRoute.PRIVACY -> {
                            var confirmSensitive by remember { mutableStateOf(true) }
                            SettingsSectionHeader("Security")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Two-step verification",
                                    shape = PixelRadii.groupedRowShape(0, 3),
                                    trailing = { Text("Managed in Telegram", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                )
                                ExpressiveSettingRow(
                                    title = "Passcode lock",
                                    shape = PixelRadii.groupedRowShape(1, 3),
                                    trailing = { Text("Off", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                )
                                ExpressiveSettingRow(
                                    title = "Confirm sensitive actions",
                                    subtitle = "Ask before security changes",
                                    shape = PixelRadii.groupedRowShape(2, 3),
                                    trailing = { Switch(checked = confirmSensitive, onCheckedChange = { confirmSensitive = it }) },
                                    onClick = { confirmSensitive = !confirmSensitive }
                                )
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Active Devices (Live TDLib)")
                            if (loadingSessions) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                }
                            } else if (sessions.isEmpty()) {
                                ExpressiveSettingRow(
                                    title = "No active sessions returned",
                                    subtitle = "Tap refresh above to query TDLib",
                                    icon = Icons.Rounded.Devices,
                                    shape = PixelRadii.groupedRowShape(0, 1)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    sessions.forEachIndexed { idx, s ->
                                        ExpressiveSettingRow(
                                            title = buildString {
                                                append(s.deviceModel)
                                                if (s.isCurrent) append(" · This device")
                                            },
                                            subtitle = "${s.appName} · ${s.location.ifBlank { s.platform }}",
                                            icon = Icons.Rounded.Devices,
                                            shape = PixelRadii.groupedRowShape(idx, sessions.size),
                                            trailing = if (!s.isCurrent) {
                                                {
                                                    TextButton(
                                                        onClick = {
                                                            scope.launch {
                                                                val ok = onTerminateSession(s.id)
                                                                if (ok) {
                                                                    sessions = sessions.filterNot { it.id == s.id }
                                                                    onToast("Terminated ${s.deviceModel}")
                                                                } else {
                                                                    onToast("Could not terminate session")
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Text("End", color = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            } else null
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Privacy")
                            val pRows = listOf(
                                "Phone number" to "Nobody",
                                "Last seen & online" to "Everybody",
                                "Profile photos" to "Everybody",
                                "Calls" to "Everybody"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                pRows.forEachIndexed { idx, (k, v) ->
                                    ExpressiveSettingRow(
                                        title = k,
                                        shape = PixelRadii.groupedRowShape(idx, pRows.size),
                                        trailing = { Text(v, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    )
                                }
                            }
                        }

                        SettingsSubRoute.NOTIFICATIONS -> {
                            val map = remember {
                                mutableStateMapOf(
                                    "Private Chats" to true,
                                    "Groups" to true,
                                    "Channels" to true,
                                    "Show Badge Icon" to true,
                                    "Include Muted Chats" to false
                                )
                            }
                            val keys = map.keys.toList()
                            SettingsSectionHeader("Notifications")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                keys.forEachIndexed { idx, k ->
                                    val v = map[k] ?: false
                                    ExpressiveSettingRow(
                                        title = k,
                                        shape = PixelRadii.groupedRowShape(idx, keys.size),
                                        trailing = { Switch(checked = v, onCheckedChange = { map[k] = it }) },
                                        onClick = { map[k] = !v }
                                    )
                                }
                            }
                        }

                        SettingsSubRoute.DATA_STORAGE -> {
                            var wifi by remember { mutableStateOf(true) }
                            var mobile by remember { mutableStateOf(true) }
                            SettingsSectionHeader("Live TDLib Storage")
                            if (loadingStorage) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                }
                            } else {
                                val stats = storageStats
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    ExpressiveSettingRow(
                                        title = "Cached Media Files",
                                        subtitle = stats?.let { "${formatBytes(it.filesSize)} across ${it.fileCount} files" } ?: "Tap refresh to inspect",
                                        icon = Icons.Rounded.Storage,
                                        shape = PixelRadii.groupedRowShape(0, 3)
                                    )
                                    ExpressiveSettingRow(
                                        title = "TDLib Database",
                                        subtitle = stats?.let { formatBytes(it.databaseSize) } ?: "—",
                                        icon = Icons.Rounded.Storage,
                                        shape = PixelRadii.groupedRowShape(1, 3)
                                    )
                                    ExpressiveSettingRow(
                                        title = if (optimizingStorage) "Clearing local cache…" else "Clear local cache",
                                        subtitle = "Runs TDLib OptimizeStorage",
                                        icon = Icons.Rounded.DeleteSweep,
                                        shape = PixelRadii.groupedRowShape(2, 3),
                                        onClick = {
                                            if (!optimizingStorage) {
                                                scope.launch {
                                                    optimizingStorage = true
                                                    val ok = onOptimizeStorage()
                                                    storageStats = onLoadStorageStats()
                                                    optimizingStorage = false
                                                    onToast(if (ok) "TDLib cache optimized" else "Cache optimization failed")
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Auto-Download")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Mobile data",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = { Switch(checked = mobile, onCheckedChange = { mobile = it }) },
                                    onClick = { mobile = !mobile }
                                )
                                ExpressiveSettingRow(
                                    title = "Wi-Fi",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = { Switch(checked = wifi, onCheckedChange = { wifi = it }) },
                                    onClick = { wifi = !wifi }
                                )
                            }
                        }

                        SettingsSubRoute.CHAT_FOLDERS -> {
                            var allOn by remember { mutableStateOf(true) }
                            var mentionsOn by remember { mutableStateOf(false) }
                            SettingsSectionHeader("Synced Telegram Folders")
                            val displayFolders = if (folderNames.isEmpty()) listOf("All", "Unread") else folderNames
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                displayFolders.forEachIndexed { idx, fname ->
                                    ExpressiveSettingRow(
                                        title = fname,
                                        subtitle = if (fname == "All" || fname == "Unread") "Built-in filter" else "Cloud Telegram folder",
                                        icon = Icons.Rounded.Folder,
                                        shape = PixelRadii.groupedRowShape(idx, displayFolders.size)
                                    )
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Folder Options")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Show All Chats tab",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = { Switch(checked = allOn, onCheckedChange = { allOn = it }) },
                                    onClick = { allOn = !allOn }
                                )
                                ExpressiveSettingRow(
                                    title = "Unread mentions badge",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = { Switch(checked = mentionsOn, onCheckedChange = { mentionsOn = it }) },
                                    onClick = { mentionsOn = !mentionsOn }
                                )
                            }
                        }

                        SettingsSubRoute.POWER_SAVING -> {
                            var threshold by remember { mutableFloatStateOf(10f) }
                            var stickers by remember { mutableStateOf(true) }
                            var autoplay by remember { mutableStateOf(true) }
                            SettingsSectionHeader(
                                "Battery threshold · ${if (threshold.roundToInt() == 0) "Off" else "Below ${threshold.roundToInt()}%"}"
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Slider(
                                        value = threshold,
                                        onValueChange = { threshold = it },
                                        valueRange = 0f..50f,
                                        steps = 9
                                    )
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Options")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Animated Stickers",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = { Switch(checked = stickers, onCheckedChange = { stickers = it }) },
                                    onClick = { stickers = !stickers }
                                )
                                ExpressiveSettingRow(
                                    title = "Autoplay Videos",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = { Switch(checked = autoplay, onCheckedChange = { autoplay = it }) },
                                    onClick = { autoplay = !autoplay }
                                )
                            }
                        }

                        SettingsSubRoute.LANGUAGE -> {
                            val langs = listOf("System", "English", "Русский", "हिन्दी")
                            SettingsSectionHeader("App Language")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                langs.forEachIndexed { idx, lang ->
                                    ExpressiveSettingRow(
                                        title = lang,
                                        shape = PixelRadii.groupedRowShape(idx, langs.size),
                                        trailing = {
                                            RadioButton(
                                                selected = selectedLanguage == lang,
                                                onClick = { onSelectLanguage(lang) }
                                            )
                                        },
                                        onClick = { onSelectLanguage(lang) }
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

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 10.dp, bottom = 8.dp)
    )
}

@Composable
private fun ExpressiveSettingRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(16.dp),
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .bouncyPress(0.985f)
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier.clip(shape)
                }
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 15.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Medium,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

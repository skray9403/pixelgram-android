package com.pixelgram.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.PixelAvatar
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.SessionItem
import com.pixelgram.app.ui.data.StorageStatsItem
import com.pixelgram.app.ui.theme.PixelAccent
import com.pixelgram.app.ui.theme.PixelRadii
import kotlinx.coroutines.launch

enum class SettingsSubRoute(val title: String, val subtitle: String) {
    FOLDERS("Chat Folders", "Synced TDLib folders & filter chips"),
    PRIVACY("Privacy & Security", "MTProto 2.0, Secret Chats & passcode"),
    NOTIFICATIONS("Notifications", "Per-chat alerts & mute rules"),
    STORAGE("Data & Storage", "Local TDLib cache & media downloads"),
    DEVICES("Devices", "Active Telegram sessions"),
    ABOUT("About pixelGram", "Material 3 Expressive + TDLib")
}

@Composable
fun SettingsHubScreen(
    meName: String,
    meInitials: String,
    meSubtitle: String,
    mePhotoPath: String?,
    isDark: Boolean,
    accent: PixelAccent,
    reducedMotion: Boolean,
    messageFontSizeSp: Float,
    onToggleDark: () -> Unit,
    onSelectAccent: (PixelAccent) -> Unit,
    onToggleReducedMotion: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onOpenSub: (SettingsSubRoute) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.bouncyPress(0.90f)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to chats")
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                fontWeight = FontWeight.SemiBold
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(
                topStart = PixelRadii.SheetTop,
                topEnd = PixelRadii.SheetTop
            ),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PixelAvatar(
                            key = "me_settings",
                            initials = meInitials,
                            photoPath = mePhotoPath,
                            size = 56.dp,
                            ringBorder = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = meSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "pixelGram · Material 3 Expressive",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "APPEARANCE & MOTION",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 10.dp, bottom = 5.dp)
                    )

                    Surface(
                        shape = PixelRadii.groupedRowShape(0, 4),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Text("Color Palette", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            Text(accent.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PixelAccent.entries.forEach { preset ->
                                    val selected = preset == accent
                                    Surface(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .bouncyPress(0.88f),
                                        shape = CircleShape,
                                        color = preset.swatch,
                                        border = if (selected) {
                                            BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface)
                                        } else {
                                            null
                                        },
                                        onClick = { onSelectAccent(preset) }
                                    ) {
                                        if (selected) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = preset.label,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = PixelRadii.groupedRowShape(1, 4),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                Text("Elevated tonal surface sheet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = isDark, onCheckedChange = { onToggleDark() })
                        }
                    }

                    Surface(
                        shape = PixelRadii.groupedRowShape(2, 4),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Reduced Motion", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                Text("Switch to standard motion scheme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = reducedMotion, onCheckedChange = { onToggleReducedMotion() })
                        }
                    }

                    Surface(
                        shape = PixelRadii.groupedRowShape(3, 4),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Message text size", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                Text(
                                    text = "${messageFontSizeSp.toInt()}sp",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Slider(
                                value = messageFontSizeSp,
                                onValueChange = onFontSizeChange,
                                valueRange = 12f..18f,
                                steps = 5
                            )
                        }
                    }
                }

                val items = listOf(
                    Triple(Icons.Rounded.Folder, SettingsSubRoute.FOLDERS, "Synced folders"),
                    Triple(Icons.Rounded.Shield, SettingsSubRoute.PRIVACY, "MTProto 2.0 & Secret Chats"),
                    Triple(Icons.Rounded.Notifications, SettingsSubRoute.NOTIFICATIONS, "Sounds & mute rules"),
                    Triple(Icons.Rounded.Storage, SettingsSubRoute.STORAGE, "Live TDLib cache & cleanup"),
                    Triple(Icons.Rounded.Devices, SettingsSubRoute.DEVICES, "Manage active Telegram sessions"),
                    Triple(Icons.Rounded.Info, SettingsSubRoute.ABOUT, "Material 3 Expressive + TDLib")
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "TELEGRAM",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 10.dp, bottom = 5.dp)
                    )
                    items.forEachIndexed { idx, (icon, route, desc) ->
                        SettingsNavRow(
                            icon = icon,
                            title = route.title,
                            subtitle = desc,
                            shape = PixelRadii.groupedRowShape(idx, items.size),
                            onClick = { onOpenSub(route) }
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPress(0.98f),
                    shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    onClick = { showLogoutDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Log out of Telegram",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log out of pixelGram?") },
            text = { Text("Your local TDLib session will be closed and you'll return to the sign-in screen.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("Log out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyPress(0.98f),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsSubScreen(
    sub: SettingsSubRoute,
    folderNames: List<String>,
    onLoadSessions: suspend () -> List<SessionItem>,
    onTerminateSession: suspend (Long) -> Boolean,
    onLoadStorageStats: suspend () -> StorageStatsItem?,
    onOptimizeStorage: suspend () -> Boolean,
    onToast: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var sessions by remember { mutableStateOf<List<SessionItem>>(emptyList()) }
    var storage by remember { mutableStateOf<StorageStatsItem?>(null) }

    LaunchedEffect(sub) {
        when (sub) {
            SettingsSubRoute.DEVICES -> {
                loading = true
                sessions = onLoadSessions()
                loading = false
            }
            SettingsSubRoute.STORAGE -> {
                loading = true
                storage = onLoadStorageStats()
                loading = false
            }
            else -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.bouncyPress(0.90f)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = sub.title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                fontWeight = FontWeight.SemiBold
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(
                topStart = PixelRadii.SheetTop,
                topEnd = PixelRadii.SheetTop
            ),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (sub) {
                    SettingsSubRoute.DEVICES -> {
                        if (loading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else if (sessions.isEmpty()) {
                            Text("No active sessions reported by TDLib.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                sessions.forEachIndexed { idx, s ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = PixelRadii.groupedRowShape(idx, sessions.size),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = s.deviceModel + if (s.isCurrent) " (This device)" else "",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "${s.appName} · ${s.platform}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (s.location.isNotBlank()) {
                                                    Text(
                                                        text = s.location,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            if (!s.isCurrent) {
                                                TextButton(
                                                    onClick = {
                                                        scope.launch {
                                                            if (onTerminateSession(s.id)) {
                                                                sessions = sessions.filterNot { it.id == s.id }
                                                                onToast("Terminated ${s.deviceModel}")
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Text("Terminate", color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSubRoute.STORAGE -> {
                        if (loading) {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            val stats = storage
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("TDLib Local Storage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    val filesMb = (stats?.filesSizeBytes ?: 0L) / (1024f * 1024f)
                                    val dbMb = (stats?.databaseSizeBytes ?: 0L) / (1024f * 1024f)
                                    Text("Cached media files: ${"%.1f".format(filesMb)} MB (${stats?.fileCount ?: 0} files)", style = MaterialTheme.typography.bodyMedium)
                                    Text("TDLib database: ${"%.1f".format(dbMb)} MB", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(6.dp))
                                    FilledTonalButton(
                                        onClick = {
                                            scope.launch {
                                                loading = true
                                                onOptimizeStorage()
                                                storage = onLoadStorageStats()
                                                loading = false
                                                onToast("TDLib cache optimized")
                                            }
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier.bouncyPress(0.95f)
                                    ) {
                                        Text("Clear TDLib Cache")
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(sub.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(sub.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (sub == SettingsSubRoute.FOLDERS && folderNames.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Active chips: ${folderNames.joinToString(" · ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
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

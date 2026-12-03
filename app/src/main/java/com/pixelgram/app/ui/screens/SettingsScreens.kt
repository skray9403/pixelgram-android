package com.pixelgram.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.components.AvatarCircle
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.PixelAccent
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

fun groupShape(index: Int, total: Int): Shape = when {
    total <= 1 -> RoundedCornerShape(22.dp)
    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    index == total - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    else -> RoundedCornerShape(6.dp)
}

@Composable
fun PixelSectionLabel(title: String) {
    Text(
        text = title,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 10.dp, bottom = 7.dp, top = 4.dp)
    )
}

@Composable
fun PixelSettingRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(14.dp),
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    val extra = LocalPixelColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .clip(shape)
            .background(extra.cardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon?.let {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(extra.elevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                if (!subtitle.isNullOrEmpty()) {
                    Text(subtitle, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 1.dp))
                }
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun SettingsHubScreen(
    selectedLanguage: String,
    meName: String = "pixelGram User",
    meSubtitle: String = "Connected via TDLib",
    meInitials: String = "P",
    mePhotoPath: String? = null,
    onOpenSubPage: (SettingsSubRoute) -> Unit,
    onActionToast: (String) -> Unit
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        AmbientTopMeshGlow(modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = statusTop + 18.dp, bottom = navBottom + 96.dp, start = 14.dp, end = 14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarCircle(
                        photoPath = mePhotoPath,
                        initials = meInitials,
                        bgColor = Color(0xFF2F6F7E),
                        textColor = Color.White,
                        size = 76.dp,
                        fontSize = 28.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(meName, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(meSubtitle, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                PixelSectionLabel("Quick Actions")
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    PixelSettingRow("Archived chats", "3 archived conversations", Icons.Rounded.Archive, groupShape(0, 3)) { onActionToast("Archived chats") }
                    PixelSettingRow("Hidden chats", "Biometric lock enabled", Icons.Rounded.Lock, groupShape(1, 3)) { onOpenSubPage(SettingsSubRoute.PRIVACY) }
                    PixelSettingRow("Mark all as read", "Clear 14 unread badges", Icons.Rounded.DoneAll, groupShape(2, 3)) { onActionToast("Marked all read") }
                }

                Spacer(Modifier.height(20.dp))
                PixelSectionLabel("pixelGram Settings")
                val items = listOf(
                    Triple(SettingsSubRoute.ACCOUNT, "Number, username, bio", Icons.Rounded.Person),
                    Triple(SettingsSubRoute.CHAT_SETTINGS, "Theme, accent, text size, dock", Icons.Rounded.Chat),
                    Triple(SettingsSubRoute.PRIVACY, "Last seen, devices, passkeys", Icons.Rounded.Security),
                    Triple(SettingsSubRoute.NOTIFICATIONS, "Sounds, calls, badges", Icons.Rounded.Notifications),
                    Triple(SettingsSubRoute.DATA_STORAGE, "Media download settings", Icons.Rounded.Storage),
                    Triple(SettingsSubRoute.CHAT_FOLDERS, "Sort chats into folders", Icons.Rounded.Folder),
                    Triple(SettingsSubRoute.POWER_SAVING, "Battery threshold, animations", Icons.Rounded.Bolt),
                    Triple(SettingsSubRoute.LANGUAGE, selectedLanguage, Icons.Rounded.Language)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    items.forEachIndexed { idx, (r, sub, ic) ->
                        PixelSettingRow(r.title, sub, ic, groupShape(idx, items.size)) { onOpenSubPage(r) }
                    }
                }
            }
        }
        TopFeather(modifier = Modifier.align(Alignment.TopCenter), extraHeight = 20.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun SettingsSubScreen(
    route: SettingsSubRoute,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit,
    compactDockEnabled: Boolean,
    onToggleCompactDock: () -> Unit,
    messageFontSizeSp: Float,
    onMessageFontSizeChange: (Float) -> Unit,
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onActionToast: (String) -> Unit
) {
    val extra = LocalPixelColors.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        AmbientTopMeshGlow(modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = statusTop + 18.dp, bottom = navBottom + 96.dp, start = 14.dp, end = 14.dp)
        ) {
            item {
                when (route) {
                    SettingsSubRoute.ACCOUNT -> {
                        PixelSectionLabel("Profile Info")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            PixelSettingRow("Sumit", "First name", shape = groupShape(0, 3))
                            PixelSettingRow("@sumitdev", "Username", shape = groupShape(1, 3))
                            PixelSettingRow("+91 98100 00000", "Phone number", shape = groupShape(2, 3))
                        }
                    }
                    SettingsSubRoute.CHAT_SETTINGS -> {
                        PixelSectionLabel("Appearance & Dock")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            PixelSettingRow("Dark OLED Mode", "True OLED pixelGram surface", shape = groupShape(0, 2), trailing = { Switch(isDark, { onToggleDark() }) }, onClick = onToggleDark)
                            PixelSettingRow("Safari-Style Scroll Compact Dock", "0.84× shrink preserving full tab text", shape = groupShape(1, 2), trailing = { Switch(compactDockEnabled, { onToggleCompactDock() }) }, onClick = onToggleCompactDock)
                        }
                        Spacer(Modifier.height(14.dp))
                        PixelSectionLabel("Dynamic Accent")
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(extra.cardSurface).padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PixelAccent.entries.forEach { opt ->
                                Column(modifier = Modifier.clickable { onSelectAccent(opt) }, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(opt.swatch)
                                            .then(if (opt == accent) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    )
                                    Text(opt.label.split(" ").last(), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        PixelSectionLabel("Message Text Size · ${messageFontSizeSp.roundToInt()}sp")
                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(extra.cardSurface).padding(horizontal = 14.dp, vertical = 6.dp)) {
                            Slider(value = messageFontSizeSp, onValueChange = onMessageFontSizeChange, valueRange = 12f..17f, steps = 4)
                        }
                    }
                    SettingsSubRoute.PRIVACY -> {
                        var confirmSensitive by remember { mutableStateOf(true) }
                        PixelSectionLabel("Security")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            PixelSettingRow("Two-step verification", shape = groupShape(0, 4), trailing = { Text("Off", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) })
                            PixelSettingRow("Passcode lock", shape = groupShape(1, 4), trailing = { Text("Off", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) })
                            PixelSettingRow("Devices", shape = groupShape(2, 4), trailing = { Text("4", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) })
                            PixelSettingRow("Confirm sensitive actions", "Ask before security changes", shape = groupShape(3, 4), trailing = { Switch(confirmSensitive, { confirmSensitive = it }) }, onClick = { confirmSensitive = !confirmSensitive })
                        }
                        Spacer(Modifier.height(14.dp))
                        PixelSectionLabel("Privacy")
                        val pRows = listOf("Phone number" to "Nobody", "Last seen & online" to "Everybody", "Profile photos" to "Everybody", "Calls" to "Everybody")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            pRows.forEachIndexed { idx, (k, v) ->
                                PixelSettingRow(k, shape = groupShape(idx, pRows.size), trailing = { Text(v, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) })
                            }
                        }
                    }
                    SettingsSubRoute.NOTIFICATIONS -> {
                        val map = remember { mutableStateMapOf("Private Chats" to true, "Groups" to true, "Channels" to true, "Show Badge Icon" to true, "Include Muted Chats" to false) }
                        val keys = map.keys.toList()
                        PixelSectionLabel("Notifications")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            keys.forEachIndexed { idx, k ->
                                val v = map[k] ?: false
                                PixelSettingRow(k, shape = groupShape(idx, keys.size), trailing = { Switch(v, { map[k] = it }) }, onClick = { map[k] = !v })
                            }
                        }
                    }
                    SettingsSubRoute.DATA_STORAGE -> {
                        var wifi by remember { mutableStateOf(true) }
                        var mobile by remember { mutableStateOf(true) }
                        PixelSectionLabel("Storage & Auto-Download")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            PixelSettingRow("Clear local cache", "142 MB cached", shape = groupShape(0, 3)) { onActionToast("Cache cleared") }
                            PixelSettingRow("Mobile data", shape = groupShape(1, 3), trailing = { Switch(mobile, { mobile = it }) }, onClick = { mobile = !mobile })
                            PixelSettingRow("Wi-Fi", shape = groupShape(2, 3), trailing = { Switch(wifi, { wifi = it }) }, onClick = { wifi = !wifi })
                        }
                    }
                    SettingsSubRoute.CHAT_FOLDERS -> {
                        var allOn by remember { mutableStateOf(true) }
                        var mentionsOn by remember { mutableStateOf(false) }
                        PixelSectionLabel("My folders")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            PixelSettingRow("All", "All your chats", shape = groupShape(0, 3), trailing = { Switch(allOn, { allOn = it }) }, onClick = { allOn = !allOn })
                            PixelSettingRow("Personal", "Cloud folder", shape = groupShape(1, 3))
                            PixelSettingRow("Mentions", "Unread mentions", shape = groupShape(2, 3), trailing = { Switch(mentionsOn, { mentionsOn = it }) }, onClick = { mentionsOn = !mentionsOn })
                        }
                    }
                    SettingsSubRoute.POWER_SAVING -> {
                        var threshold by remember { mutableFloatStateOf(10f) }
                        var stickers by remember { mutableStateOf(true) }
                        var autoplay by remember { mutableStateOf(true) }
                        PixelSectionLabel("Battery threshold · ${if (threshold.roundToInt() == 0) "Off" else "Below ${threshold.roundToInt()}%"}")
                        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(extra.cardSurface).padding(horizontal = 14.dp, vertical = 6.dp)) {
                            Slider(value = threshold, onValueChange = { threshold = it }, valueRange = 0f..50f, steps = 9)
                        }
                        Spacer(Modifier.height(14.dp))
                        PixelSectionLabel("Options")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            PixelSettingRow("Animated Stickers", shape = groupShape(0, 2), trailing = { Switch(stickers, { stickers = it }) }, onClick = { stickers = !stickers })
                            PixelSettingRow("Autoplay Videos", shape = groupShape(1, 2), trailing = { Switch(autoplay, { autoplay = it }) }, onClick = { autoplay = !autoplay })
                        }
                    }
                    SettingsSubRoute.LANGUAGE -> {
                        val langs = listOf("System", "English", "Русский", "हिन्दी")
                        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            langs.forEachIndexed { idx, l ->
                                PixelSettingRow(l, shape = groupShape(idx, langs.size), trailing = { RadioButton(selectedLanguage == l, { onSelectLanguage(l) }) }, onClick = { onSelectLanguage(l) })
                            }
                        }
                    }
                }
            }
        }
        TopFeather(modifier = Modifier.align(Alignment.TopCenter), extraHeight = 20.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

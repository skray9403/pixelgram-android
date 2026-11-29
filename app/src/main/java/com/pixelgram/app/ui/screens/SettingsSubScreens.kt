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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.PixelAccent
import kotlin.math.roundToInt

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
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 60.dp, bottom = 122.dp, start = 14.dp, end = 14.dp)
        ) {
            item {
                when (route) {
                    SettingsSubRoute.ACCOUNT -> AccountSubContent(onActionToast)
                    SettingsSubRoute.CHAT_SETTINGS -> ChatSettingsSubContent(
                        isDark = isDark,
                        onToggleDark = onToggleDark,
                        accent = accent,
                        onSelectAccent = onSelectAccent,
                        compactDockEnabled = compactDockEnabled,
                        onToggleCompactDock = onToggleCompactDock,
                        messageFontSizeSp = messageFontSizeSp,
                        onMessageFontSizeChange = onMessageFontSizeChange
                    )
                    SettingsSubRoute.PRIVACY -> PrivacySubContent(onActionToast)
                    SettingsSubRoute.NOTIFICATIONS -> NotificationsSubContent(onActionToast)
                    SettingsSubRoute.DATA_STORAGE -> DataStorageSubContent(onActionToast)
                    SettingsSubRoute.CHAT_FOLDERS -> FoldersSubContent(onActionToast)
                    SettingsSubRoute.POWER_SAVING -> PowerSavingSubContent()
                    SettingsSubRoute.LANGUAGE -> LanguageSubContent(selectedLanguage, onSelectLanguage)
                }
            }
        }
        TopFeather(modifier = Modifier.align(Alignment.TopCenter), height = 54.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun AccountSubContent(onActionToast: (String) -> Unit) {
    SettingsSectionHeader("Your name")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow(title = "Sumit", subtitle = "First name", shape = groupShape(0, 3))
        SettingsSpaciousRow(title = "Last name", subtitle = "Optional", shape = groupShape(1, 3))
        SettingsSpaciousRow(
            title = "Bio",
            subtitle = "Everyone can see your bio",
            shape = groupShape(2, 3),
            trailing = { Text("70", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        )
    }
    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Your info")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow(title = "+91 98100 00000", subtitle = "Phone number", shape = groupShape(0, 3))
        SettingsSpaciousRow(title = "@sumitdev", subtitle = "Username", shape = groupShape(1, 3))
        SettingsSpaciousRow(title = "Add birthday", subtitle = "Visible per Privacy settings", shape = groupShape(2, 3))
    }
    Spacer(Modifier.height(16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow(
            title = "Personal channel",
            shape = groupShape(0, 2),
            trailing = { Text("Add", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
            onClick = { onActionToast("Add personal channel") }
        )
        SettingsSpaciousRow(
            title = "Add account",
            icon = Icons.Rounded.PersonAdd,
            shape = groupShape(1, 2),
            onClick = { onActionToast("Add account flow") }
        )
    }
}

@Composable
private fun ChatSettingsSubContent(
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit,
    compactDockEnabled: Boolean,
    onToggleCompactDock: () -> Unit,
    messageFontSizeSp: Float,
    onMessageFontSizeChange: (Float) -> Unit
) {
    val extra = LocalPixelColors.current
    SettingsSectionHeader("Appearance & Dock")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow(
            title = "Dark OLED Mode",
            subtitle = "True OLED pixelGram dark surface",
            shape = groupShape(0, 2),
            trailing = { Switch(checked = isDark, onCheckedChange = { onToggleDark() }) },
            onClick = onToggleDark
        )
        SettingsSpaciousRow(
            title = "Safari-Style Scroll Compact Dock",
            subtitle = "Keep full tab text while shrinking on scroll",
            shape = groupShape(1, 2),
            trailing = { Switch(checked = compactDockEnabled, onCheckedChange = { onToggleCompactDock() }) },
            onClick = onToggleCompactDock
        )
    }
    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Dynamic Accent")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(extra.cardSurface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PixelAccent.entries.forEach { opt ->
            val selected = opt == accent
            Column(
                modifier = Modifier.clickable { onSelectAccent(opt) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(opt.swatch)
                        .then(
                            if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            else Modifier
                        )
                )
                Text(opt.label.split(" ").last(), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Message Text Size · ${messageFontSizeSp.roundToInt()}sp")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(extra.cardSurface)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Slider(
            value = messageFontSizeSp,
            onValueChange = onMessageFontSizeChange,
            valueRange = 12f..18f,
            steps = 5
        )
    }
}

@Composable
private fun PrivacySubContent(onActionToast: (String) -> Unit) {
    var confirmSensitive by remember { mutableStateOf(true) }
    var archiveUnknown by remember { mutableStateOf(false) }

    SettingsSectionHeader("Security")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow("Two-step verification", icon = Icons.Rounded.Shield, shape = groupShape(0, 6), trailing = { Text("Off", color = MaterialTheme.colorScheme.onSurfaceVariant) })
        SettingsSpaciousRow("Auto-delete messages", icon = Icons.Rounded.Timer, shape = groupShape(1, 6), trailing = { Text("Off", color = MaterialTheme.colorScheme.onSurfaceVariant) })
        SettingsSpaciousRow("Passcode lock", icon = Icons.Rounded.Lock, shape = groupShape(2, 6), trailing = { Text("Off", color = MaterialTheme.colorScheme.onSurfaceVariant) })
        SettingsSpaciousRow("Blocked users", icon = Icons.Rounded.Block, shape = groupShape(3, 6), trailing = { Text("0", color = MaterialTheme.colorScheme.onSurfaceVariant) })
        SettingsSpaciousRow("Devices", icon = Icons.Rounded.Devices, shape = groupShape(4, 6), trailing = { Text("4", color = MaterialTheme.colorScheme.onSurfaceVariant) })
        SettingsSpaciousRow(
            title = "Confirm sensitive actions",
            subtitle = "Ask before changing account security",
            shape = groupShape(5, 6),
            trailing = { Switch(checked = confirmSensitive, onCheckedChange = { confirmSensitive = it }) },
            onClick = { confirmSensitive = !confirmSensitive }
        )
    }
    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Privacy")
    val rows = listOf(
        "Phone number" to "Nobody",
        "Last seen & online" to "Everybody",
        "Profile photos" to "Everybody",
        "Forwarded messages" to "Everybody",
        "Calls" to "Everybody",
        "Voice messages" to "Everybody",
        "Birthday" to "My contacts",
        "Invites" to "Everybody"
    )
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        rows.forEachIndexed { idx, (label, value) ->
            SettingsSpaciousRow(
                title = label,
                shape = groupShape(idx, rows.size),
                trailing = { Text(value, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                onClick = { onActionToast("$label: $value") }
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Unknown users")
    SettingsSpaciousRow(
        title = "Archive and mute",
        subtitle = "Automatically archive new chats from non-contacts",
        shape = RoundedCornerShape(22.dp),
        trailing = { Switch(checked = archiveUnknown, onCheckedChange = { archiveUnknown = it }) },
        onClick = { archiveUnknown = !archiveUnknown }
    )
}

@Composable
private fun NotificationsSubContent(onActionToast: (String) -> Unit) {
    val toggles = remember {
        mutableStateMapOf(
            "Private Chats" to true,
            "Groups" to true,
            "Channels" to true,
            "Show Badge Icon" to true,
            "Include Muted Chats" to false,
            "Count Unread Messages" to true,
            "Sounds" to true,
            "Vibrate" to true,
            "Preview" to true,
            "Contact joined" to true,
            "Pinned messages" to true,
            "Keep-Alive Service" to false,
            "Smooth Transitions" to true
        )
    }

    @Composable
    fun ToggleGroup(header: String, keys: List<String>) {
        SettingsSectionHeader(header)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            keys.forEachIndexed { idx, k ->
                val v = toggles[k] ?: false
                SettingsSpaciousRow(
                    title = k,
                    shape = groupShape(idx, keys.size),
                    trailing = { Switch(checked = v, onCheckedChange = { toggles[k] = it }) },
                    onClick = { toggles[k] = !v }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    ToggleGroup("Notifications for chats", listOf("Private Chats", "Groups", "Channels"))
    ToggleGroup("Badge Counter", listOf("Show Badge Icon", "Include Muted Chats", "Count Unread Messages"))
    ToggleGroup("In-App Notifications", listOf("Sounds", "Vibrate", "Preview"))
    ToggleGroup("Events and background", listOf("Contact joined", "Pinned messages", "Keep-Alive Service", "Smooth Transitions"))

    SettingsSpaciousRow(
        title = "Reset All Notifications",
        subtitle = "Reset Telegram notification settings for all scopes",
        shape = RoundedCornerShape(22.dp),
        onClick = { onActionToast("All notification settings reset") }
    )
}

@Composable
private fun DataStorageSubContent(onActionToast: (String) -> Unit) {
    var mobile by remember { mutableStateOf(true) }
    var wifi by remember { mutableStateOf(true) }
    var roaming by remember { mutableStateOf(false) }

    SettingsSectionHeader("Storage usage")
    SettingsSpaciousRow(
        title = "Clear local cache",
        subtitle = "142 MB cached media",
        shape = RoundedCornerShape(22.dp),
        trailing = { Text("Clear", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) },
        onClick = { onActionToast("Cleared 142 MB cache") }
    )
    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Automatic media download")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow("When using mobile data", shape = groupShape(0, 3), trailing = { Switch(mobile, { mobile = it }) }, onClick = { mobile = !mobile })
        SettingsSpaciousRow("When connected to Wi-Fi", shape = groupShape(1, 3), trailing = { Switch(wifi, { wifi = it }) }, onClick = { wifi = !wifi })
        SettingsSpaciousRow("When roaming", shape = groupShape(2, 3), trailing = { Switch(roaming, { roaming = it }) }, onClick = { roaming = !roaming })
    }
}

@Composable
private fun FoldersSubContent(onActionToast: (String) -> Unit) {
    var allOn by remember { mutableStateOf(true) }
    var mentionsOn by remember { mutableStateOf(false) }

    SettingsSectionHeader("My folders")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSpaciousRow(
            title = "All",
            subtitle = "All your chats",
            icon = Icons.Rounded.Folder,
            shape = groupShape(0, 4),
            trailing = { Switch(allOn, { allOn = it }) },
            onClick = { allOn = !allOn }
        )
        SettingsSpaciousRow(
            title = "Unread",
            subtitle = "Cloud folder",
            icon = Icons.Rounded.Folder,
            shape = groupShape(1, 4),
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Rounded.DragIndicator, contentDescription = "Reorder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
        SettingsSpaciousRow(
            title = "Personal",
            subtitle = "Cloud folder",
            icon = Icons.Rounded.Folder,
            shape = groupShape(2, 4),
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Rounded.DragIndicator, contentDescription = "Reorder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
        SettingsSpaciousRow(
            title = "Mentions",
            subtitle = "Mentions and unread private messages",
            icon = Icons.Rounded.Folder,
            shape = groupShape(3, 4),
            trailing = { Switch(mentionsOn, { mentionsOn = it }) },
            onClick = { mentionsOn = !mentionsOn }
        )
    }
    Spacer(Modifier.height(14.dp))
    Button(
        onClick = { onActionToast("Create folder dialog") },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = LocalPixelColors.current.elevatedSurface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text("Create folder", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PowerSavingSubContent() {
    var threshold by remember { mutableFloatStateOf(10f) }
    val options = remember {
        mutableStateMapOf(
            "Animated Stickers" to true,
            "Animated Emoji" to true,
            "Effects in Chats" to true,
            "Autoplay Videos" to true,
            "Autoplay GIFs" to true,
            "Particles" to true,
            "Smooth Transitions" to true
        )
    }

    SettingsSectionHeader("Power saving threshold")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(LocalPixelColors.current.cardSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Battery threshold", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(
                text = if (threshold.roundToInt() == 0) "Off" else "Below ${threshold.roundToInt()}%",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = threshold,
            onValueChange = { threshold = it },
            valueRange = 0f..50f,
            steps = 9
        )
        Text(
            text = "This is an app-level preference. Android does not allow third-party apps to change the system Battery Saver threshold.",
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(16.dp))
    SettingsSectionHeader("Power saving options")
    val keys = options.keys.toList()
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        keys.forEachIndexed { idx, k ->
            val v = options[k] ?: true
            SettingsSpaciousRow(
                title = k,
                shape = groupShape(idx, keys.size),
                trailing = { Switch(v, { options[k] = it }) },
                onClick = { options[k] = !v }
            )
        }
    }
}

@Composable
private fun LanguageSubContent(
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit
) {
    val langs = listOf("System", "English", "Русский", "हिन्दी")
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        langs.forEachIndexed { idx, lang ->
            SettingsSpaciousRow(
                title = lang,
                icon = Icons.Rounded.Language,
                shape = groupShape(idx, langs.size),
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

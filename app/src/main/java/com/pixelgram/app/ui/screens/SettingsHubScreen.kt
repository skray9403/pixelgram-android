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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.theme.LocalPixelColors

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

/**
 * Merged Profile & Settings Hub opened from the top-right profile avatar,
 * using spacious Google Messages-style Settings density (64.dp rows, 16.sp titles).
 */
@Composable
fun SettingsHubScreen(
    selectedLanguage: String,
    onOpenSubPage: (SettingsSubRoute) -> Unit,
    onActionToast: (String) -> Unit
) {
    val extra = LocalPixelColors.current

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 68.dp, bottom = 122.dp, start = 14.dp, end = 14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(86.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF2F6F7E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("S", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(extra.elevatedSurface)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .clickable { onActionToast("Photo picker opened") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Change photo", modifier = Modifier.size(15.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Sumit", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                    Text("@sumitdev", fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "+•• ••••• •••••",
                        fontSize = 12.5.sp,
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                SettingsSectionHeader("Quick Actions")
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    SettingsSpaciousRow(
                        title = "Archived chats",
                        subtitle = "3 archived conversations",
                        icon = Icons.Rounded.Archive,
                        shape = groupShape(0, 3),
                        onClick = { onActionToast("Opened Archived chats") }
                    )
                    SettingsSpaciousRow(
                        title = "Hidden chats",
                        subtitle = "Biometric lock enabled",
                        icon = Icons.Rounded.Lock,
                        shape = groupShape(1, 3),
                        onClick = { onOpenSubPage(SettingsSubRoute.PRIVACY) }
                    )
                    SettingsSpaciousRow(
                        title = "Mark all as read",
                        subtitle = "Clear 14 unread badges",
                        icon = Icons.Rounded.DoneAll,
                        shape = groupShape(2, 3),
                        onClick = { onActionToast("All chats marked as read") }
                    )
                }

                Spacer(Modifier.height(16.dp))
                SettingsSectionHeader("pixelGram Settings")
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
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    items.forEachIndexed { idx, (route, sub, icon) ->
                        SettingsSpaciousRow(
                            title = route.title,
                            subtitle = sub,
                            icon = icon,
                            shape = groupShape(idx, items.size),
                            onClick = { onOpenSubPage(route) }
                        )
                    }
                }
            }
        }

        TopFeather(modifier = Modifier.align(Alignment.TopCenter), height = 56.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = { onActionToast("Showing @sumitdev QR code") }) {
                Icon(Icons.Rounded.QrCode2, contentDescription = "My QR Code")
            }
        }
    }
}

fun groupShape(index: Int, total: Int): Shape = when {
    total <= 1 -> RoundedCornerShape(22.dp)
    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
    index == total - 1 -> RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    else -> RoundedCornerShape(8.dp)
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 10.dp, bottom = 10.dp, top = 4.dp)
    )
}

@Composable
fun SettingsSpaciousRow(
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
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(extra.cardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            icon?.let {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(extra.elevatedSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

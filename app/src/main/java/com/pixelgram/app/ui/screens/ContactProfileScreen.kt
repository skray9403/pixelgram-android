package com.pixelgram.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.theme.LocalPixelColors

@Composable
fun ContactProfileScreen(
    chat: ChatItem,
    onMessageClick: () -> Unit,
    onActionToast: (String) -> Unit
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var muted by remember { mutableStateOf(chat.isMuted) }
    val handle = "@" + chat.name.lowercase().replace(" ", "")

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = statusTop + 20.dp, bottom = navBottom + 96.dp, start = 14.dp, end = 14.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(76.dp).clip(CircleShape).background(chat.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.initials, color = chat.avatarTextColor, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(chat.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (chat.isOnline) "online" else "last seen recently", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(Modifier.height(18.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfilePillBtn("Message", Icons.Rounded.Chat, false, Modifier.weight(1f), onMessageClick)
                    ProfilePillBtn("Call", Icons.Rounded.Call, false, Modifier.weight(1f)) { onActionToast("Calling ${chat.name}...") }
                    ProfilePillBtn("Video", Icons.Rounded.Videocam, false, Modifier.weight(1f)) { onActionToast("Video calling ${chat.name}...") }
                    ProfilePillBtn(if (muted) "Unmute" else "Mute", if (muted) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications, muted, Modifier.weight(1f)) {
                        muted = !muted
                        onActionToast(if (muted) "Muted" else "Unmuted")
                    }
                }

                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    PixelSettingRow(
                        title = handle,
                        subtitle = "Username",
                        shape = groupShape(0, 2),
                        trailing = { Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        onClick = { onActionToast("Copied $handle") }
                    )
                    PixelSettingRow(
                        title = "9035612262",
                        subtitle = "ID",
                        shape = groupShape(1, 2),
                        trailing = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        onClick = { onActionToast("Copied User ID") }
                    )
                }
            }
        }
        TopFeather(modifier = Modifier.align(Alignment.TopCenter), extraHeight = 20.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ProfilePillBtn(label: String, icon: ImageVector, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val extra = LocalPixelColors.current
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = CircleShape,
            color = if (active) MaterialTheme.colorScheme.primaryContainer else extra.cardSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp), tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
            }
        }
        Text(label, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

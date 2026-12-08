package com.pixelgram.app.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.backend.SharedMediaTab
import com.pixelgram.app.backend.TdBridgeExtras
import com.pixelgram.app.td.ChatKind
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.ui.components.PixelAvatar
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.theme.PixelRadii

@Composable
fun ContactProfileScreen(
    chat: ChatItem,
    onBack: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleMute: () -> Unit,
    onTogglePin: () -> Unit,
    onArchive: () -> Unit,
    onClearHistory: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier,
    td: TdClient? = null,
    files: Map<Int, String> = emptyMap(),
    isHiddenChat: Boolean = false,
    onToggleHideChat: (() -> Unit)? = null,
    onStartSecretChat: (() -> Unit)? = null
) {
    var profilePhotoIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedMediaTab by remember { mutableIntStateOf(0) }
    var sharedItems by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var loadingShared by remember { mutableStateOf(false) }

    LaunchedEffect(chat.userIdLong, td) {
        if (td != null && chat.userIdLong != 0L) {
            profilePhotoIds = TdBridgeExtras.loadUserProfilePhotos(td, chat.userIdLong)
        }
    }

    LaunchedEffect(chat.chatIdLong, selectedMediaTab, td) {
        if (td != null && chat.chatIdLong != 0L) {
            loadingShared = true
            sharedItems = TdBridgeExtras.searchSharedMedia(
                td,
                chat.chatIdLong,
                SharedMediaTab.entries[selectedMediaTab],
                files
            )
            loadingShared = false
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
                text = "Chat Info",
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
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Hero Avatar & Identity
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PixelAvatar(
                        key = chat.id,
                        initials = chat.initials,
                        photoPath = chat.photoPath,
                        size = 84.dp,
                        kind = chat.kind,
                        isOnline = chat.isOnline
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = chat.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (chat.isVerified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = when {
                            chat.isOnline -> "online"
                            chat.kind == ChatKind.Channel -> "Telegram Channel"
                            chat.kind == ChatKind.Group -> "Telegram Group"
                            chat.kind == ChatKind.Secret -> "End-to-End Encrypted Secret Chat"
                            chat.kind == ChatKind.Saved -> "Personal Cloud Storage"
                            else -> "Telegram Chat"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Profile Photos Strip
                if (profilePhotoIds.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(profilePhotoIds, key = { it }) { fid ->
                            val path = files[fid]
                            val bmp = remember(path) {
                                path?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
                            }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Profile photo",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                // 4-Column Pill Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionPill(
                        icon = Icons.Rounded.Call,
                        label = "Call",
                        onClick = { onToast("VoIP calls require native tgcalls") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionPill(
                        icon = Icons.Rounded.Search,
                        label = "Search",
                        onClick = onSearchClick,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionPill(
                        icon = if (chat.isMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                        label = if (chat.isMuted) "Muted" else "Mute",
                        active = chat.isMuted,
                        onClick = onToggleMute,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionPill(
                        icon = Icons.Rounded.PushPin,
                        label = if (chat.isPinned) "Pinned" else "Pin",
                        active = chat.isPinned,
                        onClick = onTogglePin,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Segmented 20dp/4dp Chat Actions
                val showSecret = chat.kind == ChatKind.Private && chat.userIdLong != 0L && onStartSecretChat != null
                val showHide = onToggleHideChat != null
                val totalRows = 2 + (if (showSecret) 1 else 0) + (if (showHide) 1 else 0)
                var rowIdx = 0

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (showSecret) {
                        val idx = rowIdx++
                        Surface(
                            modifier = Modifier.fillMaxWidth().bouncyPress(0.98f),
                            shape = PixelRadii.groupedRowShape(idx, totalRows),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = { onStartSecretChat?.invoke() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Start Secret Chat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                    Text("Device-only end-to-end encryption", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if (showHide) {
                        val idx = rowIdx++
                        Surface(
                            modifier = Modifier.fillMaxWidth().bouncyPress(0.98f),
                            shape = PixelRadii.groupedRowShape(idx, totalRows),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = { onToggleHideChat?.invoke() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isHiddenChat) "Unhide conversation" else "Hide conversation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                    Text("Move to PIN-protected Hidden Chats vault", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    val archIdx = rowIdx++
                    Surface(
                        modifier = Modifier.fillMaxWidth().bouncyPress(0.98f),
                        shape = PixelRadii.groupedRowShape(archIdx, totalRows),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        onClick = onArchive
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(Icons.Rounded.Archive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Archive conversation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                Text("Move out of your main chat sheet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    val clearIdx = rowIdx
                    Surface(
                        modifier = Modifier.fillMaxWidth().bouncyPress(0.98f),
                        shape = PixelRadii.groupedRowShape(clearIdx, totalRows),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        onClick = onClearHistory
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Clear chat history", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.error)
                                Text("Remove messages from this chat via TDLib", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Shared Media Tabs (Media | Files | Links | Voice)
                if (td != null && chat.chatIdLong != 0L) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                            TabRow(selectedTabIndex = selectedMediaTab, containerColor = Color.Transparent) {
                                SharedMediaTab.entries.forEachIndexed { idx, tab ->
                                    Tab(
                                        selected = selectedMediaTab == idx,
                                        onClick = { selectedMediaTab = idx },
                                        text = { Text(tab.label, maxLines = 1) }
                                    )
                                }
                            }
                            if (loadingShared) {
                                Box(Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            } else if (sharedItems.isEmpty()) {
                                Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        "No shared ${SharedMediaTab.entries[selectedMediaTab].label.lowercase()} yet",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    sharedItems.take(8).forEach { item ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    item.fileName?.ifBlank { item.text } ?: item.text,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    item.time,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // MTProto / Secret Chat Encryption Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (chat.kind == ChatKind.Secret) "End-to-End Encrypted" else "MTProto 2.0 Cloud Encryption",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (chat.kind == ChatKind.Secret) {
                                    "Device-specific encryption keys with zero cloud storage."
                                } else {
                                    "Encrypted in transit and at rest via TDLib across distributed Telegram servers."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.bouncyPress(0.93f),
        shape = RoundedCornerShape(PixelRadii.GroupedOuter),
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

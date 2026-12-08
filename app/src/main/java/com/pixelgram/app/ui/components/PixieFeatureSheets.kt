package com.pixelgram.app.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gif
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pixelgram.app.backend.AnimationItem
import com.pixelgram.app.backend.ForumTopicItem
import com.pixelgram.app.backend.GroupMemberItem
import com.pixelgram.app.backend.StickerItem
import com.pixelgram.app.backend.StickerSetItem
import com.pixelgram.app.backend.TdBridgeExtras
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickerGifSheet(
    td: TdClient,
    files: Map<Int, String>,
    onSendSticker: (StickerItem) -> Unit,
    onSendAnimation: (AnimationItem) -> Unit,
    onInsertEmoji: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(0) }
    var stickerSets by remember { mutableStateOf<List<StickerSetItem>>(emptyList()) }
    var activeSetId by remember { mutableStateOf<Long?>(null) }
    var stickers by remember { mutableStateOf<List<StickerItem>>(emptyList()) }
    var animations by remember { mutableStateOf<List<AnimationItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        stickerSets = TdBridgeExtras.loadInstalledStickerSets(td)
        animations = TdBridgeExtras.loadSavedAnimations(td)
        activeSetId = stickerSets.firstOrNull()?.id
        loading = false
    }

    LaunchedEffect(activeSetId) {
        val sid = activeSetId ?: return@LaunchedEffect
        stickers = TdBridgeExtras.loadStickerSet(td, sid)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp, max = 480.dp)
                .padding(bottom = 16.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Stickers") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("GIFs") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Emoji") })
            }

            when (selectedTab) {
                0 -> {
                    if (loading) {
                        Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (stickerSets.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("No installed sticker packs", color = cs.onSurfaceVariant)
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(stickerSets, key = { it.id }) { set ->
                                FilterChip(
                                    selected = set.id == activeSetId,
                                    onClick = { activeSetId = set.id },
                                    label = { Text(set.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                )
                            }
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(stickers, key = { it.fileId }) { st ->
                                val path = files[st.fileId]
                                val bmp = remember(path) {
                                    path?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
                                }
                                Surface(
                                    onClick = {
                                        onSendSticker(st)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = cs.surfaceContainerHigh,
                                    modifier = Modifier.aspectRatio(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = st.emoji,
                                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                                contentScale = ContentScale.Fit
                                            )
                                        } else {
                                            Text(st.emoji.ifBlank { "✨" }, fontSize = 28.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (animations.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                            Text("No saved GIFs yet", color = cs.onSurfaceVariant)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(animations, key = { it.fileId }) { anim ->
                                Surface(
                                    onClick = {
                                        onSendAnimation(anim)
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = cs.surfaceContainerHigh,
                                    modifier = Modifier.height(88.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(8.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Rounded.Gif, null, tint = cs.primary, modifier = Modifier.size(30.dp))
                                        Text(
                                            anim.fileName.ifBlank { "${anim.duration}s GIF" },
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    val quickEmojis = listOf(
                        "😀", "😂", "🥹", "😍", "🤩", "😎", "🥳", "🤔",
                        "👍", "👎", "🔥", "❤️", "💯", "✨", "🎉", "🙏",
                        "🤝", "⚡", "🚀", "💡", "📌", "✅", "❌", "👀",
                        "😭", "😤", "🤯", "🫡", "🫶", "💀", "🤡", "😴"
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(8),
                        contentPadding = PaddingValues(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(quickEmojis) { em ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onInsertEmoji(em) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(em, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForwardChatSheet(
    chats: List<ChatItem>,
    onSelectChat: (ChatItem) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val filtered = remember(chats, query) {
        if (query.isBlank()) chats
        else chats.filter { it.name.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
            Text("Forward to…", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search chats") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filtered, key = { it.id }) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectChat(chat)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelAvatar(
                            key = chat.id,
                            initials = chat.initials,
                            photoPath = chat.photoPath,
                            size = 42.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(chat.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(chat.preview, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMessageSheet(
    scheduledMessages: List<ChatMessage>,
    onScheduleAtEpoch: (Int) -> Unit,
    onDeleteScheduled: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var customMinutes by remember { mutableStateOf("120") }
    val nowSec = (System.currentTimeMillis() / 1000L).toInt()
    val tomorrow9Am = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis / 1000L
    }.toInt()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, null, tint = cs.primary)
                Spacer(Modifier.width(8.dp))
                Text("Schedule message", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = { onScheduleAtEpoch(nowSec + 1800); onDismiss() },
                    modifier = Modifier.weight(1f)
                ) { Text("In 30m") }
                FilledTonalButton(
                    onClick = { onScheduleAtEpoch(nowSec + 3600); onDismiss() },
                    modifier = Modifier.weight(1f)
                ) { Text("In 1h") }
                FilledTonalButton(
                    onClick = { onScheduleAtEpoch(tomorrow9Am); onDismiss() },
                    modifier = Modifier.weight(1f)
                ) { Text("9 AM") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customMinutes,
                    onValueChange = { customMinutes = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Custom delay (minutes)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    val mins = customMinutes.toIntOrNull()?.coerceAtLeast(1) ?: 30
                    onScheduleAtEpoch(nowSec + mins * 60)
                    onDismiss()
                }) { Text("Schedule") }
            }

            if (scheduledMessages.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Scheduled in this chat (${scheduledMessages.size})", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                LazyColumn(modifier = Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(scheduledMessages, key = { it.id }) { sm ->
                        Surface(shape = RoundedCornerShape(12.dp), color = cs.surfaceContainerHigh) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(sm.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(sm.time, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteScheduled(sm.msgIdLong) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Cancel", tint = cs.error)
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
fun InAppVideoViewerDialog(
    filePath: String,
    title: String,
    onOpenExternal: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val mc = MediaController(ctx)
                        mc.setAnchorView(this)
                        setMediaController(mc)
                        setVideoURI(Uri.fromFile(File(filePath)))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close", tint = Color.White)
                }
                Text(
                    title.ifBlank { "Video" },
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenExternal) {
                    Icon(Icons.Rounded.OpenInNew, "Open external", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun InAppDocumentPreviewDialog(
    filePath: String,
    fileName: String,
    onOpenExternal: () -> Unit,
    onDismiss: () -> Unit
) {
    val file = remember(filePath) { File(filePath) }
    val previewText = remember(filePath) {
        runCatching {
            if (file.length() > 256_000) {
                file.bufferedReader().use { it.readText().take(24_000) + "\n\n… (truncated)" }
            } else {
                file.readText()
            }
        }.getOrNull()
    }
    val isImage = remember(fileName) {
        val lower = fileName.lowercase(Locale.US)
        lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp")
    }
    val bmp = remember(filePath, isImage) {
        if (isImage) runCatching { BitmapFactory.decodeFile(filePath) }.getOrNull() else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(fileName.ifBlank { "Document" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Box(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                when {
                    bmp != null -> Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = fileName,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                    previewText != null && previewText.none { it.code == 0 } -> Text(
                        text = previewText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                    else -> Text(
                        "Binary file (${file.length() / 1024} KB). Tap Open External to view with an installed app.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onOpenExternal(); onDismiss() }) { Text("Open External") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun JumpToDateDialog(
    onPickEpochSeconds: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var customDate by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time))
    }
    val nowSec = (System.currentTimeMillis() / 1000L).toInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Jump to date") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onPickEpochSeconds(nowSec - 86400); onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("Yesterday")
                    }
                    FilledTonalButton(onClick = { onPickEpochSeconds(nowSec - 7 * 86400); onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("7 days ago")
                    }
                }
                FilledTonalButton(onClick = { onPickEpochSeconds(nowSec - 30 * 86400); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                    Text("30 days ago")
                }
                OutlinedTextField(
                    value = customDate,
                    onValueChange = { customDate = it },
                    label = { Text("Custom date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsed = runCatching {
                    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(customDate)?.time
                }.getOrNull()
                if (parsed != null) {
                    onPickEpochSeconds((parsed / 1000L).toInt())
                }
                onDismiss()
            }) { Text("Jump") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumTopicsSheet(
    topics: List<ForumTopicItem>,
    activeTopicId: Int,
    onSelectTopic: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = cs.surfaceContainerLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Forum, null, tint = cs.primary)
                Spacer(Modifier.width(8.dp))
                Text("Forum Topics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Surface(
                onClick = { onSelectTopic(0, ""); onDismiss() },
                shape = RoundedCornerShape(14.dp),
                color = if (activeTopicId == 0) cs.primaryContainer else cs.surfaceContainerHigh
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("All Messages", fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                }
            }
            if (topics.isEmpty()) {
                Text("No forum topics found for this chat.", color = cs.onSurfaceVariant, modifier = Modifier.padding(8.dp))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(topics, key = { it.topicId }) { topic ->
                        Surface(
                            onClick = { onSelectTopic(topic.topicId, topic.name); onDismiss() },
                            shape = RoundedCornerShape(14.dp),
                            color = if (activeTopicId == topic.topicId) cs.primaryContainer else cs.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("# ${topic.name}", fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                if (topic.unreadCount > 0) {
                                    Surface(shape = CircleShape, color = cs.primary) {
                                        Text(
                                            topic.unreadCount.toString(),
                                            color = cs.onPrimary,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelSheet(
    td: TdClient,
    chatId: Long,
    currentTitle: String,
    onToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var titleInput by remember { mutableStateOf(currentTitle) }
    var descInput by remember { mutableStateOf("") }
    var inviteLink by remember { mutableStateOf<String?>(null) }
    var members by remember { mutableStateOf<List<GroupMemberItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(chatId) {
        loading = true
        members = TdBridgeExtras.loadSupergroupMembers(td, chatId)
        loading = false
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = cs.surfaceContainerLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Group Admin Panel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Group title") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(onClick = {
                    scope.launch {
                        val ok = TdBridgeExtras.updateChatTitle(td, chatId, titleInput)
                        onToast(if (ok) "Title updated" else "Admin rights required")
                    }
                }) { Text("Save") }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = descInput,
                    onValueChange = { descInput = it },
                    label = { Text("Description") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(onClick = {
                    scope.launch {
                        val ok = TdBridgeExtras.updateChatDescription(td, chatId, descInput)
                        onToast(if (ok) "Description updated" else "Admin rights required")
                    }
                }) { Text("Set") }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            inviteLink = TdBridgeExtras.createInviteLink(td, chatId)
                            if (inviteLink == null) onToast("Cannot create invite link")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Link, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create Invite Link")
                }
                if (inviteLink != null) {
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(inviteLink!!))
                        onToast("Invite link copied")
                    }) {
                        Icon(Icons.Rounded.ContentCopy, "Copy")
                    }
                }
            }
            if (inviteLink != null) {
                Text(inviteLink!!, style = MaterialTheme.typography.labelMedium, color = cs.primary)
            }

            HorizontalDivider()
            Text("Members & Tags (${members.size})", style = MaterialTheme.typography.labelLarge, color = cs.primary)

            if (loading) {
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (members.isEmpty()) {
                Text("No member list available (not a supergroup or insufficient permissions).", color = cs.onSurfaceVariant)
            } else {
                LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(members, key = { it.userId }) { m ->
                        Surface(shape = RoundedCornerShape(12.dp), color = cs.surfaceContainerHigh) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(m.name, fontWeight = FontWeight.Medium)
                                        if (m.tag.isNotBlank()) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = cs.secondaryContainer) {
                                                Text(
                                                    m.tag,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = cs.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(m.roleLabel, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                                if (m.roleLabel != "Owner") {
                                    IconButton(onClick = {
                                        scope.launch {
                                            val ok = TdBridgeExtras.setMemberBanned(td, chatId, m.userId, !m.isBanned)
                                            if (ok) {
                                                members = TdBridgeExtras.loadSupergroupMembers(td, chatId)
                                                onToast(if (m.isBanned) "Unbanned ${m.name}" else "Banned ${m.name}")
                                            } else {
                                                onToast("Admin rights required")
                                            }
                                        }
                                    }) {
                                        Icon(
                                            Icons.Rounded.Block,
                                            contentDescription = if (m.isBanned) "Unban" else "Ban",
                                            tint = if (m.isBanned) cs.primary else cs.error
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
}

@Composable
fun SensitiveConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = { onConfirm(); onDismiss() }) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

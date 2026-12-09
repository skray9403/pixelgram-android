package com.pixelgram.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.delay
import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.td.ChatKind
import android.net.Uri
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import com.pixelgram.app.backend.ForumTopicItem
import com.pixelgram.app.backend.InlineBotResultsItem
import com.pixelgram.app.backend.InlineButtonItem
import com.pixelgram.app.backend.TdBridge
import com.pixelgram.app.backend.MediaSanitizer
import com.pixelgram.app.backend.TdBridgeExtras
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.ui.components.AdminPanelSheet
import com.pixelgram.app.ui.components.ForumTopicsSheet
import com.pixelgram.app.ui.components.ForwardChatSheet
import com.pixelgram.app.ui.components.InAppDocumentPreviewDialog
import com.pixelgram.app.ui.components.InAppVideoViewerDialog
import com.pixelgram.app.ui.components.JumpToDateDialog
import com.pixelgram.app.ui.components.ScheduleMessageSheet
import com.pixelgram.app.ui.components.StickerGifSheet
import kotlinx.coroutines.launch

import com.pixelgram.app.ui.components.PixelAvatar
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.theme.PixelRadii
import java.io.File


private fun openLocalFile(context: Context, path: String, mimeType: String?, onError: (String) -> Unit) {
    val file = File(path)
    if (!file.exists()) {
        onError("File not downloaded yet")
        return
    }
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType?.takeIf { it.isNotBlank() } ?: "*/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open with"))
    }.onFailure {
        onError("No app found to open this file")
    }
}

private val LINK_REGEX = Regex("https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+", RegexOption.IGNORE_CASE)

@Stable
private class ChatThreadOverlayState {
    var showTopMenu by mutableStateOf(false)
    var showStickerSheet by mutableStateOf(false)
    var forwardMsg by mutableStateOf<ChatMessage?>(null)
    var showScheduleSheet by mutableStateOf(false)
    var scheduledMessages by mutableStateOf<List<ChatMessage>>(emptyList())
    var showJumpDateDialog by mutableStateOf(false)
    var showForumSheet by mutableStateOf(false)
    var forumTopics by mutableStateOf<List<ForumTopicItem>>(emptyList())
    var activeTopicId by mutableIntStateOf(0)
    var activeTopicName by mutableStateOf("")
    var showAdminSheet by mutableStateOf(false)
    var showFormatBar by mutableStateOf(false)
    var selfDestructSec by mutableIntStateOf(0)
    var chatAutoDeleteSec by mutableIntStateOf(0)
    var showTimerDialog by mutableStateOf(false)
    var inspectedSender by mutableStateOf<ChatMessage?>(null)
    var inlineBotResults by mutableStateOf<InlineBotResultsItem?>(null)
    var videoPreview by mutableStateOf<Pair<String, String>?>(null)
    var docPreview by mutableStateOf<Triple<String, String, String?>?>(null)
    var infoMsg by mutableStateOf<ChatMessage?>(null)
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun ChatThreadScreen(
    chat: ChatItem,
    messages: List<ChatMessage>,
    tdFiles: Map<Int, String>,
    composerText: String,
    messageFontSizeSp: Float,
    onComposerChange: (String) -> Unit,
    onSend: (String, ChatMessage?) -> Unit,
    onReact: (ChatMessage, String) -> Unit,
    onDelete: (ChatMessage) -> Unit,
    onDownloadFile: (Int) -> Unit,
    onSendVoiceNote: (String, Int) -> Unit = { _, _ -> },
    onVotePoll: (ChatMessage, Int) -> Unit = { _, _ -> },
    onAttachClick: () -> Unit,
    onOpenProfile: () -> Unit,
    onSearchClick: () -> Unit,
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier,
    td: TdClient? = null,
    allChats: List<ChatItem> = emptyList(),
    onSendRichOrScheduled: ((String, ChatMessage?, Int, Int) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val ui = remember(chat.chatIdLong) { ChatThreadOverlayState() }
    LaunchedEffect(chat.chatIdLong, td) {
        if (td != null && chat.chatIdLong != 0L) {
            ui.chatAutoDeleteSec = TdBridgeExtras.getChatAutoDeleteTimer(td, chat.chatIdLong)
        }
    }

    val context = LocalContext.current
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingVideoFile by remember { mutableStateOf<File?>(null) }
    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = pendingCameraFile
        if (ok && file != null && file.exists() && td != null && chat.chatIdLong != 0L) {
            scope.launch {
                val cleanPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    MediaSanitizer.sanitizeImageFile(context, file.absolutePath)
                }
                val sent = TdBridgeExtras.sendPhotoWithSelfDestruct(td, chat.chatIdLong, cleanPath, "", ui.selfDestructSec)
                onToast(if (sent) (if (ui.selfDestructSec != 0) "Self-destruct photo sent" else "Photo sent") else "Failed to send photo")
                ui.selfDestructSec = 0
            }
        }
    }
    val captureVideoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CaptureVideo()) { ok ->
        val file = pendingVideoFile
        if (ok && file != null && file.exists() && td != null && chat.chatIdLong != 0L) {
            scope.launch {
                val sent = TdBridgeExtras.sendVideoNoteMessage(td, chat.chatIdLong, file.absolutePath, 5)
                onToast(if (sent) "Video note sent" else "Failed to send video note")
            }
        }
    }
    var pendingCameraAction by remember { mutableStateOf<String?>(null) }
    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            onToast("Camera permission denied")
            return@rememberLauncherForActivityResult
        }
        val act = pendingCameraAction
        pendingCameraAction = null
        if (act == "photo") {
            val f = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
            pendingCameraFile = f
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
            takePictureLauncher.launch(uri)
        } else if (act == "videonote") {
            val f = File(context.cacheDir, "vnote_${System.currentTimeMillis()}.mp4")
            pendingVideoFile = f
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
            captureVideoLauncher.launch(uri)
        }
    }
    fun launchCameraCapture(mode: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            if (mode == "photo") {
                val f = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                pendingCameraFile = f
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                takePictureLauncher.launch(uri)
            } else {
                val f = File(context.cacheDir, "vnote_${System.currentTimeMillis()}.mp4")
                pendingVideoFile = f
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                captureVideoLauncher.launch(uri)
            }
        } else {
            pendingCameraAction = mode
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(composerText, td, chat.chatIdLong) {
        val m = Regex("^@([A-Za-z0-9_]{3,})\\s+(.+)$").find(composerText.trim())
        if (m != null && td != null && chat.chatIdLong != 0L) {
            kotlinx.coroutines.delay(350)
            ui.inlineBotResults = TdBridgeExtras.queryInlineBot(td, m.groupValues[1], chat.chatIdLong, m.groupValues[2])
        } else {
            ui.inlineBotResults = null
        }
    }
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var recorderRef by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordFilePath by remember { mutableStateOf<String?>(null) }

    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPlayback() {
        runCatching { mediaPlayerRef?.stop() }
        runCatching { mediaPlayerRef?.release() }
        mediaPlayerRef = null
        playingMsgId = null
    }

    fun toggleAudioPlayback(msg: ChatMessage, localPath: String) {
        if (playingMsgId == msg.id) {
            stopPlayback()
            return
        }
        stopPlayback()
        runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(localPath)
                setOnCompletionListener { stopPlayback() }
                prepare()
                start()
            }
            mediaPlayerRef = mp
            playingMsgId = msg.id
        }.onFailure {
            stopPlayback()
            onToast("Could not play audio")
        }
    }

    fun startVoiceRecording() {
        runCatching {
            val useOgg = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            val ext = if (useOgg) "ogg" else "m4a"
            val outFile = File(context.cacheDir, "voice_${System.currentTimeMillis()}.$ext")
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            if (useOgg) {
                rec.setOutputFormat(MediaRecorder.OutputFormat.OGG)
                rec.setAudioEncoder(MediaRecorder.AudioEncoder.OPUS)
            } else {
                rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            }
            rec.setOutputFile(outFile.absolutePath)
            rec.prepare()
            rec.start()
            recorderRef = rec
            recordFilePath = outFile.absolutePath
            recordSeconds = 0
            isRecording = true
        }.onFailure {
            onToast("Could not start voice recording")
        }
    }

    fun finishVoiceRecording(send: Boolean) {
        val path = recordFilePath
        val dur = recordSeconds.coerceAtLeast(1)
        runCatching { recorderRef?.stop() }
        runCatching { recorderRef?.release() }
        recorderRef = null
        isRecording = false
        recordFilePath = null
        if (send && path != null && File(path).exists()) {
            onSendVoiceNote(path, dur)
        } else if (path != null) {
            runCatching { File(path).delete() }
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recordSeconds++
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopPlayback()
            if (isRecording) finishVoiceRecording(send = false)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecording() else onToast("Microphone permission required for voice notes")
    }

    var replyingTo by remember { mutableStateOf<ChatMessage?>(null) }
    var contextMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var viewerPhotoPath by remember { mutableStateOf<String?>(null) }

    val latestOutgoingIndex = remember(messages) {
        messages.indexOfLast { it.isOutgoing }
    }
    val messageById = remember(messages) {
        messages.associateBy { it.msgIdLong }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val blurModifier = if (contextMsg != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(18.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            // Conversation Top Bar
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
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .bouncyPress(0.98f)
                        .clickable(onClick = onOpenProfile)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelAvatar(
                        key = chat.id,
                        initials = chat.initials,
                        photoPath = chat.photoPath,
                        size = 38.dp,
                        kind = chat.kind,
                        isOnline = chat.isOnline
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = chat.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (chat.isVerified) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = when {
                                chat.isTyping -> "typing…"
                                chat.isOnline -> "online"
                                chat.kind == ChatKind.Channel -> "Telegram Channel"
                                chat.kind == ChatKind.Group -> "Telegram Group"
                                chat.kind == ChatKind.Secret -> "Secret Chat · E2EE"
                                chat.kind == ChatKind.Saved -> "Cloud storage"
                                chat.kind == ChatKind.Bot -> "bot"
                                else -> "last seen recently"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                            color = if (chat.isTyping || chat.isOnline) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { ui.showTimerDialog = true },
                    modifier = Modifier.bouncyPress(0.90f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Disappearing & media timers",
                        tint = if (ui.chatAutoDeleteSec > 0 || ui.selfDestructSec != 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.bouncyPress(0.90f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(
                        onClick = { ui.showTopMenu = true },
                        modifier = Modifier.bouncyPress(0.90f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(expanded = ui.showTopMenu, onDismissRequest = { ui.showTopMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Chat info & shared media") },
                            leadingIcon = { Icon(Icons.Rounded.Info, null) },
                            onClick = { ui.showTopMenu = false; onOpenProfile() }
                        )
                        DropdownMenuItem(
                            text = { Text("Camera photo") },
                            leadingIcon = { Icon(Icons.Rounded.CameraAlt, null) },
                            onClick = { ui.showTopMenu = false; launchCameraCapture("photo") }
                        )
                        DropdownMenuItem(
                            text = { Text("Record video note") },
                            leadingIcon = { Icon(Icons.Rounded.Videocam, null) },
                            onClick = { ui.showTopMenu = false; launchCameraCapture("videonote") }
                        )
                        DropdownMenuItem(
                            text = {
                                val label = when (ui.selfDestructSec) {
                                    -1 -> "Self-destruct: View Once"
                                    5 -> "Self-destruct: 5s"
                                    10 -> "Self-destruct: 10s"
                                    else -> "Self-destruct: Off"
                                }
                                Text(label)
                            },
                            leadingIcon = { Icon(Icons.Rounded.Timer, null) },
                            onClick = {
                                ui.selfDestructSec = when (ui.selfDestructSec) {
                                    0 -> -1
                                    -1 -> 5
                                    5 -> 10
                                    else -> 0
                                }
                                onToast(
                                    when (ui.selfDestructSec) {
                                        -1 -> "Next camera photo: View Once"
                                        5 -> "Next camera photo: 5s timer"
                                        10 -> "Next camera photo: 10s timer"
                                        else -> "Self-destruct timer off"
                                    }
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Schedule message") },
                            leadingIcon = { Icon(Icons.Rounded.Schedule, null) },
                            onClick = {
                                ui.showTopMenu = false
                                if (td != null && chat.chatIdLong != 0L) {
                                    scope.launch {
                                        ui.scheduledMessages = TdBridgeExtras.loadScheduledMessages(td, chat.chatIdLong, tdFiles)
                                    }
                                }
                                ui.showScheduleSheet = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Jump to date") },
                            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                            onClick = { ui.showTopMenu = false; ui.showJumpDateDialog = true }
                        )
                        if (chat.kind == ChatKind.Group || chat.isForum) {
                            DropdownMenuItem(
                                text = { Text("Forum topics") },
                                leadingIcon = { Icon(Icons.Rounded.Forum, null) },
                                onClick = {
                                    ui.showTopMenu = false
                                    if (td != null && chat.chatIdLong != 0L) {
                                        scope.launch {
                                            ui.forumTopics = TdBridgeExtras.loadForumTopics(td, chat.chatIdLong)
                                        }
                                    }
                                    ui.showForumSheet = true
                                }
                            )
                        }
                        if (chat.kind == ChatKind.Group || chat.kind == ChatKind.Channel) {
                            DropdownMenuItem(
                                text = { Text("Admin panel & member tags") },
                                leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, null) },
                                onClick = { ui.showTopMenu = false; ui.showAdminSheet = true }
                            )
                        }
                    }
                }
            }

            // 28dp Rounded-Top Message Sheet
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
                        .imePadding()
                ) {
                    if (messages.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.padding(horizontal = 32.dp),
                                shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(48.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Start messaging ${chat.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (chat.kind == ChatKind.Secret) {
                                            "Messages are end-to-end encrypted on device."
                                        } else {
                                            "Synced live via TDLib MTProto 2.0."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            itemsIndexed(messages, key = { _, m -> m.id }) { index, msg ->
                                val prev = messages.getOrNull(index - 1)
                                val next = messages.getOrNull(index + 1)
                                val clusteredTop = prev != null && prev.isOutgoing == msg.isOutgoing
                                val clusteredBottom = next != null && next.isOutgoing == msg.isOutgoing
                                val isLatestOutgoing = index == latestOutgoingIndex
                                val resolvedPhotoPath = msg.mediaLocalPath?.takeIf { it.isNotBlank() }
                                    ?: tdFiles[msg.mediaFileId]
                                val quotedMsg = if (msg.replyToMsgId != 0L) messageById[msg.replyToMsgId] else null

                                // Automatically trigger TDLib download for inline photo thumbnails
                                LaunchedEffect(msg.mediaKind, msg.mediaFileId, resolvedPhotoPath) {
                                    if ((msg.mediaKind == "photo" || msg.mediaKind == "sticker") && msg.mediaFileId > 0 && resolvedPhotoPath.isNullOrBlank()) {
                                        onDownloadFile(msg.mediaFileId)
                                    }
                                }

                                SwipeableMessageRow(
                                    message = msg,
                                    quotedMessage = quotedMsg,
                                    chatTitle = chat.name,
                                    isGroupChat = chat.kind == ChatKind.Group || chat.kind == ChatKind.Channel || chat.isForum,
                                    onSenderClick = { ui.inspectedSender = it },
                                    resolvedMediaPath = resolvedPhotoPath,
                                    clusteredTop = clusteredTop,
                                    clusteredBottom = clusteredBottom,
                                    isLatestOutgoing = isLatestOutgoing,
                                    fontSizeSp = messageFontSizeSp,
                                    onPhotoClick = { path -> viewerPhotoPath = path },
                                    isPlayingAudio = playingMsgId == msg.id,
                                    onVoiceClick = {
                                        val path = resolvedPhotoPath
                                        if (!path.isNullOrBlank() && File(path).exists()) {
                                            toggleAudioPlayback(msg, path)
                                        } else if (msg.mediaFileId > 0) {
                                            onDownloadFile(msg.mediaFileId)
                                            onToast("Downloading audio via TDLib…")
                                        }
                                    },
                                    onVotePoll = { optIdx ->
                                        onVotePoll(msg, optIdx)
                                        onToast("Vote submitted")
                                    },
                                    onDocumentClick = {
                                        val path = resolvedPhotoPath
                                        if (!path.isNullOrBlank() && File(path).exists()) {
                                            if (msg.mediaKind == "video") {
                                                ui.videoPreview = path to (msg.fileName ?: "Video")
                                            } else {
                                                ui.docPreview = Triple(path, msg.fileName ?: "Document", msg.mimeType)
                                            }
                                        } else if (msg.mediaFileId > 0) {
                                            onDownloadFile(msg.mediaFileId)
                                            onToast("Downloading ${msg.fileName ?: msg.mediaKind ?: "file"} via TDLib…")
                                        }
                                    },
                                    onInlineButtonClick = { btn ->
                                        when {
                                            !btn.url.isNullOrBlank() -> {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(btn.url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                                }
                                            }
                                            btn.callbackData != null && td != null && chat.chatIdLong != 0L -> {
                                                scope.launch {
                                                    val ans = TdBridgeExtras.clickInlineButton(td, chat.chatIdLong, msg.msgIdLong, btn.callbackData)
                                                    if (!ans?.text.isNullOrBlank()) onToast(ans!!.text)
                                                    else onToast("Action sent to bot")
                                                }
                                            }
                                        }
                                    },
                                    onSwipeReply = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        replyingTo = msg
                                    },
                                    onLongPress = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        contextMsg = msg
                                    },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }

                    // Expanding Reply Composer Bar
                    if (chat.kind != ChatKind.Channel) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .navigationBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            AnimatedVisibility(
                                visible = replyingTo != null,
                                enter = expandVertically(MaterialTheme.motionScheme.fastSpatialSpec()) +
                                    fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) +
                                    fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
                            ) {
                                replyingTo?.let { target ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Reply,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (target.isOutgoing) "Replying to yourself" else "Replying to ${chat.name}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = target.text,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = { replyingTo = null },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Cancel reply",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .bouncyPress(0.90f),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    onClick = onAttachClick
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Attach",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { ui.showStickerSheet = true },
                                    modifier = Modifier.size(38.dp).bouncyPress(0.90f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                                        contentDescription = "Stickers & GIFs",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { ui.showFormatBar = !ui.showFormatBar },
                                    modifier = Modifier.size(36.dp).bouncyPress(0.90f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TextFormat,
                                        contentDescription = "Formatting",
                                        tint = if (ui.showFormatBar) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 46.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (isRecording) {
                                            val mins = recordSeconds / 60
                                            val secs = recordSeconds % 60
                                            Text(
                                                text = String.format("Recording voice note · %d:%02d", mins, secs),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        } else if (composerText.isEmpty()) {
                                            Text(
                                                text = if (chat.kind == ChatKind.Secret) "Secret message…" else "Message",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                            )
                                        }
                                        BasicTextField(
                                            value = composerText,
                                            onValueChange = onComposerChange,
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            maxLines = 5,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                val hasText = composerText.isNotBlank()
                                if (isRecording) {
                                    Surface(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .bouncyPress(0.88f),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        onClick = { finishVoiceRecording(send = false) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Cancel recording",
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .bouncyPress(0.88f),
                                    shape = CircleShape,
                                    color = when {
                                        isRecording -> MaterialTheme.colorScheme.error
                                        hasText -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when {
                                            isRecording -> finishVoiceRecording(send = true)
                                            hasText -> {
                                                if (onSendRichOrScheduled != null) {
                                                    onSendRichOrScheduled(composerText.trim(), replyingTo, 0, ui.activeTopicId)
                                                } else {
                                                    onSend(composerText.trim(), replyingTo)
                                                }
                                                replyingTo = null
                                            }
                                            else -> {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context, Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) startVoiceRecording()
                                                else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val sendEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                                        val sendSpatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                                        AnimatedContent(
                                            targetState = hasText || isRecording,
                                            transitionSpec = {
                                                (fadeIn(sendEffectsSpec) +
                                                    scaleIn(sendSpatialSpec, initialScale = 0.7f))
                                                    .togetherWith(
                                                        fadeOut(sendEffectsSpec) +
                                                            scaleOut(sendSpatialSpec, targetScale = 0.7f)
                                                    )
                                            },
                                            label = "composer_send_morph"
                                        ) { sending ->
                                            Icon(
                                                imageVector = if (sending) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                                                contentDescription = if (sending) "Send" else "Record voice note",
                                                tint = if (sending) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                },
                                                modifier = Modifier.size(20.dp)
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

        // Fullscreen Photo Viewer Overlay
        viewerPhotoPath?.let { path ->
            val fullBmp = remember(path) {
                val f = File(path)
                if (f.exists()) runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull() else null
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { viewerPhotoPath = null }
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                if (fullBmp != null) {
                    Image(
                        bitmap = fullBmp,
                        contentDescription = "Photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                IconButton(
                    onClick = { viewerPhotoPath = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close photo", tint = Color.White)
                }
            }
        }

        // Long-Press Blurred Reaction + Cascading Context Menu Overlay
        AnimatedVisibility(
            visible = contextMsg != null,
            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
        ) {
            contextMsg?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.36f))
                        .clickable { contextMsg = null }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 10.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("❤️", "👍", "😂", "😮", "😢", "🔥").forEach { emoji ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .bouncyPress(0.84f)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onReact(msg, emoji)
                                                contextMsg = null
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = emoji, fontSize = 20.sp)
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(PixelRadii.BubbleOuter),
                            color = if (msg.isOutgoing) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shadowElevation = 6.dp,
                            modifier = Modifier.widthIn(max = 296.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isOutgoing) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(PixelRadii.ContextMenu),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shadowElevation = 12.dp,
                            modifier = Modifier.width(236.dp)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                ContextActionRow(
                                    icon = Icons.AutoMirrored.Rounded.Reply,
                                    label = "Reply",
                                    onClick = {
                                        replyingTo = msg
                                        contextMsg = null
                                    }
                                )
                                ContextActionRow(
                                    icon = Icons.AutoMirrored.Rounded.Forward,
                                    label = "Forward",
                                    onClick = {
                                        ui.forwardMsg = msg
                                        contextMsg = null
                                    }
                                )
                                ContextActionRow(
                                    icon = Icons.Rounded.ContentCopy,
                                    label = "Copy text",
                                    onClick = {
                                        clipboard.setText(AnnotatedString(msg.text))
                                        onToast("Copied to clipboard")
                                        contextMsg = null
                                    }
                                )
                                ContextActionRow(
                                    icon = Icons.Rounded.Info,
                                    label = "Message info",
                                    onClick = {
                                        ui.infoMsg = msg
                                        contextMsg = null
                                    }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                ContextActionRow(
                                    icon = Icons.Rounded.DeleteOutline,
                                    label = "Delete",
                                    isDestructive = true,
                                    onClick = {
                                        onDelete(msg)
                                        contextMsg = null
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        ChatThreadOverlays(
            ui = ui,
            chat = chat,
            messages = messages,
            td = td,
            tdFiles = tdFiles,
            allChats = allChats,
            composerText = composerText,
            replyingTo = replyingTo,
            onClearReply = { replyingTo = null },
            onComposerChange = onComposerChange,
            onSendRichOrScheduled = onSendRichOrScheduled,
            onScrollToIndex = { idx -> scope.launch { listState.animateScrollToItem(idx) } },
            onCopyText = { txt -> clipboard.setText(AnnotatedString(txt)) },
            onToast = onToast,
            context = context
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SwipeableMessageRow(
    message: ChatMessage,
    quotedMessage: ChatMessage?,
    chatTitle: String,
    isGroupChat: Boolean = false,
    onSenderClick: (ChatMessage) -> Unit = {},
    resolvedMediaPath: String?,
    clusteredTop: Boolean,
    clusteredBottom: Boolean,
    isLatestOutgoing: Boolean,
    fontSizeSp: Float,
    isPlayingAudio: Boolean = false,
    onVoiceClick: () -> Unit = {},
    onVotePoll: (Int) -> Unit = {},
    onPhotoClick: (String) -> Unit,
    onDocumentClick: () -> Unit,
    onInlineButtonClick: (InlineButtonItem) -> Unit = {},
    onSwipeReply: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    val density = LocalDensity.current
    val maxSwipePx = with(density) { 64.dp.toPx() }
    val triggerPx = with(density) { 44.dp.toPx() }
    val springSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    val bubbleShape = RoundedCornerShape(
        topStart = if (!message.isOutgoing && clusteredTop) PixelRadii.BubbleInner else PixelRadii.BubbleOuter,
        topEnd = if (message.isOutgoing && clusteredTop) PixelRadii.BubbleInner else PixelRadii.BubbleOuter,
        bottomStart = if (!message.isOutgoing && clusteredBottom) PixelRadii.BubbleInner else PixelRadii.BubbleOuter,
        bottomEnd = if (message.isOutgoing && clusteredBottom) PixelRadii.BubbleInner else PixelRadii.BubbleOuter
    )

    val containerColor = when {
        message.isOutgoing && isLatestOutgoing -> MaterialTheme.colorScheme.primary
        message.isOutgoing -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        message.isOutgoing && isLatestOutgoing -> MaterialTheme.colorScheme.onPrimary
        message.isOutgoing -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val linkifiedText = remember(message.text, contentColor) {
        buildAnnotatedString {
            append(message.text)
            LINK_REGEX.findAll(message.text).forEach { match ->
                addLink(
                    LinkAnnotation.Url(
                        url = match.value,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = contentColor,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    ),
                    start = match.range.first,
                    end = match.range.last + 1
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = if (message.isOutgoing) 52.dp else 0.dp,
                end = if (message.isOutgoing) 0.dp else 52.dp,
                top = if (clusteredTop) 2.dp else 8.dp,
                bottom = if (clusteredBottom) 2.dp else 4.dp
            )
            .pointerInput(message.id) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffset.value >= triggerPx) {
                            onSwipeReply()
                        }
                        scope.launch { dragOffset.animateTo(0f, springSpec) }
                    },
                    onDragCancel = {
                        scope.launch { dragOffset.animateTo(0f, springSpec) }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        val next = (dragOffset.value + dragAmount).coerceIn(0f, maxSwipePx)
                        scope.launch { dragOffset.snapTo(next) }
                    }
                )
            }
            .graphicsLayer { translationX = dragOffset.value },
        horizontalAlignment = if (message.isOutgoing) Alignment.End else Alignment.Start
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 52.dp, max = 304.dp)
                .bouncyPress(0.97f)
                .combinedClickable(
                    onClick = onLongPress,
                    onLongClick = onLongPress
                ),
            shape = bubbleShape,
            color = containerColor,
            contentColor = contentColor
        ) {
            Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)) {
                // Sender Name & Details in Group / Channel chats
                if (isGroupChat && !message.isOutgoing && message.senderName.isNotBlank()) {
                    val senderAccent = remember(message.senderUserId, message.senderName) {
                        val palette = listOf(
                            Color(0xFF2E7D32), Color(0xFF1565C0), Color(0xFFC62828),
                            Color(0xFF6A1B9A), Color(0xFF00838F), Color(0xFFEF6C00)
                        )
                        val hash = (if (message.senderUserId != 0L) message.senderUserId else message.senderName.hashCode().toLong())
                        palette[(kotlin.math.abs(hash) % palette.size).toInt()]
                    }
                    Row(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSenderClick(message) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = message.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = senderAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (message.senderUsername.isNotBlank()) {
                            Text(
                                text = "@${message.senderUsername}",
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                // Quoted Reply Block
                if (message.replyToMsgId != 0L) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = contentColor.copy(alpha = 0.13f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = when {
                                    quotedMessage == null -> "Replied message"
                                    quotedMessage.isOutgoing -> "You"
                                    else -> chatTitle
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = quotedMessage?.text ?: "Original message",
                                style = MaterialTheme.typography.bodySmall,
                                color = contentColor.copy(alpha = 0.82f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Inline Sticker Renderer (WebP / Thumbnail bitmap)
                if (message.mediaKind == "sticker") {
                    val stickerBmp = remember(resolvedMediaPath) {
                        resolvedMediaPath?.takeIf { it.isNotBlank() }?.let { p ->
                            val f = File(p)
                            if (f.exists()) runCatching { BitmapFactory.decodeFile(p)?.asImageBitmap() }.getOrNull() else null
                        }
                    }
                    if (stickerBmp != null) {
                        Image(
                            bitmap = stickerBmp,
                            contentDescription = message.text,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(168.dp)
                                .padding(bottom = 2.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(contentColor.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = message.text.ifBlank { "🎭" },
                                fontSize = 44.sp
                            )
                        }
                    }
                }

                // Inline Photo Preview (live downloaded from TDLib)
                if (message.mediaKind == "photo") {
                    val photoBmp = remember(resolvedMediaPath) {
                        resolvedMediaPath?.takeIf { it.isNotBlank() }?.let { p ->
                            val f = File(p)
                            if (f.exists()) runCatching { BitmapFactory.decodeFile(p)?.asImageBitmap() }.getOrNull() else null
                        }
                    }
                    if (photoBmp != null) {
                        Image(
                            bitmap = photoBmp,
                            contentDescription = message.text,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 230.dp)
                                .padding(bottom = if (message.text != "Photo") 6.dp else 0.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { resolvedMediaPath?.let(onPhotoClick) }
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = contentColor.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .padding(bottom = 6.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = contentColor
                                    )
                                    Text(
                                        text = "Loading photo…",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = contentColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Inline Voice / Audio Player Card
                if (message.mediaKind == "voice" || message.mediaKind == "audio") {
                    val isDownloaded = !resolvedMediaPath.isNullOrBlank() && File(resolvedMediaPath).exists()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = contentColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clickable(onClick = onVoiceClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(contentColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isPlayingAudio -> Icons.Rounded.Pause
                                        isDownloaded -> Icons.Rounded.PlayArrow
                                        else -> Icons.Rounded.Download
                                    },
                                    contentDescription = if (isPlayingAudio) "Pause" else "Play",
                                    tint = contentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (message.mediaKind == "audio" && !message.fileName.isNullOrBlank()) message.fileName else "Voice message",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        if (message.mediaDurationSec > 0) append("${message.mediaDurationSec}s · ")
                                        append(
                                            when {
                                                isPlayingAudio -> "Playing…"
                                                isDownloaded -> "Tap to play"
                                                else -> "Tap to download"
                                            }
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = contentColor.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                // Inline Video Card (Download & Open natively via FileProvider)
                if (message.mediaKind == "video") {
                    val isDownloaded = !resolvedMediaPath.isNullOrBlank() && File(resolvedMediaPath).exists()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = contentColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clickable(onClick = onDocumentClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Rounded.PlayCircle else Icons.Rounded.Download,
                                contentDescription = "Video",
                                tint = contentColor,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.fileName?.ifBlank { "Video" } ?: "Video",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        if (message.mediaDurationSec > 0) append("${message.mediaDurationSec}s · ")
                                        append(if (isDownloaded) "Tap to play video" else "Tap to download")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = contentColor.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }

                // Interactive Poll Options Card (live TDLib SetPollAnswer)
                if (message.mediaKind == "poll" && message.pollOptions.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        message.pollOptions.forEachIndexed { optIdx, opt ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = contentColor.copy(alpha = if (opt.isChosen) 0.24f else 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onVotePoll(optIdx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (opt.isChosen) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Chosen",
                                                tint = contentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = opt.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (opt.isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                            color = contentColor
                                        )
                                    }
                                    if (opt.percentage > 0 || opt.voterCount > 0) {
                                        Text(
                                            text = "${opt.percentage}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = contentColor.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Document Card
                if (message.mediaKind == "document" && !message.fileName.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = contentColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clickable(onClick = onDocumentClick)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.fileName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (message.fileSizeBytes > 0L) {
                                    val kb = message.fileSizeBytes / 1024
                                    val docReady = !resolvedMediaPath.isNullOrBlank() && File(resolvedMediaPath).exists()
                                    val sizeLbl = if (kb >= 1024) "${kb / 1024} MB" else "$kb KB"
                                    Text(
                                        text = if (docReady) "$sizeLbl · Tap to open" else "$sizeLbl · Tap to download",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = contentColor.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Download",
                                tint = contentColor.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                val hideDuplicatePhotoLabel = message.mediaKind == "photo" && message.text == "Photo"
                val hideDuplicateDocLabel = message.mediaKind == "document" && message.text == message.fileName
                val hideStickerLabel = message.mediaKind == "sticker"
                if (!hideDuplicatePhotoLabel && !hideDuplicateDocLabel && !hideStickerLabel) {
                    Text(
                        text = linkifiedText,
                        style = TextStyle(
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.38f).sp,
                            color = contentColor
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (message.viewsCount > 0) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.72f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = message.viewsCount.toString(),
                            style = TextStyle(fontSize = 10.5.sp, fontFeatureSettings = "tnum"),
                            color = contentColor.copy(alpha = 0.72f)
                        )
                    }
                    Text(
                        text = message.time,
                        style = TextStyle(fontSize = 10.5.sp, fontFeatureSettings = "tnum"),
                        color = contentColor.copy(alpha = 0.72f)
                    )
                }
            }
        }

        if (message.inlineButtons.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(top = 4.dp).widthIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                message.inlineButtons.forEach { btnRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        btnRow.forEach { btn ->
                            Surface(
                                onClick = { onInlineButtonClick(btn) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = btn.text,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (message.isOutgoing && !clusteredBottom) {
            Row(
                modifier = Modifier.padding(top = 2.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DoneAll,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (message.isRead) "Read" else "Sent",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyPress(0.97f)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = tint, fontWeight = FontWeight.Medium)
    }
}


@Composable
private fun ChatTimerDialog(
    chatAutoDeleteSec: Int,
    selfDestructSec: Int,
    onSelectAutoDelete: (Int, String) -> Unit,
    onSelectSelfDestruct: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    val autoDeleteOptions = listOf(
        0 to "Off",
        60 to "1 minute",
        3600 to "1 hour",
        86400 to "24 hours",
        604800 to "7 days",
        2592000 to "30 days"
    )
    val selfDestructOptions = listOf(
        0 to "Off",
        -1 to "View once",
        5 to "5s",
        15 to "15s",
        30 to "30s",
        60 to "60s"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
        title = { Text("Message & Media Timers") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Chat Auto-Delete (new messages)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    autoDeleteOptions.chunked(3).forEach { rowOpts ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowOpts.forEach { (sec, label) ->
                                FilterChip(
                                    selected = chatAutoDeleteSec == sec,
                                    onClick = { onSelectAutoDelete(sec, label) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
                Text(
                    "Next Photo Self-Destruct",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    selfDestructOptions.chunked(3).forEach { rowOpts ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowOpts.forEach { (sec, label) ->
                                FilterChip(
                                    selected = selfDestructSec == sec,
                                    onClick = { onSelectSelfDestruct(sec, label) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun SenderDetailsDialog(
    message: ChatMessage,
    onCopy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(message.senderName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (message.senderUsername.isNotBlank()) {
                    Text("Username: @${message.senderUsername}", style = MaterialTheme.typography.bodyMedium)
                }
                if (message.senderUserId != 0L) {
                    Text("User ID: ${message.senderUserId}", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "Sent at: ${message.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val copyText = if (message.senderUsername.isNotBlank()) "@${message.senderUsername}" else message.senderUserId.toString()
                onCopy(copyText)
            }) {
                Text("Copy ID")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatThreadOverlays(
    ui: ChatThreadOverlayState,
    chat: ChatItem,
    messages: List<ChatMessage>,
    td: TdClient?,
    tdFiles: Map<Int, String>,
    allChats: List<ChatItem>,
    composerText: String,
    replyingTo: ChatMessage?,
    onClearReply: () -> Unit,
    onComposerChange: (String) -> Unit,
    onSendRichOrScheduled: ((String, ChatMessage?, Int, Int) -> Unit)?,
    onScrollToIndex: (Int) -> Unit,
    onCopyText: (String) -> Unit,
    onToast: (String) -> Unit,
    context: Context
) {
    val scope = rememberCoroutineScope()

    ui.infoMsg?.let { msg ->
        ModalBottomSheet(
            onDismissRequest = { ui.infoMsg = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Message Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Sent / Received", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    Text(msg.time.ifBlank { "Just now" }, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Status", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        if (msg.isRead) "Read" else "Delivered",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (ui.showTimerDialog) {
        ChatTimerDialog(
            chatAutoDeleteSec = ui.chatAutoDeleteSec,
            selfDestructSec = ui.selfDestructSec,
            onSelectAutoDelete = { sec, label ->
                if (td != null && chat.chatIdLong != 0L) {
                    scope.launch {
                        val ok = TdBridgeExtras.setChatAutoDeleteTimer(td, chat.chatIdLong, sec)
                        if (ok) {
                            ui.chatAutoDeleteSec = sec
                            onToast(if (sec == 0) "Auto-delete turned off" else "Auto-delete set to $label")
                        } else {
                            onToast("Could not update chat timer")
                        }
                    }
                }
            },
            onSelectSelfDestruct = { sec, label ->
                ui.selfDestructSec = sec
                onToast(if (sec == 0) "Self-destruct media off" else "Next photo timer: $label")
            },
            onDismiss = { ui.showTimerDialog = false }
        )
    }

    ui.inspectedSender?.let { sm ->
        SenderDetailsDialog(
            message = sm,
            onCopy = { copyText ->
                onCopyText(copyText)
                onToast("Copied $copyText")
                ui.inspectedSender = null
            },
            onDismiss = { ui.inspectedSender = null }
        )
    }

    if (ui.showStickerSheet && td != null) {
        StickerGifSheet(
            td = td,
            files = tdFiles,
            onSendSticker = { st ->
                scope.launch {
                    val ok = TdBridgeExtras.sendSticker(td, chat.chatIdLong, st.fileId, st.width, st.height, st.emoji)
                    if (!ok) onToast("Failed to send sticker")
                }
            },
            onSendAnimation = { anim ->
                scope.launch {
                    val ok = TdBridgeExtras.sendAnimation(td, chat.chatIdLong, anim.fileId, anim.duration, anim.width, anim.height)
                    if (!ok) onToast("Failed to send GIF")
                }
            },
            onInsertEmoji = { em -> onComposerChange(composerText + em) },
            onDismiss = { ui.showStickerSheet = false }
        )
    }

    ui.forwardMsg?.let { msgToFwd ->
        ForwardChatSheet(
            chats = allChats,
            onSelectChat = { target ->
                if (td != null && target.chatIdLong != 0L && chat.chatIdLong != 0L) {
                    scope.launch {
                        val ok = TdBridgeExtras.forwardMessages(td, target.chatIdLong, chat.chatIdLong, longArrayOf(msgToFwd.msgIdLong))
                        onToast(if (ok) "Forwarded to ${target.name}" else "Forward failed")
                    }
                } else {
                    onToast("Forwarded to ${target.name}")
                }
                ui.forwardMsg = null
            },
            onDismiss = { ui.forwardMsg = null }
        )
    }

    if (ui.showScheduleSheet) {
        ScheduleMessageSheet(
            scheduledMessages = ui.scheduledMessages,
            onScheduleAtEpoch = { epochSec ->
                val textToSend = composerText.trim()
                if (textToSend.isBlank()) {
                    onToast("Type a message first to schedule")
                } else if (onSendRichOrScheduled != null) {
                    onSendRichOrScheduled(textToSend, replyingTo, epochSec, ui.activeTopicId)
                    onClearReply()
                    onToast("Message scheduled")
                }
            },
            onDeleteScheduled = { msgId ->
                if (td != null && chat.chatIdLong != 0L) {
                    scope.launch {
                        TdBridge.deleteMessages(td, chat.chatIdLong, longArrayOf(msgId))
                        ui.scheduledMessages = ui.scheduledMessages.filterNot { it.msgIdLong == msgId }
                        onToast("Scheduled message cancelled")
                    }
                }
            },
            onDismiss = { ui.showScheduleSheet = false }
        )
    }

    if (ui.showJumpDateDialog) {
        JumpToDateDialog(
            onPickEpochSeconds = { epoch ->
                if (td != null && chat.chatIdLong != 0L) {
                    scope.launch {
                        val foundId = TdBridgeExtras.findMessageByDate(td, chat.chatIdLong, epoch)
                        val idx = messages.indexOfFirst { it.msgIdLong == foundId }
                        if (idx >= 0) {
                            onScrollToIndex(idx)
                            onToast("Jumped to date")
                        } else if (foundId != null) {
                            onToast("Found message #$foundId for that date")
                        } else {
                            onToast("No messages found for that date")
                        }
                    }
                }
            },
            onDismiss = { ui.showJumpDateDialog = false }
        )
    }

    if (ui.showForumSheet) {
        ForumTopicsSheet(
            topics = ui.forumTopics,
            activeTopicId = ui.activeTopicId,
            onSelectTopic = { tid, tname ->
                ui.activeTopicId = tid
                ui.activeTopicName = tname
            },
            onDismiss = { ui.showForumSheet = false }
        )
    }

    if (ui.showAdminSheet && td != null && chat.chatIdLong != 0L) {
        AdminPanelSheet(
            td = td,
            chatId = chat.chatIdLong,
            currentTitle = chat.name,
            onToast = onToast,
            onDismiss = { ui.showAdminSheet = false }
        )
    }

    ui.videoPreview?.let { (vPath, vTitle) ->
        InAppVideoViewerDialog(
            filePath = vPath,
            title = vTitle,
            onOpenExternal = { openLocalFile(context, vPath, "video/mp4", onToast) },
            onDismiss = { ui.videoPreview = null }
        )
    }

    ui.docPreview?.let { (dPath, dName, dMime) ->
        InAppDocumentPreviewDialog(
            filePath = dPath,
            fileName = dName,
            onOpenExternal = { openLocalFile(context, dPath, dMime, onToast) },
            onDismiss = { ui.docPreview = null }
        )
    }
}

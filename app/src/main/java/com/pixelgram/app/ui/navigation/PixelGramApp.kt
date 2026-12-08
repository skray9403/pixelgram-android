package com.pixelgram.app.ui.navigation

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.pixelgram.app.account.Accounts
import com.pixelgram.app.auth.AuthStep
import com.pixelgram.app.ui.data.PixelPrefs
import com.pixelgram.app.backend.PixelBackend
import com.pixelgram.app.backend.TdBridge
import com.pixelgram.app.backend.TdBridge.toChatItem
import com.pixelgram.app.backend.TdBridge.toChatMessage
import androidx.fragment.app.FragmentActivity
import com.pixelgram.app.backend.MediaSanitizer
import com.pixelgram.app.backend.TdBridgeExtras
import com.pixelgram.app.security.VaultBiometric
import com.pixelgram.app.notify.PixelNotifier
import com.pixelgram.app.td.ChatKind
import com.pixelgram.app.td.LIST_ARCHIVE
import com.pixelgram.app.td.LIST_MAIN
import com.pixelgram.app.td.folderKey
import com.pixelgram.app.ui.components.HomeTab
import com.pixelgram.app.ui.components.PixelFloatingDock
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.ContactItem
import com.pixelgram.app.ui.screens.ArchivedChatsScreen
import com.pixelgram.app.ui.screens.AuthScreen
import com.pixelgram.app.ui.screens.ChatThreadScreen
import com.pixelgram.app.ui.screens.ChatsScreen
import com.pixelgram.app.ui.screens.ContactProfileScreen
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.pixelgram.app.ui.screens.SearchScreen
import com.pixelgram.app.ui.screens.SecretVaultScreen
import com.pixelgram.app.ui.screens.SettingsHubScreen
import com.pixelgram.app.ui.screens.SettingsSubRoute
import com.pixelgram.app.ui.screens.SettingsSubScreen
import com.pixelgram.app.ui.screens.ContactsScreen
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.PixelAccent
import com.pixelgram.app.ui.theme.PixelRadii
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File

sealed class AppRoute {
    data object RootTabs : AppRoute()
    data object Search : AppRoute()
    data object Archived : AppRoute()
    data object SecretVault : AppRoute()
    data object Contacts : AppRoute()
    data class ChatThread(val chat: ChatItem) : AppRoute()
    data class ContactProfile(val chat: ChatItem) : AppRoute()
    data object SettingsHub : AppRoute()
    data class SettingsSub(val sub: SettingsSubRoute) : AppRoute()
}

private fun copyUriToCacheFile(context: Context, uri: Uri, fallbackName: String): String? {
    return runCatching {
        var displayName = fallbackName
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = c.getString(idx)
                    if (!name.isNullOrBlank()) displayName = name
                }
            }
        }
        val safeName = "${System.currentTimeMillis()}_${displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")}"
        val outFile = File(context.cacheDir, safeName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        }
        outFile.absolutePath
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PixelGramApp(
    backend: PixelBackend,
    prefs: PixelPrefs = PixelPrefs(LocalContext.current),
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit,
    reducedMotion: Boolean = false,
    onToggleReducedMotion: () -> Unit = {},
    pendingDeepLink: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    pendingNotifChatId: Long? = null,
    onNotifChatConsumed: () -> Unit = {}
) {
    val authUi by backend.auth.state.collectAsState()
    if (authUi.step != AuthStep.Ready) {
        AuthScreen(ui = authUi, auth = backend.auth, td = backend.td)
        return
    }

    val context = LocalContext.current
    var unlocked by remember { mutableStateOf(prefs.passcodePin.isEmpty()) }
    if (!unlocked && prefs.passcodePin.isNotEmpty()) {
        var pinAttempt by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text("pixelGram Locked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = pinAttempt,
                        onValueChange = {
                            pinAttempt = it.filter(Char::isDigit).take(6)
                            pinError = false
                            if (pinAttempt == prefs.passcodePin) unlocked = true
                        },
                        label = { Text("Enter passcode") },
                        isError = pinError,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (pinAttempt == prefs.passcodePin) unlocked = true else pinError = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Unlock")
                    }
                }
            }
        }
        return
    }

    val tdState by backend.store.snapshot.collectAsState()
    val connectionState by backend.store.connection.collectAsState()
    val connectionStatus = TdBridge.connectionLabel(connectionState)

    // CRITICAL: Trigger TDLib LoadChats + GetMe + online option as soon as auth is Ready
    LaunchedEffect(authUi.step) {
        if (authUi.step == AuthStep.Ready) {
            TdBridge.syncInitialChats(backend.td)
        }
    }

    // Sync each Telegram cloud chat folder as soon as TDLib delivers folder metadata
    LaunchedEffect(tdState.folders) {
        if (tdState.folders.isNotEmpty()) {
            TdBridge.syncFolderChats(backend.td, tdState.folders.map { it.id })
        }
    }
    val extra = LocalPixelColors.current
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }

    fun toast(msg: String) {
        scope.launch {
            snackbarHost.currentSnackbarData?.dismiss()
            snackbarHost.showSnackbar(msg)
        }
    }

    // Folder membership map from TDLib
    val folderMembership = remember(tdState.lists, tdState.folders) {
        val map = mutableMapOf<Long, MutableList<String>>()
        tdState.folders.forEach { folder ->
            tdState.lists[folderKey(folder.id)].orEmpty().forEach { row ->
                map.getOrPut(row.id) { mutableListOf() }.add(folder.title)
            }
        }
        map
    }

    val liveChats = remember(tdState.lists[LIST_MAIN], tdState.files, folderMembership) {
        tdState.lists[LIST_MAIN].orEmpty().map { row ->
            row.toChatItem(
                folderTitles = folderMembership[row.id].orEmpty(),
                files = tdState.files
            )
        }
    }

    val archivedChats = remember(tdState.lists[LIST_ARCHIVE], tdState.files) {
        tdState.lists[LIST_ARCHIVE].orEmpty().map { row ->
            row.toChatItem(files = tdState.files)
        }
    }

    val liveChannels = remember(liveChats) {
        liveChats.filter { it.kind == ChatKind.Channel }
    }

    val liveFolders = remember(liveChats, tdState.folders, tdState.lists) {
        buildList {
            add("All" to liveChats.size)
            add("Unread" to liveChats.count { it.unreadCount > 0 })
            add("Personal" to liveChats.count { it.kind == ChatKind.Private || it.kind == ChatKind.Secret || it.kind == ChatKind.Saved })
            add("Groups" to liveChats.count { it.kind == ChatKind.Group })
            add("Channels" to liveChats.count { it.kind == ChatKind.Channel })
            add("Bots" to liveChats.count { it.kind == ChatKind.Bot })
            tdState.folders.forEach { folder ->
                if (none { it.first.equals(folder.title, ignoreCase = true) }) {
                    val count = tdState.lists[folderKey(folder.id)].orEmpty().size
                    add(folder.title to count)
                }
            }
        }
    }

    var liveContacts by remember { mutableStateOf<List<ContactItem>>(emptyList()) }
    LaunchedEffect(authUi.step, tdState.users.size) {
        liveContacts = TdBridge.loadContacts(backend.td, tdState.users, tdState.files)
    }

    val meUser = tdState.users[tdState.meId]
    val meName = meUser?.name ?: "pixelGram User"
    val meInitials = TdBridge.initialsFor(meName)
    val meSubtitle = buildString {
        if (!meUser?.username.isNullOrBlank()) append("@${meUser?.username}")
        if (!meUser?.phone.isNullOrBlank()) {
            if (isNotEmpty()) append(" · ")
            if (prefs.hidePhoneNumber) append("+••• •••• ${meUser?.phone?.takeLast(3)}")
            else append("+${meUser?.phone}")
        }
        if (isEmpty()) append("Connected via TDLib")
    }
    val mePhotoPath = meUser?.localPhoto ?: meUser?.photoFileId?.let { tdState.files[it] }
    LaunchedEffect(tdState.meId, meName, mePhotoPath) {
        if (tdState.meId != 0L && meUser != null) {
            Accounts.remember(context, meName, meUser.phone, tdState.meId, mePhotoPath)
        }
    }
    val savedAccounts = remember(tdState.meId, meName) { Accounts.all(context) }
    val activeAccountId = remember { Accounts.active(context) }
    var hiddenChatIds by remember { mutableStateOf(prefs.hiddenChatIds) }
    var vaultUnlocked by remember { mutableStateOf(false) }
    var showVaultPinDialog by remember { mutableStateOf(false) }
    var pendingVaultChat by remember { mutableStateOf<ChatItem?>(null) }
    val visibleChats = remember(liveChats, hiddenChatIds) {
        liveChats.filterNot { hiddenChatIds.contains(it.chatIdLong) }
    }
    val visibleArchivedChats = remember(archivedChats, hiddenChatIds) {
        archivedChats.filterNot { hiddenChatIds.contains(it.chatIdLong) }
    }
    val hiddenChats = remember(liveChats, archivedChats, hiddenChatIds) {
        (liveChats + archivedChats).distinctBy { it.chatIdLong }.filter { hiddenChatIds.contains(it.chatIdLong) }
    }
    var starBalance by remember { mutableStateOf(0L) }
    LaunchedEffect(tdState.meId) {
        if (tdState.meId != 0L) {
            starBalance = TdBridgeExtras.loadStarBalance(backend.td, tdState.meId)
        }
    }

    val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.RootTabs) }
    val currentRoute = backStack.last()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && vaultUnlocked) {
                vaultUnlocked = false
                val idx = backStack.indexOfFirst { it == AppRoute.SecretVault }
                if (idx >= 0) {
                    while (backStack.size > idx) backStack.removeAt(backStack.lastIndex)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    var chatsSortEpoch by remember { mutableIntStateOf(0) }
    var wasOnRootTabs by remember { mutableStateOf(true) }
    LaunchedEffect(backStack.size, currentRoute) {
        val onRoot = currentRoute == AppRoute.RootTabs
        if (!onRoot && wasOnRootTabs) {
            chatsSortEpoch += 1
        }
        wasOnRootTabs = onRoot
        if (vaultUnlocked && backStack.none { it == AppRoute.SecretVault }) {
            vaultUnlocked = false
        }
    }
    LaunchedEffect(currentRoute) {
        val openId = (currentRoute as? AppRoute.ChatThread)?.chat?.chatIdLong ?: 0L
        PixelNotifier.activeChatId = openId
        if (openId != 0L) PixelNotifier.cancelForChat(context, openId)
    }
    LaunchedEffect(pendingNotifChatId, liveChats.size) {
        val cid = pendingNotifChatId ?: return@LaunchedEffect
        val target = liveChats.firstOrNull { it.chatIdLong == cid }
            ?: archivedChats.firstOrNull { it.chatIdLong == cid }
        if (target != null) {
            backStack.add(AppRoute.ChatThread(target))
            onNotifChatConsumed()
        }
    }
    LaunchedEffect(pendingDeepLink, authUi.step) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        if (authUi.step == AuthStep.Ready) {
            val cid = TdBridgeExtras.resolveDeepLink(backend.td, link)
            if (cid != null) {
                val target = liveChats.firstOrNull { it.chatIdLong == cid }
                    ?: ChatItem(
                        id = cid.toString(),
                        name = "Telegram Chat",
                        initials = "TG",
                        avatarColor = TdBridge.avatarColorsFor(cid).first,
                        avatarTextColor = TdBridge.avatarColorsFor(cid).second,
                        preview = "",
                        time = "",
                        chatIdLong = cid
                    )
                backStack.add(AppRoute.ChatThread(target))
            }
            onDeepLinkConsumed()
        }
    }
    val previousRoute = if (backStack.size > 1) backStack[backStack.size - 2] else null
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val chatsListState = rememberLazyListState()

    var isForwardNav by remember { mutableStateOf(true) }
    var predictiveProgress by remember { mutableFloatStateOf(0f) }
    var predictiveEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    var searchQuery by remember { mutableStateOf("") }
    var composerText by remember { mutableStateOf("") }
    var messageFontSizeSp by remember { mutableFloatStateOf(prefs.messageFontSizeSp) }
    var compactDockEnabled by remember { mutableStateOf(prefs.compactDockEnabled) }
    var selectedLanguage by remember { mutableStateOf(prefs.selectedLanguage) }
    val contactsListState = rememberLazyListState()
    var showAttachSheet by remember { mutableStateOf(false) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showDiagnosticsSheet by remember { mutableStateOf(false) }

    val messages = remember { mutableStateListOf<ChatMessage>() }
    val activeChatId = (currentRoute as? AppRoute.ChatThread)?.chat?.chatIdLong ?: 0L

    // Real Android Multi-Media & Multi-File Pickers with full EXIF/metadata stripping
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty() && activeChatId != 0L) {
            val cap = composerText.trim()
            composerText = ""
            scope.launch {
                toast(if (uris.size == 1) "Stripping metadata & sending…" else "Stripping metadata & sending ${uris.size} items…")
                val cleaned = withContext(Dispatchers.IO) {
                    uris.mapNotNull { u ->
                        val mime = context.contentResolver.getType(u).orEmpty()
                        val isVideo = mime.startsWith("video/")
                        val cleanPath = if (isVideo) {
                            MediaSanitizer.copyCleanMediaUri(context, u, "mp4")
                        } else {
                            MediaSanitizer.sanitizeImageUri(context, u)
                        }
                        cleanPath?.let { it to isVideo }
                    }
                }
                if (cleaned.isNotEmpty()) {
                    val ok = TdBridgeExtras.sendMediaAlbum(backend.td, activeChatId, cleaned, cap)
                    if (!ok) toast("Failed to send media")
                } else {
                    toast("Could not process selected media")
                }
            }
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty() && activeChatId != 0L) {
            val cap = composerText.trim()
            composerText = ""
            scope.launch {
                toast(if (uris.size == 1) "Stripping metadata & sending file…" else "Sending ${uris.size} files…")
                uris.forEachIndexed { idx, u ->
                    val mime = context.contentResolver.getType(u).orEmpty()
                    val cleanPath = withContext(Dispatchers.IO) {
                        if (mime.startsWith("image/")) {
                            MediaSanitizer.sanitizeImageUri(context, u)
                        } else {
                            val ext = mime.substringAfter("/", "bin").substringBefore(";")
                            MediaSanitizer.copyCleanMediaUri(context, u, ext)
                        }
                    }
                    if (cleanPath != null) {
                        val sent = TdBridge.sendDocumentMessage(
                            backend.td,
                            activeChatId,
                            cleanPath,
                            if (idx == 0) cap else ""
                        )
                        if (sent != null && messages.none { it.msgIdLong == sent.msgIdLong }) {
                            messages.add(sent)
                        }
                    }
                }
            }
        }
    }

    fun navigate(route: AppRoute) {
        if (backStack.lastOrNull() != route) {
            isForwardNav = true
            backStack.add(route)
        }
    }

    fun popBack() {
        if (backStack.size > 1) {
            isForwardNav = false
            backStack.removeAt(backStack.lastIndex)
        }
    }

    DisposableEffect(activeChatId) {
        if (activeChatId != 0L) {
            val row = tdState.lists[LIST_MAIN]?.firstOrNull { it.id == activeChatId }
                ?: tdState.lists[LIST_ARCHIVE]?.firstOrNull { it.id == activeChatId }
            TdBridge.openChat(backend.td, activeChatId, row?.lastMessageId ?: 0L)
        }
        onDispose {
            if (activeChatId != 0L) TdBridge.closeChat(backend.td, activeChatId)
        }
    }

    LaunchedEffect(activeChatId) {
        messages.clear()
        composerText = ""
        if (activeChatId != 0L) {
            messages.addAll(TdBridge.loadChatHistory(backend.td, activeChatId, tdState.files, users = tdState.users, chats = tdState.allChats.associateBy { it.id }))
            backend.td.updates.collect { upd ->
                when (upd) {
                    is TdApi.UpdateNewMessage -> if (upd.message.chatId == activeChatId) {
                        val mapped = upd.message.toChatMessage(tdState.files, tdState.users, tdState.allChats.associateBy { it.id })
                        if (messages.none { it.msgIdLong == mapped.msgIdLong }) {
                            messages.add(mapped)
                        }
                    }
                    is TdApi.UpdateMessageSendSucceeded -> if (upd.message.chatId == activeChatId) {
                        val mapped = upd.message.toChatMessage(tdState.files, tdState.users, tdState.allChats.associateBy { it.id })
                        val idx = messages.indexOfFirst { it.msgIdLong == upd.oldMessageId }
                        if (idx >= 0) {
                            messages[idx] = mapped
                        } else if (messages.none { it.msgIdLong == mapped.msgIdLong }) {
                            messages.add(mapped)
                        }
                    }
                    is TdApi.UpdateDeleteMessages -> if (upd.chatId == activeChatId && upd.isPermanent) {
                        val deletedSet = upd.messageIds.toSet()
                        messages.removeAll { it.msgIdLong in deletedSet }
                    }
                }
            }
        }
    }

    PredictiveBackHandler(enabled = backStack.size > 1) { progressFlow ->
        try {
            progressFlow.collect { event ->
                predictiveProgress = event.progress.coerceIn(0f, 1f)
                predictiveEdge = event.swipeEdge
            }
            predictiveProgress = 0f
            popBack()
        } catch (_: CancellationException) {
            predictiveProgress = 0f
        }
    }

    @Composable
    fun RenderRoute(route: AppRoute) {
        when (route) {
            AppRoute.RootTabs -> ChatsScreen(
                                chats = visibleChats,
                                folders = liveFolders,
                                archivedCount = visibleArchivedChats.size,
                                meInitials = meInitials,
                                mePhotoPath = mePhotoPath,
                                connectionStatus = connectionStatus,
                                onSyncClick = {
                                    scope.launch {
                                        TdBridge.syncInitialChats(backend.td)
                                        toast("Syncing Telegram chats…")
                                    }
                                },
                                onChatClick = { navigate(AppRoute.ChatThread(it)) },
                                onSearchClick = { navigate(AppRoute.Search) },
                                onSettingsClick = { navigate(AppRoute.SettingsHub) },
                                onArchivedClick = { navigate(AppRoute.Archived) },
                                onDiagnosticsClick = { showDiagnosticsSheet = true },
                                onPinChats = { ids, pin ->
                                    ids.forEach { TdBridge.togglePin(backend.td, it, pin) }
                                    toast(if (pin) "Pinned ${ids.size} chat(s)" else "Unpinned ${ids.size} chat(s)")
                                },
                                onMuteChats = { ids, mute ->
                                    ids.forEach { TdBridge.muteChat(backend.td, it, if (mute) Int.MAX_VALUE else 0) }
                                    toast(if (mute) "Muted ${ids.size} chat(s)" else "Unmuted ${ids.size} chat(s)")
                                },
                                onArchiveChats = { ids ->
                                    ids.forEach { TdBridge.archiveChat(backend.td, it) }
                                    toast("Archived ${ids.size} chat(s)")
                                },
                                onDeleteChats = { ids ->
                                    ids.forEach { TdBridge.deleteChatHistory(backend.td, it) }
                                    toast("Deleted history for ${ids.size} chat(s)")
                                },
                                onHideChats = { ids ->
                                    prefs.hideChats(ids)
                                    hiddenChatIds = prefs.hiddenChatIds
                                    toast("Moved ${ids.size} chat(s) to Secret Vault")
                                },
                                onOpenVaultClick = {
                                    pendingVaultChat = null
                                    if (vaultUnlocked) {
                                        navigate(AppRoute.SecretVault)
                                    } else if (prefs.vaultPin.isNotEmpty() && context is FragmentActivity && VaultBiometric.canAuthenticate(context)) {
                                        VaultBiometric.authenticate(
                                            activity = context,
                                            onSuccess = {
                                                vaultUnlocked = true
                                                navigate(AppRoute.SecretVault)
                                            },
                                            onFallbackPin = { showVaultPinDialog = true },
                                            onError = { showVaultPinDialog = true }
                                        )
                                    } else {
                                        showVaultPinDialog = true
                                    }
                                },
                                sortResetEpoch = chatsSortEpoch,
                                listState = chatsListState
                            )


            AppRoute.Contacts -> ContactsScreen(
                contacts = liveContacts,
                meInitials = meInitials,
                mePhotoPath = mePhotoPath,
                onSelectContact = { ct ->
                    scope.launch {
                        val existing = liveChats.firstOrNull { it.userIdLong == ct.userIdLong && it.userIdLong != 0L }
                        if (existing != null) {
                            if (hiddenChatIds.contains(existing.chatIdLong) && !vaultUnlocked) {
                                pendingVaultChat = existing
                                if (prefs.vaultPin.isNotEmpty() && context is FragmentActivity && VaultBiometric.canAuthenticate(context)) {
                                    VaultBiometric.authenticate(
                                        activity = context,
                                        onSuccess = {
                                            vaultUnlocked = true
                                            navigate(AppRoute.SecretVault)
                                            navigate(AppRoute.ChatThread(existing))
                                            pendingVaultChat = null
                                        },
                                        onFallbackPin = { showVaultPinDialog = true },
                                        onError = { showVaultPinDialog = true }
                                    )
                                } else {
                                    showVaultPinDialog = true
                                }
                            } else {
                                navigate(AppRoute.ChatThread(existing))
                            }
                        } else {
                            val chatId = TdBridge.openPrivateChat(backend.td, ct.userIdLong)
                            if (chatId != null) {
                                val item = liveChats.firstOrNull { it.chatIdLong == chatId } ?: ChatItem(
                                    id = chatId.toString(),
                                    name = ct.name,
                                    initials = ct.initials,
                                    avatarColor = ct.avatarColor,
                                    avatarTextColor = ct.avatarTextColor,
                                    preview = "",
                                    time = "",
                                    isOnline = ct.isOnline,
                                    photoPath = ct.photoPath,
                                    chatIdLong = chatId,
                                    userIdLong = ct.userIdLong
                                )
                                navigate(AppRoute.ChatThread(item))
                            } else {
                                toast("Could not open chat with ${ct.name}")
                            }
                        }
                    }
                },
                onSearchClick = { navigate(AppRoute.Search) },
                onSettingsClick = { navigate(AppRoute.SettingsHub) },
                onRefreshClick = {
                    scope.launch {
                        TdBridge.syncInitialChats(backend.td)
                        liveContacts = TdBridge.loadContacts(backend.td, tdState.users, tdState.files)
                        toast("Contacts synced")
                    }
                },
                onBack = { popBack() },
                listState = contactsListState
            )

            AppRoute.Search -> SearchScreen(
                query = searchQuery,
                chats = visibleChats + visibleArchivedChats,
                onSearchGlobal = { q ->
                    TdBridge.searchGlobalChats(backend.td, q, tdState.files)
                        .filterNot { hiddenChatIds.contains(it.chatIdLong) }
                },
                onQueryChange = { q ->
                    if (prefs.vaultPin.isNotEmpty() && q == prefs.vaultPin) {
                        searchQuery = ""
                        vaultUnlocked = true
                        if (backStack.lastOrNull() == AppRoute.Search) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                        navigate(AppRoute.SecretVault)
                    } else {
                        searchQuery = q
                    }
                },
                onChatClick = { navigate(AppRoute.ChatThread(it)) },
                onBack = { popBack() }
            )

            AppRoute.Archived -> ArchivedChatsScreen(
                archivedChats = visibleArchivedChats,
                onChatClick = { navigate(AppRoute.ChatThread(it)) },
                onUnarchive = { chat ->
                    TdBridge.unarchiveChat(backend.td, chat.chatIdLong)
                    toast("Unarchived ${chat.name}")
                },
                onBack = { popBack() }
            )

            AppRoute.SecretVault -> SecretVaultScreen(
                chats = hiddenChats,
                onChatClick = { navigate(AppRoute.ChatThread(it)) },
                onUnhideChats = { ids ->
                    prefs.unhideChats(ids)
                    hiddenChatIds = prefs.hiddenChatIds
                    toast("Moved ${ids.size} chat(s) back to Chats")
                },
                onPinChats = { ids, pin ->
                    ids.forEach { TdBridge.togglePin(backend.td, it, pin) }
                    toast(if (pin) "Pinned ${ids.size} chat(s)" else "Unpinned ${ids.size} chat(s)")
                },
                onMuteChats = { ids, mute ->
                    ids.forEach { TdBridge.muteChat(backend.td, it, if (mute) Int.MAX_VALUE else 0) }
                    toast(if (mute) "Muted ${ids.size} chat(s)" else "Unmuted ${ids.size} chat(s)")
                },
                onDeleteChats = { ids ->
                    ids.forEach { TdBridge.deleteChatHistory(backend.td, it) }
                    toast("Deleted history for ${ids.size} chat(s)")
                },
                onLockAndExit = {
                    vaultUnlocked = false
                    popBack()
                    toast("Secret Vault locked")
                }
            )

            is AppRoute.ChatThread -> {
                val liveChat = liveChats.firstOrNull { it.chatIdLong == route.chat.chatIdLong }
                    ?: archivedChats.firstOrNull { it.chatIdLong == route.chat.chatIdLong }
                    ?: route.chat

                ChatThreadScreen(
                    chat = liveChat,
                    messages = messages,
                    tdFiles = tdState.files,
                    composerText = composerText,
                    messageFontSizeSp = messageFontSizeSp,
                    onComposerChange = {
                        composerText = it
                        if (it.isNotBlank()) TdBridge.sendTyping(backend.td, liveChat.chatIdLong)
                    },
                    onSend = { text, replyTo ->
                        composerText = ""
                        scope.launch {
                            val sent = TdBridge.sendTextMessage(
                                td = backend.td,
                                chatId = liveChat.chatIdLong,
                                text = text,
                                replyToMsgId = replyTo?.msgIdLong ?: 0L
                            )
                            if (sent != null && messages.none { it.msgIdLong == sent.msgIdLong }) {
                                messages.add(sent)
                            }
                        }
                    },
                    onReact = { msg, emoji ->
                        TdBridge.addReaction(backend.td, liveChat.chatIdLong, msg.msgIdLong, emoji)
                        toast("Reacted $emoji")
                    },
                    onDelete = { msg ->
                        TdBridge.deleteMessages(backend.td, liveChat.chatIdLong, longArrayOf(msg.msgIdLong))
                        messages.removeAll { it.msgIdLong == msg.msgIdLong }
                        toast("Message deleted")
                    },
                    onDownloadFile = { fileId -> TdBridge.downloadFile(backend.td, fileId) },
                    onSendVoiceNote = { localPath, durationSec ->
                        scope.launch {
                            val sent = TdBridge.sendVoiceNoteMessage(backend.td, liveChat.chatIdLong, localPath, durationSec)
                            if (sent != null && messages.none { it.msgIdLong == sent.msgIdLong }) {
                                messages.add(sent)
                                toast("Voice note sent")
                            } else {
                                toast("Failed to send voice note")
                            }
                        }
                    },
                    onVotePoll = { msg, optIdx ->
                        TdBridge.votePoll(backend.td, liveChat.chatIdLong, msg.msgIdLong, optIdx)
                    },
                    onAttachClick = { showAttachSheet = true },
                    onOpenProfile = { navigate(AppRoute.ContactProfile(liveChat)) },
                    onSearchClick = { navigate(AppRoute.Search) },
                    onBack = { popBack() },
                    onToast = { toast(it) },
                    td = backend.td,
                    allChats = liveChats,
                    onSendRichOrScheduled = { text, replyTo, scheduleEpochSec, topicId ->
                        composerText = ""
                        scope.launch {
                            val ok = TdBridgeExtras.sendRichTextMessage(
                                td = backend.td,
                                chatId = liveChat.chatIdLong,
                                rawText = text,
                                replyToMsgId = replyTo?.msgIdLong ?: 0L,
                                scheduleEpochSec = scheduleEpochSec,
                                forumTopicId = topicId
                            )
                            if (ok && scheduleEpochSec == 0) {
                                val refreshed = TdBridge.loadChatHistory(backend.td, liveChat.chatIdLong, tdState.files)
                                if (refreshed.isNotEmpty()) {
                                    messages.clear()
                                    messages.addAll(refreshed)
                                }
                            }
                        }
                    }
                )
            }

            is AppRoute.ContactProfile -> {
                val liveChat = liveChats.firstOrNull { it.chatIdLong == route.chat.chatIdLong }
                    ?: archivedChats.firstOrNull { it.chatIdLong == route.chat.chatIdLong }
                    ?: route.chat

                ContactProfileScreen(
                    chat = liveChat,
                    onBack = { popBack() },
                    onSearchClick = { navigate(AppRoute.Search) },
                    onToggleMute = {
                        TdBridge.muteChat(backend.td, liveChat.chatIdLong, if (liveChat.isMuted) 0 else Int.MAX_VALUE)
                        toast(if (liveChat.isMuted) "Unmuted ${liveChat.name}" else "Muted ${liveChat.name}")
                    },
                    onTogglePin = {
                        TdBridge.togglePin(backend.td, liveChat.chatIdLong, !liveChat.isPinned)
                        toast(if (liveChat.isPinned) "Unpinned ${liveChat.name}" else "Pinned ${liveChat.name}")
                    },
                    onArchive = {
                        TdBridge.archiveChat(backend.td, liveChat.chatIdLong)
                        toast("Archived ${liveChat.name}")
                        popBack()
                    },
                    onClearHistory = {
                        TdBridge.deleteChatHistory(backend.td, liveChat.chatIdLong)
                        messages.clear()
                        toast("Cleared chat history")
                        popBack()
                    },
                    onToast = { toast(it) },
                    td = backend.td,
                    files = tdState.files,
                    isHiddenChat = hiddenChatIds.contains(liveChat.chatIdLong),
                    onToggleHideChat = {
                        val nowHidden = prefs.toggleHiddenChat(liveChat.chatIdLong)
                        hiddenChatIds = prefs.hiddenChatIds
                        toast(if (nowHidden) "Moved to Hidden Chats vault" else "Restored from Hidden Chats")
                        if (nowHidden) popBack()
                    },
                    onStartSecretChat = {
                        scope.launch {
                            val secretId = TdBridgeExtras.createSecretChat(backend.td, liveChat.userIdLong)
                            if (secretId != null) {
                                toast("Secret Chat started")
                                val secChat = liveChat.copy(
                                    id = secretId.toString(),
                                    chatIdLong = secretId,
                                    kind = ChatKind.Secret
                                )
                                navigate(AppRoute.ChatThread(secChat))
                            } else {
                                toast("Could not start Secret Chat")
                            }
                        }
                    }
                )
            }

            AppRoute.SettingsHub -> SettingsHubScreen(
                meName = meName,
                meInitials = meInitials,
                meSubtitle = meSubtitle,
                mePhotoPath = mePhotoPath,
                archivedCount = archivedChats.size,
                unreadCount = tdState.unread[LIST_MAIN]?.unmuted ?: liveChats.sumOf { it.unreadCount },
                selectedLanguage = selectedLanguage,
                passcodeEnabled = prefs.passcodePin.isNotEmpty(),
                savedAccounts = savedAccounts,
                activeAccountId = activeAccountId,
                onSwitchAccount = { id -> Accounts.switchTo(context, id) },
                onAddAccount = { Accounts.add(context) },
                onOpenArchived = { navigate(AppRoute.Archived) },
                onOpenContacts = { navigate(AppRoute.Contacts) },
                onMarkAllRead = {
                    val unreadPairs = tdState.lists[LIST_MAIN].orEmpty()
                        .filter { it.unread > 0 && it.lastMessageId != 0L }
                        .map { it.id to it.lastMessageId }
                    if (unreadPairs.isEmpty()) {
                        toast("All chats are already read")
                    } else {
                        TdBridge.markAllRead(backend.td, unreadPairs)
                        toast("Marked ${unreadPairs.size} chat(s) as read")
                    }
                },
                onOpenSub = { navigate(AppRoute.SettingsSub(it)) },
                onLogout = { TdBridge.logout(backend.td) },
                onBack = { popBack() },
                onOpenSavedMessages = {
                    scope.launch {
                        val savedId = TdBridge.openPrivateChat(backend.td, tdState.meId)
                        if (savedId != null) {
                            val existing = liveChats.firstOrNull { it.chatIdLong == savedId }
                            val chat = existing ?: ChatItem(
                                id = savedId.toString(),
                                name = "Saved Messages",
                                initials = "SM",
                                avatarColor = TdBridge.avatarColorsFor(savedId).first,
                                avatarTextColor = TdBridge.avatarColorsFor(savedId).second,
                                preview = "",
                                time = "",
                                chatIdLong = savedId,
                                kind = ChatKind.Saved
                            )
                            navigate(AppRoute.ChatThread(chat))
                        } else {
                            toast("Could not open Saved Messages")
                        }
                    }
                },
                starBalance = starBalance,
                isPremium = meUser?.premium ?: false,
                hiddenChatsCount = hiddenChats.size,
                connectionStateLabel = connectionStatus ?: "Connected",
                onForceSync = {
                    scope.launch { TdBridge.syncInitialChats(backend.td) }
                },
                onToast = { toast(it) }
            )

            is AppRoute.SettingsSub -> SettingsSubScreen(
                sub = route.sub,
                prefs = prefs,
                meName = meName,
                meUsername = meUser?.username.orEmpty(),
                mePhone = meUser?.phone.orEmpty(),
                savedAccounts = savedAccounts,
                activeAccountId = activeAccountId,
                onSwitchAccount = { id -> Accounts.switchTo(context, id) },
                onAddAccount = { Accounts.add(context) },
                isDark = isDark,
                onToggleDark = onToggleDark,
                accent = accent,
                onSelectAccent = onSelectAccent,
                compactDockEnabled = compactDockEnabled,
                onToggleCompactDock = {
                    compactDockEnabled = !compactDockEnabled
                    prefs.compactDockEnabled = compactDockEnabled
                },
                reducedMotion = reducedMotion,
                onToggleReducedMotion = onToggleReducedMotion,
                messageFontSizeSp = messageFontSizeSp,
                onMessageFontSizeChange = {
                    messageFontSizeSp = it
                    prefs.messageFontSizeSp = it
                },
                selectedLanguage = selectedLanguage,
                onSelectLanguage = {
                    selectedLanguage = it
                    prefs.selectedLanguage = it
                    toast("Language set to $it")
                },
                folderNames = liveFolders.map { it.first },
                onLoadSessions = { TdBridge.loadActiveSessions(backend.td) },
                onTerminateSession = { sid -> TdBridge.terminateSession(backend.td, sid) },
                onLoadStorageStats = { TdBridge.loadStorageStats(backend.td) },
                onOptimizeStorage = { TdBridge.optimizeStorage(backend.td) },
                onLoadPrivacyRules = { TdBridge.loadPrivacyRules(backend.td) },
                onSetPrivacyRule = { k, lvl -> TdBridge.setPrivacyRule(backend.td, k, lvl) },
                onLoadNotificationScopes = { TdBridge.loadNotificationScopes(backend.td) },
                onSetNotificationScope = { k, en -> TdBridge.setNotificationScope(backend.td, k, en) },
                onLogout = { TdBridge.logout(backend.td) },
                onToast = { toast(it) },
                onBack = { popBack() },
                td = backend.td,
                liveFolders = tdState.folders,
                hiddenChats = hiddenChats,
                onOpenHiddenChat = { hc -> navigate(AppRoute.ChatThread(hc)) },
                onUnhideChat = { cid ->
                    prefs.toggleHiddenChat(cid)
                    hiddenChatIds = prefs.hiddenChatIds
                    toast("Restored chat from Hidden Chats")
                },
                starBalance = starBalance,
                isPremium = meUser?.premium ?: false,
                allChats = liveChats + archivedChats,
                onSetPrivacyRuleWithExceptions = { k, lvl, allow, restrict ->
                    TdBridge.setPrivacyRule(backend.td, k, lvl, allow, restrict)
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (predictiveProgress > 0f && previousRoute != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 0.94f + (0.06f * predictiveProgress)
                        scaleX = s
                        scaleY = s
                        alpha = 0.65f + (0.35f * predictiveProgress)
                    }
            ) {
                RenderRoute(previousRoute)
            }
        }

        val fgCorner = (28f * predictiveProgress).dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f - (0.10f * predictiveProgress)
                    scaleX = scale
                    scaleY = scale
                    val dir = if (predictiveEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                    translationX = dir * predictiveProgress * 44.dp.toPx()
                    shape = RoundedCornerShape(fgCorner)
                    clip = predictiveProgress > 0f
                }
        ) {
            val spatialIntOffset = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
            val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    if (isForwardNav) {
                        (slideInHorizontally(spatialIntOffset) { it / 4 } + fadeIn(fastEffects))
                            .togetherWith(slideOutHorizontally(spatialIntOffset) { -it / 6 } + fadeOut(fastEffects))
                    } else {
                        (slideInHorizontally(spatialIntOffset) { -it / 5 } + fadeIn(fastEffects))
                            .togetherWith(slideOutHorizontally(spatialIntOffset) { it / 4 } + fadeOut(fastEffects))
                    }
                },
                label = "pixelgram_route_transition"
            ) { route ->
                RenderRoute(route)
            }
        }

        SnackbarHost(
            hostState = snackbarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 84.dp)
        )

        if (showDiagnosticsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showDiagnosticsSheet = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(extra.statusConnected)
                        )
                        Text(
                            text = "pixelGram TDLib Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Account: $meName ($meSubtitle)", style = MaterialTheme.typography.bodySmall)
                            Text("Chats synced: ${liveChats.size} main · ${archivedChats.size} archived", style = MaterialTheme.typography.bodySmall)
                            Text("Folders synced: ${tdState.folders.size}", style = MaterialTheme.typography.bodySmall)
                            Text("Design System: Material 3 Expressive (28dp sheet · 22dp/4dp bubbles)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        // Live Attach Sheet (Photo, File, Poll)
        if (showAttachSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAttachSheet = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Share to Chat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .bouncyPress(0.93f),
                            shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = {
                                showAttachSheet = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = "Photo", tint = MaterialTheme.colorScheme.primary)
                                Text("Photo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .bouncyPress(0.93f),
                            shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = {
                                showAttachSheet = false
                                documentPickerLauncher.launch(arrayOf("*/*"))
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Description, contentDescription = "File", tint = MaterialTheme.colorScheme.primary)
                                Text("File", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .bouncyPress(0.93f),
                            shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = {
                                showAttachSheet = false
                                showPollDialog = true
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Poll, contentDescription = "Poll", tint = MaterialTheme.colorScheme.primary)
                                Text("Poll", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        // Live Telegram Poll Composer Dialog
        if (showPollDialog && activeChatId != 0L) {
            var question by remember { mutableStateOf("") }
            var opt1 by remember { mutableStateOf("") }
            var opt2 by remember { mutableStateOf("") }
            var opt3 by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showPollDialog = false },
                title = { Text("Create Poll") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            label = { Text("Question") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = opt1,
                            onValueChange = { opt1 = it },
                            label = { Text("Option 1") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = opt2,
                            onValueChange = { opt2 = it },
                            label = { Text("Option 2") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = opt3,
                            onValueChange = { opt3 = it },
                            label = { Text("Option 3 (optional)") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val opts = listOf(opt1, opt2, opt3).filter { it.isNotBlank() }
                            if (question.isNotBlank() && opts.size >= 2) {
                                showPollDialog = false
                                scope.launch {
                                    val sent = TdBridge.sendPollMessage(backend.td, activeChatId, question, opts)
                                    if (sent != null && messages.none { it.msgIdLong == sent.msgIdLong }) {
                                        messages.add(sent)
                                    }
                                    toast("Poll sent")
                                }
                            } else {
                                toast("Enter a question and at least 2 options")
                            }
                        }
                    ) {
                        Text("Send Poll")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPollDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showVaultPinDialog) {
            val isSetup = prefs.vaultPin.isEmpty()
            var pinAttempt by remember(showVaultPinDialog) { mutableStateOf("") }
            var pinError by remember(showVaultPinDialog) { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = {
                    showVaultPinDialog = false
                    pendingVaultChat = null
                },
                icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                title = { Text(if (isSetup) "Create Secret Vault PIN" else "Unlock Secret Vault") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (isSetup) {
                                "Set a 4–6 digit PIN for your Secret Vault. Hidden chats stay completely invisible until unlocked."
                            } else {
                                "Enter your Vault PIN to access your hidden chats."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = pinAttempt,
                            onValueChange = {
                                pinAttempt = it.filter(Char::isDigit).take(6)
                                pinError = false
                                if (!isSetup && pinAttempt == prefs.vaultPin) {
                                    vaultUnlocked = true
                                    showVaultPinDialog = false
                                    navigate(AppRoute.SecretVault)
                                    pendingVaultChat?.let { target ->
                                        navigate(AppRoute.ChatThread(target))
                                        pendingVaultChat = null
                                    }
                                }
                            },
                            label = { Text(if (isSetup) "New Vault PIN (4–6 digits)" else "Vault PIN") },
                            singleLine = true,
                            isError = pinError,
                            supportingText = if (pinError) {
                                { Text(if (isSetup) "Enter at least 4 digits" else "Incorrect Vault PIN") }
                            } else null,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (isSetup) {
                                if (pinAttempt.length >= 4) {
                                    prefs.vaultPin = pinAttempt
                                    vaultUnlocked = true
                                    showVaultPinDialog = false
                                    navigate(AppRoute.SecretVault)
                                    toast("Secret Vault PIN created")
                                } else {
                                    pinError = true
                                }
                            } else {
                                if (pinAttempt == prefs.vaultPin) {
                                    vaultUnlocked = true
                                    showVaultPinDialog = false
                                    navigate(AppRoute.SecretVault)
                                    pendingVaultChat?.let { target ->
                                        navigate(AppRoute.ChatThread(target))
                                        pendingVaultChat = null
                                    }
                                } else {
                                    pinError = true
                                }
                            }
                        }
                    ) {
                        Text(if (isSetup) "Create & Open" else "Unlock")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showVaultPinDialog = false
                            pendingVaultChat = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

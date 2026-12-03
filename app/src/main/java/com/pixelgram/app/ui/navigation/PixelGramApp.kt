package com.pixelgram.app.ui.navigation

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.auth.AuthStep
import com.pixelgram.app.backend.PixelBackend
import com.pixelgram.app.backend.TdBridge
import com.pixelgram.app.backend.TdBridge.toChatItem
import com.pixelgram.app.backend.TdBridge.toChatMessage
import com.pixelgram.app.td.LIST_MAIN
import com.pixelgram.app.td.folderKey
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.components.ContextMenuEntry
import com.pixelgram.app.ui.components.ContextMenuRequest
import com.pixelgram.app.ui.components.DockRightMode
import com.pixelgram.app.ui.components.DockSpec
import com.pixelgram.app.ui.components.LayeredContextMenuOverlay
import com.pixelgram.app.ui.components.PersistentZeroSumDock
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.ContactItem
import com.pixelgram.app.ui.screens.AuthScreen
import com.pixelgram.app.ui.screens.ChatThreadScreen
import com.pixelgram.app.ui.screens.ChatsScreen
import com.pixelgram.app.ui.screens.ContactProfileScreen
import com.pixelgram.app.ui.screens.ContactsScreen
import com.pixelgram.app.ui.screens.SearchScreen
import com.pixelgram.app.ui.screens.SettingsHubScreen
import com.pixelgram.app.ui.screens.SettingsSubRoute
import com.pixelgram.app.ui.screens.SettingsSubScreen
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens
import com.pixelgram.app.ui.theme.PixelAccent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

sealed class AppRoute {
    data object RootTabs : AppRoute()
    data object Search : AppRoute()
    data class ChatThread(val chat: ChatItem) : AppRoute()
    data class ContactProfile(val chat: ChatItem) : AppRoute()
    data object SettingsHub : AppRoute()
    data class SettingsSub(val sub: SettingsSubRoute) : AppRoute()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PixelGramApp(
    backend: PixelBackend,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit
) {
    val authUi by backend.auth.state.collectAsState()
    if (authUi.step != AuthStep.Ready) {
        AuthScreen(ui = authUi, auth = backend.auth, td = backend.td)
        return
    }

    val tdState by backend.store.snapshot.collectAsState()
    val clipboard = LocalClipboardManager.current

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

    val liveFolders = remember(liveChats, tdState.folders, tdState.lists) {
        buildList {
            add("All" to liveChats.size)
            add("Unread" to liveChats.count { it.unreadCount > 0 })
            tdState.folders.forEach { folder ->
                val count = tdState.lists[folderKey(folder.id)].orEmpty().size
                add(folder.title to count)
            }
        }
    }

    val unreadCount = tdState.unread[LIST_MAIN]?.unmuted ?: liveChats.sumOf { it.unreadCount }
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
            append("+${meUser?.phone}")
        }
        if (isEmpty()) append("Connected via TDLib")
    }
    val mePhotoPath = meUser?.localPhoto ?: meUser?.photoFileId?.let { tdState.files[it] }

    val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.RootTabs) }
    val currentRoute = backStack.last()
    val previousRoute = if (backStack.size > 1) backStack[backStack.size - 2] else null
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

    val messages = remember { mutableStateListOf<ChatMessage>() }
    val activeChatId = (currentRoute as? AppRoute.ChatThread)?.chat?.chatIdLong ?: 0L

    DisposableEffect(activeChatId) {
        if (activeChatId != 0L) {
            val row = tdState.lists[LIST_MAIN]?.firstOrNull { it.id == activeChatId }
            TdBridge.openChat(backend.td, activeChatId, row?.lastMessageId ?: 0L)
        }
        onDispose {
            if (activeChatId != 0L) TdBridge.closeChat(backend.td, activeChatId)
        }
    }

    LaunchedEffect(activeChatId) {
        messages.clear()
        if (activeChatId != 0L) {
            messages.addAll(TdBridge.loadChatHistory(backend.td, activeChatId))
            backend.td.updates.collect { upd ->
                when (upd) {
                    is TdApi.UpdateNewMessage -> if (upd.message.chatId == activeChatId) {
                        val mapped = upd.message.toChatMessage()
                        if (messages.none { it.msgIdLong == mapped.msgIdLong }) {
                            messages.add(mapped)
                        }
                    }
                    is TdApi.UpdateMessageSendSucceeded -> if (upd.message.chatId == activeChatId) {
                        val mapped = upd.message.toChatMessage()
                        val idx = messages.indexOfFirst { it.msgIdLong == upd.oldMessageId }
                        if (idx >= 0) messages[idx] = mapped else if (messages.none { it.msgIdLong == mapped.msgIdLong }) messages.add(mapped)
                    }
                    is TdApi.UpdateDeleteMessages -> if (upd.chatId == activeChatId && upd.isPermanent) {
                        val deletedSet = upd.messageIds.toSet()
                        messages.removeAll { it.msgIdLong in deletedSet }
                    }
                }
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var composerText by remember { mutableStateOf("") }
    var compactDockEnabled by remember { mutableStateOf(true) }
    var isDockCompact by remember { mutableStateOf(false) }
    var messageFontSizeSp by remember { mutableFloatStateOf(14f) }
    var selectedLanguage by remember { mutableStateOf("System") }

    var predictiveProgress by remember { mutableFloatStateOf(0f) }
    var predictiveDir by remember { mutableIntStateOf(1) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var menuRequest by remember { mutableStateOf<ContextMenuRequest?>(null) }

    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun toast(msg: String) {
        scope.launch {
            snackbarHost.currentSnackbarData?.dismiss()
            snackbarHost.showSnackbar(msg)
        }
    }

    var isForwardNav by remember { mutableStateOf(true) }

    fun navigate(route: AppRoute) {
        isDockCompact = false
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

    PredictiveBackHandler(enabled = backStack.size > 1) { progressFlow ->
        try {
            progressFlow.collect { event ->
                predictiveProgress = event.progress.coerceIn(0f, 1f)
                predictiveDir = if (event.swipeEdge == BackEventCompat.EDGE_RIGHT) -1 else 1
            }
            popBack()
        } catch (_: CancellationException) {
            // Cancelled back gesture
        } finally {
            predictiveProgress = 0f
        }
    }

    fun dockSpecFor(route: AppRoute): DockSpec = when (route) {
        AppRoute.RootTabs -> DockSpec(0f, 0f, 263f, 9f, 52f, 0f, pagerState.currentPage.toFloat(), 1f, 0f, 0f, 0f, DockRightMode.SEARCH)
        AppRoute.Search -> DockSpec(52f, 8f, 204f, 8f, 52f, 1f, 0f, 0f, 1f, 0f, 0f, DockRightMode.CLEAR)
        is AppRoute.ChatThread -> DockSpec(52f, 8f, 204f, 8f, 52f, 0f, 0f, 0f, 0f, 1f, 0f, DockRightMode.VOICE_SEND)
        is AppRoute.ContactProfile -> DockSpec(52f, 8f, 164f, 8f, 92f, 0f, 0f, 0f, 0f, 0f, 1f, DockRightMode.PROFILE_TWO, "Message ${route.chat.name.substringBefore(" ")}")
        AppRoute.SettingsHub -> DockSpec(52f, 8f, 204f, 8f, 52f, 0f, 0f, 0f, 0f, 0f, 1f, DockRightMode.SETTINGS_MORE, "Profile & Settings")
        is AppRoute.SettingsSub -> DockSpec(52f, 8f, 264f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, DockRightMode.NONE, route.sub.title)
    }

    @Composable
    fun RenderRoute(route: AppRoute) {
        when (route) {
            AppRoute.RootTabs -> HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                if (page == 0) {
                    ChatsScreen(
                        chats = liveChats,
                        folders = liveFolders,
                        compactDockEnabled = compactDockEnabled,
                        isDockCompact = isDockCompact,
                        onCompactChange = { isDockCompact = it },
                        onOpenChat = { navigate(AppRoute.ChatThread(it)) },
                        onLongPressChat = { chat, rect ->
                            menuRequest = ContextMenuRequest(
                                caption = chat.name,
                                anchorBounds = rect,
                                entries = listOf(
                                    ContextMenuEntry(if (chat.isPinned) "Unpin chat" else "Pin chat", Icons.Rounded.PushPin) {
                                        TdBridge.togglePin(backend.td, chat.chatIdLong, !chat.isPinned)
                                        toast(if (chat.isPinned) "Unpinned ${chat.name}" else "Pinned ${chat.name}")
                                    },
                                    ContextMenuEntry("Mute", Icons.Rounded.NotificationsOff, subItems = listOf(
                                        ContextMenuEntry("For 1 hour") {
                                            TdBridge.muteChat(backend.td, chat.chatIdLong, 3600)
                                            toast("Muted 1h")
                                        },
                                        ContextMenuEntry("For 8 hours") {
                                            TdBridge.muteChat(backend.td, chat.chatIdLong, 28800)
                                            toast("Muted 8h")
                                        },
                                        ContextMenuEntry("Forever") {
                                            TdBridge.muteChat(backend.td, chat.chatIdLong, Int.MAX_VALUE)
                                            toast("Muted forever")
                                        }
                                    )),
                                    ContextMenuEntry("Archive chat", Icons.Rounded.Folder) {
                                        TdBridge.archiveChat(backend.td, chat.chatIdLong)
                                        toast("Archived ${chat.name}")
                                    },
                                    ContextMenuEntry("Delete history", Icons.Rounded.DeleteOutline, isDanger = true) {
                                        TdBridge.deleteChatHistory(backend.td, chat.chatIdLong)
                                        toast("Cleared ${chat.name}")
                                    }
                                )
                            )
                        },
                        onOpenProfileSettings = { navigate(AppRoute.SettingsHub) },
                        onNewChatClick = { scope.launch { pagerState.animateScrollToPage(1) } }
                    )
                } else {
                    ContactsScreen(
                        contacts = liveContacts,
                        compactDockEnabled = compactDockEnabled,
                        onCompactChange = { isDockCompact = it },
                        onSelectContact = { c ->
                            scope.launch {
                                val chatId = TdBridge.openPrivateChat(backend.td, c.userIdLong) ?: c.userIdLong
                                navigate(
                                    AppRoute.ChatThread(
                                        ChatItem(
                                            id = chatId.toString(),
                                            name = c.name,
                                            initials = c.initials,
                                            avatarColor = c.avatarColor,
                                            avatarTextColor = c.avatarTextColor,
                                            preview = "",
                                            time = "now",
                                            unreadCount = 0,
                                            isOnline = c.isOnline,
                                            photoPath = c.photoPath,
                                            chatIdLong = chatId
                                        )
                                    )
                                )
                            }
                        },
                        onLongPressContact = { c, rect ->
                            menuRequest = ContextMenuRequest(
                                caption = c.name,
                                anchorBounds = rect,
                                entries = listOf(
                                    ContextMenuEntry("Open chat", Icons.Rounded.Lock) {
                                        scope.launch {
                                            val chatId = TdBridge.openPrivateChat(backend.td, c.userIdLong) ?: return@launch
                                            navigate(AppRoute.ChatThread(ChatItem(chatId.toString(), c.name, c.initials, c.avatarColor, c.avatarTextColor, "", "now", 0, c.isOnline, photoPath = c.photoPath, chatIdLong = chatId)))
                                        }
                                    }
                                )
                            )
                        },
                        onMenuClick = { rect ->
                            menuRequest = ContextMenuRequest(
                                caption = "Contacts",
                                anchorBounds = rect,
                                entries = listOf(
                                    ContextMenuEntry("Refresh contacts") {
                                        scope.launch {
                                            liveContacts = TdBridge.loadContacts(backend.td, tdState.users, tdState.files)
                                            toast("Contacts refreshed")
                                        }
                                    }
                                )
                            )
                        },
                        onOpenProfileSettings = { navigate(AppRoute.SettingsHub) }
                    )
                }
            }

            AppRoute.Search -> SearchScreen(
                query = searchQuery,
                chats = liveChats,
                onSelectChat = { navigate(AppRoute.ChatThread(it)) }
            )

            is AppRoute.ChatThread -> ChatThreadScreen(
                chat = route.chat,
                messages = messages,
                messageFontSizeSp = messageFontSizeSp,
                onOpenProfile = { navigate(AppRoute.ContactProfile(route.chat)) },
                onCallClick = { toast("Voice calls coming soon") },
                onMenuClick = { rect ->
                    menuRequest = ContextMenuRequest(
                        caption = route.chat.name,
                        anchorBounds = rect,
                        entries = listOf(
                            ContextMenuEntry("View profile") { navigate(AppRoute.ContactProfile(route.chat)) },
                            ContextMenuEntry("Mute", Icons.Rounded.NotificationsOff, subItems = listOf(
                                ContextMenuEntry("For 1 hour") {
                                    TdBridge.muteChat(backend.td, route.chat.chatIdLong, 3600)
                                    toast("Muted 1h")
                                },
                                ContextMenuEntry("Forever") {
                                    TdBridge.muteChat(backend.td, route.chat.chatIdLong, Int.MAX_VALUE)
                                    toast("Muted forever")
                                }
                            )),
                            ContextMenuEntry("Clear history", Icons.Rounded.DeleteOutline, isDanger = true) {
                                TdBridge.deleteChatHistory(backend.td, route.chat.chatIdLong)
                                messages.clear()
                                toast("History cleared")
                            }
                        )
                    )
                },
                onLongPressMessage = { msg, rect ->
                    menuRequest = ContextMenuRequest(
                        caption = msg.time.ifBlank { "Message" },
                        anchorBounds = rect,
                        entries = listOf(
                            ContextMenuEntry("Reply", Icons.Rounded.Reply) { toast("Replying...") },
                            ContextMenuEntry("Copy text", Icons.Rounded.ContentCopy) {
                                clipboard.setText(AnnotatedString(msg.text))
                                toast("Copied")
                            },
                            ContextMenuEntry("Delete", Icons.Rounded.DeleteOutline, isDanger = true) {
                                if (msg.msgIdLong != 0L) {
                                    TdBridge.deleteMessages(backend.td, route.chat.chatIdLong, longArrayOf(msg.msgIdLong))
                                }
                                messages.remove(msg)
                                toast("Deleted")
                            }
                        )
                    )
                }
            )

            is AppRoute.ContactProfile -> ContactProfileScreen(
                chat = route.chat,
                onMessageClick = { navigate(AppRoute.ChatThread(route.chat)) },
                onActionToast = { toast(it) }
            )

            AppRoute.SettingsHub -> SettingsHubScreen(
                selectedLanguage = selectedLanguage,
                meName = meName,
                meSubtitle = meSubtitle,
                meInitials = meInitials,
                mePhotoPath = mePhotoPath,
                onOpenSubPage = { navigate(AppRoute.SettingsSub(it)) },
                onActionToast = { toast(it) }
            )

            is AppRoute.SettingsSub -> SettingsSubScreen(
                route = route.sub,
                isDark = isDark,
                onToggleDark = onToggleDark,
                accent = accent,
                onSelectAccent = onSelectAccent,
                compactDockEnabled = compactDockEnabled,
                onToggleCompactDock = { compactDockEnabled = !compactDockEnabled },
                messageFontSizeSp = messageFontSizeSp,
                onMessageFontSizeChange = { messageFontSizeSp = it },
                selectedLanguage = selectedLanguage,
                onSelectLanguage = {
                    selectedLanguage = it
                    toast("Language: $it")
                },
                onActionToast = { toast(it) }
            )
        }
    }

    val p = predictiveProgress
    val eased = 1f - (1f - p).pow(1.45f)
    val liveTabPos = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        AmbientTopMeshGlow(modifier = Modifier.fillMaxSize())

        if (p > 0.002f && previousRoute != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 0.94f + eased * 0.06f
                        scaleX = s
                        scaleY = s
                        translationX = -predictiveDir * (1f - eased) * 16.dp.toPx()
                        alpha = 0.72f + eased * 0.28f
                    }
            ) {
                RenderRoute(previousRoute)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 1f - eased * 0.11f
                    scaleX = s
                    scaleY = s
                    translationX = predictiveDir * eased * 26.dp.toPx()
                    shape = RoundedCornerShape(min(28f, eased * 32f).dp)
                    clip = p > 0.002f
                    alpha = if (p < 0.62f) 1f - p * 0.12f else max(0f, 1f - (p - 0.52f) * 2.1f)
                }
        ) {
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    val dir = if (isForwardNav) 1 else -1
                    (slideInHorizontally(MotionTokens.spatial()) { fullW -> dir * (fullW / 4) } +
                        scaleIn(MotionTokens.spatial(), initialScale = if (isForwardNav) 0.95f else 0.97f) +
                        fadeIn(MotionTokens.effects()))
                        .togetherWith(
                            slideOutHorizontally(MotionTokens.spatial()) { fullW -> -dir * (fullW / 5) } +
                                scaleOut(MotionTokens.spatial(), targetScale = 0.96f) +
                                fadeOut(MotionTokens.effects())
                        )
                },
                label = "routeTransition"
            ) { route ->
                RenderRoute(route)
            }
        }

        // Single Root-Mounted Zero-Sum 324dp Dock
        PersistentZeroSumDock(
            currentSpec = dockSpecFor(currentRoute),
            previousSpec = previousRoute?.let { dockSpecFor(it) },
            predictiveBackProgress = predictiveProgress,
            livePagerTabPos = if (currentRoute == AppRoute.RootTabs) liveTabPos else null,
            isRootTab = currentRoute == AppRoute.RootTabs,
            isScrolledCompact = isDockCompact,
            unreadCount = unreadCount,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            composerText = composerText,
            onComposerTextChange = { composerText = it },
            onSelectTab = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
            onOpenSearch = { navigate(AppRoute.Search) },
            onBack = { popBack() },
            onSendMessage = {
                val txt = composerText.trim()
                val chatId = (currentRoute as? AppRoute.ChatThread)?.chat?.chatIdLong ?: 0L
                if (txt.isNotEmpty() && chatId != 0L) {
                    composerText = ""
                    scope.launch {
                        val sent = TdBridge.sendTextMessage(backend.td, chatId, txt)
                        if (sent != null && messages.none { it.msgIdLong == sent.msgIdLong }) {
                            messages.add(sent)
                        }
                    }
                } else {
                    toast("Hold to record voice message")
                }
            },
            onAttachClick = { showAttachSheet = true },
            onProfileCallClick = {
                val prof = currentRoute as? AppRoute.ContactProfile
                if (prof != null) toast("Voice calls coming soon")
            },
            onRightMenuClick = { rect ->
                when (currentRoute) {
                    AppRoute.SettingsHub -> {
                        menuRequest = ContextMenuRequest(
                            caption = "Account",
                            anchorBounds = rect,
                            entries = listOf(
                                ContextMenuEntry("Edit profile") { navigate(AppRoute.SettingsSub(SettingsSubRoute.ACCOUNT)) },
                                ContextMenuEntry("Log out", isDanger = true) {
                                    TdBridge.logout(backend.td)
                                    toast("Logging out...")
                                }
                            )
                        )
                    }
                    is AppRoute.ContactProfile -> {
                        menuRequest = ContextMenuRequest(
                            caption = currentRoute.chat.name,
                            anchorBounds = rect,
                            entries = listOf(
                                ContextMenuEntry("Mute", Icons.Rounded.NotificationsOff) {
                                    TdBridge.muteChat(backend.td, currentRoute.chat.chatIdLong, Int.MAX_VALUE)
                                    toast("Muted")
                                },
                                ContextMenuEntry("Clear history", isDanger = true) {
                                    TdBridge.deleteChatHistory(backend.td, currentRoute.chat.chatIdLong)
                                    toast("Cleared")
                                }
                            )
                        )
                    }
                    else -> Unit
                }
            },
            onTitleClick = {
                val prof = currentRoute as? AppRoute.ContactProfile
                if (prof != null) navigate(AppRoute.ChatThread(prof.chat))
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        LayeredContextMenuOverlay(
            request = menuRequest,
            onDismiss = { menuRequest = null }
        )

        if (showAttachSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAttachSheet = false },
                containerColor = LocalPixelColors.current.cardSurface
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Text("Attach", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("Gallery", "File", "Location", "Contact").forEach { item ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(LocalPixelColors.current.elevatedSurface)
                                    .clickable {
                                        showAttachSheet = false
                                        toast("Selected $item")
                                    }
                                    .padding(vertical = 15.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 72.dp, start = 24.dp, end = 24.dp)
        ) { data ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                border = BorderStroke(1.dp, LocalPixelColors.current.pillOutline),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = data.visuals.message,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.components.ContextMenuEntry
import com.pixelgram.app.ui.components.ContextMenuRequest
import com.pixelgram.app.ui.components.DockRightMode
import com.pixelgram.app.ui.components.DockSpec
import com.pixelgram.app.ui.components.LayeredContextMenuOverlay
import com.pixelgram.app.ui.components.PersistentZeroSumDock
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.SampleData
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
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit
) {
    val backStack = remember { mutableStateListOf<AppRoute>(AppRoute.RootTabs) }
    val currentRoute = backStack.last()
    val previousRoute = if (backStack.size > 1) backStack[backStack.size - 2] else null
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

    val messages = remember { mutableStateListOf(*SampleData.initialMessages.toTypedArray()) }
    var searchQuery by remember { mutableStateOf("") }
    var composerText by remember { mutableStateOf("") }
    var compactDockEnabled by remember { mutableStateOf(true) }
    var isDockCompact by remember { mutableStateOf(false) }
    var messageFontSizeSp by remember { mutableFloatStateOf(13.5f) }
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
                        chats = SampleData.chats,
                        compactDockEnabled = compactDockEnabled,
                        isDockCompact = isDockCompact,
                        onCompactChange = { isDockCompact = it },
                        onOpenChat = { navigate(AppRoute.ChatThread(it)) },
                        onLongPressChat = { chat, rect ->
                            menuRequest = ContextMenuRequest(
                                caption = chat.name,
                                anchorBounds = rect,
                                entries = listOf(
                                    ContextMenuEntry("Pin chat", Icons.Rounded.PushPin) { toast("Pinned ${chat.name}") },
                                    ContextMenuEntry("Mute", Icons.Rounded.NotificationsOff, subItems = listOf(
                                        ContextMenuEntry("For 1 hour") { toast("Muted 1h") },
                                        ContextMenuEntry("For 8 hours") { toast("Muted 8h") },
                                        ContextMenuEntry("Forever") { toast("Muted forever") }
                                    )),
                                    ContextMenuEntry("Move to folder", Icons.Rounded.Folder, subItems = listOf(
                                        ContextMenuEntry("Personal") { toast("Moved to Personal") },
                                        ContextMenuEntry("Work") { toast("Moved to Work") },
                                        ContextMenuEntry("Archive") { toast("Archived") }
                                    )),
                                    ContextMenuEntry("Hide chat", Icons.Rounded.Lock) { toast("Hidden") },
                                    ContextMenuEntry("Delete chat", Icons.Rounded.DeleteOutline, isDanger = true) { toast("Deleted") }
                                )
                            )
                        },
                        onOpenProfileSettings = { navigate(AppRoute.SettingsHub) },
                        onNewChatClick = { scope.launch { pagerState.animateScrollToPage(1) } }
                    )
                } else {
                    ContactsScreen(
                        contacts = SampleData.contacts,
                        compactDockEnabled = compactDockEnabled,
                        onCompactChange = { isDockCompact = it },
                        onSelectContact = { c ->
                            navigate(AppRoute.ChatThread(ChatItem(c.id, c.name, c.initials, c.avatarColor, c.avatarTextColor, "", "now", 0, c.isOnline)))
                        },
                        onLongPressContact = { c, rect ->
                            menuRequest = ContextMenuRequest(
                                caption = c.name,
                                anchorBounds = rect,
                                entries = listOf(
                                    ContextMenuEntry("Secret chat", Icons.Rounded.Lock) { toast("Secret chat") },
                                    ContextMenuEntry("Delete contact", Icons.Rounded.DeleteOutline, isDanger = true) { toast("Removed") }
                                )
                            )
                        },
                        onMenuClick = { rect ->
                            menuRequest = ContextMenuRequest(
                                caption = "Contacts",
                                anchorBounds = rect,
                                entries = listOf(
                                    ContextMenuEntry("Sort by last seen") { toast("Sorted by last seen") },
                                    ContextMenuEntry("Sync contacts") { toast("Synced") }
                                )
                            )
                        },
                        onOpenProfileSettings = { navigate(AppRoute.SettingsHub) }
                    )
                }
            }

            AppRoute.Search -> SearchScreen(
                query = searchQuery,
                chats = SampleData.chats,
                onSelectChat = { navigate(AppRoute.ChatThread(it)) }
            )

            is AppRoute.ChatThread -> ChatThreadScreen(
                chat = route.chat,
                messages = messages,
                messageFontSizeSp = messageFontSizeSp,
                onOpenProfile = { navigate(AppRoute.ContactProfile(route.chat)) },
                onCallClick = { toast("Calling ${route.chat.name}...") },
                onMenuClick = { rect ->
                    menuRequest = ContextMenuRequest(
                        caption = route.chat.name,
                        anchorBounds = rect,
                        entries = listOf(
                            ContextMenuEntry("View profile") { navigate(AppRoute.ContactProfile(route.chat)) },
                            ContextMenuEntry("Mute", Icons.Rounded.NotificationsOff, subItems = listOf(
                                ContextMenuEntry("For 1 hour") { toast("Muted 1h") },
                                ContextMenuEntry("Forever") { toast("Muted forever") }
                            )),
                            ContextMenuEntry("Clear history", Icons.Rounded.DeleteOutline, isDanger = true) { toast("History cleared") }
                        )
                    )
                },
                onLongPressMessage = { msg, rect ->
                    menuRequest = ContextMenuRequest(
                        caption = "Today, ${msg.time}",
                        anchorBounds = rect,
                        entries = listOf(
                            ContextMenuEntry("Reply", Icons.Rounded.Reply) { toast("Replying...") },
                            ContextMenuEntry("Forward to", Icons.Rounded.Forward, subItems = listOf(
                                ContextMenuEntry("Saved Messages") { toast("Forwarded to Saved Messages") },
                                ContextMenuEntry("Rohan Verma") { toast("Forwarded to Rohan") }
                            )),
                            ContextMenuEntry("Copy text", Icons.Rounded.ContentCopy) { toast("Copied") },
                            ContextMenuEntry("Delete", Icons.Rounded.DeleteOutline, isDanger = true) {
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
            unreadCount = 16,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            composerText = composerText,
            onComposerTextChange = { composerText = it },
            onSelectTab = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
            onOpenSearch = { navigate(AppRoute.Search) },
            onBack = { popBack() },
            onSendMessage = {
                val txt = composerText.trim()
                if (txt.isNotEmpty()) {
                    messages.add(ChatMessage("m${System.currentTimeMillis()}", true, txt, "now"))
                    composerText = ""
                } else toast("Hold to record voice message")
            },
            onAttachClick = { showAttachSheet = true },
            onProfileCallClick = {
                val prof = currentRoute as? AppRoute.ContactProfile
                if (prof != null) toast("Calling ${prof.chat.name}...")
            },
            onRightMenuClick = { rect ->
                when (currentRoute) {
                    AppRoute.SettingsHub -> {
                        menuRequest = ContextMenuRequest(
                            caption = "Account",
                            anchorBounds = rect,
                            entries = listOf(
                                ContextMenuEntry("Edit profile") { navigate(AppRoute.SettingsSub(SettingsSubRoute.ACCOUNT)) },
                                ContextMenuEntry("Switch account", subItems = listOf(
                                    ContextMenuEntry("@sumitdev (Active)") { toast("Already active") },
                                    ContextMenuEntry("+ Add account") { toast("Add account") }
                                )),
                                ContextMenuEntry("Log out", isDanger = true) { toast("Log out") }
                            )
                        )
                    }
                    is AppRoute.ContactProfile -> {
                        menuRequest = ContextMenuRequest(
                            caption = currentRoute.chat.name,
                            anchorBounds = rect,
                            entries = listOf(
                                ContextMenuEntry("Share contact") { toast("Shared") },
                                ContextMenuEntry("Block user", isDanger = true) { toast("Blocked") }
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

        // Anchored Layered Context Menu Overlay (with drag-to-select & dwell-to-expand)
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

        // Compact Floating Pill Toast cleanly above the bottom dock (never overlaps top header!)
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

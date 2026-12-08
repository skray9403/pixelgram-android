package com.pixelgram.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.td.ChatKind
import com.pixelgram.app.ui.components.PixelAvatar
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.PixelRadii
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
fun ChatsScreen(
    chats: List<ChatItem>,
    folders: List<Pair<String, Int>>,
    archivedCount: Int,
    meInitials: String,
    mePhotoPath: String?,
    connectionStatus: String? = null,
    onSyncClick: () -> Unit = {},
    onChatClick: (ChatItem) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onArchivedClick: () -> Unit,
    onDiagnosticsClick: () -> Unit,
    onPinChats: (Set<Long>, Boolean) -> Unit,
    onMuteChats: (Set<Long>, Boolean) -> Unit,
    onArchiveChats: (Set<Long>) -> Unit,
    onDeleteChats: (Set<Long>) -> Unit,
    onHideChats: (Set<Long>) -> Unit = {},
    onOpenVaultClick: () -> Unit = {},
    sortResetEpoch: Int = 0,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val folderTabs = remember(folders) { folders.ifEmpty { listOf("All" to 0) } }
    val folderPagerState = rememberPagerState(initialPage = 0, pageCount = { folderTabs.size })
    val activeFolder = folderTabs.getOrNull(folderPagerState.currentPage)?.first ?: "All"
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val inSelectionMode = selectedIds.isNotEmpty()
    val haptic = LocalHapticFeedback.current
    val extra = LocalPixelColors.current
    val scope = rememberCoroutineScope()

    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 90
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1:1 WhatsFork surfaceContainer Top Chrome (smoothly morphs into Selection Bar)
            val topBarEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
            AnimatedContent(
                targetState = inSelectionMode,
                transitionSpec = {
                    fadeIn(topBarEffectsSpec) togetherWith
                        fadeOut(topBarEffectsSpec)
                },
                label = "chats_top_bar"
            ) { selecting ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selecting) {
                        val selectedChats = chats.filter { it.chatIdLong in selectedIds }
                        val allPinned = selectedChats.isNotEmpty() && selectedChats.all { it.isPinned }
                        val allMuted = selectedChats.isNotEmpty() && selectedChats.all { it.isMuted }

                        IconButton(onClick = { selectedIds = emptySet() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear selection")
                        }
                        Text(
                            text = "${selectedIds.size} selected",
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            onPinChats(selectedIds, !allPinned)
                            selectedIds = emptySet()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = if (allPinned) "Unpin" else "Pin",
                                tint = if (allPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            onMuteChats(selectedIds, !allMuted)
                            selectedIds = emptySet()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = if (allMuted) "Unmute" else "Mute",
                                tint = if (allMuted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            onHideChats(selectedIds)
                            selectedIds = emptySet()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Move to Secret Vault",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            onArchiveChats(selectedIds)
                            selectedIds = emptySet()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Archive,
                                contentDescription = "Archive",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            onDeleteChats(selectedIds)
                            selectedIds = emptySet()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .bouncyPress(0.98f)
                                .combinedClickable(
                                    onClick = onDiagnosticsClick,
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onOpenVaultClick()
                                    }
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = connectionStatus ?: "pixelGram",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = if (connectionStatus != null) 18.sp else 22.sp),
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (connectionStatus == null) extra.statusConnected else MaterialTheme.colorScheme.tertiary)
                            )
                        }

                        IconButton(
                            onClick = onSearchClick,
                            modifier = Modifier
                                .bouncyPress(0.90f)
                                .semantics { contentDescription = "Search chats" }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.width(2.dp))

                        // Top-right Profile / Settings circular avatar with 2dp Material You ring
                        PixelAvatar(
                            key = "me_profile",
                            initials = meInitials,
                            photoPath = mePhotoPath,
                            size = 36.dp,
                            ringBorder = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .bouncyPress(0.90f)
                                .clip(CircleShape)
                                .clickable(onClick = onSettingsClick)
                                .semantics { contentDescription = "Settings and profile" }
                        )
                    }
                }
            }

            // 1:1 WhatsFork 28dp rounded-top elevated conversation sheet (`surfaceContainerLowest`)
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
                Column(modifier = Modifier.fillMaxSize()) {
                    // Telegram Folder Filter Chips (synced 1:1 with HorizontalPager below)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(folderTabs.indices.toList(), key = { folderTabs[it].first }) { idx ->
                            val label = folderTabs[idx].first
                            val selected = folderPagerState.currentPage == idx
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { folderPagerState.animateScrollToPage(idx) }
                                },
                                label = { Text(label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.bouncyPress(0.94f)
                            )
                        }
                    }

                    // Horizontal swipe moves smoothly across Chat Folders; each folder freezes chat order while viewing
                    HorizontalPager(
                        state = folderPagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { pageIndex ->
                        val pageFolder = folderTabs.getOrNull(pageIndex)?.first ?: "All"
                        val pageListState = if (pageIndex == 0) listState else rememberLazyListState()
                        val liveFolderChats = remember(chats, pageFolder) {
                            chats.filter { chat -> pageFolder == "All" || pageFolder in chat.folders }
                        }
                        // Keep chat order stable while on this folder; re-sort only on folder switch or returning from another screen
                        var frozenOrder by remember(pageFolder, sortResetEpoch) {
                            mutableStateOf<List<Long>>(emptyList())
                        }
                        if (frozenOrder.isEmpty() && liveFolderChats.isNotEmpty()) {
                            frozenOrder = liveFolderChats.map { it.chatIdLong }
                        }
                        val stableChats = remember(liveFolderChats, frozenOrder) {
                            if (frozenOrder.isEmpty()) {
                                liveFolderChats
                            } else {
                                val byId = liveFolderChats.associateBy { it.chatIdLong }
                                val ordered = frozenOrder.mapNotNull { byId[it] }
                                val seen = frozenOrder.toHashSet()
                                val extras = liveFolderChats.filter { it.chatIdLong !in seen }
                                ordered + extras
                            }
                        }

                        LazyColumn(
                            state = pageListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding(),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                        ) {
                            if (pageIndex == 0 && archivedCount > 0) {
                                item(key = "archived_row") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .bouncyPress(0.98f)
                                            .clickable(onClick = onArchivedClick)
                                            .padding(horizontal = 20.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Archive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            text = "Archived",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = archivedCount.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            if (stableChats.isEmpty()) {
                                item(key = "empty_chats_$pageFolder") {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 24.dp),
                                        shape = RoundedCornerShape(PixelRadii.GroupedOuter),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(56.dp),
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ChatBubbleOutline,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (pageFolder == "All") "Syncing your Telegram chats…" else "No chats in $pageFolder",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = connectionStatus ?: "Chats from TDLib will appear here automatically.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (pageFolder == "All") {
                                                Spacer(Modifier.height(4.dp))
                                                FilledTonalButton(
                                                    onClick = onSyncClick,
                                                    modifier = Modifier.bouncyPress(0.95f)
                                                ) {
                                                    Text("Sync chats now")
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(stableChats, key = { it.id }) { chat ->
                                    val isSelected = chat.chatIdLong in selectedIds
                                    ChatRowItem(
                                        chat = chat,
                                        isSelected = isSelected,
                                        onClick = {
                                            if (inSelectionMode) {
                                                selectedIds = if (isSelected) selectedIds - chat.chatIdLong else selectedIds + chat.chatIdLong
                                            } else {
                                                onChatClick(chat)
                                            }
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            selectedIds = if (isSelected) selectedIds - chat.chatIdLong else selectedIds + chat.chatIdLong
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scroll-to-top expressive pill
        AnimatedVisibility(
            visible = isScrolled,
            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                scaleIn(MaterialTheme.motionScheme.fastSpatialSpec(), initialScale = 0.8f),
            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                scaleOut(MaterialTheme.motionScheme.fastSpatialSpec(), targetScale = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 28.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .bouncyPress(0.90f),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 4.dp,
                onClick = { scope.launch { listState.animateScrollToItem(0) } }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Scroll to top",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ChatRowItem(
    chat: ChatItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rowBg = if (isSelected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(PixelRadii.GroupedOuter))
            .background(rowBg)
            .bouncyPress(0.97f)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .heightIn(min = 68.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PixelAvatar(
            key = chat.id,
            initials = chat.initials,
            photoPath = chat.photoPath,
            size = 48.dp,
            kind = chat.kind,
            isOnline = chat.isOnline
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = chat.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                        fontWeight = if (chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium,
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
                    if (chat.kind == ChatKind.Bot) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "BOT",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = chat.time,
                    style = TextStyle(
                        fontSize = 11.5.sp,
                        fontWeight = if (chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.preview.ifBlank { "No messages yet" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    fontWeight = if (chat.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
                    color = when {
                        chat.isTyping -> MaterialTheme.colorScheme.primary
                        chat.unreadCount > 0 -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (chat.isMuted) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = "Muted",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    if (chat.isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (chat.unreadCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = if (chat.isMuted) {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        ) {
                            Text(
                                text = if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (chat.isMuted) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun groupShape(index: Int, count: Int) = PixelRadii.groupedRowShape(index, count)

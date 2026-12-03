package com.pixelgram.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.components.AvatarCircle
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatsScreen(
    chats: List<ChatItem>,
    folders: List<Pair<String, Int>> = listOf("All" to chats.size, "Unread" to chats.count { it.unreadCount > 0 }),
    compactDockEnabled: Boolean,
    isDockCompact: Boolean,
    onCompactChange: (Boolean) -> Unit,
    onOpenChat: (ChatItem) -> Unit,
    onLongPressChat: (ChatItem, Rect) -> Unit,
    onOpenProfileSettings: () -> Unit,
    onNewChatClick: () -> Unit
) {
    val extra = LocalPixelColors.current
    val listState = rememberLazyListState()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var selectedFolder by remember { mutableStateOf("All") }

    val filteredChats by remember(chats, selectedFolder) {
        derivedStateOf {
            if (selectedFolder == "All") chats else chats.filter { selectedFolder in it.folders }
        }
    }

    val scrolledPast by remember(compactDockEnabled) {
        derivedStateOf {
            compactDockEnabled && (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 48)
        }
    }
    LaunchedEffect(scrolledPast) { onCompactChange(scrolledPast) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        AmbientTopMeshGlow(modifier = Modifier.fillMaxSize())
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = statusTop + 72.dp,
                bottom = navBottom + 104.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            item(key = "folder_chips") {
                LazyRow(
                    modifier = Modifier.padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(folders.size) { idx ->
                        val (folder, count) = folders[idx]
                        val selected = selectedFolder == folder
                        val corner by animateDpAsState(
                            targetValue = if (selected) 999.dp else 12.dp,
                            animationSpec = MotionTokens.dockZeroSum(),
                            label = "chipCorner"
                        )
                        Surface(
                            onClick = { selectedFolder = folder },
                            modifier = Modifier.height(34.dp),
                            shape = RoundedCornerShape(corner),
                            color = if (selected) extra.elevatedSurface else extra.cardSurface,
                            border = BorderStroke(1.dp, if (selected) extra.pillOutline else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = folder,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(count.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(filteredChats, key = { _, it -> it.id }) { index, chat ->
                var rowRect by remember { mutableStateOf(Rect.Zero) }
                val cardShape = groupShape(index, filteredChats.size)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = MotionTokens.effects(),
                            placementSpec = MotionTokens.spatial(),
                            fadeOutSpec = MotionTokens.effects()
                        )
                        .onGloballyPositioned { rowRect = it.boundsInRoot() }
                        .clip(cardShape)
                        .background(extra.cardSurface)
                        .combinedClickable(
                            onClick = { onOpenChat(chat) },
                            onLongClick = { onLongPressChat(chat, rowRect) }
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(modifier = Modifier.size(48.dp)) {
                        AvatarCircle(
                            photoPath = chat.photoPath,
                            initials = chat.initials,
                            bgColor = chat.avatarColor,
                            textColor = chat.avatarTextColor,
                            size = 48.dp,
                            fontSize = 15.sp
                        )
                        if (chat.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(2.dp, extra.cardSurface, CircleShape)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = chat.name,
                                    fontSize = 15.sp,
                                    fontWeight = if (chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (chat.isMuted) {
                                    Icon(Icons.Rounded.NotificationsOff, contentDescription = "Muted", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                                }
                            }
                            Text(
                                text = chat.time,
                                fontSize = 11.5.sp,
                                fontWeight = if (chat.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = chat.preview,
                                fontSize = 13.sp,
                                color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (chat.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (chat.unreadCount > 0) {
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (chat.isMuted) extra.elevatedSurface else MaterialTheme.colorScheme.primary)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        chat.unreadCount.toString(),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (chat.isMuted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        TopFeather(modifier = Modifier.align(Alignment.TopCenter), extraHeight = 56.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))

        // Floating Pill Top Chrome (properly inset below status bar, zero overlap!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.height(40.dp),
                shape = CircleShape,
                color = extra.dockSurface,
                contentColor = extra.onDockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 4.dp
            ) {
                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                    Text("pixelGram", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2F6F7E))
                    .border(1.5.dp, extra.pillOutline, CircleShape)
                    .clickable(onClick = onOpenProfileSettings),
                contentAlignment = Alignment.Center
            ) {
                Text("S", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        AnimatedVisibility(
            visible = !isDockCompact,
            enter = fadeIn(MotionTokens.dockZeroSum()) + scaleIn(MotionTokens.dockZeroSum(), initialScale = 0.88f),
            exit = fadeOut(MotionTokens.micro()) + scaleOut(MotionTokens.micro(), targetScale = 0.88f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 78.dp)
        ) {
            Surface(
                onClick = onNewChatClick,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = extra.elevatedSurface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "New", modifier = Modifier.size(16.dp))
                    Text("New", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

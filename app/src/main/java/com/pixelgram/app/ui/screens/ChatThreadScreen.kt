package com.pixelgram.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.GroupPos
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatThreadScreen(
    chat: ChatItem,
    messages: List<ChatMessage>,
    messageFontSizeSp: Float,
    onOpenProfile: () -> Unit,
    onCallClick: () -> Unit,
    onMenuClick: (Rect) -> Unit,
    onLongPressMessage: (ChatMessage, Rect) -> Unit
) {
    val extra = LocalPixelColors.current
    val listState = rememberLazyListState()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var menuRect by remember { mutableStateOf(Rect.Zero) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    Box(modifier = Modifier.fillMaxSize().background(extra.chatCanvas)) {
        AmbientTopMeshGlow(modifier = Modifier.fillMaxSize())
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = statusTop + 76.dp, bottom = navBottom + 100.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item(key = "thread_header") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today · 09:02 am", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        Text("End-to-end encrypted with ${chat.name}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            itemsIndexed(messages, key = { _, it -> it.id }) { index, msg ->
                var msgRect by remember { mutableStateOf(Rect.Zero) }
                val prev = if (index > 0) messages[index - 1] else null
                val next = if (index < messages.lastIndex) messages[index + 1] else null
                val samePrev = prev != null && prev.isOutgoing == msg.isOutgoing
                val sameNext = next != null && next.isOutgoing == msg.isOutgoing
                val topGap = when {
                    prev == null -> 0.dp
                    samePrev -> 3.dp
                    else -> 12.dp
                }

                val shape = if (msg.isOutgoing) {
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = if (samePrev) 6.dp else 20.dp,
                        bottomEnd = if (sameNext) 6.dp else 20.dp,
                        bottomStart = 20.dp
                    )
                } else {
                    RoundedCornerShape(
                        topStart = if (samePrev) 6.dp else 20.dp,
                        topEnd = 20.dp,
                        bottomEnd = 20.dp,
                        bottomStart = if (sameNext) 6.dp else 20.dp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = MotionTokens.effects(),
                            placementSpec = MotionTokens.spatial(),
                            fadeOutSpec = MotionTokens.effects()
                        )
                        .padding(top = topGap),
                    horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!msg.isOutgoing) {
                        if (!sameNext) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(chat.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(chat.initials, color = chat.avatarTextColor, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Spacer(Modifier.width(28.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    Column(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .onGloballyPositioned { msgRect = it.boundsInRoot() }
                            .clip(shape)
                            .background(if (msg.isOutgoing) extra.bubbleOut else extra.bubbleIn)
                            .combinedClickable(onClick = {}, onLongClick = { onLongPressMessage(msg, msgRect) })
                            .padding(horizontal = 15.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = messageFontSizeSp.sp,
                            lineHeight = (messageFontSizeSp * 1.4f).sp,
                            color = if (msg.isOutgoing) extra.bubbleOutText else extra.bubbleInText
                        )
                        Text(
                            text = if (msg.isOutgoing) "${msg.time} ✓✓" else msg.time,
                            fontSize = 10.sp,
                            color = (if (msg.isOutgoing) extra.bubbleOutText else extra.bubbleInText).copy(alpha = 0.68f),
                            modifier = Modifier.align(Alignment.End).padding(top = 3.dp)
                        )
                    }
                }
            }
        }

        TopFeather(modifier = Modifier.align(Alignment.TopCenter), extraHeight = 60.dp, surfaceColor = extra.chatCanvas)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter), surfaceColor = extra.chatCanvas)

        // 46.dp Floating Contact Pill (zero vertical clipping of subtitle!) + Joined [Call | More]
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
                onClick = onOpenProfile,
                modifier = Modifier.height(46.dp),
                shape = CircleShape,
                color = extra.dockSurface,
                contentColor = extra.onDockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 7.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(chat.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.initials, color = chat.avatarTextColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = chat.name,
                            fontSize = 13.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (chat.isOnline) "online" else "recently",
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            color = extra.onDockSurface.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.height(44.dp),
                shape = CircleShape,
                color = extra.dockSurface,
                contentColor = extra.onDockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 4.dp
            ) {
                Row(modifier = Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCallClick, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { onMenuClick(menuRect) },
                        modifier = Modifier.size(36.dp).onGloballyPositioned { menuRect = it.boundsInRoot() }
                    ) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

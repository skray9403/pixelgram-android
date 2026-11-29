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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.GroupPos
import com.pixelgram.app.ui.theme.LocalPixelColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatThreadScreen(
    chat: ChatItem,
    messages: List<ChatMessage>,
    messageFontSizeSp: Float,
    onOpenProfile: () -> Unit,
    onCallClick: () -> Unit,
    onMenuClick: () -> Unit,
    onLongPressMessage: (ChatMessage) -> Unit
) {
    val extra = LocalPixelColors.current
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    Box(modifier = Modifier.fillMaxSize().background(extra.chatCanvas)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 96.dp, bottom = 104.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today · 09:02 am", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        Text("Encrypted chat with ${chat.name}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val shape = when {
                    msg.isOutgoing && msg.groupPosition == GroupPos.TOP -> RoundedCornerShape(19.dp, 19.dp, 5.dp, 19.dp)
                    msg.isOutgoing && msg.groupPosition == GroupPos.BOTTOM -> RoundedCornerShape(19.dp, 5.dp, 19.dp, 19.dp)
                    else -> RoundedCornerShape(19.dp)
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isOutgoing) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(shape)
                            .background(if (msg.isOutgoing) extra.bubbleOut else extra.bubbleIn)
                            .combinedClickable(onClick = {}, onLongClick = { onLongPressMessage(msg) })
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = messageFontSizeSp.sp,
                            lineHeight = (messageFontSizeSp * 1.38f).sp,
                            color = if (msg.isOutgoing) extra.bubbleOutText else extra.bubbleInText
                        )
                        Text(
                            text = if (msg.isOutgoing) "${msg.time} ✓✓" else msg.time,
                            fontSize = 10.sp,
                            color = (if (msg.isOutgoing) extra.bubbleOutText else extra.bubbleInText).copy(alpha = 0.65f),
                            modifier = Modifier.align(Alignment.End).padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        TopFeather(modifier = Modifier.align(Alignment.TopCenter), surfaceColor = extra.chatCanvas)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter), surfaceColor = extra.chatCanvas)

        // Floating Pill Top Chrome (NO solid top bar!)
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
                modifier = Modifier.height(40.dp),
                shape = CircleShape,
                color = extra.dockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(chat.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.initials, color = chat.avatarTextColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Text(chat.name, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (chat.isOnline) "online" else "recently", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Joined 2-Icon Floating Capsule [ Call | More ]
            Surface(
                modifier = Modifier.height(40.dp),
                shape = CircleShape,
                color = extra.dockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCallClick, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMenuClick, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

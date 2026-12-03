package com.pixelgram.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.components.AmbientTopMeshGlow
import com.pixelgram.app.ui.components.BottomFeather
import com.pixelgram.app.ui.components.TopFeather
import com.pixelgram.app.ui.data.ContactItem
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactsScreen(
    contacts: List<ContactItem>,
    compactDockEnabled: Boolean,
    onCompactChange: (Boolean) -> Unit,
    onSelectContact: (ContactItem) -> Unit,
    onLongPressContact: (ContactItem, Rect) -> Unit,
    onMenuClick: (Rect) -> Unit,
    onOpenProfileSettings: () -> Unit
) {
    val extra = LocalPixelColors.current
    val listState = rememberLazyListState()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var menuBtnRect by remember { mutableStateOf(Rect.Zero) }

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
            contentPadding = PaddingValues(top = statusTop + 72.dp, bottom = navBottom + 104.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            itemsIndexed(contacts, key = { _, it -> it.id }) { index, contact ->
                var rowRect by remember { mutableStateOf(Rect.Zero) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = MotionTokens.effects(),
                            placementSpec = MotionTokens.spatial(),
                            fadeOutSpec = MotionTokens.effects()
                        )
                        .onGloballyPositioned { rowRect = it.boundsInRoot() }
                        .clip(groupShape(index, contacts.size))
                        .background(extra.cardSurface)
                        .combinedClickable(
                            onClick = { onSelectContact(contact) },
                            onLongClick = { onLongPressContact(contact, rowRect) }
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(contact.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(contact.initials, color = contact.avatarTextColor, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(contact.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            contact.status,
                            fontSize = 13.sp,
                            color = if (contact.isOnline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        TopFeather(modifier = Modifier.align(Alignment.TopCenter), extraHeight = 56.dp)
        BottomFeather(modifier = Modifier.align(Alignment.BottomCenter))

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
                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text("Contacts", fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = { onMenuClick(menuBtnRect) },
                    modifier = Modifier.size(40.dp).onGloballyPositioned { menuBtnRect = it.boundsInRoot() },
                    shape = CircleShape,
                    color = extra.dockSurface,
                    contentColor = extra.onDockSurface,
                    border = BorderStroke(1.dp, extra.pillOutline),
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(19.dp))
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
        }
    }
}

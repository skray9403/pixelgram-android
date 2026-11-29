package com.pixelgram.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PeopleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens
import com.pixelgram.app.ui.theme.PixelColors

sealed class DockMode {
    data class MainTabs(val selectedTab: Int, val unreadCount: Int) : DockMode()
    data object Search : DockMode()
    data object ChatComposer : DockMode()
    data class Profile(val firstName: String) : DockMode()
    data object SettingsHub : DockMode()
    data class SubPage(val title: String) : DockMode()
}

/**
 * Cardinal-rule root-level persistent morphing bottom bar.
 * Never attached to an individual screen; morphs smoothly across all routes and 1:1 with Predictive Back.
 */
@Composable
fun PersistentMorphingDock(
    mode: DockMode,
    isCompact: Boolean,
    predictiveBackProgress: Float,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    composerText: String,
    onComposerTextChange: (String) -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onBack: () -> Unit,
    onSendMessage: () -> Unit,
    onAttachClick: () -> Unit,
    onSettingsMenuClick: () -> Unit,
    onMessageFromProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalPixelColors.current
    val dockScale by animateFloatAsState(
        targetValue = 1f - (kotlin.math.sin(predictiveBackProgress * Math.PI).toFloat() * 0.05f),
        animationSpec = MotionTokens.spatial(),
        label = "dockPredictiveScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .graphicsLayer {
                scaleX = dockScale
                scaleY = dockScale
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                fadeIn(MotionTokens.spatial()) togetherWith fadeOut(MotionTokens.micro())
            },
            label = "rootDockMorph"
        ) { target ->
            when (target) {
                is DockMode.MainTabs -> {
                    val pillHeight by animateDpAsState(
                        targetValue = if (isCompact) 44.dp else 54.dp,
                        animationSpec = MotionTokens.spatialDp(),
                        label = "compactHeight"
                    )
                    val tabPadH by animateDpAsState(
                        targetValue = if (isCompact) 11.dp else 16.dp,
                        animationSpec = MotionTokens.spatialDp(),
                        label = "compactPad"
                    )
                    val circleSize by animateDpAsState(
                        targetValue = if (isCompact) 44.dp else 52.dp,
                        animationSpec = MotionTokens.spatialDp(),
                        label = "compactSearch"
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // LiteTune-style 2-tab pill (Safari-style full-text compact on scroll, no go-to-top button)
                        Surface(
                            shape = CircleShape,
                            color = extra.dockSurface,
                            border = BorderStroke(1.dp, extra.pillOutline),
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .height(pillHeight)
                                    .padding(horizontal = 5.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DockTabItem(
                                    label = "Chats",
                                    icon = Icons.Rounded.ChatBubbleOutline,
                                    selected = target.selectedTab == 0,
                                    badgeCount = target.unreadCount,
                                    horizontalPadding = tabPadH,
                                    isCompact = isCompact,
                                    onClick = { onSelectTab(0) }
                                )
                                DockTabItem(
                                    label = "Contacts",
                                    icon = Icons.Rounded.PeopleOutline,
                                    selected = target.selectedTab == 1,
                                    badgeCount = 0,
                                    horizontalPadding = tabPadH,
                                    isCompact = isCompact,
                                    onClick = { onSelectTab(1) }
                                )
                            }
                        }

                        // Circular Search Morph Trigger
                        Surface(
                            onClick = onOpenSearch,
                            modifier = Modifier.size(circleSize),
                            shape = CircleShape,
                            color = extra.elevatedSurface,
                            border = BorderStroke(1.dp, extra.pillOutline),
                            shadowElevation = 6.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search chats",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(if (isCompact) 19.dp else 21.dp)
                                )
                            }
                        }
                    }
                }

                DockMode.Search -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = CircleShape,
                        color = extra.dockSurface,
                        border = BorderStroke(1.dp, extra.pillOutline),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            "Search chats",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 15.sp
                                        )
                                    }
                                    inner()
                                }
                            )
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        }
                    }
                }

                DockMode.ChatComposer -> {
                    // Exact Google Messages Composer Bar
                    val hasText = composerText.isNotBlank()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = CircleShape,
                            color = extra.cardSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = onAttachClick, modifier = Modifier.size(38.dp)) {
                                    Icon(
                                        Icons.Rounded.AddCircleOutline,
                                        contentDescription = "Attach",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = composerText,
                                    onValueChange = onComposerTextChange,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp),
                                    decorationBox = { inner ->
                                        if (composerText.isEmpty()) {
                                            Text(
                                                "Message",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 15.sp
                                            )
                                        }
                                        inner()
                                    }
                                )
                                IconButton(
                                    onClick = { onComposerTextChange("$composerText 😊") },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.SentimentSatisfiedAlt,
                                        contentDescription = "Emoji",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = onAttachClick, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        Icons.Rounded.Image,
                                        contentDescription = "Gallery",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onSendMessage,
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            color = if (hasText) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (hasText) Icons.Rounded.Send else Icons.Rounded.GraphicEq,
                                    contentDescription = if (hasText) "Send" else "Voice message",
                                    tint = if (hasText) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                is DockMode.Profile -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomCircleIconButton(Icons.Rounded.ArrowBack, "Back", onBack)
                        Surface(
                            onClick = onMessageFromProfile,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = CircleShape,
                            color = extra.dockSurface,
                            border = BorderStroke(1.dp, extra.pillOutline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Message ${target.firstName}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                DockMode.SettingsHub -> {
                    // LiteTune-style Settings Bottom Bar: Back + Profile & Settings Pill + 3-dot
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomCircleIconButton(Icons.Rounded.ArrowBack, "Back", onBack)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = CircleShape,
                            color = extra.dockSurface,
                            border = BorderStroke(1.dp, extra.pillOutline)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Profile & Settings",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        BottomCircleIconButton(Icons.Rounded.MoreVert, "More", onSettingsMenuClick)
                    }
                }

                is DockMode.SubPage -> {
                    // pixelGram Sub-Page Bottom Bar: Circular Back + Outlined Title Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomCircleIconButton(Icons.Rounded.ArrowBack, "Back", onBack)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = CircleShape,
                            color = extra.dockSurface,
                            border = BorderStroke(1.dp, extra.pillOutline)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = target.title,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    isCompact: Boolean,
    onClick: () -> Unit
) {
    val extra = LocalPixelColors.current
    val bg = if (selected) extra.elevatedSurface else androidx.compose.ui.graphics.Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = if (isCompact) 7.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 5.dp else 7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(if (isCompact) 16.dp else 18.dp)
        )
        Text(
            text = label,
            color = fg,
            fontSize = if (isCompact) 12.sp else 13.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(PixelColors.UnreadPink)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badgeCount.toString(),
                    color = PixelColors.OnUnreadPink,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BottomCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val extra = LocalPixelColors.current
    Surface(
        onClick = onClick,
        modifier = Modifier.size(52.dp),
        shape = CircleShape,
        color = extra.dockSurface,
        border = BorderStroke(1.dp, extra.pillOutline),
        shadowElevation = 6.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

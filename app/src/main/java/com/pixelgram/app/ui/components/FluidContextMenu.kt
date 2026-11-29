package com.pixelgram.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens

data class ContextMenuEntry(
    val label: String,
    val icon: ImageVector? = null,
    val isDanger: Boolean = false,
    val subItems: List<ContextMenuEntry> = emptyList(),
    val onClick: () -> Unit = {}
)

/**
 * TuneLit Layered Card-Elevation Context Menu (196.dp compact Pixel scale).
 * Keeps the parent menu dimmed underneath while an elevated secondary card expands over it
 * with the parent chevron rotated 90deg.
 */
@Composable
fun LayeredContextMenuOverlay(
    visible: Boolean,
    caption: String?,
    entries: List<ContextMenuEntry>,
    onDismiss: () -> Unit
) {
    val extra = LocalPixelColors.current
    var expandedParent by remember(entries, visible) { mutableStateOf<ContextMenuEntry?>(null) }
    val parentAlpha by animateFloatAsState(
        targetValue = if (expandedParent != null) 0.38f else 1f,
        animationSpec = MotionTokens.micro(),
        label = "parentDimAlpha"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(MotionTokens.micro()),
        exit = fadeOut(MotionTokens.dismiss())
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.24f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (expandedParent != null) expandedParent = null
                        else onDismiss()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            // 1. Primary Parent Floating Card (remains mounted & dimmed when submenu opens)
            Surface(
                modifier = Modifier
                    .width(196.dp)
                    .graphicsLayer { alpha = parentAlpha },
                shape = RoundedCornerShape(20.dp),
                color = extra.cardSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(5.dp)) {
                    if (!caption.isNullOrEmpty()) {
                        Text(
                            text = caption,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                    entries.forEach { entry ->
                        MenuRowItem(
                            entry = entry,
                            chevronRotated = false,
                            onClick = {
                                if (entry.subItems.isNotEmpty()) {
                                    expandedParent = entry
                                } else {
                                    entry.onClick()
                                    onDismiss()
                                }
                            }
                        )
                    }
                }
            }

            // 2. Secondary Elevated Submenu Card layered over parent
            AnimatedVisibility(
                visible = expandedParent != null,
                enter = scaleIn(MotionTokens.dockZeroSum(), initialScale = 0.92f) + fadeIn(MotionTokens.micro()),
                exit = scaleOut(MotionTokens.dismiss(), targetScale = 0.92f) + fadeOut(MotionTokens.dismiss())
            ) {
                expandedParent?.let { parent ->
                    Surface(
                        modifier = Modifier.width(196.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = extra.elevatedSurface,
                        border = BorderStroke(1.dp, extra.pillOutline),
                        shadowElevation = 20.dp
                    ) {
                        Column(modifier = Modifier.padding(5.dp)) {
                            MenuRowItem(
                                entry = parent,
                                chevronRotated = true,
                                onClick = { expandedParent = null }
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                            parent.subItems.forEach { child ->
                                MenuRowItem(
                                    entry = child,
                                    chevronRotated = false,
                                    onClick = {
                                        child.onClick()
                                        onDismiss()
                                    }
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
private fun MenuRowItem(
    entry: ContextMenuEntry,
    chevronRotated: Boolean,
    onClick: () -> Unit
) {
    val rot by animateFloatAsState(
        targetValue = if (chevronRotated) 90f else 0f,
        animationSpec = MotionTokens.dockZeroSum(),
        label = "chevronRot"
    )
    val fg = if (entry.isDanger) Color(0xFFF87171) else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            entry.icon?.let {
                Icon(it, contentDescription = null, tint = fg, modifier = Modifier.size(17.dp))
            }
            Text(
                text = entry.label,
                color = fg,
                fontSize = 13.5.sp,
                fontWeight = if (chevronRotated) FontWeight.SemiBold else FontWeight.Medium
            )
        }
        if (entry.subItems.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (chevronRotated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = rot }
            )
        }
    }
}

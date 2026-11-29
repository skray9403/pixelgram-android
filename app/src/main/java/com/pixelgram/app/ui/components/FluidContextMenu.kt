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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

data class ContextMenuEntry(
    val label: String,
    val icon: ImageVector? = null,
    val isDanger: Boolean = false,
    val subItems: List<ContextMenuEntry> = emptyList(),
    val onClick: () -> Unit = {}
)

data class ContextMenuRequest(
    val caption: String?,
    val entries: List<ContextMenuEntry>,
    val anchorBounds: Rect
)

/**
 * Trigger-anchored floating context menu with:
 * - Exact boundsInRoot() anchoring (opens below or above trigger based on clearance)
 * - Layered card-elevation submenu expansion anchored directly over the parent row's Y position
 * - Drag-to-select scrubbing with haptic ticks and 400ms dwell-to-expand submenu
 */
@Composable
fun LayeredContextMenuOverlay(
    request: ContextMenuRequest?,
    onDismiss: () -> Unit
) {
    val extra = LocalPixelColors.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    var expandedParent by remember(request) { mutableStateOf<ContextMenuEntry?>(null) }
    var hoveredKey by remember(request) { mutableStateOf<String?>(null) }
    val rowBounds = remember(request) { mutableStateMapOf<String, Rect>() }

    // 400ms dwell on a submenu parent row auto-expands the elevated submenu card
    LaunchedEffect(hoveredKey, expandedParent) {
        val key = hoveredKey ?: return@LaunchedEffect
        if (expandedParent == null && key.startsWith("p:")) {
            val label = key.removePrefix("p:")
            val match = request?.entries?.firstOrNull { it.label == label && it.subItems.isNotEmpty() }
            if (match != null) {
                delay(400)
                if (hoveredKey == key) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expandedParent = match
                }
            }
        }
    }

    val parentAlpha by animateFloatAsState(
        targetValue = if (expandedParent != null) 0.36f else 1f,
        animationSpec = MotionTokens.micro(),
        label = "parentDimAlpha"
    )

    AnimatedVisibility(
        visible = request != null,
        enter = fadeIn(MotionTokens.micro()),
        exit = fadeOut(MotionTokens.dismiss())
    ) {
        val req = request ?: return@AnimatedVisibility
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.22f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (expandedParent != null) expandedParent = null
                        else onDismiss()
                    }
                )
                .pointerInput(req, expandedParent) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val hit = rowBounds.entries.firstOrNull { (k, r) ->
                                val valid = if (expandedParent != null) k.startsWith("s:") else k.startsWith("p:")
                                valid && r.contains(offset)
                            }?.key
                            if (hit != hoveredKey) {
                                hoveredKey = hit
                                if (hit != null) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDrag = { change, _ ->
                            val pt = change.position
                            val hit = rowBounds.entries.firstOrNull { (k, r) ->
                                val valid = if (expandedParent != null) k.startsWith("s:") else k.startsWith("p:")
                                valid && r.contains(pt)
                            }?.key
                            if (hit != hoveredKey) {
                                hoveredKey = hit
                                if (hit != null) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            val key = hoveredKey
                            hoveredKey = null
                            if (key != null) {
                                if (key.startsWith("s:") && expandedParent != null) {
                                    val lbl = key.removePrefix("s:")
                                    expandedParent?.subItems?.firstOrNull { it.label == lbl }?.let {
                                        it.onClick()
                                        onDismiss()
                                    }
                                } else if (key.startsWith("p:")) {
                                    val lbl = key.removePrefix("p:")
                                    val item = req.entries.firstOrNull { it.label == lbl }
                                    if (item != null) {
                                        if (item.subItems.isNotEmpty()) expandedParent = item
                                        else { item.onClick(); onDismiss() }
                                    }
                                }
                            }
                        },
                        onDragCancel = { hoveredKey = null }
                    )
                }
        ) {
            val screenW = constraints.maxWidth.toFloat()
            val screenH = constraints.maxHeight.toFloat()
            val menuW = with(density) { 202.dp.toPx() }
            val marginPx = with(density) { 12.dp.toPx() }
            val estH = with(density) { ((req.entries.size * 42) + (if (req.caption != null) 28 else 0) + 12).dp.toPx() }
            val bottomSafe = with(density) { 84.dp.toPx() }
            val topSafe = with(density) { 48.dp.toPx() }

            val anchor = req.anchorBounds
            val menuX = if (anchor == Rect.Zero) {
                (screenW - menuW) / 2f
            } else {
                (anchor.right - menuW).coerceIn(marginPx, screenW - menuW - marginPx)
            }
            val opensUpward = anchor != Rect.Zero && (anchor.bottom + estH + 12f > screenH - bottomSafe)
            val menuY = when {
                anchor == Rect.Zero -> (screenH - estH) / 2f
                opensUpward -> (anchor.top - estH - with(density) { 8.dp.toPx() }).coerceAtLeast(topSafe)
                else -> (anchor.bottom + with(density) { 6.dp.toPx() }).coerceAtMost(screenH - estH - bottomSafe)
            }

            // 1. Anchored Parent Floating Card
            Surface(
                modifier = Modifier
                    .offset { IntOffset(menuX.roundToInt(), menuY.roundToInt()) }
                    .width(202.dp)
                    .graphicsLayer { alpha = parentAlpha },
                shape = RoundedCornerShape(20.dp),
                color = extra.cardSurface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(5.dp)) {
                    if (!req.caption.isNullOrEmpty()) {
                        Text(
                            text = req.caption,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                    req.entries.forEach { entry ->
                        val rowKey = "p:${entry.label}"
                        MenuRowItem(
                            entry = entry,
                            highlighted = hoveredKey == rowKey,
                            chevronRotated = false,
                            modifier = Modifier.onGloballyPositioned { rowBounds[rowKey] = it.boundsInRoot() },
                            onClick = {
                                if (entry.subItems.isNotEmpty()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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

            // 2. Layered Elevated Submenu Card aligned directly over the parent row's Y coordinate
            val activeSub = expandedParent
            AnimatedVisibility(
                visible = activeSub != null,
                enter = scaleIn(
                    animationSpec = MotionTokens.dockZeroSum(),
                    initialScale = 0.92f,
                    transformOrigin = TransformOrigin(0.5f, if (opensUpward) 1f else 0f)
                ) + fadeIn(MotionTokens.micro()),
                exit = scaleOut(
                    animationSpec = MotionTokens.dismiss(),
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(0.5f, if (opensUpward) 1f else 0f)
                ) + fadeOut(MotionTokens.dismiss())
            ) {
                activeSub?.let { parent ->
                    val parentRowRect = rowBounds["p:${parent.label}"]
                    val subEstH = with(density) { ((parent.subItems.size + 1) * 42 + 16).dp.toPx() }
                    val rawSubY = (parentRowRect?.top ?: menuY) - with(density) { 5.dp.toPx() }
                    val subY = rawSubY.coerceIn(topSafe, (screenH - subEstH - bottomSafe).coerceAtLeast(topSafe))

                    Surface(
                        modifier = Modifier
                            .offset { IntOffset(menuX.roundToInt(), subY.roundToInt()) }
                            .width(202.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = extra.elevatedSurface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, extra.pillOutline),
                        shadowElevation = 22.dp
                    ) {
                        Column(modifier = Modifier.padding(5.dp)) {
                            MenuRowItem(
                                entry = parent,
                                highlighted = false,
                                chevronRotated = true,
                                onClick = { expandedParent = null }
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                            parent.subItems.forEach { child ->
                                val subKey = "s:${child.label}"
                                MenuRowItem(
                                    entry = child,
                                    highlighted = hoveredKey == subKey,
                                    chevronRotated = false,
                                    modifier = Modifier.onGloballyPositioned { rowBounds[subKey] = it.boundsInRoot() },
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
    highlighted: Boolean,
    chevronRotated: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val rot by animateFloatAsState(
        targetValue = if (chevronRotated) 90f else 0f,
        animationSpec = MotionTokens.dockZeroSum(),
        label = "chevronRot"
    )
    val bg = if (highlighted) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = when {
        entry.isDanger -> Color(0xFFF87171)
        highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(bg)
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
                fontWeight = if (chevronRotated || highlighted) FontWeight.SemiBold else FontWeight.Medium
            )
        }
        if (entry.subItems.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (chevronRotated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = rot }
            )
        }
    }
}

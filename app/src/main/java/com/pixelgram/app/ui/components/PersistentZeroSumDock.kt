package com.pixelgram.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.MotionTokens
import com.pixelgram.app.ui.theme.PixelColors
import kotlinx.coroutines.launch
import kotlin.math.min

enum class DockRightMode { SEARCH, CLEAR, VOICE_SEND, PROFILE_TWO, SETTINGS_MORE, NONE }

@Immutable
data class DockSpec(
    val leftW: Float,
    val leftGap: Float,
    val centerW: Float,
    val rightGap: Float,
    val rightW: Float,
    val leftIconMorph: Float,
    val tabPos: Float,
    val opTabs: Float,
    val opSearch: Float,
    val opComposer: Float,
    val opTitle: Float,
    val rightMode: DockRightMode,
    val centerTitle: String = ""
) {
    init {
        require(kotlin.math.abs((leftW + leftGap + centerW + rightGap + rightW) - 324f) < 0.01f)
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun lerpDockSpec(a: DockSpec, b: DockSpec, t: Float): DockSpec = DockSpec(
    leftW = lerp(a.leftW, b.leftW, t),
    leftGap = lerp(a.leftGap, b.leftGap, t),
    centerW = lerp(a.centerW, b.centerW, t),
    rightGap = lerp(a.rightGap, b.rightGap, t),
    rightW = lerp(a.rightW, b.rightW, t),
    leftIconMorph = lerp(a.leftIconMorph, b.leftIconMorph, t),
    tabPos = lerp(a.tabPos, b.tabPos, t),
    opTabs = lerp(a.opTabs, b.opTabs, t),
    opSearch = lerp(a.opSearch, b.opSearch, t),
    opComposer = lerp(a.opComposer, b.opComposer, t),
    opTitle = lerp(a.opTitle, b.opTitle, t),
    rightMode = if (t >= 0.5f) b.rightMode else a.rightMode,
    centerTitle = if (t >= 0.5f) b.centerTitle else a.centerTitle
)

/**
 * Locked Persistent Zero-Sum 324dp 3-Capsule Morphing Bottom Bar.
 * Uses critically-damped spring (0.95f, 920f) for transitions and snaps 1:1 during Predictive Back.
 */
@Composable
fun PersistentZeroSumDock(
    currentSpec: DockSpec,
    previousSpec: DockSpec?,
    predictiveBackProgress: Float,
    isRootTab: Boolean,
    isScrolledCompact: Boolean,
    unreadCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    composerText: String,
    onComposerTextChange: (String) -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onBack: () -> Unit,
    onSendMessage: () -> Unit,
    onAttachClick: () -> Unit,
    onProfileCallClick: () -> Unit,
    onRightMenuClick: () -> Unit,
    onTitleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalPixelColors.current
    val scrubbing = predictiveBackProgress > 0.001f && previousSpec != null
    val target = if (scrubbing && previousSpec != null) {
        lerpDockSpec(currentSpec, previousSpec, predictiveBackProgress)
    } else {
        currentSpec
    }

    val aLeftW = remember { Animatable(target.leftW) }
    val aLeftGap = remember { Animatable(target.leftGap) }
    val aCenterW = remember { Animatable(target.centerW) }
    val aRightGap = remember { Animatable(target.rightGap) }
    val aRightW = remember { Animatable(target.rightW) }
    val aMorph = remember { Animatable(target.leftIconMorph) }
    val aTabPos = remember { Animatable(target.tabPos) }
    val aOpTabs = remember { Animatable(target.opTabs) }
    val aOpSearch = remember { Animatable(target.opSearch) }
    val aOpComp = remember { Animatable(target.opComposer) }
    val aOpTitle = remember { Animatable(target.opTitle) }
    val aDockScale = remember { Animatable(1f) }
    val aDockY = remember { Animatable(0f) }

    val targetScale = if (isRootTab && isScrolledCompact && !scrubbing) 0.84f else 1f
    val targetY = if (isRootTab && isScrolledCompact && !scrubbing) 4f else 0f

    LaunchedEffect(target, scrubbing, targetScale, targetY) {
        if (scrubbing) {
            aLeftW.snapTo(target.leftW)
            aLeftGap.snapTo(target.leftGap)
            aCenterW.snapTo(target.centerW)
            aRightGap.snapTo(target.rightGap)
            aRightW.snapTo(target.rightW)
            aMorph.snapTo(target.leftIconMorph)
            aTabPos.snapTo(target.tabPos)
            aOpTabs.snapTo(target.opTabs)
            aOpSearch.snapTo(target.opSearch)
            aOpComp.snapTo(target.opComposer)
            aOpTitle.snapTo(target.opTitle)
            aDockScale.snapTo(1f)
            aDockY.snapTo(0f)
        } else {
            val sp = MotionTokens.dockZeroSum<Float>()
            launch { aLeftW.animateTo(target.leftW, sp) }
            launch { aLeftGap.animateTo(target.leftGap, sp) }
            launch { aCenterW.animateTo(target.centerW, sp) }
            launch { aRightGap.animateTo(target.rightGap, sp) }
            launch { aRightW.animateTo(target.rightW, sp) }
            launch { aMorph.animateTo(target.leftIconMorph, sp) }
            launch { aTabPos.animateTo(target.tabPos, sp) }
            launch { aOpTabs.animateTo(target.opTabs, sp) }
            launch { aOpSearch.animateTo(target.opSearch, sp) }
            launch { aOpComp.animateTo(target.opComposer, sp) }
            launch { aOpTitle.animateTo(target.opTitle, sp) }
            launch { aDockScale.animateTo(targetScale, sp) }
            launch { aDockY.animateTo(targetY, sp) }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val fitScale = min(1f, (maxWidth.value - 22f) / 324f)
        val combinedScale = fitScale * aDockScale.value

        Row(
            modifier = Modifier
                .width(324.dp)
                .height(52.dp)
                .graphicsLayer {
                    scaleX = combinedScale
                    scaleY = combinedScale
                    translationY = aDockY.value.dp.toPx()
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. capLeft (SVG Back <-> Close Canvas line morph)
            val lw = aLeftW.value.coerceAtLeast(0f)
            val leftAlpha = min(1f, lw / 22f)
            Surface(
                modifier = Modifier
                    .width(lw.dp)
                    .height(52.dp)
                    .graphicsLayer { alpha = leftAlpha },
                shape = CircleShape,
                color = extra.dockSurface,
                border = if (lw >= 4f) BorderStroke(1.dp, extra.pillOutline) else null,
                shadowElevation = if (lw >= 4f) 6.dp else 0.dp
            ) {
                if (lw > 20f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        MorphingBackCloseIcon(
                            morph = aMorph.value,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.width(aLeftGap.value.coerceAtLeast(0f).dp))

            // 2. capCenter (Stacked cross-fading layers)
            Surface(
                modifier = Modifier
                    .width(aCenterW.value.coerceAtLeast(0f).dp)
                    .height(52.dp),
                shape = CircleShape,
                color = extra.dockSurface,
                border = BorderStroke(1.dp, extra.pillOutline),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    // Layer A: 2-Tab Root Pill (Chats + Contacts)
                    if (aOpTabs.value > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp)
                                .graphicsLayer { alpha = aOpTabs.value }
                        ) {
                            // Sliding active indicator
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        translationX = size.width * aTabPos.value
                                    }
                                    .clip(CircleShape)
                                    .background(extra.elevatedSurface)
                            )
                            Row(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .clickable { onSelectTab(0) },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Chats",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (aTabPos.value < 0.5f) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (unreadCount > 0) {
                                        Spacer(Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(PixelColors.UnreadPink)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                unreadCount.toString(),
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PixelColors.OnUnreadPink
                                            )
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .clickable { onSelectTab(1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Contacts",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (aTabPos.value >= 0.5f) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Layer B: Search Input
                    if (aOpSearch.value > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                                .graphicsLayer { alpha = aOpSearch.value },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text("Search chats...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                    }
                                    inner()
                                }
                            )
                        }
                    }

                    // Layer C: Google Messages Composer
                    if (aOpComp.value > 0.02f) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp)
                                .graphicsLayer { alpha = aOpComp.value },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onAttachClick, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Attach", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                            BasicTextField(
                                value = composerText,
                                onValueChange = onComposerTextChange,
                                singleLine = true,
                                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    if (composerText.isEmpty()) {
                                        Text("Message", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                    }
                                    inner()
                                }
                            )
                            IconButton(
                                onClick = { onComposerTextChange("$composerText 😊") },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.SentimentSatisfiedAlt, contentDescription = "Emoji", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                            }
                        }
                    }

                    // Layer D: Bottom-Docked Heading / Profile CTA
                    if (aOpTitle.value > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(onClick = onTitleClick)
                                .padding(horizontal = 16.dp)
                                .graphicsLayer { alpha = aOpTitle.value },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = target.centerTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(aRightGap.value.coerceAtLeast(0f).dp))

            // 3. capRight
            val rw = aRightW.value.coerceAtLeast(0f)
            val rightAlpha = min(1f, rw / 22f)
            val hasText = composerText.isNotBlank()
            val rightBg = when {
                target.rightMode == DockRightMode.VOICE_SEND && hasText -> MaterialTheme.colorScheme.primary
                target.rightMode == DockRightMode.VOICE_SEND -> MaterialTheme.colorScheme.primaryContainer
                else -> extra.dockSurface
            }

            Surface(
                modifier = Modifier
                    .width(rw.dp)
                    .height(52.dp)
                    .graphicsLayer { alpha = rightAlpha },
                shape = CircleShape,
                color = rightBg,
                border = if (rw >= 4f && target.rightMode != DockRightMode.VOICE_SEND) {
                    BorderStroke(1.dp, extra.pillOutline)
                } else null,
                shadowElevation = if (rw >= 4f) 6.dp else 0.dp
            ) {
                if (rw > 20f) {
                    when (target.rightMode) {
                        DockRightMode.SEARCH -> Box(
                            modifier = Modifier.fillMaxSize().clickable(onClick = onOpenSearch),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(20.dp))
                        }
                        DockRightMode.CLEAR -> Box(
                            modifier = Modifier.fillMaxSize().clickable { onSearchQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                        }
                        DockRightMode.VOICE_SEND -> Box(
                            modifier = Modifier.fillMaxSize().clickable(onClick = onSendMessage),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (hasText) Icons.Rounded.Send else Icons.Rounded.GraphicEq,
                                contentDescription = if (hasText) "Send" else "Voice",
                                tint = if (hasText) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DockRightMode.SETTINGS_MORE -> Box(
                            modifier = Modifier.fillMaxSize().clickable(onClick = onRightMenuClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(20.dp))
                        }
                        DockRightMode.PROFILE_TWO -> Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onProfileCallClick, modifier = Modifier.size(38.dp)) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call", modifier = Modifier.size(19.dp))
                            }
                            IconButton(onClick = onRightMenuClick, modifier = Modifier.size(38.dp)) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(19.dp))
                            }
                        }
                        DockRightMode.NONE -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphingBackCloseIcon(morph: Float, tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val s = size.width / 24f
        val stroke = 2.2.dp.toPx()
        val m = morph.coerceIn(0f, 1f)

        drawLine(
            color = tint,
            start = Offset(lerp(19f, 18f, m) * s, lerp(12f, 6f, m) * s),
            end = Offset(lerp(5f, 6f, m) * s, lerp(12f, 18f, m) * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(lerp(12f, 6f, m) * s, lerp(5f, 6f, m) * s),
            end = Offset(lerp(5f, 18f, m) * s, lerp(12f, 18f, m) * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        val alpha3 = (1f - m * 2.4f).coerceAtLeast(0f)
        if (alpha3 > 0.01f) {
            drawLine(
                color = tint.copy(alpha = alpha3),
                start = Offset(12f * s, 19f * s),
                end = Offset(5f * s, 12f * s),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

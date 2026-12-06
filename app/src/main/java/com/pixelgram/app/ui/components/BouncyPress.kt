package com.pixelgram.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.pixelgram.app.ui.theme.LocalReducedMotion

/**
 * Material 3 Expressive draw-phase spring press feedback modifier.
 * Uses `MaterialTheme.motionScheme.fastSpatialSpec()` and `requireUnconsumed = false`
 * so every row, chip, pill, and bubble feels lively without blocking click/scroll/swipe.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun Modifier.bouncyPress(pressedScale: Float = 0.97f): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return@composed this

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "bouncyPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

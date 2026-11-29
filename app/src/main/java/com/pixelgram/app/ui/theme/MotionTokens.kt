package com.pixelgram.app.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * Locked critically-damped TuneLit zero-sum dock spring (dampingRatio=0.95f, stiffness=920f)
 * plus M3 Expressive motion tokens.
 */
object MotionTokens {
    fun <T> dockZeroSum(): SpringSpec<T> = spring(
        dampingRatio = 0.95f,
        stiffness = 920f
    )

    fun <T> micro(): SpringSpec<T> = spring(
        dampingRatio = 0.82f,
        stiffness = 900f
    )

    fun <T> spatial(): SpringSpec<T> = spring(
        dampingRatio = 0.76f,
        stiffness = 420f
    )

    fun <T> dismiss(): SpringSpec<T> = spring(
        dampingRatio = 0.88f,
        stiffness = 650f
    )
}

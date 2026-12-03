package com.pixelgram.app.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

object MotionTokens {
    // Material 3 Expressive spring physics: noticeable, fluid, non-instantaneous
    fun <T> dockZeroSum(): SpringSpec<T> = spring(dampingRatio = 0.74f, stiffness = 460f)
    fun <T> micro(): SpringSpec<T> = spring(dampingRatio = 0.78f, stiffness = 620f)
    fun <T> spatial(): SpringSpec<T> = spring(dampingRatio = 0.72f, stiffness = 360f)
    fun <T> effects(): SpringSpec<T> = spring(dampingRatio = 1.0f, stiffness = 420f)
    fun <T> dismiss(): SpringSpec<T> = spring(dampingRatio = 0.85f, stiffness = 520f)
}

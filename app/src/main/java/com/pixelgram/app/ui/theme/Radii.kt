package com.pixelgram.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalReducedMotion = staticCompositionLocalOf { false }

object PixelRadii {
    val SheetTop = 28.dp
    val GroupedOuter = 20.dp
    val GroupedInner = 4.dp
    val BubbleOuter = 22.dp
    val BubbleInner = 4.dp
    val ContextMenu = 24.dp
    val BannerCard = 20.dp

    fun groupedRowShape(index: Int, count: Int): RoundedCornerShape {
        if (count <= 1) return RoundedCornerShape(GroupedOuter)
        return when (index) {
            0 -> RoundedCornerShape(
                topStart = GroupedOuter,
                topEnd = GroupedOuter,
                bottomStart = GroupedInner,
                bottomEnd = GroupedInner
            )
            count - 1 -> RoundedCornerShape(
                topStart = GroupedInner,
                topEnd = GroupedInner,
                bottomStart = GroupedOuter,
                bottomEnd = GroupedOuter
            )
            else -> RoundedCornerShape(GroupedInner)
        }
    }
}

private val LightPastelAvatars = listOf(
    Color(0xFFE7E8E2) to Color(0xFF61645C),
    Color(0xFFD5E6C7) to Color(0xFF283A21),
    Color(0xFFD3E3FD) to Color(0xFF041E49),
    Color(0xFFFFE0B2) to Color(0xFF3E2200),
    Color(0xFFF9DEDC) to Color(0xFF410E0B),
    Color(0xFFE8DEF8) to Color(0xFF21005D),
    Color(0xFFC2E7FF) to Color(0xFF001D35),
    Color(0xFFFFD8E4) to Color(0xFF31111D)
)

private val DarkPastelAvatars = listOf(
    Color(0xFF2D302A) to Color(0xFFC4C8BC),
    Color(0xFF384C30) to Color(0xFFD5E6C7),
    Color(0xFF0842A0) to Color(0xFFD3E3FD),
    Color(0xFF6F3800) to Color(0xFFFFE0B2),
    Color(0xFF8C1D18) to Color(0xFFF9DEDC),
    Color(0xFF4F378B) to Color(0xFFE8DEF8),
    Color(0xFF004A77) to Color(0xFFC2E7FF),
    Color(0xFF633B48) to Color(0xFFFFD8E4)
)

fun expressiveAvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val palette = if (isDark) DarkPastelAvatars else LightPastelAvatars
    val idx = (key.hashCode() and 0x7fffffff) % palette.size
    return palette[idx]
}

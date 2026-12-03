package com.pixelgram.app.ui.theme

import androidx.compose.ui.graphics.Color

enum class PixelAccent(val label: String, val swatch: Color) {
    ESPRESSO("Warm Espresso", Color(0xFF6E3E1F)),
    PLUM("Plum Ambient", Color(0xFF5C2C40)),
    SAGE("Messages Sage", Color(0xFFC4D7B2)),
    SKY("Telegram Sky", Color(0xFF9BC4FF)),
    VIOLET("Expressive Violet", Color(0xFFD0BCFF))
}

object PixelColors {
    val DarkSurface = Color(0xFF0B0D0E)
    val DarkChatCanvas = Color(0xFF111315)
    val DarkCard = Color(0xFF16181A)
    val DarkElevated = Color(0xFF23272B)
    val DarkOnSurface = Color(0xFFECEEF0)
    val DarkOnSurfaceVariant = Color(0xFF9AA0A6)
    val DarkOutline = Color(0x1CFFFFFF)
    val DarkOutlineStrong = Color(0x30FFFFFF)

    val LightSurface = Color(0xFFF6F8FA)
    val LightChatCanvas = Color(0xFFFFFFFF)
    val LightCard = Color(0xFFFFFFFF)
    val LightElevated = Color(0xFFE5EAF0)
    val LightOnSurface = Color(0xFF14181F)
    val LightOnSurfaceVariant = Color(0xFF5F6773)
    val LightOutline = Color(0x1C14181F)
    val LightOutlineStrong = Color(0x2E14181F)

    // Editorial Adaptive Surfaces (from reference mockups)
    val EspressoLightBg = Color(0xFFFDF1E7)
    val EspressoLightCard = Color(0xFFF6E6D8)
    val EspressoLightInk = Color(0xFF3C2314)
    val EspressoLightMute = Color(0xFF8A6A56)
    val EspressoDockBg = Color(0xFF28180E)

    val PlumLightBg = Color(0xFFFDF2F6)
    val PlumLightCard = Color(0xFFF7E5EC)
    val PlumLightInk = Color(0xFF38212E)
    val PlumLightMute = Color(0xFF876979)
    val PlumDockBg = Color(0xFF250B16)
    val PlumGlowLeft = Color(0x6BF48FD6)
    val PlumGlowRight = Color(0x616EEEE0)

    val UnreadPink = Color(0xFFF4B8C3)
    val OnUnreadPink = Color(0xFF3E101A)
}

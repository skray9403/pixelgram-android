package com.pixelgram.app.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PixelExtraColors(
    val chatCanvas: Color,
    val cardSurface: Color,
    val elevatedSurface: Color,
    val bubbleOut: Color,
    val bubbleOutText: Color,
    val bubbleIn: Color,
    val bubbleInText: Color,
    val pillOutline: Color,
    val dockSurface: Color
)

val LocalPixelColors = staticCompositionLocalOf {
    PixelExtraColors(
        chatCanvas = PixelColors.DarkChatCanvas,
        cardSurface = PixelColors.DarkCard,
        elevatedSurface = PixelColors.DarkElevated,
        bubbleOut = Color(0xFFC4D7B2),
        bubbleOutText = Color(0xFF16220E),
        bubbleIn = Color(0xFF212426),
        bubbleInText = PixelColors.DarkOnSurface,
        pillOutline = PixelColors.DarkOutlineStrong,
        dockSurface = Color(0xEB16181B)
    )
}

@Composable
fun PixelGramTheme(
    darkTheme: Boolean = true,
    accent: PixelAccent = PixelAccent.SAGE,
    content: @Composable () -> Unit
) {
    val (primary, onPrimary, primaryContainer, onPrimaryContainer) = when (accent) {
        PixelAccent.SAGE -> if (darkTheme) {
            listOf(Color(0xFFC4D7B2), Color(0xFF16220E), Color(0xFF35412E), Color(0xFFD8E9C8))
        } else {
            listOf(Color(0xFF3F6212), Color.White, Color(0xFFDCECC9), Color(0xFF182909))
        }
        PixelAccent.SKY -> if (darkTheme) {
            listOf(Color(0xFF9BC4FF), Color(0xFF06214D), Color(0xFF1D3557), Color(0xFFDCEAFF))
        } else {
            listOf(Color(0xFF1A73E8), Color.White, Color(0xFFD8E7FF), Color(0xFF072E6B))
        }
        PixelAccent.VIOLET -> if (darkTheme) {
            listOf(Color(0xFFD0BCFF), Color(0xFF381E72), Color(0xFF3E2D68), Color(0xFFEFE6FF))
        } else {
            listOf(Color(0xFF6750A4), Color.White, Color(0xFFEADDFF), Color(0xFF21005D))
        }
    }

    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            background = PixelColors.DarkSurface,
            surface = PixelColors.DarkSurface,
            surfaceVariant = PixelColors.DarkElevated,
            onBackground = PixelColors.DarkOnSurface,
            onSurface = PixelColors.DarkOnSurface,
            onSurfaceVariant = PixelColors.DarkOnSurfaceVariant,
            outline = PixelColors.DarkOutline,
            outlineVariant = PixelColors.DarkOutlineStrong
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            background = PixelColors.LightSurface,
            surface = PixelColors.LightSurface,
            surfaceVariant = PixelColors.LightElevated,
            onBackground = PixelColors.LightOnSurface,
            onSurface = PixelColors.LightOnSurface,
            onSurfaceVariant = PixelColors.LightOnSurfaceVariant,
            outline = PixelColors.LightOutline,
            outlineVariant = PixelColors.LightOutlineStrong
        )
    }

    val extra = if (darkTheme) {
        PixelExtraColors(
            chatCanvas = PixelColors.DarkChatCanvas,
            cardSurface = PixelColors.DarkCard,
            elevatedSurface = PixelColors.DarkElevated,
            bubbleOut = primary,
            bubbleOutText = onPrimary,
            bubbleIn = Color(0xFF212426),
            bubbleInText = PixelColors.DarkOnSurface,
            pillOutline = PixelColors.DarkOutlineStrong,
            dockSurface = Color(0xEB16181B)
        )
    } else {
        PixelExtraColors(
            chatCanvas = PixelColors.LightChatCanvas,
            cardSurface = PixelColors.LightCard,
            elevatedSurface = PixelColors.LightElevated,
            bubbleOut = primaryContainer,
            bubbleOutText = onPrimaryContainer,
            bubbleIn = Color(0xFFEFF2F5),
            bubbleInText = PixelColors.LightOnSurface,
            pillOutline = PixelColors.LightOutlineStrong,
            dockSurface = Color(0xF5FFFFFF)
        )
    }

    CompositionLocalProvider(LocalPixelColors provides extra) {
        MaterialTheme(colorScheme = scheme) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
                content()
            }
        }
    }
}

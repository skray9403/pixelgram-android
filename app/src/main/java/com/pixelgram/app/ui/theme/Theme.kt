package com.pixelgram.app.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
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
    val dockSurface: Color,
    val onDockSurface: Color,
    val dockActivePill: Color,
    val ambientGlowLeft: Color = Color.Transparent,
    val ambientGlowRight: Color = Color.Transparent
)

val LocalPixelColors = staticCompositionLocalOf {
    PixelExtraColors(
        chatCanvas = PixelColors.EspressoLightBg,
        cardSurface = PixelColors.EspressoLightCard,
        elevatedSurface = Color(0xFFEBD5C3),
        bubbleOut = Color(0xFF6E3E1F),
        bubbleOutText = PixelColors.EspressoLightBg,
        bubbleIn = Color(0xFFF4E2D3),
        bubbleInText = PixelColors.EspressoLightInk,
        pillOutline = Color(0x1F3C2314),
        dockSurface = PixelColors.EspressoDockBg,
        onDockSurface = PixelColors.EspressoLightBg,
        dockActivePill = Color(0xFF6E3E1F)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PixelGramTheme(
    darkTheme: Boolean = false,
    accent: PixelAccent = PixelAccent.ESPRESSO,
    content: @Composable () -> Unit
) {
    val (primary, onPrimary, primaryContainer, onPrimaryContainer) = when (accent) {
        PixelAccent.ESPRESSO -> if (darkTheme) {
            listOf(Color(0xFFE5B896), Color(0xFF28180E), Color(0xFF6E3E1F), Color(0xFFFDF1E7))
        } else {
            listOf(Color(0xFF6E3E1F), PixelColors.EspressoLightBg, Color(0xFFEBD5C3), PixelColors.EspressoLightInk)
        }
        PixelAccent.PLUM -> if (darkTheme) {
            listOf(Color(0xFFF2B8D4), Color(0xFF250B16), Color(0xFF5C2C40), Color(0xFFFDF2F6))
        } else {
            listOf(Color(0xFF5C2C40), PixelColors.PlumLightBg, Color(0xFFEED5E0), PixelColors.PlumLightInk)
        }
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

    val surfaceBg = when {
        darkTheme -> PixelColors.DarkSurface
        accent == PixelAccent.ESPRESSO -> PixelColors.EspressoLightBg
        accent == PixelAccent.PLUM -> PixelColors.PlumLightBg
        else -> PixelColors.LightSurface
    }
    val onSurfaceInk = when {
        darkTheme -> PixelColors.DarkOnSurface
        accent == PixelAccent.ESPRESSO -> PixelColors.EspressoLightInk
        accent == PixelAccent.PLUM -> PixelColors.PlumLightInk
        else -> PixelColors.LightOnSurface
    }
    val onSurfaceMute = when {
        darkTheme -> PixelColors.DarkOnSurfaceVariant
        accent == PixelAccent.ESPRESSO -> PixelColors.EspressoLightMute
        accent == PixelAccent.PLUM -> PixelColors.PlumLightMute
        else -> PixelColors.LightOnSurfaceVariant
    }

    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            background = surfaceBg,
            surface = surfaceBg,
            surfaceVariant = PixelColors.DarkElevated,
            onBackground = onSurfaceInk,
            onSurface = onSurfaceInk,
            onSurfaceVariant = onSurfaceMute,
            outline = PixelColors.DarkOutline,
            outlineVariant = PixelColors.DarkOutlineStrong
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onSurfaceInk,
            background = surfaceBg,
            surface = surfaceBg,
            surfaceVariant = primaryContainer,
            onBackground = onSurfaceInk,
            onSurface = onSurfaceInk,
            onSurfaceVariant = onSurfaceMute,
            outline = PixelColors.LightOutline,
            outlineVariant = PixelColors.LightOutlineStrong
        )
    }

    val extra = when {
        darkTheme -> PixelExtraColors(
            chatCanvas = PixelColors.DarkChatCanvas,
            cardSurface = PixelColors.DarkCard,
            elevatedSurface = PixelColors.DarkElevated,
            bubbleOut = primary,
            bubbleOutText = onPrimary,
            bubbleIn = Color(0xFF212426),
            bubbleInText = PixelColors.DarkOnSurface,
            pillOutline = PixelColors.DarkOutlineStrong,
            dockSurface = if (accent == PixelAccent.PLUM) PixelColors.PlumDockBg else if (accent == PixelAccent.ESPRESSO) PixelColors.EspressoDockBg else Color(0xEB16181B),
            onDockSurface = PixelColors.DarkOnSurface,
            dockActivePill = if (accent == PixelAccent.PLUM) Color(0xFF5C2C40) else if (accent == PixelAccent.ESPRESSO) Color(0xFF6E3E1F) else PixelColors.DarkElevated,
            ambientGlowLeft = if (accent == PixelAccent.PLUM) PixelColors.PlumGlowLeft.copy(alpha = 0.22f) else Color.Transparent,
            ambientGlowRight = if (accent == PixelAccent.PLUM) PixelColors.PlumGlowRight.copy(alpha = 0.18f) else Color.Transparent
        )
        accent == PixelAccent.ESPRESSO -> PixelExtraColors(
            chatCanvas = PixelColors.EspressoLightBg,
            cardSurface = PixelColors.EspressoLightCard,
            elevatedSurface = Color(0xFFEBD5C3),
            bubbleOut = Color(0xFF6E3E1F),
            bubbleOutText = PixelColors.EspressoLightBg,
            bubbleIn = Color(0xFFF4E2D3),
            bubbleInText = PixelColors.EspressoLightInk,
            pillOutline = Color(0x1F3C2314),
            dockSurface = PixelColors.EspressoDockBg,
            onDockSurface = PixelColors.EspressoLightBg,
            dockActivePill = Color(0xFF6E3E1F),
            ambientGlowLeft = Color(0x4AEBC39B),
            ambientGlowRight = Color(0x3ADCAF82)
        )
        accent == PixelAccent.PLUM -> PixelExtraColors(
            chatCanvas = PixelColors.PlumLightBg,
            cardSurface = PixelColors.PlumLightCard,
            elevatedSurface = Color(0xFFEED5E0),
            bubbleOut = Color(0xFF5C2C40),
            bubbleOutText = PixelColors.PlumLightBg,
            bubbleIn = Color(0xFFF5E2EA),
            bubbleInText = PixelColors.PlumLightInk,
            pillOutline = Color(0x1F38212E),
            dockSurface = PixelColors.PlumDockBg,
            onDockSurface = PixelColors.PlumLightBg,
            dockActivePill = Color(0xFF5C2C40),
            ambientGlowLeft = PixelColors.PlumGlowLeft,
            ambientGlowRight = PixelColors.PlumGlowRight
        )
        else -> PixelExtraColors(
            chatCanvas = PixelColors.LightChatCanvas,
            cardSurface = PixelColors.LightCard,
            elevatedSurface = PixelColors.LightElevated,
            bubbleOut = primaryContainer,
            bubbleOutText = onPrimaryContainer,
            bubbleIn = Color(0xFFEFF2F5),
            bubbleInText = PixelColors.LightOnSurface,
            pillOutline = PixelColors.LightOutlineStrong,
            dockSurface = Color(0xF5FFFFFF),
            onDockSurface = PixelColors.LightOnSurface,
            dockActivePill = PixelColors.LightElevated
        )
    }

    CompositionLocalProvider(LocalPixelColors provides extra) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            motionScheme = MotionScheme.expressive()
        ) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
                content()
            }
        }
    }
}

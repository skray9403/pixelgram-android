package com.pixelgram.app.ui.theme

import android.provider.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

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
    val ambientGlowRight: Color = Color.Transparent,
    val statusConnected: Color = Color(0xFF1E8E3E),
    val statusRingUnviewed: Color = Color(0xFF4F6346),
    val statusRingViewed: Color = Color(0xFFC5C8BC)
)

val LocalPixelColors = staticCompositionLocalOf {
    PixelExtraColors(
        chatCanvas = Color(0xFFFFFFFF),
        cardSurface = Color(0xFFF4F5F0),
        elevatedSurface = Color(0xFFE0E3DA),
        bubbleOut = Color(0xFF3F5936),
        bubbleOutText = Color(0xFFFFFFFF),
        bubbleIn = Color(0xFFE0E3DA),
        bubbleInText = Color(0xFF141612),
        pillOutline = Color(0xFFBEC2B6),
        dockSurface = Color(0xFFFFFFFF),
        onDockSurface = Color(0xFF141612),
        dockActivePill = Color(0xFFD8E3CF)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PixelGramTheme(
    darkTheme: Boolean = false,
    accent: PixelAccent = PixelAccent.SAGE,
    reducedMotionOverride: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemAnimatorScale = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
    }
    val reducedMotion = reducedMotionOverride || systemAnimatorScale == 0f

    val scheme = when (accent) {
        PixelAccent.SAGE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFBCE0A8),
                onPrimary = Color(0xFF1A2E14),
                primaryContainer = Color(0xFF344C2B),
                onPrimaryContainer = Color(0xFFE0F2D4),
                secondary = Color(0xFFC6D4BA),
                onSecondary = Color(0xFF23301E),
                secondaryContainer = Color(0xFF3B4A35),
                onSecondaryContainer = Color(0xFFE4F0DA),
                tertiary = Color(0xFFA6DBDB),
                onTertiary = Color(0xFF003737),
                tertiaryContainer = Color(0xFF1E5252),
                onTertiaryContainer = Color(0xFFC8F2F2),
                background = Color(0xFF151815),
                surface = Color(0xFF151815),
                onSurface = Color(0xFFF2F3ED),
                onSurfaceVariant = Color(0xFFCACFC3),
                surfaceContainerLowest = Color(0xFF1E221E),
                surfaceContainerLow = Color(0xFF252A25),
                surfaceContainer = Color(0xFF161916),
                surfaceContainerHigh = Color(0xFF2F342F),
                surfaceContainerHighest = Color(0xFF3B413B),
                outline = Color(0xFF969B8F),
                outlineVariant = Color(0xFF4A4F46),
                error = Color(0xFFF2B8B5),
                onError = Color(0xFF601410),
                errorContainer = Color(0xFF8C1D18),
                onErrorContainer = Color(0xFFF9DEDC)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF3F5936),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFCDE5BE),
                onPrimaryContainer = Color(0xFF10210C),
                secondary = Color(0xFF4C5C45),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFD8E3CF),
                onSecondaryContainer = Color(0xFF131F10),
                tertiary = Color(0xFF2B5E5E),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFB5E6E6),
                onTertiaryContainer = Color(0xFF002020),
                background = Color(0xFFECEEE7),
                surface = Color(0xFFECEEE7),
                onSurface = Color(0xFF141612),
                onSurfaceVariant = Color(0xFF3E4239),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF4F5F0),
                surfaceContainer = Color(0xFFE9EBE4),
                surfaceContainerHigh = Color(0xFFE0E3DA),
                surfaceContainerHighest = Color(0xFFD6DAD0),
                outline = Color(0xFF6B6F65),
                outlineVariant = Color(0xFFBEC2B6),
                error = Color(0xFFB3261E),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFF9DEDC),
                onErrorContainer = Color(0xFF410E0B)
            )
        }

        PixelAccent.SKY -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF99CBFA),
                onPrimary = Color(0xFF003353),
                primaryContainer = Color(0xFF12486F),
                onPrimaryContainer = Color(0xFFD6EBFF),
                secondary = Color(0xFFB6C8DA),
                onSecondary = Color(0xFF1F3242),
                secondaryContainer = Color(0xFF2D4356),
                onSecondaryContainer = Color(0xFFDAEAF9),
                tertiary = Color(0xFFC6C3EC),
                onTertiary = Color(0xFF2E2C4E),
                tertiaryContainer = Color(0xFF444365),
                onTertiaryContainer = Color(0xFFE4E1FF),
                background = Color(0xFF11161B),
                surface = Color(0xFF11161B),
                onSurface = Color(0xFFEDF2F7),
                onSurfaceVariant = Color(0xFFC2CCD6),
                surfaceContainerLowest = Color(0xFF192028),
                surfaceContainerLow = Color(0xFF202832),
                surfaceContainer = Color(0xFF131920),
                surfaceContainerHigh = Color(0xFF29333F),
                surfaceContainerHighest = Color(0xFF34404E),
                outline = Color(0xFF8D98A3),
                outlineVariant = Color(0xFF3E4954)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF1A5C8A),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFCFE5FF),
                onPrimaryContainer = Color(0xFF001D33),
                secondary = Color(0xFF4E6070),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFD2E4F5),
                onSecondaryContainer = Color(0xFF0B1D2B),
                tertiary = Color(0xFF5C5B7E),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFE2DFFF),
                onTertiaryContainer = Color(0xFF191837),
                background = Color(0xFFEAF0F6),
                surface = Color(0xFFEAF0F6),
                onSurface = Color(0xFF13181D),
                onSurfaceVariant = Color(0xFF3E4852),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF3F6FA),
                surfaceContainer = Color(0xFFE6ECF2),
                surfaceContainerHigh = Color(0xFFDCE4EC),
                surfaceContainerHighest = Color(0xFFD1DBE6),
                outline = Color(0xFF6D7782),
                outlineVariant = Color(0xFFBCC6D0)
            )
        }

        PixelAccent.ESPRESSO -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFE5B896),
                onPrimary = Color(0xFF28180E),
                primaryContainer = Color(0xFF6E3E1F),
                onPrimaryContainer = Color(0xFFFDF1E7),
                secondary = Color(0xFFD7C2B4),
                onSecondary = Color(0xFF3A2A20),
                secondaryContainer = Color(0xFF4D372B),
                onSecondaryContainer = Color(0xFFF4DFD1),
                background = Color(0xFF161311),
                surface = Color(0xFF161311),
                onSurface = Color(0xFFF3ECE7),
                onSurfaceVariant = Color(0xFFCFC4BC),
                surfaceContainerLowest = Color(0xFF201B18),
                surfaceContainerLow = Color(0xFF27211E),
                surfaceContainer = Color(0xFF181412),
                surfaceContainerHigh = Color(0xFF312A26),
                surfaceContainerHighest = Color(0xFF3D3530),
                outlineVariant = Color(0xFF50453E)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF6E3E1F),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEBD5C3),
                onPrimaryContainer = Color(0xFF281407),
                secondary = Color(0xFF725B4B),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFF4DFD1),
                onSecondaryContainer = Color(0xFF29180D),
                background = Color(0xFFF5ECE4),
                surface = Color(0xFFF5ECE4),
                onSurface = Color(0xFF1F1915),
                onSurfaceVariant = Color(0xFF51443B),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFFAF4EE),
                surfaceContainer = Color(0xFFF1E7DE),
                surfaceContainerHigh = Color(0xFFE9DDD2),
                surfaceContainerHighest = Color(0xFFE0D2C5),
                outlineVariant = Color(0xFFD0C0B3)
            )
        }

        PixelAccent.PLUM -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFF2B8D4),
                onPrimary = Color(0xFF250B16),
                primaryContainer = Color(0xFF5C2C40),
                onPrimaryContainer = Color(0xFFFDF2F6),
                secondary = Color(0xFFDABEC8),
                onSecondary = Color(0xFF3B2630),
                secondaryContainer = Color(0xFF4F3240),
                onSecondaryContainer = Color(0xFFF7DCE7),
                background = Color(0xFF171215),
                surface = Color(0xFF171215),
                onSurface = Color(0xFFF4ECEF),
                onSurfaceVariant = Color(0xFFD2C3C9),
                surfaceContainerLowest = Color(0xFF211A1E),
                surfaceContainerLow = Color(0xFF292125),
                surfaceContainer = Color(0xFF191417),
                surfaceContainerHigh = Color(0xFF33292E),
                surfaceContainerHighest = Color(0xFF3F343A),
                outlineVariant = Color(0xFF53444C)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF5C2C40),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEED5E0),
                onPrimaryContainer = Color(0xFF250B16),
                secondary = Color(0xFF6E535F),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFF5DCE6),
                onSecondaryContainer = Color(0xFF27131C),
                background = Color(0xFFF5ECEF),
                surface = Color(0xFFF5ECEF),
                onSurface = Color(0xFF20181C),
                onSurfaceVariant = Color(0xFF514349),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFFAF3F6),
                surfaceContainer = Color(0xFFF1E6EB),
                surfaceContainerHigh = Color(0xFFE8DBE1),
                surfaceContainerHighest = Color(0xFFDFD0D7),
                outlineVariant = Color(0xFFCDBDC4)
            )
        }

        PixelAccent.VIOLET -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFD0BCFF),
                onPrimary = Color(0xFF381E72),
                primaryContainer = Color(0xFF4F378B),
                onPrimaryContainer = Color(0xFFEADDFF),
                secondary = Color(0xFFCCC2DC),
                onSecondary = Color(0xFF332D41),
                secondaryContainer = Color(0xFF4A4458),
                onSecondaryContainer = Color(0xFFE8DEF8),
                background = Color(0xFF141218),
                surface = Color(0xFF141218),
                onSurface = Color(0xFFE6E0E9),
                onSurfaceVariant = Color(0xFFCAC4D0),
                surfaceContainerLowest = Color(0xFF1D1B22),
                surfaceContainerLow = Color(0xFF24212A),
                surfaceContainer = Color(0xFF17151B),
                surfaceContainerHigh = Color(0xFF2E2A35),
                surfaceContainerHighest = Color(0xFF393541),
                outlineVariant = Color(0xFF49454F)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF6750A4),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEADDFF),
                onPrimaryContainer = Color(0xFF21005D),
                secondary = Color(0xFF625B71),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE8DEF8),
                onSecondaryContainer = Color(0xFF1D192B),
                background = Color(0xFFF1EEF7),
                surface = Color(0xFFF1EEF7),
                onSurface = Color(0xFF1D1B20),
                onSurfaceVariant = Color(0xFF49454F),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF7F4FC),
                surfaceContainer = Color(0xFFECE8F3),
                surfaceContainerHigh = Color(0xFFE3DFEB),
                surfaceContainerHighest = Color(0xFFDAD5E3),
                outlineVariant = Color(0xFFCAC4D0)
            )
        }
    }

    val extra = PixelExtraColors(
        chatCanvas = scheme.surfaceContainerLowest,
        cardSurface = scheme.surfaceContainerLow,
        elevatedSurface = scheme.surfaceContainerHigh,
        bubbleOut = scheme.primary,
        bubbleOutText = scheme.onPrimary,
        bubbleIn = scheme.surfaceContainerHigh,
        bubbleInText = scheme.onSurface,
        pillOutline = scheme.outlineVariant,
        dockSurface = if (darkTheme) scheme.surfaceContainerHigh else scheme.surfaceContainerLowest,
        onDockSurface = scheme.onSurface,
        dockActivePill = scheme.secondaryContainer,
        ambientGlowLeft = Color.Transparent,
        ambientGlowRight = Color.Transparent,
        statusConnected = if (darkTheme) Color(0xFF81C995) else Color(0xFF1E8E3E),
        statusRingUnviewed = scheme.primary,
        statusRingViewed = scheme.outlineVariant
    )

    CompositionLocalProvider(
        LocalPixelColors provides extra,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive()
        ) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
                content()
            }
        }
    }
}

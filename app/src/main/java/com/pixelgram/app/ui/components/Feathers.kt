package com.pixelgram.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TopFeather(
    modifier: Modifier = Modifier,
    extraHeight: Dp = 44.dp,
    surfaceColor: Color = MaterialTheme.colorScheme.surface
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(statusTop + extraHeight)
            .background(
                Brush.verticalGradient(
                    0.0f to surfaceColor.copy(alpha = 0.98f),
                    0.55f to surfaceColor.copy(alpha = 0.78f),
                    1.0f to Color.Transparent
                )
            )
    )
}

@Composable
fun BottomFeather(
    modifier: Modifier = Modifier,
    height: Dp = 88.dp,
    surfaceColor: Color = MaterialTheme.colorScheme.surface
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.46f to surfaceColor.copy(alpha = 0.80f),
                    1.0f to surfaceColor.copy(alpha = 0.98f)
                )
            )
    )
}


@Composable
fun AmbientTopMeshGlow(modifier: Modifier = Modifier) {
    val extra = com.pixelgram.app.ui.theme.LocalPixelColors.current
    Box(
        modifier = modifier.drawBehind {
            if (extra.ambientGlowLeft != Color.Transparent) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(extra.ambientGlowLeft, Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.12f),
                        radius = size.width * 0.75f
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.18f, size.height * 0.12f)
                )
            }
            if (extra.ambientGlowRight != Color.Transparent) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(extra.ambientGlowRight, Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.14f),
                        radius = size.width * 0.70f
                    ),
                    radius = size.width * 0.70f,
                    center = Offset(size.width * 0.86f, size.height * 0.14f)
                )
            }
        }
    )
}

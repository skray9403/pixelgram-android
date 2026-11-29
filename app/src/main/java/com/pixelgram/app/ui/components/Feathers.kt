package com.pixelgram.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TopFeather(
    modifier: Modifier = Modifier,
    height: Dp = 68.dp,
    surfaceColor: Color = MaterialTheme.colorScheme.surface
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0.0f to surfaceColor.copy(alpha = 0.98f),
                    0.52f to surfaceColor.copy(alpha = 0.74f),
                    1.0f to Color.Transparent
                )
            )
    )
}

@Composable
fun BottomFeather(
    modifier: Modifier = Modifier,
    height: Dp = 84.dp,
    surfaceColor: Color = MaterialTheme.colorScheme.surface
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.46f to surfaceColor.copy(alpha = 0.78f),
                    1.0f to surfaceColor.copy(alpha = 0.98f)
                )
            )
    )
}

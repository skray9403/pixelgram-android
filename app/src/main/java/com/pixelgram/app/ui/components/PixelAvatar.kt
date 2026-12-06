package com.pixelgram.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.td.ChatKind
import com.pixelgram.app.ui.theme.LocalPixelColors
import com.pixelgram.app.ui.theme.expressiveAvatarColors
import java.io.File

@Composable
fun PixelAvatar(
    key: String,
    initials: String,
    photoPath: String? = null,
    size: Dp = 48.dp,
    kind: ChatKind = ChatKind.Private,
    isOnline: Boolean = false,
    ringBorder: BorderStroke? = null,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (bg, fg) = remember(key, isDark) { expressiveAvatarColors(key, isDark) }
    val bitmap = remember(photoPath) {
        photoPath?.takeIf { it.isNotBlank() }?.let { path ->
            val f = File(path)
            if (f.exists()) runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull() else null
        }
    }
    val extra = LocalPixelColors.current

    Box(modifier = modifier.size(size)) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = if (kind == ChatKind.Saved) MaterialTheme.colorScheme.primaryContainer else bg,
            border = ringBorder
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    kind == ChatKind.Saved -> Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = "Saved Messages",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(size * 0.46f)
                    )
                    bitmap != null -> Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    else -> Text(
                        text = initials.take(2),
                        color = fg,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (size.value * 0.34f).sp
                    )
                }
            }
        }

        if (isOnline && kind == ChatKind.Private) {
            Surface(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = extra.statusConnected,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {}
        } else if (kind == ChatKind.Secret) {
            Surface(
                modifier = Modifier
                    .size(17.dp)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Secret Chat",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

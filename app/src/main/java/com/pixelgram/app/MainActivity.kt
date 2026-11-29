package com.pixelgram.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pixelgram.app.ui.navigation.PixelGramApp
import com.pixelgram.app.ui.theme.PixelAccent
import com.pixelgram.app.ui.theme.PixelGramTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            var isDark by rememberSaveable { mutableStateOf(true) }
            var accent by rememberSaveable { mutableStateOf(PixelAccent.SAGE) }

            PixelGramTheme(darkTheme = isDark, accent = accent) {
                PixelGramApp(
                    isDark = isDark,
                    onToggleDark = { isDark = !isDark },
                    accent = accent,
                    onSelectAccent = { accent = it }
                )
            }
        }
    }
}

package com.pixelgram.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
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
        val backend = (application as PixelGramApplication).backend
        setContent {
            var isDark by rememberSaveable { mutableStateOf(false) }
            var accent by rememberSaveable { mutableStateOf(PixelAccent.SAGE) }
            var reducedMotion by rememberSaveable { mutableStateOf(false) }

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            PixelGramTheme(
                darkTheme = isDark,
                accent = accent,
                reducedMotionOverride = reducedMotion
            ) {
                PixelGramApp(
                    backend = backend,
                    isDark = isDark,
                    onToggleDark = { isDark = !isDark },
                    accent = accent,
                    onSelectAccent = { accent = it },
                    reducedMotion = reducedMotion,
                    onToggleReducedMotion = { reducedMotion = !reducedMotion }
                )
            }
        }
    }
}

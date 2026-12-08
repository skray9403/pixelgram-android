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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pixelgram.app.ui.data.PixelPrefs
import com.pixelgram.app.ui.navigation.PixelGramApp
import com.pixelgram.app.ui.theme.PixelGramTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val backend = (application as PixelGramApplication).backend
        val prefs = PixelPrefs(applicationContext)
        setContent {
            var isDark by remember { mutableStateOf(prefs.isDark) }
            var accent by remember { mutableStateOf(prefs.accent) }
            var reducedMotion by remember { mutableStateOf(prefs.reducedMotion) }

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
                    prefs = prefs,
                    isDark = isDark,
                    onToggleDark = {
                        isDark = !isDark
                        prefs.isDark = isDark
                    },
                    accent = accent,
                    onSelectAccent = {
                        accent = it
                        prefs.accent = it
                    },
                    reducedMotion = reducedMotion,
                    onToggleReducedMotion = {
                        reducedMotion = !reducedMotion
                        prefs.reducedMotion = reducedMotion
                    }
                )
            }
        }
    }
}

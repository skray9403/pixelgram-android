package com.pixelgram.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.pixelgram.app.notify.PixelNotifier
import com.pixelgram.app.ui.data.PixelPrefs
import com.pixelgram.app.ui.navigation.PixelGramApp
import com.pixelgram.app.ui.theme.PixelGramTheme

class MainActivity : FragmentActivity() {
    private val pendingDeepLinkState = mutableStateOf<String?>(null)
    private val pendingNotifChatIdState = mutableStateOf<Long?>(null)

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeIntent(intent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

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
                    },
                    pendingDeepLink = pendingDeepLinkState.value,
                    onDeepLinkConsumed = { pendingDeepLinkState.value = null },
                    pendingNotifChatId = pendingNotifChatIdState.value,
                    onNotifChatConsumed = { pendingNotifChatIdState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        consumeIntent(intent)
    }

    private fun consumeIntent(intent: Intent?) {
        if (intent == null) return
        val notifChatId = intent.getLongExtra(PixelNotifier.EXTRA_CHAT_ID, 0L)
        if (notifChatId != 0L) {
            pendingNotifChatIdState.value = notifChatId
        }
        val uri = intent.dataString
        if (!uri.isNullOrBlank() && (uri.startsWith("tg://") || uri.contains("t.me/") || uri.contains("telegram.me/") || uri.contains("telegram.dog/"))) {
            pendingDeepLinkState.value = uri
        }
    }
}

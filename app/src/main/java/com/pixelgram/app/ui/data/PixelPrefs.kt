package com.pixelgram.app.ui.data

import android.content.Context
import com.pixelgram.app.ui.theme.PixelAccent

class PixelPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pixelgram_prefs", Context.MODE_PRIVATE)

    var isDark: Boolean
        get() = prefs.getBoolean("is_dark", false)
        set(value) { prefs.edit().putBoolean("is_dark", value).apply() }

    var accent: PixelAccent
        get() {
            val saved = prefs.getString("accent", PixelAccent.SAGE.name)
            return PixelAccent.entries.firstOrNull { it.name == saved } ?: PixelAccent.SAGE
        }
        set(value) { prefs.edit().putString("accent", value.name).apply() }

    var reducedMotion: Boolean
        get() = prefs.getBoolean("reduced_motion", false)
        set(value) { prefs.edit().putBoolean("reduced_motion", value).apply() }

    var compactDockEnabled: Boolean
        get() = prefs.getBoolean("compact_dock", true)
        set(value) { prefs.edit().putBoolean("compact_dock", value).apply() }

    var messageFontSizeSp: Float
        get() = prefs.getFloat("msg_font_size", 15f)
        set(value) { prefs.edit().putFloat("msg_font_size", value).apply() }

    var selectedLanguage: String
        get() = prefs.getString("language", "System") ?: "System"
        set(value) { prefs.edit().putString("language", value).apply() }

    var confirmSensitive: Boolean
        get() = prefs.getBoolean("confirm_sensitive", true)
        set(value) { prefs.edit().putBoolean("confirm_sensitive", value).apply() }

    var passcodePin: String
        get() = prefs.getString("passcode_pin", "") ?: ""
        set(value) { prefs.edit().putString("passcode_pin", value).apply() }

    var autoDownloadMobile: Boolean
        get() = prefs.getBoolean("auto_dl_mobile", true)
        set(value) { prefs.edit().putBoolean("auto_dl_mobile", value).apply() }

    var autoDownloadWifi: Boolean
        get() = prefs.getBoolean("auto_dl_wifi", true)
        set(value) { prefs.edit().putBoolean("auto_dl_wifi", value).apply() }

    var powerThreshold: Float
        get() = prefs.getFloat("power_threshold", 10f)
        set(value) { prefs.edit().putFloat("power_threshold", value).apply() }

    var animatedStickers: Boolean
        get() = prefs.getBoolean("animated_stickers", true)
        set(value) { prefs.edit().putBoolean("animated_stickers", value).apply() }

    var autoplayVideos: Boolean
        get() = prefs.getBoolean("autoplay_videos", true)
        set(value) { prefs.edit().putBoolean("autoplay_videos", value).apply() }

    var showBadgeIcon: Boolean
        get() = prefs.getBoolean("show_badge_icon", true)
        set(value) { prefs.edit().putBoolean("show_badge_icon", value).apply() }

    var includeMutedChats: Boolean
        get() = prefs.getBoolean("include_muted_chats", false)
        set(value) { prefs.edit().putBoolean("include_muted_chats", value).apply() }
}

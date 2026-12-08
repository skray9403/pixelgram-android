package com.pixelgram.app.ui.data

import android.content.Context
import com.pixelgram.app.ui.theme.PixelAccent
import org.json.JSONArray
import org.json.JSONObject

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

    var vaultPin: String
        get() = prefs.getString("vault_pin", "") ?: ""
        set(value) { prefs.edit().putString("vault_pin", value).apply() }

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

    var hidePhoneNumber: Boolean
        get() = prefs.getBoolean("hide_phone_number", false)
        set(value) { prefs.edit().putBoolean("hide_phone_number", value).apply() }

    var osNotificationsEnabled: Boolean
        get() = prefs.getBoolean("os_notifications_enabled", true)
        set(value) { prefs.edit().putBoolean("os_notifications_enabled", value).apply() }

    var hiddenChatIds: Set<Long>
        get() = prefs.getStringSet("hidden_chat_ids", emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()
        set(value) {
            prefs.edit().putStringSet("hidden_chat_ids", value.map { it.toString() }.toSet()).apply()
        }

    fun toggleHiddenChat(chatId: Long): Boolean {
        val current = hiddenChatIds.toMutableSet()
        val nowHidden = if (current.contains(chatId)) {
            current.remove(chatId)
            false
        } else {
            current.add(chatId)
            true
        }
        hiddenChatIds = current
        return nowHidden
    }

    fun hideChats(chatIds: Set<Long>) {
        if (chatIds.isEmpty()) return
        hiddenChatIds = hiddenChatIds + chatIds
    }

    fun unhideChats(chatIds: Set<Long>) {
        if (chatIds.isEmpty()) return
        hiddenChatIds = hiddenChatIds - chatIds
    }

    fun exportToJson(): String {
        val obj = JSONObject()
        obj.put("version", 1)
        obj.put("isDark", isDark)
        obj.put("accent", accent.name)
        obj.put("reducedMotion", reducedMotion)
        obj.put("compactDockEnabled", compactDockEnabled)
        obj.put("messageFontSizeSp", messageFontSizeSp.toDouble())
        obj.put("selectedLanguage", selectedLanguage)
        obj.put("confirmSensitive", confirmSensitive)
        obj.put("autoDownloadMobile", autoDownloadMobile)
        obj.put("autoDownloadWifi", autoDownloadWifi)
        obj.put("powerThreshold", powerThreshold.toDouble())
        obj.put("animatedStickers", animatedStickers)
        obj.put("autoplayVideos", autoplayVideos)
        obj.put("showBadgeIcon", showBadgeIcon)
        obj.put("includeMutedChats", includeMutedChats)
        obj.put("hidePhoneNumber", hidePhoneNumber)
        obj.put("osNotificationsEnabled", osNotificationsEnabled)
        val hiddenArr = JSONArray()
        hiddenChatIds.forEach { hiddenArr.put(it) }
        obj.put("hiddenChatIds", hiddenArr)
        return obj.toString(2)
    }

    fun importFromJson(raw: String): Boolean = runCatching {
        val obj = JSONObject(raw)
        if (obj.has("isDark")) isDark = obj.getBoolean("isDark")
        if (obj.has("accent")) {
            val acc = PixelAccent.entries.firstOrNull { it.name == obj.getString("accent") }
            if (acc != null) accent = acc
        }
        if (obj.has("reducedMotion")) reducedMotion = obj.getBoolean("reducedMotion")
        if (obj.has("compactDockEnabled")) compactDockEnabled = obj.getBoolean("compactDockEnabled")
        if (obj.has("messageFontSizeSp")) messageFontSizeSp = obj.getDouble("messageFontSizeSp").toFloat()
        if (obj.has("selectedLanguage")) selectedLanguage = obj.getString("selectedLanguage")
        if (obj.has("confirmSensitive")) confirmSensitive = obj.getBoolean("confirmSensitive")
        if (obj.has("autoDownloadMobile")) autoDownloadMobile = obj.getBoolean("autoDownloadMobile")
        if (obj.has("autoDownloadWifi")) autoDownloadWifi = obj.getBoolean("autoDownloadWifi")
        if (obj.has("powerThreshold")) powerThreshold = obj.getDouble("powerThreshold").toFloat()
        if (obj.has("animatedStickers")) animatedStickers = obj.getBoolean("animatedStickers")
        if (obj.has("autoplayVideos")) autoplayVideos = obj.getBoolean("autoplayVideos")
        if (obj.has("showBadgeIcon")) showBadgeIcon = obj.getBoolean("showBadgeIcon")
        if (obj.has("includeMutedChats")) includeMutedChats = obj.getBoolean("includeMutedChats")
        if (obj.has("hidePhoneNumber")) hidePhoneNumber = obj.getBoolean("hidePhoneNumber")
        if (obj.has("osNotificationsEnabled")) osNotificationsEnabled = obj.getBoolean("osNotificationsEnabled")
        if (obj.has("hiddenChatIds")) {
            val arr = obj.getJSONArray("hiddenChatIds")
            val ids = mutableSetOf<Long>()
            for (i in 0 until arr.length()) ids.add(arr.getLong(i))
            hiddenChatIds = ids
        }
        true
    }.getOrDefault(false)
}

package com.pixelgram.app.backend

import androidx.compose.ui.graphics.Color
import com.pixelgram.app.td.ChatRow
import com.pixelgram.app.td.FolderInfo
import com.pixelgram.app.td.LIST_ARCHIVE
import com.pixelgram.app.td.LIST_MAIN
import com.pixelgram.app.td.MessagePreview
import com.pixelgram.app.td.PreviewKind
import com.pixelgram.app.td.Seen
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.td.UserInfo
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.ContactItem
import org.drinkless.tdlib.TdApi
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object TdBridge {
    private val avatarPalette = listOf(
        Color(0xFF6E3E1F) to Color(0xFFFDF1E7),
        Color(0xFF5C2C40) to Color(0xFFFDF2F6),
        Color(0xFF2F6F7E) to Color.White,
        Color(0xFF3F6212) to Color.White,
        Color(0xFF1D4ED8) to Color.White,
        Color(0xFF7C2D58) to Color.White,
        Color(0xFF0F766E) to Color.White,
        Color(0xFF4338CA) to Color.White
    )

    fun avatarColorsFor(id: Long): Pair<Color, Color> {
        val idx = abs(id % avatarPalette.size).toInt()
        return avatarPalette[idx]
    }

    fun initialsFor(title: String): String {
        val parts = title.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    fun formatTime(epochSeconds: Int): String {
        if (epochSeconds <= 0) return ""
        val msgCal = Calendar.getInstance().apply { timeInMillis = epochSeconds * 1000L }
        val nowCal = Calendar.getInstance()
        return when {
            msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) ->
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochSeconds * 1000L))
            msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                nowCal.get(Calendar.DAY_OF_YEAR) - msgCal.get(Calendar.DAY_OF_YEAR) == 1 ->
                "Yesterday"
            else ->
                SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(epochSeconds * 1000L))
        }
    }

    fun previewText(preview: MessagePreview?): String {
        if (preview == null) return ""
        val prefix = preview.sender?.takeIf { it.isNotBlank() }?.let { "$it: " } ?: ""
        val body = when (preview.kind) {
            PreviewKind.Text -> preview.text
            PreviewKind.Photo -> if (preview.text.isNotBlank()) "Photo · ${preview.text}" else "Photo"
            PreviewKind.Video -> if (preview.text.isNotBlank()) "Video · ${preview.text}" else "Video"
            PreviewKind.Gif -> if (preview.text.isNotBlank()) "GIF · ${preview.text}" else "GIF"
            PreviewKind.Sticker -> if (preview.text.isNotBlank()) "${preview.text} Sticker" else "Sticker"
            PreviewKind.Voice -> if (preview.text.isNotBlank()) "Voice message · ${preview.text}" else "Voice message"
            PreviewKind.VideoNote -> "Video message"
            PreviewKind.Audio -> if (preview.text.isNotBlank()) "Audio · ${preview.text}" else "Audio"
            PreviewKind.File -> if (preview.text.isNotBlank()) "File · ${preview.text}" else "File"
            PreviewKind.Poll -> if (preview.text.isNotBlank()) "Poll · ${preview.text}" else "Poll"
            PreviewKind.Location -> "Location"
            PreviewKind.Contact -> if (preview.text.isNotBlank()) "Contact · ${preview.text}" else "Contact"
            PreviewKind.Gift -> if (preview.text.isNotBlank()) "Gift · ${preview.text}" else "Gift"
            PreviewKind.Service, PreviewKind.Other -> preview.text.ifBlank { "Message" }
        }
        return "$prefix$body"
    }

    fun ChatRow.toChatItem(
        folderTitles: List<String> = emptyList(),
        files: Map<Int, String> = emptyMap()
    ): ChatItem {
        val (bg, fg) = avatarColorsFor(id)
        val folderSet = buildSet {
            add("All")
            if (unread > 0) add("Unread")
            addAll(folderTitles)
        }
        return ChatItem(
            id = id.toString(),
            name = title.ifBlank { "Telegram Chat" },
            initials = initialsFor(title),
            avatarColor = bg,
            avatarTextColor = fg,
            preview = if (typing) "typing..." else previewText(preview),
            time = formatTime(date),
            unreadCount = unread,
            isOnline = online,
            isMuted = muted,
            folders = folderSet,
            photoPath = photoPath ?: files[photoFileId],
            chatIdLong = id,
            isPinned = pinned
        )
    }

    fun UserInfo.toContactItem(files: Map<Int, String> = emptyMap()): ContactItem {
        val (bg, fg) = avatarColorsFor(id)
        val statusText = when {
            online -> "online"
            bot -> "bot"
            seen == Seen.Recently -> "last seen recently"
            seen == Seen.Week -> "last seen within a week"
            seen == Seen.Month -> "last seen within a month"
            else -> "offline"
        }
        return ContactItem(
            id = id.toString(),
            name = name,
            initials = initialsFor(name),
            avatarColor = bg,
            avatarTextColor = fg,
            status = statusText,
            isOnline = online,
            photoPath = localPhoto ?: files[photoFileId],
            userIdLong = id
        )
    }

    fun TdApi.Message.toChatMessage(): ChatMessage {
        val body = when (val c = content) {
            is TdApi.MessageText -> c.text.text
            is TdApi.MessagePhoto -> c.caption.text.ifBlank { "📷 Photo" }
            is TdApi.MessageVideo -> c.caption.text.ifBlank { "🎥 Video" }
            is TdApi.MessageVoiceNote -> "🎤 Voice message (${c.voiceNote.duration}s)"
            is TdApi.MessageVideoNote -> "⭕ Video message (${c.videoNote.duration}s)"
            is TdApi.MessageAudio -> "🎵 ${c.audio.title.ifBlank { c.audio.fileName }}"
            is TdApi.MessageDocument -> c.caption.text.ifBlank { "📎 ${c.document.fileName}" }
            is TdApi.MessageSticker -> "${c.sticker.emoji} Sticker"
            is TdApi.MessageAnimatedEmoji -> c.emoji
            is TdApi.MessageAnimation -> c.caption.text.ifBlank { "GIF" }
            is TdApi.MessageLocation -> "📍 Location"
            is TdApi.MessageContact -> "👤 ${c.contact.firstName} ${c.contact.lastName}".trim()
            is TdApi.MessagePoll -> "📊 ${c.poll.question.text}"
            is TdApi.MessageCall -> "📞 Call (${c.duration}s)"
            else -> c.javaClass.simpleName.removePrefix("Message")
        }
        return ChatMessage(
            id = id.toString(),
            isOutgoing = isOutgoing,
            text = body,
            time = formatTime(date),
            msgIdLong = id
        )
    }

    suspend fun loadChatHistory(td: TdClient, chatId: Long, limit: Int = 50): List<ChatMessage> {
        val result = runCatching {
            td.send(TdApi.GetChatHistory(chatId, 0L, 0, limit, false))
        }.getOrNull() ?: return emptyList()
        return result.messages.orEmpty()
            .sortedBy { it.date * 1_000_000L + (it.id and 0xFFFFF) }
            .map { it.toChatMessage() }
    }

    suspend fun sendTextMessage(td: TdClient, chatId: Long, text: String): ChatMessage? {
        val content = TdApi.InputMessageText(
            TdApi.FormattedText(text, emptyArray()),
            null,
            false
        )
        val sent = runCatching {
            td.send(TdApi.SendMessage(chatId, null, null, null, null, content))
        }.getOrNull() ?: return null
        return sent.toChatMessage()
    }

    suspend fun loadContacts(td: TdClient, users: Map<Long, UserInfo>, files: Map<Int, String>): List<ContactItem> {
        val res = runCatching { td.send(TdApi.GetContacts()) }.getOrNull() ?: return emptyList()
        return res.userIds.toList().mapNotNull { uid ->
            val cached = users[uid]
            if (cached != null) {
                cached.toContactItem(files)
            } else {
                val u = runCatching { td.send(TdApi.GetUser(uid)) }.getOrNull() ?: return@mapNotNull null
                val name = listOf(u.firstName, u.lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "User" }
                val (bg, fg) = avatarColorsFor(u.id)
                ContactItem(
                    id = u.id.toString(),
                    name = name,
                    initials = initialsFor(name),
                    avatarColor = bg,
                    avatarTextColor = fg,
                    status = if (u.status is TdApi.UserStatusOnline) "online" else "recently",
                    isOnline = u.status is TdApi.UserStatusOnline,
                    photoPath = u.profilePhoto?.small?.local?.path?.takeIf { it.isNotBlank() },
                    userIdLong = u.id
                )
            }
        }
    }

    suspend fun openPrivateChat(td: TdClient, userId: Long): Long? =
        runCatching { td.send(TdApi.CreatePrivateChat(userId, false)).id }.getOrNull()

    suspend fun searchChatsOnServer(td: TdClient, query: String): List<Long> =
        runCatching { td.send(TdApi.SearchChatsOnServer(query, null, 20)).chatIds.toList() }.getOrElse { emptyList() }

    fun openChat(td: TdClient, chatId: Long, lastMessageId: Long) {
        td.fire(TdApi.OpenChat(chatId))
        if (lastMessageId != 0L) {
            td.fire(TdApi.ViewMessages(chatId, longArrayOf(lastMessageId), null, true))
        }
    }

    fun closeChat(td: TdClient, chatId: Long) {
        td.fire(TdApi.CloseChat(chatId))
    }

    fun togglePin(td: TdClient, chatId: Long, pinned: Boolean) {
        td.fire(TdApi.ToggleChatIsPinned(TdApi.ChatListMain(), chatId, pinned))
    }

    fun muteChat(td: TdClient, chatId: Long, muteSeconds: Int) {
        val settings = TdApi.ChatNotificationSettings().apply {
            useDefaultMuteFor = false
            muteFor = muteSeconds
            useDefaultSound = true
            useDefaultShowPreview = true
            useDefaultMuteStories = true
            useDefaultStorySound = true
            useDefaultShowStoryPoster = true
            useDefaultDisablePinnedMessageNotifications = true
            useDefaultDisableMentionNotifications = true
        }
        td.fire(TdApi.SetChatNotificationSettings(chatId, settings))
    }

    fun archiveChat(td: TdClient, chatId: Long) {
        td.fire(TdApi.AddChatToList(chatId, TdApi.ChatListArchive()))
    }

    fun deleteChatHistory(td: TdClient, chatId: Long) {
        td.fire(TdApi.DeleteChatHistory(chatId, true, false))
    }

    fun deleteMessages(td: TdClient, chatId: Long, msgIds: LongArray) {
        td.fire(TdApi.DeleteMessages(chatId, msgIds, true))
    }

    fun logout(td: TdClient) {
        td.fire(TdApi.LogOut())
    }
}

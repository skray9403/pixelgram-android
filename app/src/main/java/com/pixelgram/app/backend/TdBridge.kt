package com.pixelgram.app.backend

import androidx.compose.ui.graphics.Color
import com.pixelgram.app.td.ChatKind
import com.pixelgram.app.td.ChatRow
import com.pixelgram.app.td.MessagePreview
import com.pixelgram.app.td.PreviewKind
import com.pixelgram.app.td.Seen
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.td.UserInfo
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.ui.data.ChatMessage
import com.pixelgram.app.ui.data.ContactItem
import com.pixelgram.app.ui.data.SessionItem
import com.pixelgram.app.ui.data.NotificationScopesState
import com.pixelgram.app.ui.data.PollOptionItem
import com.pixelgram.app.ui.data.PrivacyRulesState
import com.pixelgram.app.ui.data.StorageStatsItem
import org.drinkless.tdlib.TdApi
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object TdBridge {
    private val avatarPalette = listOf(
        Color(0xFF3F5936) to Color.White,
        Color(0xFF1A5C8A) to Color.White,
        Color(0xFF5C2C40) to Color.White,
        Color(0xFF6E3E1F) to Color.White,
        Color(0xFF2B5E5E) to Color.White,
        Color(0xFF4F378B) to Color.White,
        Color(0xFF0F766E) to Color.White,
        Color(0xFF633B48) to Color.White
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
            when (kind) {
                ChatKind.Private, ChatKind.Secret, ChatKind.Saved -> add("Personal")
                ChatKind.Group -> add("Groups")
                ChatKind.Channel -> add("Channels")
                ChatKind.Bot -> add("Bots")
            }
            addAll(folderTitles)
        }
        return ChatItem(
            id = id.toString(),
            name = title.ifBlank { "Telegram Chat" },
            initials = initialsFor(title),
            avatarColor = bg,
            avatarTextColor = fg,
            preview = if (typing) "typing…" else previewText(preview),
            time = formatTime(date),
            unreadCount = unread,
            isOnline = online,
            isMuted = muted,
            folders = folderSet,
            photoPath = photoPath ?: files[photoFileId],
            chatIdLong = id,
            isPinned = pinned,
            kind = kind,
            isVerified = verified,
            isTyping = typing,
            userIdLong = userId,
            isForum = forum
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

    fun TdApi.Message.toChatMessage(
        files: Map<Int, String> = emptyMap(),
        users: Map<Long, UserInfo> = emptyMap(),
        chats: Map<Long, ChatRow> = emptyMap()
    ): ChatMessage {
        var mediaKind: String? = null
        var mediaFileId = 0
        var mediaLocalPath: String? = null
        var fileName: String? = null
        var fileSizeBytes = 0L
        var mediaDurationSec = 0
        var mimeType: String? = null
        var pollOptions: List<PollOptionItem> = emptyList()

        val body = when (val c = content) {
            is TdApi.MessageText -> c.text.text
            is TdApi.MessagePhoto -> {
                mediaKind = "photo"
                val best = c.photo.sizes.lastOrNull()?.photo
                mediaFileId = best?.id ?: 0
                mediaLocalPath = best?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                c.caption.text.ifBlank { "Photo" }
            }
            is TdApi.MessageVideo -> {
                mediaKind = "video"
                mediaFileId = c.video.video?.id ?: 0
                mediaLocalPath = c.video.video?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                fileName = c.video.fileName.ifBlank { "video.mp4" }
                fileSizeBytes = c.video.video?.size ?: 0L
                mediaDurationSec = c.video.duration
                mimeType = c.video.mimeType.ifBlank { "video/mp4" }
                c.caption.text.ifBlank { "Video" }
            }
            is TdApi.MessageVoiceNote -> {
                mediaKind = "voice"
                mediaFileId = c.voiceNote.voice?.id ?: 0
                mediaLocalPath = c.voiceNote.voice?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                mediaDurationSec = c.voiceNote.duration
                mimeType = c.voiceNote.mimeType.ifBlank { "audio/ogg" }
                "Voice message (${c.voiceNote.duration}s)"
            }
            is TdApi.MessageVideoNote -> {
                mediaKind = "video"
                mediaFileId = c.videoNote.video?.id ?: 0
                mediaLocalPath = c.videoNote.video?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                mediaDurationSec = c.videoNote.duration
                mimeType = "video/mp4"
                "Video message (${c.videoNote.duration}s)"
            }
            is TdApi.MessageAudio -> {
                mediaKind = "audio"
                mediaFileId = c.audio.audio?.id ?: 0
                mediaLocalPath = c.audio.audio?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                fileName = c.audio.title.ifBlank { c.audio.fileName }
                fileSizeBytes = c.audio.audio?.size ?: 0L
                mediaDurationSec = c.audio.duration
                mimeType = c.audio.mimeType.ifBlank { "audio/*" }
                c.audio.title.ifBlank { c.audio.fileName }
            }
            is TdApi.MessageDocument -> {
                mediaKind = "document"
                fileName = c.document.fileName
                fileSizeBytes = c.document.document?.size ?: 0L
                mediaFileId = c.document.document?.id ?: 0
                mediaLocalPath = c.document.document?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                mimeType = c.document.mimeType.ifBlank { "*/*" }
                c.caption.text.ifBlank { c.document.fileName }
            }
            is TdApi.MessageSticker -> {
                mediaKind = "sticker"
                val isWebp = c.sticker.format is TdApi.StickerFormatWebp
                val chosenFile = if (isWebp) {
                    c.sticker.sticker ?: c.sticker.thumbnail?.file
                } else {
                    c.sticker.thumbnail?.file ?: c.sticker.sticker
                }
                mediaFileId = chosenFile?.id ?: 0
                mediaLocalPath = chosenFile?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                c.sticker.emoji.ifBlank { "Sticker" }
            }
            is TdApi.MessageAnimatedEmoji -> c.emoji
            is TdApi.MessageAnimation -> {
                mediaKind = "video"
                mediaFileId = c.animation.animation?.id ?: 0
                mediaLocalPath = c.animation.animation?.local?.path?.takeIf { it.isNotBlank() } ?: files[mediaFileId]
                mimeType = c.animation.mimeType.ifBlank { "video/mp4" }
                c.caption.text.ifBlank { "GIF" }
            }
            is TdApi.MessageLocation -> "Location"
            is TdApi.MessageContact -> "${c.contact.firstName} ${c.contact.lastName}".trim()
            is TdApi.MessagePoll -> {
                mediaKind = "poll"
                pollOptions = c.poll.options.orEmpty().map { opt ->
                    PollOptionItem(
                        text = opt.text.text,
                        voterCount = opt.voterCount,
                        percentage = opt.votePercentage,
                        isChosen = opt.isChosen
                    )
                }
                c.poll.question.text
            }
            is TdApi.MessageCall -> "Call (${c.duration}s)"
            else -> c.javaClass.simpleName.removePrefix("Message")
        }

        val replyId = (replyTo as? TdApi.MessageReplyToMessage)?.messageId ?: 0L
        val views = interactionInfo?.viewCount ?: 0
        val inlineButtons = (replyMarkup as? TdApi.ReplyMarkupInlineKeyboard)?.rows.orEmpty().map { row ->
            row.orEmpty().map { btn ->
                when (val t = btn.type) {
                    is TdApi.InlineKeyboardButtonTypeUrl -> InlineButtonItem(btn.text.orEmpty(), url = t.url)
                    is TdApi.InlineKeyboardButtonTypeCallback -> InlineButtonItem(btn.text.orEmpty(), callbackData = t.data)
                    else -> InlineButtonItem(btn.text.orEmpty())
                }
            }
        }

        var resolvedSenderName = ""
        var resolvedSenderUserId = 0L
        var resolvedSenderUsername = ""
        var resolvedSenderPhoto: String? = null
        when (val sid = senderId) {
            is TdApi.MessageSenderUser -> {
                resolvedSenderUserId = sid.userId
                val u = users[sid.userId]
                if (u != null) {
                    resolvedSenderName = "${u.firstName} ${u.lastName}".trim()
                        .ifBlank { u.username?.let { "@$it" } ?: "User #${sid.userId}" }
                    resolvedSenderUsername = u.username.orEmpty()
                    resolvedSenderPhoto = u.localPhoto?.takeIf { it.isNotBlank() } ?: files[u.photoFileId]
                } else {
                    resolvedSenderName = "User #${sid.userId}"
                }
            }
            is TdApi.MessageSenderChat -> {
                val ch = chats[sid.chatId]
                resolvedSenderName = ch?.title ?: "Chat #${sid.chatId}"
                resolvedSenderPhoto = ch?.photoPath?.takeIf { it.isNotBlank() } ?: files[ch?.photoFileId ?: 0]
            }
        }

        return ChatMessage(
            id = id.toString(),
            isOutgoing = isOutgoing,
            text = body,
            time = formatTime(date),
            msgIdLong = id,
            senderName = resolvedSenderName,
            senderUserId = resolvedSenderUserId,
            senderUsername = resolvedSenderUsername,
            senderPhotoPath = resolvedSenderPhoto,
            replyToMsgId = replyId,
            mediaKind = mediaKind,
            mediaFileId = mediaFileId,
            mediaLocalPath = mediaLocalPath,
            fileName = fileName,
            fileSizeBytes = fileSizeBytes,
            viewsCount = views,
            mediaDurationSec = mediaDurationSec,
            mimeType = mimeType,
            pollOptions = pollOptions,
            inlineButtons = inlineButtons
        )
    }

    suspend fun loadChatHistory(
        td: TdClient,
        chatId: Long,
        files: Map<Int, String> = emptyMap(),
        limit: Int = 50,
        users: Map<Long, UserInfo> = emptyMap(),
        chats: Map<Long, ChatRow> = emptyMap()
    ): List<ChatMessage> {
        val result = runCatching {
            td.send(TdApi.GetChatHistory(chatId, 0L, 0, limit, false))
        }.getOrNull() ?: return emptyList()
        return result.messages.orEmpty()
            .sortedBy { it.date * 1_000_000L + (it.id and 0xFFFFF) }
            .map { it.toChatMessage(files, users, chats) }
    }

    suspend fun sendTextMessage(
        td: TdClient,
        chatId: Long,
        text: String,
        replyToMsgId: Long = 0L
    ): ChatMessage? {
        val content = TdApi.InputMessageText(
            TdApi.FormattedText(text, emptyArray()),
            null,
            false
        )
        val replyTo = if (replyToMsgId != 0L) {
            TdApi.InputMessageReplyToMessage(replyToMsgId, null, 0, "")
        } else {
            null
        }
        val sent = runCatching {
            td.send(TdApi.SendMessage(chatId, null, replyTo, null, null, content))
        }.getOrNull() ?: return null
        return sent.toChatMessage()
    }

    suspend fun sendPhotoMessage(
        td: TdClient,
        chatId: Long,
        localPath: String,
        caption: String = ""
    ): ChatMessage? {
        val photo = TdApi.InputPhoto(
            TdApi.InputFileLocal(localPath),
            null,
            null,
            IntArray(0),
            0,
            0
        )
        val content = TdApi.InputMessagePhoto(
            photo,
            TdApi.FormattedText(caption, emptyArray()),
            false,
            null,
            false
        )
        val sent = runCatching {
            td.send(TdApi.SendMessage(chatId, null, null, null, null, content))
        }.getOrNull() ?: return null
        return sent.toChatMessage()
    }

    suspend fun sendDocumentMessage(
        td: TdClient,
        chatId: Long,
        localPath: String,
        caption: String = ""
    ): ChatMessage? {
        val doc = TdApi.InputDocument(
            TdApi.InputFileLocal(localPath),
            null,
            false
        )
        val content = TdApi.InputMessageDocument(
            doc,
            TdApi.FormattedText(caption, emptyArray())
        )
        val sent = runCatching {
            td.send(TdApi.SendMessage(chatId, null, null, null, null, content))
        }.getOrNull() ?: return null
        return sent.toChatMessage()
    }

    suspend fun sendPollMessage(
        td: TdClient,
        chatId: Long,
        question: String,
        options: List<String>
    ): ChatMessage? {
        val tdOptions = options
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { TdApi.InputPollOption(TdApi.FormattedText(it, emptyArray()), null) }
            .toTypedArray()
        if (tdOptions.size < 2) return null

        val content = TdApi.InputMessagePoll(
            TdApi.FormattedText(question.trim(), emptyArray()),
            tdOptions,
            TdApi.FormattedText("", emptyArray()),
            null,
            true,
            false,
            true,
            false,
            emptyArray(),
            false,
            false,
            TdApi.InputPollTypeRegular(false),
            0,
            0,
            false
        )
        val sent = runCatching {
            td.send(TdApi.SendMessage(chatId, null, null, null, null, content))
        }.getOrNull() ?: return null
        return sent.toChatMessage()
    }

    fun downloadFile(td: TdClient, fileId: Int, priority: Int = 16) {
        if (fileId <= 0) return
        td.fire(TdApi.DownloadFile(fileId, priority, 0L, 0L, false))
    }

    fun addReaction(td: TdClient, chatId: Long, msgId: Long, emoji: String) {
        if (chatId == 0L || msgId == 0L) return
        td.fire(
            TdApi.AddMessageReaction(
                chatId,
                msgId,
                TdApi.ReactionTypeEmoji(emoji),
                false,
                true
            )
        )
    }

    fun sendTyping(td: TdClient, chatId: Long) {
        if (chatId == 0L) return
        td.fire(TdApi.SendChatAction(chatId, null, "", TdApi.ChatActionTyping()))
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

    suspend fun searchGlobalChats(td: TdClient, query: String, files: Map<Int, String>): List<ChatItem> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        val serverIds = runCatching { td.send(TdApi.SearchChatsOnServer(q, null, 15)).chatIds.toList() }.getOrElse { emptyList() }
        val publicIds = runCatching { td.send(TdApi.SearchPublicChats(q, null)).chatIds.toList() }.getOrElse { emptyList() }
        val combined = (serverIds + publicIds).distinct().take(20)
        return combined.mapNotNull { cid ->
            val chat = runCatching { td.send(TdApi.GetChat(cid)) }.getOrNull() ?: return@mapNotNull null
            val (bg, fg) = avatarColorsFor(chat.id)
            val kind = when (val t = chat.type) {
                is TdApi.ChatTypePrivate -> ChatKind.Private
                is TdApi.ChatTypeSecret -> ChatKind.Secret
                is TdApi.ChatTypeBasicGroup -> ChatKind.Group
                is TdApi.ChatTypeSupergroup -> if (t.isChannel) ChatKind.Channel else ChatKind.Group
                else -> ChatKind.Private
            }
            val photoId = chat.photo?.small?.id ?: 0
            val photoPath = chat.photo?.small?.local?.path?.takeIf { it.isNotBlank() } ?: files[photoId]
            ChatItem(
                id = chat.id.toString(),
                name = chat.title.ifBlank { "Telegram Chat" },
                initials = initialsFor(chat.title),
                avatarColor = bg,
                avatarTextColor = fg,
                preview = if (kind == ChatKind.Channel) "Public channel" else "Global Telegram result",
                time = "",
                unreadCount = chat.unreadCount,
                photoPath = photoPath,
                chatIdLong = chat.id,
                kind = kind
            )
        }
    }

    suspend fun loadActiveSessions(td: TdClient): List<SessionItem> {
        val res = runCatching { td.send(TdApi.GetActiveSessions()) }.getOrNull() ?: return emptyList()
        return res.sessions.orEmpty().map { s ->
            SessionItem(
                id = s.id,
                deviceModel = s.deviceModel.ifBlank { "Unknown device" },
                appName = "${s.applicationName} ${s.applicationVersion}".trim(),
                platform = listOf(s.platform, s.systemVersion).filter { it.isNotBlank() }.joinToString(" "),
                location = s.location.ifBlank { s.ipAddress },
                isCurrent = s.isCurrent
            )
        }
    }

    suspend fun terminateSession(td: TdClient, sessionId: Long): Boolean =
        runCatching { td.send(TdApi.TerminateSession(sessionId)); true }.getOrDefault(false)

    suspend fun loadStorageStats(td: TdClient): StorageStatsItem? {
        val res = runCatching { td.send(TdApi.GetStorageStatisticsFast()) }.getOrNull() ?: return null
        return StorageStatsItem(
            filesSizeBytes = res.filesSize,
            databaseSizeBytes = res.databaseSize,
            fileCount = res.fileCount
        )
    }

    suspend fun optimizeStorage(td: TdClient): Boolean =
        runCatching {
            td.send(TdApi.OptimizeStorage(0L, 0, 0, 0, emptyArray(), LongArray(0), LongArray(0), false, 20))
            true
        }.getOrDefault(false)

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

    fun unarchiveChat(td: TdClient, chatId: Long) {
        td.fire(TdApi.AddChatToList(chatId, TdApi.ChatListMain()))
    }

    fun deleteChatHistory(td: TdClient, chatId: Long) {
        td.fire(TdApi.DeleteChatHistory(chatId, true, false))
    }

    fun deleteMessages(td: TdClient, chatId: Long, msgIds: LongArray) {
        td.fire(TdApi.DeleteMessages(chatId, msgIds, true))
    }


    suspend fun syncInitialChats(td: TdClient): Int {
        runCatching { td.fire(TdApi.SetOption("online", TdApi.OptionValueBoolean(true))) }
        runCatching {
            val me = td.send(TdApi.GetMe())
            td.emit(TdApi.UpdateUser(me))
            td.emit(TdApi.UpdateOption("my_id", TdApi.OptionValueInteger(me.id)))
        }
        repeat(4) {
            val loaded = runCatching {
                td.send(TdApi.LoadChats(TdApi.ChatListMain(), 100))
                true
            }.getOrElse { false }
            if (!loaded) return@repeat
        }
        runCatching { td.send(TdApi.LoadChats(TdApi.ChatListArchive(), 50)) }

        // Explicitly hydrate TdStore via GetChats + GetChat so missed startup updates never leave the list empty
        var hydrated = 0
        val mainIds = runCatching { td.send(TdApi.GetChats(TdApi.ChatListMain(), 100)).chatIds }.getOrNull() ?: LongArray(0)
        for (chatId in mainIds) {
            runCatching {
                val chat = td.send(TdApi.GetChat(chatId))
                td.emit(TdApi.UpdateNewChat(chat))
                val privateUid = (chat.type as? TdApi.ChatTypePrivate)?.userId ?: 0L
                if (privateUid != 0L) {
                    runCatching { td.emit(TdApi.UpdateUser(td.send(TdApi.GetUser(privateUid)))) }
                }
                hydrated++
            }
        }
        val archIds = runCatching { td.send(TdApi.GetChats(TdApi.ChatListArchive(), 50)).chatIds }.getOrNull() ?: LongArray(0)
        for (chatId in archIds) {
            runCatching {
                val chat = td.send(TdApi.GetChat(chatId))
                td.emit(TdApi.UpdateNewChat(chat))
            }
        }
        return hydrated
    }

    suspend fun syncFolderChats(td: TdClient, folderIds: List<Int>) {
        folderIds.forEach { id ->
            runCatching { td.send(TdApi.LoadChats(TdApi.ChatListFolder(id), 50)) }
        }
    }

    fun markAllRead(td: TdClient, unreadChats: List<Pair<Long, Long>>) {
        unreadChats.forEach { (chatId, lastMsgId) ->
            if (chatId != 0L && lastMsgId != 0L) {
                td.fire(TdApi.ViewMessages(chatId, longArrayOf(lastMsgId), null, true))
            }
        }
    }

    fun connectionLabel(state: TdApi.ConnectionState): String? = when (state) {
        is TdApi.ConnectionStateWaitingForNetwork -> "Waiting for network…"
        is TdApi.ConnectionStateConnectingToProxy -> "Connecting to proxy…"
        is TdApi.ConnectionStateConnecting -> "Connecting…"
        is TdApi.ConnectionStateUpdating -> "Updating…"
        is TdApi.ConnectionStateReady -> null
        else -> null
    }


    suspend fun sendVoiceNoteMessage(
        td: TdClient,
        chatId: Long,
        localPath: String,
        durationSec: Int
    ): ChatMessage? {
        val voice = TdApi.InputVoiceNote(
            TdApi.InputFileLocal(localPath),
            durationSec.coerceAtLeast(1),
            ByteArray(0)
        )
        val content = TdApi.InputMessageVoiceNote(voice, null, null)
        val sent = runCatching {
            td.send(TdApi.SendMessage(chatId, null, null, null, null, content))
        }.getOrNull() ?: return null
        return sent.toChatMessage()
    }

    fun votePoll(td: TdClient, chatId: Long, messageId: Long, optionIndex: Int) {
        td.fire(TdApi.SetPollAnswer(chatId, messageId, intArrayOf(optionIndex)))
    }

    private fun ruleLabel(rules: TdApi.UserPrivacySettingRules?): String {
        val list = rules?.rules.orEmpty()
        return when {
            list.any { it is TdApi.UserPrivacySettingRuleAllowAll } -> "Everybody"
            list.any { it is TdApi.UserPrivacySettingRuleAllowContacts } -> "My Contacts"
            list.any { it is TdApi.UserPrivacySettingRuleRestrictAll } -> "Nobody"
            else -> "Everybody"
        }
    }

    private fun allowedUsersOf(rules: TdApi.UserPrivacySettingRules?): Set<Long> =
        rules?.rules.orEmpty()
            .filterIsInstance<TdApi.UserPrivacySettingRuleAllowUsers>()
            .flatMap { it.userIds.toList() }
            .toSet()

    private fun restrictedUsersOf(rules: TdApi.UserPrivacySettingRules?): Set<Long> =
        rules?.rules.orEmpty()
            .filterIsInstance<TdApi.UserPrivacySettingRuleRestrictUsers>()
            .flatMap { it.userIds.toList() }
            .toSet()

    private fun settingForKey(key: String): TdApi.UserPrivacySetting = when (key) {
        "phone" -> TdApi.UserPrivacySettingShowPhoneNumber()
        "status" -> TdApi.UserPrivacySettingShowStatus()
        "photo" -> TdApi.UserPrivacySettingShowProfilePhoto()
        else -> TdApi.UserPrivacySettingAllowCalls()
    }

    suspend fun loadPrivacyRules(td: TdClient): PrivacyRulesState {
        val phone = runCatching { td.send(TdApi.GetUserPrivacySettingRules(TdApi.UserPrivacySettingShowPhoneNumber())) }.getOrNull()
        val status = runCatching { td.send(TdApi.GetUserPrivacySettingRules(TdApi.UserPrivacySettingShowStatus())) }.getOrNull()
        val photo = runCatching { td.send(TdApi.GetUserPrivacySettingRules(TdApi.UserPrivacySettingShowProfilePhoto())) }.getOrNull()
        val calls = runCatching { td.send(TdApi.GetUserPrivacySettingRules(TdApi.UserPrivacySettingAllowCalls())) }.getOrNull()
        return PrivacyRulesState(
            phoneNumber = ruleLabel(phone),
            lastSeen = ruleLabel(status),
            profilePhotos = ruleLabel(photo),
            calls = ruleLabel(calls),
            allowUsers = mapOf(
                "phone" to allowedUsersOf(phone),
                "status" to allowedUsersOf(status),
                "photo" to allowedUsersOf(photo),
                "calls" to allowedUsersOf(calls)
            ),
            restrictUsers = mapOf(
                "phone" to restrictedUsersOf(phone),
                "status" to restrictedUsersOf(status),
                "photo" to restrictedUsersOf(photo),
                "calls" to restrictedUsersOf(calls)
            )
        )
    }

    suspend fun setPrivacyRule(
        td: TdClient,
        key: String,
        level: String,
        allowUserIds: Set<Long> = emptySet(),
        restrictUserIds: Set<Long> = emptySet()
    ): Boolean {
        val ruleList = mutableListOf<TdApi.UserPrivacySettingRule>()
        if (allowUserIds.isNotEmpty()) {
            ruleList += TdApi.UserPrivacySettingRuleAllowUsers(allowUserIds.toLongArray())
        }
        if (restrictUserIds.isNotEmpty()) {
            ruleList += TdApi.UserPrivacySettingRuleRestrictUsers(restrictUserIds.toLongArray())
        }
        ruleList += when (level) {
            "Everybody" -> TdApi.UserPrivacySettingRuleAllowAll()
            "My Contacts" -> TdApi.UserPrivacySettingRuleAllowContacts()
            else -> TdApi.UserPrivacySettingRuleRestrictAll()
        }
        return runCatching {
            td.send(TdApi.SetUserPrivacySettingRules(settingForKey(key), TdApi.UserPrivacySettingRules(ruleList.toTypedArray())))
            true
        }.getOrDefault(false)
    }

    suspend fun loadNotificationScopes(td: TdClient): NotificationScopesState {
        val priv = runCatching { td.send(TdApi.GetScopeNotificationSettings(TdApi.NotificationSettingsScopePrivateChats())) }.getOrNull()
        val grp = runCatching { td.send(TdApi.GetScopeNotificationSettings(TdApi.NotificationSettingsScopeGroupChats())) }.getOrNull()
        val ch = runCatching { td.send(TdApi.GetScopeNotificationSettings(TdApi.NotificationSettingsScopeChannelChats())) }.getOrNull()
        return NotificationScopesState(
            privateChats = (priv?.muteFor ?: 0) == 0,
            groups = (grp?.muteFor ?: 0) == 0,
            channels = (ch?.muteFor ?: 0) == 0
        )
    }

    suspend fun setNotificationScope(td: TdClient, scopeKey: String, enabled: Boolean): Boolean {
        val scope: TdApi.NotificationSettingsScope = when (scopeKey) {
            "private" -> TdApi.NotificationSettingsScopePrivateChats()
            "group" -> TdApi.NotificationSettingsScopeGroupChats()
            else -> TdApi.NotificationSettingsScopeChannelChats()
        }
        val current = runCatching { td.send(TdApi.GetScopeNotificationSettings(scope)) }.getOrNull()
            ?: TdApi.ScopeNotificationSettings()
        current.muteFor = if (enabled) 0 else Int.MAX_VALUE
        return runCatching {
            td.send(TdApi.SetScopeNotificationSettings(scope, current))
            true
        }.getOrDefault(false)
    }

    fun logout(td: TdClient) {
        td.fire(TdApi.LogOut())
    }
}

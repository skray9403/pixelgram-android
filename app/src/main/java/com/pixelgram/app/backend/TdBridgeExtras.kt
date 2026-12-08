package com.pixelgram.app.backend

import androidx.compose.runtime.Immutable
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.ui.data.ChatMessage
import org.drinkless.tdlib.TdApi

@Immutable
data class InlineButtonItem(
    val text: String,
    val url: String? = null,
    val callbackData: ByteArray? = null
)

@Immutable
data class StickerSetItem(
    val id: Long,
    val title: String,
    val name: String,
    val size: Int,
    val isInstalled: Boolean,
    val coverFileId: Int = 0
)

@Immutable
data class StickerItem(
    val fileId: Int,
    val emoji: String,
    val width: Int,
    val height: Int
)

@Immutable
data class AnimationItem(
    val fileId: Int,
    val duration: Int,
    val width: Int,
    val height: Int,
    val fileName: String
)

@Immutable
data class ForumTopicItem(
    val topicId: Int,
    val name: String,
    val unreadCount: Int,
    val isClosed: Boolean,
    val isPinned: Boolean
)

@Immutable
data class GroupMemberItem(
    val userId: Long,
    val name: String,
    val tag: String,
    val roleLabel: String,
    val isBanned: Boolean
)

@Immutable
data class InlineBotResultItem(
    val id: String,
    val title: String,
    val description: String
)

@Immutable
data class InlineBotResultsItem(
    val queryId: Long,
    val results: List<InlineBotResultItem>
)

enum class SharedMediaTab(val label: String) {
    MEDIA("Media"),
    FILES("Files"),
    LINKS("Links"),
    VOICE("Voice")
}

object TdBridgeExtras {

    /**
     * Parses lightweight markdown (**bold**, __italic__, `code`, ~~strike~~, ||spoiler||)
     * into TdApi.FormattedText with exact UTF-16 entity offsets.
     */
    fun parseRichText(raw: String): TdApi.FormattedText {
        val out = StringBuilder()
        val entities = mutableListOf<TdApi.TextEntity>()
        val markers: List<Pair<String, () -> TdApi.TextEntityType>> = listOf(
            "**" to { TdApi.TextEntityTypeBold() },
            "__" to { TdApi.TextEntityTypeItalic() },
            "~~" to { TdApi.TextEntityTypeStrikethrough() },
            "||" to { TdApi.TextEntityTypeSpoiler() },
            "`" to { TdApi.TextEntityTypeCode() }
        )
        var i = 0
        while (i < raw.length) {
            var matched = false
            for ((delim, typeFactory) in markers) {
                if (raw.startsWith(delim, i)) {
                    val end = raw.indexOf(delim, i + delim.length)
                    if (end > i + delim.length) {
                        val inner = raw.substring(i + delim.length, end)
                        val startOffset = out.length
                        out.append(inner)
                        entities.add(TdApi.TextEntity(startOffset, inner.length, typeFactory()))
                        i = end + delim.length
                        matched = true
                        break
                    }
                }
            }
            if (!matched) {
                out.append(raw[i])
                i++
            }
        }
        return TdApi.FormattedText(out.toString(), entities.toTypedArray())
    }

    suspend fun sendRichTextMessage(
        td: TdClient,
        chatId: Long,
        rawText: String,
        replyToMsgId: Long = 0L,
        scheduleEpochSec: Int = 0,
        forumTopicId: Int = 0
    ): Boolean {
        val formatted = parseRichText(rawText)
        val content = TdApi.InputMessageText(formatted, null, false)
        val replyTo = if (replyToMsgId != 0L) TdApi.InputMessageReplyToMessage(replyToMsgId, null, 0, "") else null
        val topic = if (forumTopicId != 0) TdApi.MessageTopicForum(forumTopicId) else null
        val options = if (scheduleEpochSec > 0) {
            TdApi.MessageSendOptions(
                null, false, false, false, false, 0L, false,
                TdApi.MessageSchedulingStateSendAtDate(scheduleEpochSec, 0),
                0L, 0, false
            )
        } else null
        return runCatching {
            td.send(TdApi.SendMessage(chatId, topic, replyTo, options, null, content))
            true
        }.getOrDefault(false)
    }

    suspend fun forwardMessages(
        td: TdClient,
        targetChatId: Long,
        fromChatId: Long,
        messageIds: LongArray
    ): Boolean = runCatching {
        td.send(TdApi.ForwardMessages(targetChatId, null, fromChatId, messageIds, null, false, false))
        true
    }.getOrDefault(false)

    suspend fun loadScheduledMessages(
        td: TdClient,
        chatId: Long,
        files: Map<Int, String>
    ): List<ChatMessage> = runCatching {
        val res = td.send(TdApi.GetChatScheduledMessages(chatId))
        with(TdBridge) {
            res.messages.orEmpty().map { it.toChatMessage(files) }
        }
    }.getOrDefault(emptyList())

    suspend fun loadInstalledStickerSets(td: TdClient): List<StickerSetItem> = runCatching {
        val res = td.send(TdApi.GetInstalledStickerSets(TdApi.StickerTypeRegular()))
        res.sets.orEmpty().map { s ->
            StickerSetItem(
                id = s.id,
                title = s.title.orEmpty(),
                name = s.name.orEmpty(),
                size = s.size,
                isInstalled = s.isInstalled,
                coverFileId = s.covers?.firstOrNull()?.sticker?.id ?: 0
            )
        }
    }.getOrDefault(emptyList())

    suspend fun loadStickerSet(td: TdClient, setId: Long): List<StickerItem> = runCatching {
        val set = td.send(TdApi.GetStickerSet(setId))
        set.stickers.orEmpty().map { st ->
            val fid = st.sticker?.id ?: 0
            if (fid != 0) TdBridge.downloadFile(td, fid, 12)
            StickerItem(fid, st.emoji.orEmpty(), st.width, st.height)
        }
    }.getOrDefault(emptyList())

    suspend fun toggleStickerSet(td: TdClient, setId: Long, install: Boolean): Boolean = runCatching {
        td.send(TdApi.ChangeStickerSet(setId, install, false))
        true
    }.getOrDefault(false)

    suspend fun loadSavedAnimations(td: TdClient): List<AnimationItem> = runCatching {
        val res = td.send(TdApi.GetSavedAnimations())
        res.animations.orEmpty().map { anim ->
            val fid = anim.animation?.id ?: 0
            if (fid != 0) TdBridge.downloadFile(td, fid, 10)
            AnimationItem(fid, anim.duration, anim.width, anim.height, anim.fileName.orEmpty())
        }
    }.getOrDefault(emptyList())

    suspend fun sendSticker(
        td: TdClient,
        chatId: Long,
        fileId: Int,
        width: Int,
        height: Int,
        emoji: String
    ): Boolean = runCatching {
        val input = TdApi.InputMessageSticker(
            TdApi.InputSticker(TdApi.InputFileId(fileId), null, width.coerceAtLeast(1), height.coerceAtLeast(1)),
            emoji
        )
        td.send(TdApi.SendMessage(chatId, null, null, null, null, input))
        true
    }.getOrDefault(false)

    suspend fun sendAnimation(
        td: TdClient,
        chatId: Long,
        fileId: Int,
        duration: Int,
        width: Int,
        height: Int
    ): Boolean = runCatching {
        val input = TdApi.InputMessageAnimation(
            TdApi.InputAnimation(
                TdApi.InputFileId(fileId),
                null,
                IntArray(0),
                duration,
                width.coerceAtLeast(1),
                height.coerceAtLeast(1)
            ),
            null,
            false,
            false
        )
        td.send(TdApi.SendMessage(chatId, null, null, null, null, input))
        true
    }.getOrDefault(false)

    suspend fun sendPhotoWithSelfDestruct(
        td: TdClient,
        chatId: Long,
        localPath: String,
        caption: String = "",
        selfDestructSeconds: Int = 0
    ): Boolean = runCatching {
        val sd: TdApi.MessageSelfDestructType? = when {
            selfDestructSeconds < 0 -> TdApi.MessageSelfDestructTypeImmediately()
            selfDestructSeconds > 0 -> TdApi.MessageSelfDestructTypeTimer(selfDestructSeconds)
            else -> null
        }
        val cap = if (caption.isNotBlank()) TdApi.FormattedText(caption, emptyArray()) else null
        val input = TdApi.InputMessagePhoto(
            TdApi.InputPhoto(TdApi.InputFileLocal(localPath), null, null, IntArray(0), 0, 0),
            cap,
            false,
            sd,
            false
        )
        td.send(TdApi.SendMessage(chatId, null, null, null, null, input))
        true
    }.getOrDefault(false)

    suspend fun sendVideoNoteMessage(
        td: TdClient,
        chatId: Long,
        localPath: String,
        durationSec: Int = 5
    ): Boolean = runCatching {
        val input = TdApi.InputMessageVideoNote(
            TdApi.InputVideoNote(TdApi.InputFileLocal(localPath), null, durationSec.coerceAtLeast(1), 384),
            null
        )
        td.send(TdApi.SendMessage(chatId, null, null, null, null, input))
        true
    }.getOrDefault(false)

    suspend fun sendVideoMessage(
        td: TdClient,
        chatId: Long,
        localPath: String,
        caption: String = "",
        selfDestructSeconds: Int = 0
    ): Boolean = runCatching {
        val sd: TdApi.MessageSelfDestructType? = when {
            selfDestructSeconds < 0 -> TdApi.MessageSelfDestructTypeImmediately()
            selfDestructSeconds > 0 -> TdApi.MessageSelfDestructTypeTimer(selfDestructSeconds)
            else -> null
        }
        val cap = if (caption.isNotBlank()) TdApi.FormattedText(caption, emptyArray()) else null
        val input = TdApi.InputMessageVideo(
            TdApi.InputVideo(TdApi.InputFileLocal(localPath), null, null, 0, IntArray(0), 0, 0, 0, true),
            cap,
            false,
            sd,
            false
        )
        td.send(TdApi.SendMessage(chatId, null, null, null, null, input))
        true
    }.getOrDefault(false)

    suspend fun findMessageByDate(td: TdClient, chatId: Long, epochSec: Int): Long? = runCatching {
        td.send(TdApi.GetChatMessageByDate(chatId, epochSec)).id
    }.getOrNull()

    suspend fun loadForumTopics(td: TdClient, chatId: Long): List<ForumTopicItem> = runCatching {
        val res = td.send(TdApi.GetForumTopics(chatId, "", 0, 0L, 0, 40))
        res.topics.orEmpty().map { t ->
            ForumTopicItem(
                topicId = t.info?.forumTopicId ?: 0,
                name = t.info?.name.orEmpty().ifBlank { "General" },
                unreadCount = t.unreadCount,
                isClosed = t.info?.isClosed ?: false,
                isPinned = t.isPinned
            )
        }
    }.getOrDefault(emptyList())

    suspend fun loadSupergroupMembers(
        td: TdClient,
        chatId: Long
    ): List<GroupMemberItem> = runCatching {
        val chat = td.send(TdApi.GetChat(chatId))
        val sg = chat.type as? TdApi.ChatTypeSupergroup ?: return@runCatching emptyList()
        val res = td.send(TdApi.GetSupergroupMembers(sg.supergroupId, null, 0, 50))
        res.members.orEmpty().mapNotNull { m ->
            val uid = (m.memberId as? TdApi.MessageSenderUser)?.userId ?: return@mapNotNull null
            val user = runCatching { td.send(TdApi.GetUser(uid)) }.getOrNull()
            val fullName = listOfNotNull(user?.firstName, user?.lastName)
                .joinToString(" ").trim().ifBlank { "User $uid" }
            val role = when (m.status) {
                is TdApi.ChatMemberStatusCreator -> "Owner"
                is TdApi.ChatMemberStatusAdministrator -> "Admin"
                is TdApi.ChatMemberStatusBanned -> "Banned"
                is TdApi.ChatMemberStatusRestricted -> "Restricted"
                else -> "Member"
            }
            GroupMemberItem(
                userId = uid,
                name = fullName,
                tag = m.tag.orEmpty(),
                roleLabel = role,
                isBanned = m.status is TdApi.ChatMemberStatusBanned
            )
        }
    }.getOrDefault(emptyList())

    suspend fun setMemberBanned(td: TdClient, chatId: Long, userId: Long, ban: Boolean): Boolean = runCatching {
        val status: TdApi.ChatMemberStatus = if (ban) {
            TdApi.ChatMemberStatusBanned(0)
        } else {
            TdApi.ChatMemberStatusMember(0)
        }
        td.send(TdApi.SetChatMemberStatus(chatId, TdApi.MessageSenderUser(userId), status))
        true
    }.getOrDefault(false)

    suspend fun updateChatTitle(td: TdClient, chatId: Long, title: String): Boolean = runCatching {
        td.send(TdApi.SetChatTitle(chatId, title))
        true
    }.getOrDefault(false)

    suspend fun updateChatDescription(td: TdClient, chatId: Long, desc: String): Boolean = runCatching {
        td.send(TdApi.SetChatDescription(chatId, desc))
        true
    }.getOrDefault(false)

    suspend fun createInviteLink(td: TdClient, chatId: Long): String? = runCatching {
        td.send(TdApi.CreateChatInviteLink(chatId, "pixelGram invite", 0, 0, false)).inviteLink
    }.getOrNull()

    suspend fun createSecretChat(td: TdClient, userId: Long): Long? = runCatching {
        td.send(TdApi.CreateNewSecretChat(userId)).id
    }.getOrNull()

    suspend fun clickInlineButton(
        td: TdClient,
        chatId: Long,
        msgId: Long,
        data: ByteArray
    ): TdApi.CallbackQueryAnswer? = runCatching {
        td.send(TdApi.GetCallbackQueryAnswer(chatId, msgId, TdApi.CallbackQueryPayloadData(data)))
    }.getOrNull()

    suspend fun queryInlineBot(
        td: TdClient,
        botUsername: String,
        chatId: Long,
        query: String
    ): InlineBotResultsItem? = runCatching {
        val clean = botUsername.trimStart('@')
        val botChat = td.send(TdApi.SearchPublicChat(clean))
        val botUserId = (botChat.type as? TdApi.ChatTypePrivate)?.userId ?: return@runCatching null
        val res = td.send(TdApi.GetInlineQueryResults(botUserId, chatId, null, query, ""))
        val items = res.results.orEmpty().take(12).mapNotNull { r ->
            when (r) {
                is TdApi.InlineQueryResultArticle -> InlineBotResultItem(r.id, r.title.orEmpty(), r.description.orEmpty())
                is TdApi.InlineQueryResultPhoto -> InlineBotResultItem(r.id, r.title.orEmpty().ifBlank { "Photo" }, r.description.orEmpty())
                is TdApi.InlineQueryResultAnimation -> InlineBotResultItem(r.id, r.title.orEmpty().ifBlank { "GIF" }, "Animation")
                else -> null
            }
        }
        InlineBotResultsItem(res.inlineQueryId, items)
    }.getOrNull()

    suspend fun sendInlineBotResult(
        td: TdClient,
        chatId: Long,
        queryId: Long,
        resultId: String
    ): Boolean = runCatching {
        td.send(TdApi.SendInlineQueryResultMessage(chatId, null, null, null, queryId, resultId, false))
        true
    }.getOrDefault(false)

    suspend fun searchSharedMedia(
        td: TdClient,
        chatId: Long,
        tab: SharedMediaTab,
        files: Map<Int, String>
    ): List<ChatMessage> = runCatching {
        val filter: TdApi.SearchMessagesFilter = when (tab) {
            SharedMediaTab.MEDIA -> TdApi.SearchMessagesFilterPhotoAndVideo()
            SharedMediaTab.FILES -> TdApi.SearchMessagesFilterDocument()
            SharedMediaTab.LINKS -> TdApi.SearchMessagesFilterUrl()
            SharedMediaTab.VOICE -> TdApi.SearchMessagesFilterVoiceNote()
        }
        val res = td.send(TdApi.SearchChatMessages(chatId, null, "", null, 0L, 0, 30, filter))
        with(TdBridge) {
            res.messages.orEmpty().map { it.toChatMessage(files) }
        }
    }.getOrDefault(emptyList())

    suspend fun loadUserProfilePhotos(td: TdClient, userId: Long): List<Int> = runCatching {
        val res = td.send(TdApi.GetUserProfilePhotos(userId, 0, 10))
        res.photos.orEmpty().mapNotNull { photo ->
            val fid = photo.sizes.orEmpty().lastOrNull()?.photo?.id ?: 0
            if (fid != 0) {
                TdBridge.downloadFile(td, fid, 12)
                fid
            } else null
        }
    }.getOrDefault(emptyList())

    suspend fun loadStarBalance(td: TdClient, meUserId: Long): Long = runCatching {
        if (meUserId == 0L) return@runCatching 0L
        val res = td.send(TdApi.GetStarTransactions(TdApi.MessageSenderUser(meUserId), "", null, "", 1))
        res.starAmount?.starCount ?: 0L
    }.getOrDefault(0L)

    suspend fun createFolder(
        td: TdClient,
        title: String,
        includeContacts: Boolean,
        includeGroups: Boolean,
        includeChannels: Boolean,
        includeBots: Boolean
    ): Boolean = runCatching {
        val folder = TdApi.ChatFolder(
            TdApi.ChatFolderName(TdApi.FormattedText(title, emptyArray()), false),
            TdApi.ChatFolderIcon(""),
            -1,
            false,
            LongArray(0),
            LongArray(0),
            LongArray(0),
            false,
            false,
            false,
            includeContacts,
            false,
            includeBots,
            includeGroups,
            includeChannels
        )
        td.send(TdApi.CreateChatFolder(folder))
        true
    }.getOrDefault(false)

    suspend fun deleteFolder(td: TdClient, folderId: Int): Boolean = runCatching {
        td.send(TdApi.DeleteChatFolder(folderId, LongArray(0)))
        true
    }.getOrDefault(false)

    suspend fun updateProfileName(td: TdClient, firstName: String, lastName: String): Boolean = runCatching {
        td.send(TdApi.SetName(firstName.trim(), lastName.trim()))
        true
    }.getOrDefault(false)

    suspend fun updateUsername(td: TdClient, username: String): Boolean = runCatching {
        td.send(TdApi.SetUsername(username.trim().trimStart('@')))
        true
    }.getOrDefault(false)

    suspend fun updateBio(td: TdClient, bio: String): Boolean = runCatching {
        td.send(TdApi.SetBio(bio.trim()))
        true
    }.getOrDefault(false)

    suspend fun resolveDeepLink(td: TdClient, rawUrl: String): Long? = runCatching {
        val url = rawUrl.trim()
        when {
            url.startsWith("tg://resolve", ignoreCase = true) -> {
                val domain = Regex("domain=([^&]+)").find(url)?.groupValues?.getOrNull(1) ?: return@runCatching null
                td.send(TdApi.SearchPublicChat(domain)).id
            }
            url.startsWith("tg://join", ignoreCase = true) -> {
                val invite = Regex("invite=([^&]+)").find(url)?.groupValues?.getOrNull(1) ?: return@runCatching null
                (td.send(TdApi.JoinChatByInviteLink("https://t.me/+$invite")) as? TdApi.ChatJoinResultSuccess)?.chatId
            }
            url.startsWith("tg://user", ignoreCase = true) -> {
                val uid = Regex("id=(\\d+)").find(url)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: return@runCatching null
                td.send(TdApi.CreatePrivateChat(uid, false)).id
            }
            url.contains("t.me/+") || url.contains("t.me/joinchat/") -> {
                (td.send(TdApi.JoinChatByInviteLink(url)) as? TdApi.ChatJoinResultSuccess)?.chatId
            }
            url.contains("t.me/") || url.contains("telegram.me/") || url.contains("telegram.dog/") -> {
                val path = url.substringAfter("t.me/", "")
                    .ifEmpty { url.substringAfter("telegram.me/", "") }
                    .ifEmpty { url.substringAfter("telegram.dog/", "") }
                    .substringBefore("?")
                    .substringBefore("/")
                    .trimStart('@')
                if (path.isNotBlank()) td.send(TdApi.SearchPublicChat(path)).id else null
            }
            else -> null
        }
    }.getOrNull()

    suspend fun sendMediaAlbum(
        td: TdClient,
        chatId: Long,
        items: List<Pair<String, Boolean>>, // (localPath, isVideo)
        caption: String = "",
        selfDestructSec: Int = 0
    ): Boolean = runCatching {
        if (items.isEmpty()) return@runCatching false
        if (items.size == 1) {
            val (path, isVideo) = items.first()
            return@runCatching if (isVideo) {
                sendVideoMessage(td, chatId, path, caption)
            } else {
                sendPhotoWithSelfDestruct(td, chatId, path, caption, selfDestructSec)
            }
        }
        items.chunked(10).forEachIndexed { chunkIdx, chunk ->
            val contents = chunk.mapIndexed { idx, (path, isVideo) ->
                val cap = if (chunkIdx == 0 && idx == 0 && caption.isNotBlank()) parseRichText(caption) else null
                if (isVideo) {
                    TdApi.InputMessageVideo(
                        TdApi.InputVideo(TdApi.InputFileLocal(path), null, null, 0, IntArray(0), 0, 0, 0, true),
                        cap,
                        false,
                        null,
                        false
                    )
                } else {
                    TdApi.InputMessagePhoto(
                        TdApi.InputPhoto(TdApi.InputFileLocal(path), null, null, IntArray(0), 0, 0),
                        cap,
                        false,
                        null,
                        false
                    )
                }
            }.toTypedArray<TdApi.InputMessageContent>()
            td.send(TdApi.SendMessageAlbum(chatId, null, null, null, contents))
        }
        true
    }.getOrDefault(false)

    suspend fun setChatAutoDeleteTimer(td: TdClient, chatId: Long, seconds: Int): Boolean = runCatching {
        td.send(TdApi.SetChatMessageAutoDeleteTime(chatId, seconds))
        true
    }.getOrDefault(false)

    suspend fun getChatAutoDeleteTimer(td: TdClient, chatId: Long): Int = runCatching {
        td.send(TdApi.GetChat(chatId)).messageAutoDeleteTime
    }.getOrDefault(0)
}

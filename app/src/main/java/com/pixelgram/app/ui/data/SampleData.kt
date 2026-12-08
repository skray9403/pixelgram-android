package com.pixelgram.app.ui.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pixelgram.app.backend.InlineButtonItem
import com.pixelgram.app.td.ChatKind

@Immutable
data class ChatItem(
    val id: String,
    val name: String,
    val initials: String,
    val avatarColor: Color,
    val avatarTextColor: Color = Color.White,
    val preview: String,
    val time: String,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
    val isMuted: Boolean = false,
    val folders: Set<String> = setOf("All"),
    val photoPath: String? = null,
    val chatIdLong: Long = 0L,
    val isPinned: Boolean = false,
    val kind: ChatKind = ChatKind.Private,
    val isVerified: Boolean = false,
    val isTyping: Boolean = false,
    val userIdLong: Long = 0L,
    val isForum: Boolean = false
)

@Immutable
data class ContactItem(
    val id: String,
    val name: String,
    val initials: String,
    val avatarColor: Color,
    val avatarTextColor: Color = Color.White,
    val status: String,
    val isOnline: Boolean = false,
    val photoPath: String? = null,
    val userIdLong: Long = 0L,
    val isForum: Boolean = false
)

enum class GroupPos { SINGLE, TOP, MIDDLE, BOTTOM }

@Immutable
data class ChatMessage(
    val id: String,
    val isOutgoing: Boolean,
    val text: String,
    val time: String,
    val groupPosition: GroupPos = GroupPos.SINGLE,
    val msgIdLong: Long = 0L,
    val senderName: String = "",
    val senderUserId: Long = 0L,
    val senderUsername: String = "",
    val senderPhotoPath: String? = null,
    val replyToMsgId: Long = 0L,
    val isRead: Boolean = true,
    val mediaKind: String? = null,
    val mediaFileId: Int = 0,
    val mediaLocalPath: String? = null,
    val fileName: String? = null,
    val fileSizeBytes: Long = 0L,
    val viewsCount: Int = 0,
    val reactions: List<String> = emptyList(),
    val mediaDurationSec: Int = 0,
    val mimeType: String? = null,
    val pollOptions: List<PollOptionItem> = emptyList(),
    val inlineButtons: List<List<InlineButtonItem>> = emptyList()
)

@Immutable
data class PollOptionItem(
    val text: String,
    val voterCount: Int,
    val percentage: Int,
    val isChosen: Boolean
)

@Immutable
data class PrivacyRulesState(
    val phoneNumber: String = "Nobody",
    val lastSeen: String = "Everybody",
    val profilePhotos: String = "Everybody",
    val calls: String = "Everybody",
    val allowUsers: Map<String, Set<Long>> = emptyMap(),
    val restrictUsers: Map<String, Set<Long>> = emptyMap()
)

@Immutable
data class NotificationScopesState(
    val privateChats: Boolean = true,
    val groups: Boolean = true,
    val channels: Boolean = true
)

@Immutable
data class SessionItem(
    val id: Long,
    val deviceModel: String,
    val appName: String,
    val platform: String,
    val location: String,
    val isCurrent: Boolean
)

@Immutable
data class StorageStatsItem(
    val filesSizeBytes: Long,
    val databaseSizeBytes: Long,
    val fileCount: Int
)

object SampleData {
    val chats = listOf(
        ChatItem("saved", "Saved Messages", "SM", Color(0xFF3F5936), Color.White, "M3 Expressive tokens & TDLib notes", "09:48", 0, folders = setOf("All", "Personal"), isPinned = true, kind = ChatKind.Saved),
        ChatItem("priya", "Priya Sharma", "PS", Color(0xFFEAB308), Color(0xFF1C1917), "Check the long-press blur reaction overlay!", "09:08", 2, true, folders = setOf("All", "Unread", "Personal"), kind = ChatKind.Private),
        ChatItem("android", "Compose & M3E Devs", "CM", Color(0xFF0F766E), Color.White, "Ananya: HorizontalPager feels super smooth", "08:12", 5, isMuted = false, folders = setOf("All", "Unread", "Groups"), kind = ChatKind.Group),
        ChatItem("tgnews", "Telegram News", "TN", Color(0xFF1A5C8A), Color.White, "TDLib 1.8.40 faster local search & stories", "07:45", 1, folders = setOf("All", "Unread", "Channels"), kind = ChatKind.Channel, isVerified = true)
    )

    val contacts = listOf(
        ContactItem("priya", "Priya Sharma", "PS", Color(0xFFEAB308), Color(0xFF1C1917), "online", true),
        ContactItem("rohan", "Rohan Verma", "RV", Color(0xFF3B5998), Color.White, "online", true),
        ContactItem("kabir", "Kabir Mehta", "KM", Color(0xFF7C2D58), Color.White, "last seen 10m ago", false)
    )

    val initialMessages = listOf(
        ChatMessage("m1", false, "Did you port the WhatsFork M3E sheet and floating dock to pixelGram?", "09:02", GroupPos.SINGLE),
        ChatMessage("m2", true, "Yes — 28dp rounded-top sheet, 22dp/4dp clustered bubbles, and live TDLib sync.", "09:04", GroupPos.TOP),
        ChatMessage("m3", true, "Swipe from either edge to test 1:1 Predictive Back!", "09:04", GroupPos.BOTTOM)
    )
}

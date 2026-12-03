package com.pixelgram.app.ui.data

import androidx.compose.ui.graphics.Color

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
    val isPinned: Boolean = false
)

data class ContactItem(
    val id: String,
    val name: String,
    val initials: String,
    val avatarColor: Color,
    val avatarTextColor: Color = Color.White,
    val status: String,
    val isOnline: Boolean = false,
    val photoPath: String? = null,
    val userIdLong: Long = 0L
)

enum class GroupPos { SINGLE, TOP, BOTTOM }

data class ChatMessage(
    val id: String,
    val isOutgoing: Boolean,
    val text: String,
    val time: String,
    val groupPosition: GroupPos = GroupPos.SINGLE,
    val msgIdLong: Long = 0L
)

object SampleData {
    val chats = listOf(
        ChatItem("priya", "Priya Sharma", "PS", Color(0xFFEAB308), Color(0xFF1C1917), "Sent a photo · Golden hour ridge", "09:08", 2, true, folders = setOf("All", "Unread", "Personal")),
        ChatItem("rohan", "Rohan Verma", "RV", Color(0xFF3B5998), Color.White, "Zero-sum 324dp rail has zero edge jitter", "08:54", 1, true, folders = setOf("All", "Unread", "Personal", "Work")),
        ChatItem("saved", "Saved Messages", "SM", Color(0xFF525866), Color.White, "TuneLit dock invariants & ODE constants", "08:30", 0, folders = setOf("All", "Personal", "Work")),
        ChatItem("android", "Android Dev India", "AD", Color(0xFF0F766E), Color.White, "Ananya: Layered submenu card keeps context", "08:12", 14, isMuted = true, folders = setOf("All", "Unread", "Work")),
        ChatItem("kabir", "Kabir Mehta", "KM", Color(0xFF7C2D58), Color.White, "Are we testing the new APK tonight?", "07:45", 1, true, folders = setOf("All", "Unread", "Personal")),
        ChatItem("pixel", "Pixel & GrapheneOS", "PG", Color(0xFF334155), Color.White, "Battery drain down 12% on latest build", "Yesterday", 5, isMuted = true, folders = setOf("All", "Unread")),
        ChatItem("meera", "Meera Nair", "MN", Color(0xFF7C4A21), Color.White, "Got the files, thanks!", "Yesterday", 0, folders = setOf("All", "Personal", "Work")),
        ChatItem("design", "M3 Expressive Lab", "M3", Color(0xFF5B3B8C), Color.White, "Shared floating pill top chrome spec", "Yesterday", 0, folders = setOf("All", "Work")),
        ChatItem("arjun", "Arjun Patel", "AP", Color(0xFF1D4ED8), Color.White, "Catch up this weekend?", "Yesterday", 0, folders = setOf("All", "Personal")),
        ChatItem("vikram", "Vikram Joshi", "VJ", Color(0xFF047857), Color.White, "Pushed the Compose BOM update to main", "Fri", 0, true, folders = setOf("All", "Work")),
        ChatItem("neha", "Neha Kulkarni", "NK", Color(0xFFBE185D), Color.White, "Voice message · 0:28", "Fri", 0, folders = setOf("All", "Personal")),
        ChatItem("kotlin", "Kotlin Coroutines", "KC", Color(0xFF4338CA), Color.White, "SharedFlow replay cache discussion", "Thu", 8, isMuted = true, folders = setOf("All", "Unread", "Work")),
        ChatItem("siddharth", "Siddharth Rao", "SR", Color(0xFFB45309), Color.White, "See you at 6pm", "Thu", 0, folders = setOf("All", "Personal")),
        ChatItem("tdlib", "TDLib Android", "TD", Color(0xFF0E7490), Color.White, "NDK r27 build flags for arm64-v8a", "Wed", 3, isMuted = true, folders = setOf("All", "Unread", "Work")),
        ChatItem("tanvi", "Tanvi Deshmukh", "TD", Color(0xFF6D28D9), Color.White, "Thanks for sharing the link!", "Tue", 0, folders = setOf("All", "Personal")),
        ChatItem("dev", "Dev Kapoor", "DK", Color(0xFF475569), Color.White, "Let's sync on Monday morning", "Mon", 0, folders = setOf("All", "Work"))
    )

    val contacts = listOf(
        ContactItem("priya", "Priya Sharma", "PS", Color(0xFFEAB308), Color(0xFF1C1917), "online", true),
        ContactItem("rohan", "Rohan Verma", "RV", Color(0xFF3B5998), Color.White, "online", true),
        ContactItem("kabir", "Kabir Mehta", "KM", Color(0xFF7C2D58), Color.White, "online", true),
        ContactItem("ananya", "Ananya Singh", "AS", Color(0xFF0F766E), Color.White, "online", true),
        ContactItem("vikram", "Vikram Joshi", "VJ", Color(0xFF047857), Color.White, "online", true),
        ContactItem("neha", "Neha Kulkarni", "NK", Color(0xFFBE185D), Color.White, "last seen 10m ago", false),
        ContactItem("meera", "Meera Nair", "MN", Color(0xFF7C4A21), Color.White, "last seen recently", false),
        ContactItem("arjun", "Arjun Patel", "AP", Color(0xFF1D4ED8), Color.White, "last seen recently", false),
        ContactItem("siddharth", "Siddharth Rao", "SR", Color(0xFFB45309), Color.White, "last seen recently", false),
        ContactItem("tanvi", "Tanvi Deshmukh", "TD", Color(0xFF6D28D9), Color.White, "last seen recently", false),
        ContactItem("dev", "Dev Kapoor", "DK", Color(0xFF475569), Color.White, "last seen recently", false),
        ContactItem("ishaan", "Ishaan Verma", "IV", Color(0xFF0E7490), Color.White, "last seen recently", false),
        ContactItem("kavya", "Kavya Menon", "KM", Color(0xFF9333EA), Color.White, "last seen recently", false),
        ContactItem("rahul", "Rahul Sharma", "RS", Color(0xFF2563EB), Color.White, "last seen recently", false)
    )

    val initialMessages = listOf(
        ChatMessage("m1", false, "Did you port the TuneLit zero-sum 324dp dock to pixelGram?", "09:02", GroupPos.SINGLE),
        ChatMessage("m2", true, "Yes—3 physical capsules always sum to 324dp with critically damped spring physics.", "09:04", GroupPos.TOP),
        ChatMessage("m3", true, "Swipe tabs, anchored drag-to-select menus, and 1st-party Pixel spacing are all live.", "09:04", GroupPos.BOTTOM),
        ChatMessage("m4", false, "Swipe from either edge to test 1:1 predictive back!", "09:08", GroupPos.SINGLE)
    )
}

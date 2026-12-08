package com.pixelgram.app.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.pixelgram.app.MainActivity
import com.pixelgram.app.PixelGramApplication
import com.pixelgram.app.td.ChatKind
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.td.TdStore
import com.pixelgram.app.ui.data.PixelPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi

object PixelNotifier {
    const val CHANNEL_PRIVATE = "pixelgram_private"
    const val CHANNEL_GROUPS = "pixelgram_groups"
    const val CHANNEL_CHANNELS = "pixelgram_channels"
    const val ACTION_MARK_READ = "com.pixelgram.app.ACTION_MARK_READ"
    const val ACTION_REPLY = "com.pixelgram.app.ACTION_REPLY"
    const val EXTRA_CHAT_ID = "extra_chat_id"
    const val EXTRA_MSG_ID = "extra_msg_id"
    const val KEY_TEXT_REPLY = "key_text_reply"

    @Volatile
    var activeChatId: Long = 0L

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PRIVATE, "Private Chats", NotificationManager.IMPORTANCE_HIGH)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_GROUPS, "Groups", NotificationManager.IMPORTANCE_DEFAULT)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_CHANNELS, "Channels", NotificationManager.IMPORTANCE_LOW)
        )
    }

    fun start(context: Context, td: TdClient, store: TdStore, scope: CoroutineScope) {
        ensureChannels(context)
        val appContext = context.applicationContext
        val prefs = PixelPrefs(appContext)
        scope.launch {
            td.updates.collect { update ->
                if (update !is TdApi.UpdateNewMessage) return@collect
                val msg = update.message ?: return@collect
                if (msg.isOutgoing) return@collect
                if (!prefs.osNotificationsEnabled) return@collect
                if (msg.chatId == activeChatId) return@collect
                if (prefs.hiddenChatIds.contains(msg.chatId)) return@collect
                val snap = store.snapshot.value
                val chat = snap.allChats.firstOrNull { it.id == msg.chatId }
                if (chat != null && chat.muted) return@collect
                val title = chat?.title?.ifBlank { "Telegram" } ?: "New message"
                val body = extractPreview(msg.content)
                val channel = when (chat?.kind) {
                    ChatKind.Group -> CHANNEL_GROUPS
                    ChatKind.Channel -> CHANNEL_CHANNELS
                    else -> CHANNEL_PRIVATE
                }
                showNotification(appContext, msg.chatId, msg.id, title, body, channel)
            }
        }
    }

    private fun extractPreview(content: TdApi.MessageContent?): String = when (content) {
        is TdApi.MessageText -> content.text?.text.orEmpty().ifBlank { "Message" }
        is TdApi.MessagePhoto -> content.caption?.text?.ifBlank { "Photo" } ?: "Photo"
        is TdApi.MessageVideo -> content.caption?.text?.ifBlank { "Video" } ?: "Video"
        is TdApi.MessageVideoNote -> "Video message"
        is TdApi.MessageVoiceNote -> "Voice message"
        is TdApi.MessageAudio -> content.audio?.title?.ifBlank { "Audio" } ?: "Audio"
        is TdApi.MessageDocument -> content.document?.fileName?.ifBlank { "Document" } ?: "Document"
        is TdApi.MessageSticker -> "${content.sticker?.emoji.orEmpty()} Sticker".trim()
        is TdApi.MessageAnimation -> "GIF"
        is TdApi.MessagePoll -> "Poll: ${content.poll?.question?.text.orEmpty()}"
        else -> "New message"
    }

    fun showNotification(
        context: Context,
        chatId: Long,
        msgId: Long,
        title: String,
        body: String,
        channelId: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) return
        }
        val notifId = (chatId xor (chatId ushr 32)).toInt()
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_CHAT_ID, chatId)
        }
        val openPi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val readIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_MARK_READ
            putExtra(EXTRA_CHAT_ID, chatId)
            putExtra(EXTRA_MSG_ID, msgId)
        }
        val readPi = PendingIntent.getBroadcast(
            context,
            notifId + 1,
            readIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteInput = RemoteInput.Builder(KEY_TEXT_REPLY).setLabel("Reply").build()
        val replyIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_REPLY
            putExtra(EXTRA_CHAT_ID, chatId)
            putExtra(EXTRA_MSG_ID, msgId)
        }
        val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val replyPi = PendingIntent.getBroadcast(context, notifId + 2, replyIntent, replyFlags)
        val replyAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send,
            "Reply",
            replyPi
        ).addRemoteInput(remoteInput).build()

        val sender = Person.Builder().setName(title).build()
        val style = NotificationCompat.MessagingStyle(sender)
            .addMessage(body, System.currentTimeMillis(), sender)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(style)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .addAction(replyAction)
            .addAction(android.R.drawable.ic_menu_view, "Mark read", readPi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    fun cancelForChat(context: Context, chatId: Long) {
        val notifId = (chatId xor (chatId ushr 32)).toInt()
        runCatching { NotificationManagerCompat.from(context).cancel(notifId) }
    }
}

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val chatId = intent.getLongExtra(PixelNotifier.EXTRA_CHAT_ID, 0L)
        val msgId = intent.getLongExtra(PixelNotifier.EXTRA_MSG_ID, 0L)
        if (chatId == 0L) return
        val app = context.applicationContext as? PixelGramApplication ?: return
        val td = app.backend.td

        when (intent.action) {
            PixelNotifier.ACTION_MARK_READ -> {
                if (msgId != 0L) {
                    td.fire(TdApi.ViewMessages(chatId, longArrayOf(msgId), null, true))
                }
                PixelNotifier.cancelForChat(context, chatId)
            }
            PixelNotifier.ACTION_REPLY -> {
                val replyText = RemoteInput.getResultsFromIntent(intent)
                    ?.getCharSequence(PixelNotifier.KEY_TEXT_REPLY)
                    ?.toString()
                    ?.trim()
                    .orEmpty()
                if (replyText.isNotEmpty()) {
                    val content = TdApi.InputMessageText(TdApi.FormattedText(replyText, emptyArray()), null, false)
                    td.fire(TdApi.SendMessage(chatId, null, null, null, null, content))
                    if (msgId != 0L) {
                        td.fire(TdApi.ViewMessages(chatId, longArrayOf(msgId), null, true))
                    }
                }
                PixelNotifier.cancelForChat(context, chatId)
            }
        }
    }
}

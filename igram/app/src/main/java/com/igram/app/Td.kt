package com.igram.app

import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.util.Locale
import java.util.TreeMap
import java.util.concurrent.ConcurrentHashMap

data class ChatItem(
    val id: Long,
    val title: String,
    val preview: String,
    val date: Int,
    val unread: Int,
    val muted: Boolean,
    val pinned: Boolean,
    val photoPath: String?,
)

data class MsgItem(
    val id: Long,
    val text: String,
    val out: Boolean,
    val date: Int,
    val read: Boolean,
    val sending: Boolean,
)

data class Me(val id: Long, val name: String, val phone: String)

/** Тонкая обёртка над TDLib: авторизация, список чатов, история, отправка. */
object Td {
    val authState = MutableStateFlow<TdApi.AuthorizationState?>(null)
    val error = MutableStateFlow<String?>(null)
    val chatItems = MutableStateFlow<List<ChatItem>>(emptyList())
    val messages = MutableStateFlow<List<MsgItem>>(emptyList())   // новые первыми
    val me = MutableStateFlow<Me?>(null)

    private lateinit var app: Context
    private var client: Client? = null
    private val chats = ConcurrentHashMap<Long, TdApi.Chat>()
    private val files = ConcurrentHashMap<Int, String>()
    private val requested = ConcurrentHashMap.newKeySet<Int>()
    private val readOutbox = ConcurrentHashMap<Long, Long>()
    private val msgs = TreeMap<Long, TdApi.Message>()
    private var openChatId = 0L
    private var myId = 0L

    fun start(context: Context) {
        if (client != null) return
        app = context.applicationContext
        Client.execute(TdApi.SetLogVerbosityLevel(1))
        create()
    }

    private fun create() {
        chats.clear(); files.clear(); requested.clear(); readOutbox.clear()
        synchronized(msgs) { msgs.clear() }
        chatItems.value = emptyList(); messages.value = emptyList(); me.value = null
        client = Client.create(Client.ResultHandler { onUpdate(it) }, null, null)
    }

    private fun send(f: TdApi.Function<*>, cb: ((TdApi.Object) -> Unit)? = null) {
        client?.send(f, Client.ResultHandler { r ->
            if (r is TdApi.Error) error.value = r.message else cb?.invoke(r)
        })
    }

    fun clearError() { error.value = null }

    // ---------- Авторизация ----------
    fun submitPhone(phone: String) { error.value = null; send(TdApi.SetAuthenticationPhoneNumber(phone, null)) }
    fun submitCode(code: String) { error.value = null; send(TdApi.CheckAuthenticationCode(code)) }
    fun submitPassword(p: String) { error.value = null; send(TdApi.CheckAuthenticationPassword(p)) }
    fun logOut() { send(TdApi.LogOut()) }

    private fun onAuth(s: TdApi.AuthorizationState) {
        authState.value = s
        when (s) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> {
                val p = TdApi.SetTdlibParameters()
                p.databaseDirectory = app.filesDir.absolutePath + "/td"
                p.filesDirectory = app.filesDir.absolutePath + "/td_files"
                p.useFileDatabase = true
                p.useChatInfoDatabase = true
                p.useMessageDatabase = true
                p.apiId = BuildConfig.TG_API_ID
                p.apiHash = BuildConfig.TG_API_HASH
                p.systemLanguageCode = Locale.getDefault().language
                p.deviceModel = Build.MODEL
                p.systemVersion = Build.VERSION.RELEASE
                p.applicationVersion = BuildConfig.VERSION_NAME
                send(p)
            }
            is TdApi.AuthorizationStateReady -> {
                send(TdApi.GetMe()) { r ->
                    if (r is TdApi.User) {
                        myId = r.id
                        me.value = Me(r.id, listOf(r.firstName, r.lastName).filter { it.isNotBlank() }.joinToString(" "), r.phoneNumber)
                        publishChats()
                    }
                }
                send(TdApi.LoadChats(TdApi.ChatListMain(), 200))
            }
            is TdApi.AuthorizationStateClosed -> create()
            else -> {}
        }
    }

    // ---------- Обновления ----------
    private fun onUpdate(o: TdApi.Object) {
        when (o) {
            is TdApi.UpdateAuthorizationState -> onAuth(o.authorizationState)
            is TdApi.UpdateNewChat -> { chats[o.chat.id] = o.chat; readOutbox[o.chat.id] = o.chat.lastReadOutboxMessageId; publishChats() }
            is TdApi.UpdateChatTitle -> chats[o.chatId]?.let { it.title = o.title; publishChats() }
            is TdApi.UpdateChatPhoto -> chats[o.chatId]?.let { it.photo = o.photo; publishChats() }
            is TdApi.UpdateChatLastMessage -> chats[o.chatId]?.let { it.lastMessage = o.lastMessage; it.positions = o.positions; publishChats() }
            is TdApi.UpdateChatPosition -> chats[o.chatId]?.let { c ->
                val rest = c.positions.filter { p -> p.list.constructor != o.position.list.constructor }
                c.positions = (rest + o.position).toTypedArray()
                publishChats()
            }
            is TdApi.UpdateChatReadInbox -> chats[o.chatId]?.let { it.unreadCount = o.unreadCount; publishChats() }
            is TdApi.UpdateChatReadOutbox -> { readOutbox[o.chatId] = o.lastReadOutboxMessageId; if (o.chatId == openChatId) publishMessages() }
            is TdApi.UpdateChatNotificationSettings -> chats[o.chatId]?.let { it.notificationSettings = o.notificationSettings; publishChats() }
            is TdApi.UpdateFile -> {
                val f = o.file
                if (f.local.isDownloadingCompleted && f.local.path.isNotEmpty()) { files[f.id] = f.local.path; publishChats() }
            }
            is TdApi.UpdateNewMessage -> if (o.message.chatId == openChatId) {
                synchronized(msgs) { msgs[o.message.id] = o.message }
                publishMessages()
                viewMessages(openChatId, longArrayOf(o.message.id))
            }
            is TdApi.UpdateMessageSendSucceeded -> if (o.message.chatId == openChatId) {
                synchronized(msgs) { msgs.remove(o.oldMessageId); msgs[o.message.id] = o.message }
                publishMessages()
            }
            is TdApi.UpdateMessageContent -> if (o.chatId == openChatId) {
                synchronized(msgs) { msgs[o.messageId]?.content = o.newContent }
                publishMessages()
            }
            is TdApi.UpdateDeleteMessages -> if (o.chatId == openChatId && o.isPermanent) {
                synchronized(msgs) { o.messageIds.forEach { msgs.remove(it) } }
                publishMessages()
            }
            else -> {}
        }
    }

    // ---------- Список чатов ----------
    private fun publishChats() {
        val items = chats.values.mapNotNull { c ->
            val pos = c.positions.firstOrNull { it.list is TdApi.ChatListMain } ?: return@mapNotNull null
            if (pos.order == 0L) return@mapNotNull null
            pos.order to toItem(c, pos.isPinned)
        }.sortedByDescending { it.first }.map { it.second }
        chatItems.value = items
    }

    private fun toItem(c: TdApi.Chat, pinned: Boolean): ChatItem {
        val f = c.photo?.small
        var path: String? = null
        if (f != null) {
            path = files[f.id] ?: f.local.path.takeIf { f.local.isDownloadingCompleted && it.isNotEmpty() }
            if (path == null && requested.add(f.id)) {
                val d = TdApi.DownloadFile(); d.fileId = f.id; d.priority = 1
                send(d)
            }
        }
        val last = c.lastMessage
        var preview = describe(last?.content, false)
        if (last != null && last.isOutgoing && c.type !is TdApi.ChatTypePrivate) preview = "You: $preview"
        val isSaved = c.type is TdApi.ChatTypePrivate && (c.type as TdApi.ChatTypePrivate).userId == myId && myId != 0L
        return ChatItem(
            id = c.id,
            title = if (isSaved) "Saved Messages" else c.title,
            preview = preview,
            date = last?.date ?: 0,
            unread = c.unreadCount,
            muted = c.notificationSettings?.muteFor?.let { it > 0 } ?: false,
            pinned = pinned,
            photoPath = if (isSaved) null else path,
        )
    }

    private fun cap(label: String, c: TdApi.FormattedText?, multiline: Boolean): String {
        val t = c?.text.orEmpty()
        return if (t.isBlank()) label else if (multiline) "[$label]\n$t" else "$label, $t"
    }

    private fun describe(c: TdApi.MessageContent?, multiline: Boolean): String = when (c) {
        null -> ""
        is TdApi.MessageText -> if (multiline) c.text.text else c.text.text.replace('\n', ' ')
        is TdApi.MessagePhoto -> cap("Photo", c.caption, multiline)
        is TdApi.MessageVideo -> cap("Video", c.caption, multiline)
        is TdApi.MessageAnimation -> cap("GIF", c.caption, multiline)
        is TdApi.MessageDocument -> cap(c.document.fileName.ifBlank { "File" }, c.caption, multiline)
        is TdApi.MessageAudio -> cap("Audio", c.caption, multiline)
        is TdApi.MessageVoiceNote -> "Voice message"
        is TdApi.MessageVideoNote -> "Video message"
        is TdApi.MessageSticker -> "${c.sticker.emoji} Sticker"
        is TdApi.MessageContact -> "Contact"
        is TdApi.MessageLocation -> "Location"
        is TdApi.MessagePoll -> "Poll"
        is TdApi.MessageCall -> "Call"
        else -> "Message"
    }

    // ---------- Сообщения ----------
    fun openChat(chatId: Long) {
        openChatId = chatId
        synchronized(msgs) { msgs.clear() }
        messages.value = emptyList()
        send(TdApi.OpenChat(chatId))
        loadHistory(chatId, retry = true)
    }

    fun closeChat(chatId: Long) {
        if (openChatId == chatId) openChatId = 0
        send(TdApi.CloseChat(chatId))
    }

    private fun loadHistory(chatId: Long, retry: Boolean) {
        val h = TdApi.GetChatHistory()
        h.chatId = chatId; h.fromMessageId = 0; h.offset = 0; h.limit = 50; h.onlyLocal = false
        send(h) { r ->
            if (r is TdApi.Messages && chatId == openChatId) {
                val list = r.messages.filterNotNull()
                synchronized(msgs) { list.forEach { msgs[it.id] = it } }
                publishMessages()
                if (list.isNotEmpty()) viewMessages(chatId, longArrayOf(list.maxOf { it.id }))
                if (list.size < 2 && retry) Thread { Thread.sleep(500); loadHistory(chatId, false) }.start()
            }
        }
    }

    private fun viewMessages(chatId: Long, ids: LongArray) {
        val v = TdApi.ViewMessages(); v.chatId = chatId; v.messageIds = ids; v.forceRead = true
        send(v)
    }

    private fun publishMessages() {
        val readUpTo = readOutbox[openChatId] ?: 0L
        val list = synchronized(msgs) {
            msgs.values.map {
                MsgItem(
                    id = it.id,
                    text = describe(it.content, true),
                    out = it.isOutgoing,
                    date = it.date,
                    read = it.id <= readUpTo,
                    sending = it.sendingState is TdApi.MessageSendingStatePending,
                )
            }
        }
        messages.value = list.asReversed()
    }

    fun sendText(chatId: Long, text: String) {
        if (text.isBlank()) return
        val content = TdApi.InputMessageText()
        content.text = TdApi.FormattedText(text.trim(), arrayOf())
        val m = TdApi.SendMessage()
        m.chatId = chatId
        m.inputMessageContent = content
        send(m)
    }
}

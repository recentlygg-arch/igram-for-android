package com.igram.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.igram.app.MsgItem
import com.igram.app.Td

@Composable
fun ChatScreen(chatId: Long, onBack: () -> Unit) {
    val c = LocalIos.current
    val chat = Td.chatItems.collectAsState().value.firstOrNull { it.id == chatId }
    val msgs by Td.messages.collectAsState()
    var text by remember { mutableStateOf("") }

    DisposableEffect(chatId) {
        Td.openChat(chatId)
        onDispose { Td.closeChat(chatId) }
    }

    Column(Modifier.fillMaxSize().background(c.chatBg)) {
        NavBar(
            left = {
                Row(Modifier.iosPress(onBack).padding(vertical = 8.dp, horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ArrowBackIosNew, "Back", tint = c.blue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Chats", color = c.blue, fontSize = 17.sp)
                }
            },
            title = {
                Text(
                    chat?.title ?: "", color = c.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 200.dp),
                )
            },
            right = { if (chat != null) Avatar(chat.title, chat.id, chat.photoPath, 36.dp) },
        )

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            reverseLayout = true,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            itemsIndexed(msgs, key = { _, m -> m.id }) { i, m ->
                Bubble(m)
                // реверсивный список: «выше» = старше. Плашка дня показывается над первым сообщением дня.
                val older = msgs.getOrNull(i + 1)
                if (older == null || dayOf(older.date) != dayOf(m.date)) DayPill(formatDay(dayOf(m.date)))
            }
        }

        Column(Modifier.fillMaxWidth().background(c.bar).imePadding().navigationBarsPadding()) {
            HairLine()
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.Bottom) {
                Icon(Icons.Outlined.AttachFile, "Attach", tint = c.secondary, modifier = Modifier.padding(bottom = 6.dp, end = 8.dp).size(28.dp))
                Box(
                    Modifier.weight(1f).heightIn(min = 36.dp).clip(RoundedCornerShape(18.dp))
                        .background(c.bg).border(0.5.dp, c.sep, RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = text, onValueChange = { text = it }, maxLines = 6,
                        textStyle = TextStyle(fontSize = 17.sp, color = c.label),
                        cursorBrush = SolidColor(c.blue), modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (text.isEmpty()) Text("Message", color = c.secondary, fontSize = 17.sp)
                            inner()
                        },
                    )
                }
                Spacer(Modifier.width(8.dp))
                val has = text.isNotBlank()
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(if (has) c.blue else Color.Transparent)
                        .iosPress { if (has) { Td.sendText(chatId, text); text = "" } },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(if (has) Icons.Filled.ArrowUpward else Icons.Filled.Mic, "Send", tint = if (has) Color.White else c.secondary, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
private fun DayPill(label: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), Alignment.Center) {
        Text(
            label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0x66000000)).padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun Bubble(m: MsgItem) {
    val c = LocalIos.current
    val maxW = (LocalConfiguration.current.screenWidthDp * 0.78f).dp
    val bg = if (m.out) c.bubbleOut else c.bubbleIn
    val fg = if (m.out) Color.White else c.label
    val meta = if (m.out) Color(0xCCFFFFFF) else c.secondary
    val shape = RoundedCornerShape(
        topStart = 18.dp, topEnd = 18.dp,
        bottomStart = if (m.out) 18.dp else 5.dp, bottomEnd = if (m.out) 5.dp else 18.dp,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.out) Arrangement.End else Arrangement.Start) {
        Row(
            Modifier.widthIn(max = maxW).clip(shape).background(bg).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(m.text, color = fg, fontSize = 16.sp, modifier = Modifier.weight(1f, fill = false))
            Spacer(Modifier.width(8.dp))
            Text(
                formatClock(m.date) + if (m.out) (if (m.sending) " ◷" else if (m.read) " ✓✓" else " ✓") else "",
                color = meta, fontSize = 11.sp, modifier = Modifier.padding(bottom = 1.dp),
            )
        }
    }
}

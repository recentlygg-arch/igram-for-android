package com.igram.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.igram.app.ChatItem
import com.igram.app.Td

@Composable
fun ChatsTab(listState: LazyListState, onOpen: (Long) -> Unit) {
    val c = LocalIos.current
    val all by Td.chatItems.collectAsState()
    var q by remember { mutableStateOf("") }
    val items = remember(all, q) { if (q.isBlank()) all else all.filter { it.title.contains(q, ignoreCase = true) } }

    Column(Modifier.fillMaxSize().background(c.bg)) {
        NavBar(
            title = { Text("Chats", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.label) },
            left = { Text("Edit", color = c.blue, fontSize = 17.sp) },
            right = { Icon(Icons.Outlined.Edit, "New message", tint = c.blue, modifier = Modifier.size(22.dp)) },
        )
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            item { SearchField(q) { q = it } }
            items(items, key = { it.id }) { ChatRow(it, onOpen) }
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    val c = LocalIos.current
    Box(Modifier.fillMaxWidth().background(c.bg).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(10.dp)).background(c.field).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Search, null, tint = c.secondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp, color = c.label),
                cursorBrush = SolidColor(c.blue),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) Text("Search", color = c.secondary, fontSize = 16.sp)
                        inner()
                    }
                },
            )
        }
    }
}

@Composable
private fun ChatRow(item: ChatItem, onOpen: (Long) -> Unit) {
    val c = LocalIos.current
    Row(
        Modifier.fillMaxWidth().iosPress { onOpen(item.id) }.padding(start = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.padding(top = 8.dp, bottom = 8.dp)) { Avatar(item.title, item.id, item.photoPath, 54.dp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Column(Modifier.padding(top = 9.dp, end = 14.dp, bottom = 9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.title, Modifier.weight(1f), color = c.label, fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(formatListTime(item.date), color = c.secondary, fontSize = 14.sp)
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        item.preview, Modifier.weight(1f).heightIn(min = 38.dp), color = c.secondary, fontSize = 15.sp,
                        lineHeight = 19.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    when {
                        item.unread > 0 -> Box(
                            Modifier.padding(start = 8.dp).defaultMinSize(22.dp, 22.dp).clip(CircleShape)
                                .background(if (item.muted) c.badgeMuted else c.blue).padding(horizontal = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(item.unread.toString(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                        item.pinned -> Icon(Icons.Filled.PushPin, null, tint = c.secondary, modifier = Modifier.padding(start = 8.dp).size(18.dp))
                    }
                }
            }
            HairLine()
        }
    }
}

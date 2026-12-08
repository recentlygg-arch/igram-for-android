package com.igram.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import com.igram.app.Td
import org.drinkless.tdlib.TdApi

@Composable
fun App() {
    val c = LocalIos.current
    val auth by Td.authState.collectAsState()
    Box(Modifier.fillMaxSize().background(c.bg)) {
        when (val s = auth) {
            is TdApi.AuthorizationStateReady -> MainScreen()
            is TdApi.AuthorizationStateWaitPhoneNumber,
            is TdApi.AuthorizationStateWaitCode,
            is TdApi.AuthorizationStateWaitPassword -> AuthScreen(s)
            is TdApi.AuthorizationStateWaitRegistration,
            is TdApi.AuthorizationStateWaitEmailAddress,
            is TdApi.AuthorizationStateWaitEmailCode,
            is TdApi.AuthorizationStateWaitOtherDeviceConfirmation ->
                Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
                    Text("Этот шаг входа пока не поддержан. Войдите через официальное приложение Telegram.", color = c.secondary, fontSize = 15.sp)
                }
            else -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Connecting…", color = c.secondary, fontSize = 15.sp) }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector, val iconOn: ImageVector) {
    Contacts("Contacts", Icons.Outlined.Person, Icons.Filled.Person),
    Calls("Calls", Icons.Outlined.Call, Icons.Filled.Call),
    Chats("Chats", Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble),
    Settings("Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
}

@Composable
fun MainScreen() {
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    var tab by rememberSaveable { mutableStateOf(Tab.Chats) }
    val listState = rememberLazyListState()
    BackHandler(enabled = openId != null) { openId = null }

    AnimatedContent(
        targetState = openId,
        transitionSpec = {
            if (targetState != null)
                (slideInHorizontally(tween(300)) { it }) togetherWith (slideOutHorizontally(tween(300)) { -it / 3 })
            else
                (slideInHorizontally(tween(300)) { -it / 3 }) togetherWith (slideOutHorizontally(tween(300)) { it })
        },
        label = "nav",
    ) { id ->
        if (id != null) ChatScreen(id) { openId = null }
        else Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (tab) {
                    Tab.Chats -> ChatsTab(listState) { openId = it }
                    Tab.Settings -> SettingsTab()
                    else -> Placeholder(tab.label)
                }
            }
            TabBar(tab) { tab = it }
        }
    }
}

@Composable
private fun Placeholder(name: String) {
    val c = LocalIos.current
    Column(Modifier.fillMaxSize()) {
        NavBar(title = { Text(name, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.label) })
        Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Скоро", color = c.secondary, fontSize = 15.sp) }
    }
}

@Composable
private fun TabBar(selected: Tab, onSelect: (Tab) -> Unit) {
    val c = LocalIos.current
    val unread = Td.chatItems.collectAsState().value.filter { !it.muted }.sumOf { it.unread }
    Column(Modifier.fillMaxWidth().background(c.bar)) {
        HairLine()
        Row(Modifier.navigationBarsPadding().height(49.dp).fillMaxWidth()) {
            Tab.values().forEach { t ->
                val on = t == selected
                val tint = if (on) c.blue else c.secondary
                Column(
                    Modifier.weight(1f).fillMaxHeight().iosPress { onSelect(t) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box {
                        Icon(if (on) t.iconOn else t.icon, t.label, tint = tint, modifier = Modifier.size(26.dp))
                        if (t == Tab.Chats && unread > 0) {
                            Box(
                                Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-4).dp)
                                    .defaultMinSize(18.dp, 18.dp).clip(CircleShape).background(c.red).padding(horizontal = 5.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text(if (unread > 999) "999+" else unread.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
                        }
                    }
                    Text(t.label, fontSize = 10.sp, color = tint)
                }
            }
        }
    }
}

package com.igram.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.igram.app.Td
import org.drinkless.tdlib.TdApi

@Composable
fun AuthScreen(state: TdApi.AuthorizationState) {
    val c = LocalIos.current
    val err by Td.error.collectAsState()
    var value by remember(state.constructor) { mutableStateOf("") }

    val (title, hint, kb, action) = when (state) {
        is TdApi.AuthorizationStateWaitCode -> Quad(
            state.codeInfo.phoneNumber.let { "+$it".replace("++", "+") },
            "Мы отправили код в Telegram на другое ваше устройство или по SMS.",
            KeyboardType.NumberPassword, { Td.submitCode(value.trim()) },
        )
        is TdApi.AuthorizationStateWaitPassword -> Quad(
            "Password", "У аккаунта включена двухэтапная аутентификация. Введите облачный пароль.",
            KeyboardType.Password, { Td.submitPassword(value) },
        )
        else -> Quad(
            "Your Phone", "Введите номер телефона в международном формате, например +33 6 12 34 56 78.",
            KeyboardType.Phone, { Td.submitPhone(value.filter { it.isDigit() || it == '+' }) },
        )
    }

    Column(Modifier.fillMaxSize().background(c.grouped)) {
        NavBar(
            title = {},
            right = {
                Text(
                    "Next", color = if (value.length >= 3) c.blue else c.secondary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.iosPress { if (value.length >= 3) action() }.padding(8.dp),
                )
            },
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFF2AABEE)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Send, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = c.label)
            Spacer(Modifier.height(10.dp))
            Text(hint, fontSize = 15.sp, color = c.secondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.bg).padding(horizontal = 16.dp, vertical = 14.dp)) {
                BasicTextField(
                    value = value, onValueChange = { value = it; Td.clearError() },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 20.sp, color = c.label, textAlign = TextAlign.Center),
                    cursorBrush = SolidColor(c.blue),
                    keyboardOptions = KeyboardOptions(keyboardType = kb),
                    visualTransformation = if (state is TdApi.AuthorizationStateWaitPassword) PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            err?.let { Spacer(Modifier.height(14.dp)); Text(it, color = c.red, fontSize = 14.sp, textAlign = TextAlign.Center) }
        }
    }
}

private data class Quad(val a: String, val b: String, val c: KeyboardType, val d: () -> Unit)

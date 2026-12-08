package com.igram.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.igram.app.Td

@Composable
fun SettingsTab() {
    val c = LocalIos.current
    val me by Td.me.collectAsState()
    Column(Modifier.fillMaxSize().background(c.grouped)) {
        NavBar(title = { Text("Settings", fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.label) })
        Column(Modifier.padding(horizontal = 16.dp).padding(top = 24.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.bg).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(me?.name ?: "?", me?.id ?: 0, null, 64.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(me?.name ?: "", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = c.label)
                    me?.phone?.takeIf { it.isNotBlank() }?.let { Text("+$it", fontSize = 15.sp, color = c.secondary) }
                }
            }
            Spacer(Modifier.height(32.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(c.bg)
                    .iosPress { Td.logOut() }.padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) { Text("Log Out", color = c.red, fontSize = 17.sp) }
        }
    }
}

package com.novaai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaai.app.data.*
import kotlinx.coroutines.launch

private val Night = Color(0xFF090B16)
private val Panel = Color(0xFF15192A)
private val Violet = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF62D8E8)

data class Message(val role: String, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaApp() }
    }
}

@Composable
fun NovaApp() {
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var messages by remember {
        mutableStateOf(listOf(Message("assistant", "你好，我是 Nova。\n今天想一起探索什么？")))
    }
    val scope = rememberCoroutineScope()
    val pulse = rememberInfiniteTransition(label = "orb")
    val glow by pulse.animateFloat(
        0.72f, 1f,
        infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "glow"
    )

    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Violet)) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF11152A), Night, Color(0xFF090B16))))
                .padding(horizontal = 18.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Violet, Cyan))),
                    contentAlignment = Alignment.Center
                ) { Text("✦", color = Night, fontSize = 23.sp) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("NOVA AI", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("YOUR INTELLIGENT SPACE", color = Color(0xFF929AB7), fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
                Text("● 演示模式", color = Cyan, fontSize = 12.sp)
            }
            Box(Modifier.fillMaxWidth().height(158.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(132.dp).alpha(glow).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0x669B7BFF), Color(0x2262D8E8), Color.Transparent)))
                )
                Box(
                    Modifier.size(76.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFB6A0FF), Color(0xFF5BCFE0)))),
                    contentAlignment = Alignment.Center
                ) { Text("✧", color = Color.White, fontSize = 38.sp) }
                Text("随时开启灵感", Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp), color = Color(0xFFB9BED2), fontSize = 12.sp)
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { msg ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.role == "user") Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            Modifier.widthIn(max = 310.dp).clip(RoundedCornerShape(18.dp))
                                .background(if (msg.role == "user") Color(0xFF343052) else Panel)
                                .padding(14.dp)
                        ) {
                            Text(
                                if (msg.role == "user") "你" else "NOVA",
                                color = if (msg.role == "user") Color(0xFFC7B9FF) else Cyan,
                                fontSize = 10.sp, fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(msg.text, color = Color(0xFFE9EAF3), fontSize = 14.sp, lineHeight = 21.sp)
                        }
                    }
                }
                if (busy) item { Text("Nova 正在思考…", color = Cyan, fontSize = 12.sp) }
            }
            AnimatedVisibility(visible = messages.size == 1) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Suggestion("写一段文案") { draft = "帮我写一段有创意的文案" }
                    Suggestion("解释一个概念") { draft = "用简单的方式解释一个复杂概念" }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(bottom = 20.dp)
                    .clip(RoundedCornerShape(24.dp)).background(Color(0xFF1A1E31)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(Cyan),
                    decorationBox = { inner ->
                        if (draft.isEmpty()) Text("发送消息给 Nova…", color = Color(0xFF777F9C), fontSize = 14.sp)
                        inner()
                    }
                )
                Button(
                    onClick = {
                        val prompt = draft.trim()
                        if (prompt.isNotEmpty() && !busy) {
                            messages = messages + Message("user", prompt)
                            draft = ""
                            busy = true
                            scope.launch {
                                try {
                                    val history = messages.dropLast(1).takeLast(12)
                                        .map { ChatTurn(it.role, it.text) }
                                    val reply = ApiClient.api.chat(ChatRequest(prompt, history)).text
                                    messages = messages + Message("assistant", reply)
                                } catch (e: Exception) {
                                    messages = messages + Message(
                                        "assistant",
                                        "当前为未连接后端的演示版本。界面和输入可正常体验；AI 实时回复需要配置兼容的后端服务。"
                                    )
                                }
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Violet),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp)
                ) { Text("↑", fontSize = 20.sp, color = Color.White) }
            }
        }
    }
}

@Composable
private fun Suggestion(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color(0xFF20253B),
        shape = RoundedCornerShape(50),
        contentColor = Color(0xFFCFD2E5)
    ) {
        Text(label, Modifier.padding(horizontal = 13.dp, vertical = 9.dp), fontSize = 11.sp)
    }
}

package com.example.ramen_timer
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.LinearProgressIndicator

import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.CircleShape
import kotlinx.coroutines.delay

class RamenTimerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RamenTimerScreen()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamenTimerScreen() {
    var total by remember { mutableStateOf(300) }
    var left by remember { mutableStateOf(300) }
    var running by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("라면 준비 중… 🍲") }
    var finished by remember { mutableStateOf(false) }

    val progress = left.toFloat() / total.toFloat()


    // 배경 색상 애니메이션
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val bgColor by infiniteTransition.animateColor(
        initialValue = Color(0xFFFFF3E0),  // 평상시 크림색
        targetValue = if (finished) Color.Red else Color(0xFFFFF3E0),
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    // 타이머 동작
    LaunchedEffect(running, left) {
        if (running && left > 0) {
            kotlinx.coroutines.delay(1000)
            left -= 1
            val elapsed = total - left
            when (elapsed) {
                60  -> status = "아직 꼬들꼬들 😋"
                180 -> status = "먹기 딱 좋아요 🤤"
                300 -> status = "불기 시작했어요 😅"
            }
        }
        if (running && left == 0) {
            status = "라면 완성! 🍜✨"
            running = false
            finished = true
        }
    }

    // 배경색
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor), // 따뜻한 크림색 배경
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 동그란 원 안에 타이머
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(Color(0xFFFFE082), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format("%02d:%02d", left / 60, left % 60),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (finished) Color.Red else Color.Black
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(status, fontSize = 22.sp, fontWeight = FontWeight.Medium)

            Spacer(Modifier.height(20.dp))

            // 버튼들
            Row {
                Button(
                    onClick = { running = true; finished = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7043))
                ) { Text("시작") }
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = { running = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6E63))
                ) { Text("일시정지") }
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = {
                        running = false
                        finished = false
                        left = total
                        status = "라면 준비 중… 🍲"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41))
                ) { Text("리셋") }
            }

            Spacer(Modifier.height(30.dp))

            // 🍜 프리셋 버튼들 (칩 스타일)
            Text("라면 프리셋", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                listOf(
                    "육개장 3분" to 180,
                    "왕뚜껑 3분" to 180,
                    "짜파게티 5분" to 300,
                    "삼양라면 4분" to 240,
                    "너구리 4분" to 240,
                    "안성탕면 4분 30초" to 270,
                    "불닭볶음면 30초" to 30,
                    "진라면 4분" to 240,
                    "신라면 4분 30초" to 270
                ).forEach { (label, sec) ->
                    AssistChip(
                        onClick = { if (!running) { total = sec; left = sec } },
                        label = { Text(label) },
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}

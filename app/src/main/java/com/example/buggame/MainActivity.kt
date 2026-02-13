package com.example.buggame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.* // 包含 remember, mutableStateOf, getValue, setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buggame.ui.theme.BugGameTheme
import kotlinx.coroutines.delay


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BugGameTheme { // 使用你的项目主题名
                Surface(color = MaterialTheme.colorScheme.background) {
                    BugGameScreen()
                }
            }
        }
    }
}

@Composable
fun BugGameScreen() {
    // 游戏状态
    var score by remember { mutableStateOf(0) }
    var timeLeft by remember { mutableStateOf(15) }
    var bugPos by remember { mutableStateOf(Offset(200f, 200f)) }
    var isGameOver by remember { mutableStateOf(false) }

    // 屏幕尺寸感知
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp

    // 计时器逻辑
    LaunchedEffect(key1 = isGameOver) {
        if (!isGameOver) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            isGameOver = true
        }
    }

    // 虫子随机跳动逻辑
    LaunchedEffect(key1 = isGameOver) {
        if (!isGameOver) {
            while (true) {
                delay(800L) // 每0.8秒换个位置
                bugPos = Offset(
                    x = (10..(screenWidth.value.toInt() - 60)).random().toFloat(),
                    y = (10..(screenHeight.value.toInt() - 100)).random().toFloat()
                )
            }
        }
    }

    // UI 布局
    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // 顶部信息
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "分数: $score", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "时间: $timeLeft",
                fontSize = 24.sp,
                color = if (timeLeft < 5) Color.Red else Color.Unspecified
            )
        }

        // 虫子实体
        if (!isGameOver) {
            Text(
                text = "🪲", // 直接用 Emoji 或者用 Image
                fontSize = 50.sp,
                modifier = Modifier
                    .offset(x = bugPos.x.dp, y = bugPos.y.dp)
                    .clickable {
                        score++
                        // 点击后立即随机变换位置，增加反馈感
                        bugPos = Offset(
                            (10..(screenWidth.value.toInt() - 60)).random().toFloat(),
                            (10..(screenHeight.value.toInt() - 100)).random().toFloat()
                        )
                    }
            )
        } else {
            // 游戏结束弹窗
            AlertDialog(
                onDismissRequest = { },
                title = { Text("时间到！") },
                text = { Text("你的最终得分是: $score") },
                confirmButton = {
                    Button(onClick = {
                        // 重置游戏
                        score = 0
                        timeLeft = 15
                        isGameOver = false
                    }) {
                        Text("再来一局")
                    }
                }
            )
        }
    }
}
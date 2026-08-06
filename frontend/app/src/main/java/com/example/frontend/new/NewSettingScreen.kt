package com.example.frontend.new

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.Routes
import com.example.frontend.util.SecurePreferences

@Composable
fun NewSettingScreen(navController: NavController) {
    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }
    val (userId, username, email) = securePrefs.getLoginInfo()

    //var isNotificationOn by remember { mutableStateOf(true) }
    var isNotificationOn by remember {
        mutableStateOf(
            securePrefs.getBoolean("notification_enabled", true)
        )
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { NewBottomNav(navController) },
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "설정",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFE0E0E0))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("유저 정보", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            SettingCard(title = "유저네임", content = username ?: "")
            SettingCard(title = "이메일", content = email ?: "")

            HorizontalDivider(color = Color(0xFFE0E0E0))

            Text("유통기한 알림 설정", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("알림 받기", fontSize = 16.sp)
                Switch(
                    checked = isNotificationOn,
                    onCheckedChange = {
                        isNotificationOn = it
                        securePrefs.setBoolean("notification_enabled", it)

                        val message = if (it) "알림이 켜졌습니다." else "알림이 꺼졌습니다."
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF63B4F6))
                )
            }

            HorizontalDivider(color = Color(0xFFE0E0E0))

            Text("기타", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Button(
                shape = RoundedCornerShape(10.dp),
                onClick = {
                    securePrefs.clearLoginInfo()
                    navController.navigate(Routes.NewLoginScreen)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373))
            ) {
                Text("로그아웃", color = Color.White)
            }
        }
    }
}

@Composable
fun SettingCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F6FD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Gray)
                Text(text = content, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewSettingScreen() {
    NewSettingScreen(navController = rememberNavController())
}

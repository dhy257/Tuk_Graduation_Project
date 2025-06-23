package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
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
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.FridgeItem
import com.example.frontend.util.SecurePreferences
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun NewMainScreen(navController: NavController) {
    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }
    val userId = securePrefs.getLoginInfo().first ?: -1

    var fridgeItems by remember { mutableStateOf<List<FridgeItem>>(emptyList()) }
    var showExpiredDialog by remember { mutableStateOf(false) }
    var isAlarmChecked by remember { mutableStateOf(securePrefs.isAlarmChecked()) }

    val today = LocalDate.now()
    val notExpiredItems = fridgeItems.filter {
        ChronoUnit.DAYS.between(today, LocalDate.parse(it.expirationDate)) >= 0
    }
    val expiredItems = fridgeItems.filter {
        ChronoUnit.DAYS.between(today, LocalDate.parse(it.expirationDate)) < 0
    }

    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : retrofit2.Callback<List<FridgeItem>> {
                override fun onResponse(call: retrofit2.Call<List<FridgeItem>>, response: retrofit2.Response<List<FridgeItem>>) {
                    if (response.isSuccessful) {
                        fridgeItems = response.body()?.filter { it.status == "보관중" } ?: emptyList()

                        // 새로고침 시 만료 재료가 있으면 뱃지 다시 활성화
                        if (expiredItems.isNotEmpty()) {
                            isAlarmChecked = securePrefs.isAlarmChecked().not()
                        }
                    } else {
                        Log.e("MainScreen", "냉장고 목록 불러오기 실패: ${response.code()}")
                    }
                }
                override fun onFailure(call: retrofit2.Call<List<FridgeItem>>, t: Throwable) {
                    Log.e("MainScreen", "네트워크 오류: ${t.message}")
                }
            })
        }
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
                    Text("Fresh Check", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                    BadgedBox(
                        badge = {
                            if (expiredItems.isNotEmpty() && !isAlarmChecked) {
                                Badge(containerColor = Color.Red) {
                                    Text(text = if (expiredItems.size > 99) "99+" else expiredItems.size.toString(), fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    ) {
                        IconButton(onClick = { showExpiredDialog = true }) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = "알림", tint = Color.Black)
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFFE0E0E0))
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Routes.NewCameraScreen) }, containerColor = Color(0xFF63B4F6)) {
                Icon(Icons.Default.Add, contentDescription = "카메라 이동", tint = Color.White)
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .background(Color.White)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("내 냉장고 현황", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                Text("총 ${fridgeItems.size}종류를 관리하고 있어요.", fontSize = 14.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                notExpiredItems.sortedBy { it.expirationDate }.take(5).forEach { item ->
                    val dDay = ChronoUnit.DAYS.between(today, LocalDate.parse(item.expirationDate)).toInt()
                    val dDayLabel = when {
                        dDay > 0 -> "D-$dDay"
                        dDay == 0 -> "D-DAY"
                        else -> "만료됨"
                    }
                    val dDayColor = when {
                        dDay > 3 -> Color(0xFF90CAF9)
                        dDay in 1..3 -> Color(0xFFFFD54F)
                        else -> Color(0xFFEF9A9A)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                                Text("만료일: ${item.expirationDate}", fontSize = 13.sp, color = Color.Gray)
                            }
                            Surface(color = dDayColor, shape = RoundedCornerShape(16.dp)) {
                                Text(dDayLabel, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExpiredDialog) {
        AlertDialog(
            onDismissRequest = { showExpiredDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showExpiredDialog = false
                    isAlarmChecked = true
                    securePrefs.saveAlarmChecked(true)  // ✅ 뱃지 상태 영구 저장
                }) {
                    Text("확인", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFFF9FBFF),
            title = { Text("만료된 식재료 목록", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                if (expiredItems.isEmpty()) {
                    Text("만료된 식재료가 없습니다.", color = Color.Black)
                } else {
                    Column {
                        expiredItems.forEach { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                                        Text("만료일: ${item.expirationDate}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Surface(color = Color(0xFFEF9A9A), shape = RoundedCornerShape(16.dp)) {
                                        Text("만료됨", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewMainScreen() {
    NewMainScreen(navController = rememberNavController())
}
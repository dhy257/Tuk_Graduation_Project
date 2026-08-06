package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.FridgeItem
import com.example.frontend.screen.getColorForCategory
import com.example.frontend.util.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun NewCalendarScreen(navController: NavController) {
    val context = LocalContext.current
    val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1

    val expiredDates = remember { mutableStateListOf<String>() }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val dayItems = remember { mutableStateListOf<FridgeItem>() }

    var selectedYear by remember { mutableStateOf(LocalDate.now().year) }
    var selectedMonth by remember { mutableStateOf(LocalDate.now().monthValue) }

    fun loadExpiredDates(year: Int, month: Int) {
        if (userId != -1) {
            RetrofitClient.instance.getExpiringDates(year, month, userId)
                .enqueue(object : Callback<List<String>> {
                    override fun onResponse(call: Call<List<String>>, response: Response<List<String>>) {
                        if (response.isSuccessful) {
                            expiredDates.clear()
                            expiredDates.addAll(response.body() ?: emptyList())
                        }
                    }
                    override fun onFailure(call: Call<List<String>>, t: Throwable) {
                        Log.e("CalendarScreen", "만료 날짜 로딩 실패: ${t.message}")
                    }
                })
        }
    }

    fun loadDayItems(date: String) {
        RetrofitClient.instance.getExpiringItems(date).enqueue(object : Callback<List<FridgeItem>> {
            override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
                if (response.isSuccessful) {
                    dayItems.clear()
                    dayItems.addAll(response.body() ?: emptyList())
                }
            }
            override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
                Log.e("CalendarScreen", "재료 상세 로딩 실패: ${t.message}")
            }
        })
    }

    LaunchedEffect(userId, selectedYear, selectedMonth) {
        loadExpiredDates(selectedYear, selectedMonth)
    }

    Scaffold(
        topBar = { NewTopBar(title = "캘린더", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color(0xFFF2F6FD)
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            // 상단 월 이동
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    if (selectedMonth == 1) {
                        selectedMonth = 12; selectedYear--
                    } else selectedMonth--
                }) {
                    Text("< 이전달", color = Color(0xFF1045A1))
                }

                Text("${selectedYear}년 ${selectedMonth}월", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1045A1))

                TextButton(onClick = {
                    if (selectedMonth == 12) {
                        selectedMonth = 1; selectedYear++
                    } else selectedMonth++
                }) {
                    Text("다음달 >", color = Color(0xFF1045A1))
                }
            }

            val today = LocalDate.now()
            TextButton(onClick = {
                selectedYear = today.year
                selectedMonth = today.monthValue
            }) {
                Text("오늘 보기", color = Color(0xFF63B4F6))
            }

            // 요일 표시
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("일", "월", "화", "수", "목", "금", "토").forEach {
                    Text(it, fontWeight = FontWeight.Bold, color = Color.Gray)
                }
            }

            Spacer(Modifier.height(4.dp))

            // 날짜 그리드
            val expiredLocalDates = expiredDates.map { LocalDate.parse(it) }
            val firstDay = LocalDate.of(selectedYear, selectedMonth, 1)
            val startOffset = firstDay.dayOfWeek.value % 7
            val daysInMonth = YearMonth.of(selectedYear, selectedMonth).lengthOfMonth()
            val totalCells = startOffset + daysInMonth
            val weeks = (0 until totalCells).chunked(7)

            Column {
                weeks.forEach { week ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        week.forEach { index ->
                            val dayNum = index - startOffset + 1
                            if (index < startOffset || dayNum > daysInMonth) {
                                Spacer(Modifier.size(40.dp))
                            } else {
                                val date = LocalDate.of(selectedYear, selectedMonth, dayNum)
                                val isToday = date == today
                                val isExpired = expiredLocalDates.contains(date)

                                Box(
                                    Modifier.size(40.dp)
                                        .border(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = if (isToday) Color.Red else Color.LightGray,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .clickable {
                                            selectedDate = date
                                            loadDayItems(date.toString())
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$dayNum", color = Color.Black)
                                        if (isExpired) {
                                            Box(
                                                Modifier.padding(top = 2.dp)
                                                    .height(3.dp)
                                                    .width(16.dp)
                                                    .background(Color(0xFFD32F2F), RoundedCornerShape(2.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            // 선택한 날짜 재료 표시
            selectedDate?.let {
                Text("${it} 만료 재료", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1045A1))
            }

            LazyColumn {
                items(dayItems) { item ->
                    Card(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("카테고리: ${item.category}", fontSize = 13.sp, color = getColorForCategory(item.category))
                            Text("유통기한: ${item.expirationDate}", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewCalendarScreen() {
    NewCalendarScreen(navController = rememberNavController())
}
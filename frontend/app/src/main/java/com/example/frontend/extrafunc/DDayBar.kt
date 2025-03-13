package com.example.frontend

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.FridgeItem
import com.example.frontend.utils.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * D-Day 바 컴포넌트
 * - develop: 서버 연동, fridgeItems 상태로 관리
 * - HEAD: D-Day 색상 로직 / UI 구조 합침
 */
@Composable
fun DDayBar() {
    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1  // 로그인된 유저 ID

    // 서버에서 받은 냉장고 아이템을 저장할 상태
    var fridgeItems by remember { mutableStateOf<List<FridgeItem>>(emptyList()) }

    /**
     * 서버 호출 로직 (develop에서 가져온 코드)
     * - “보관중” 상태만 필터
     * - D-Day == -1인 항목은 제거
     */
    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : Callback<List<FridgeItem>> {
                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
                    if (response.isSuccessful) {
                        response.body()?.let { items ->
                            val today = LocalDate.now()

                            // HEAD 쪽 “Log.d” 활용 예
                            Log.d("DDayBar", "서버에서 받은 냉장고 아이템 개수: ${items.size}")

                            // “보관중” & D-Day != -1
                            fridgeItems = items
                                    .filter { it.status == "보관중" }
                                    .filter {
                                        val dDay = ChronoUnit.DAYS.between(today, LocalDate.parse(it.expirationDate)).toInt()
                                        dDay != -1
                                    }
                        }
                    } else {
                        Log.e("DDayBar", "냉장고 아이템 불러오기 실패: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
                    Log.e("DDayBar", "네트워크 오류: ${t.message}")
                }
            })
        }
    }

    /**
     * TOP 3만 추려서 D-Day를 표시 (HEAD와 develop 로직을 합침)
     */
    val sortedIngredients = fridgeItems
            .sortedBy { it.expirationDate } // 가장 빠른 유통기한 순
            .take(3)

    // 유통기한 임박 재료가 없을 경우
    if (sortedIngredients.isEmpty()) {
        Box(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp),
                contentAlignment = Alignment.Center
        ) {
            Text(
                    text = "유통기한이 임박한 재료가 없습니다",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
            )
        }
    } else {
        Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = "Today",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A72D3)
            )

            // TOP3 재료 각각 D-Day 표시
            sortedIngredients.forEach { ingredient ->
                val dDay = ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        LocalDate.parse(ingredient.expirationDate)
                ).toInt()

                // ✅ D-Day 색상 설정 (HEAD에서 사용하던 주석)
                val dDayColor = when {
                    dDay == 0 -> Color(0xFFD32F2F)  // 당일 (빨강)
                    dDay in 1..3 -> Color(0xFFFFA000) // 1~3일 (주황)
                    else -> Color(0xFF388E3C)        // 4일 이상 (초록)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                            painter = painterResource(id = getImageForCategory(ingredient.category)),
                            contentDescription = ingredient.name,
                            modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White, shape = CircleShape)
                                    .padding(5.dp)
                    )
                    Text(
                            text = "D-$dDay",
                            fontSize = 12.sp,
                            color = dDayColor
                    )
                    Text(
                            text = ingredient.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A72D3)
                    )
                }
            }
        }
    }
}

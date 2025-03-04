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

@Composable
fun DDayBar() {
    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1 // 로그인된 유저 ID 가져오기

    // 서버에서 받은 데이터를 저장할 리스트
    var fridgeItems by remember { mutableStateOf<List<FridgeItem>>(emptyList()) }

//    //서버에서 데이터 가져오기 (뷰모델 없이 직접 API 호출)
//    LaunchedEffect(userId) {
//        if (userId != -1) {
//            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : Callback<List<FridgeItem>> {
//                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
//                    if (response.isSuccessful) {
//                        response.body()?.let { items ->
//                            fridgeItems = items.filter { it.status == "보관중" } // "보관중" 상태만 필터링
//                            Log.d("DDayBar", "서버에서 받은 냉장고 아이템 개수: ${items.size}")
//                        }
//                    } else {
//                        Log.e("DDayBar", "냉장고 아이템 불러오기 실패: ${response.code()}")
//                    }
//                }
//
//                override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
//                    Log.e("DDayBar", "네트워크 오류: ${t.message}")
//                }
//            })
//        }
//    }
    //임시 Dday -1 안보이게//
    //서버에서 데이터 가져오기 (뷰모델 없이 직접 API 호출)
    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : Callback<List<FridgeItem>> {
                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
                    if (response.isSuccessful) {
                        response.body()?.let { items ->
                            val today = LocalDate.now()

                            fridgeItems = items
                                .filter { it.status == "보관중" } // "보관중" 상태만 필터링
                                .filter {
                                    val dDay = ChronoUnit.DAYS.between(today, LocalDate.parse(it.expirationDate))
                                    dDay.toInt() != -1  // D-Day가 -1이면 제거
                                }

                            Log.d("DDayBar", "서버에서 받은 냉장고 아이템 개수: ${items.size}, 필터링 후: ${fridgeItems.size}")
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

    val sortedIngredients = fridgeItems
        .sortedBy { it.expirationDate }
        .take(3)

    if (sortedIngredients.isEmpty()) {
        // 재료가 없을 때 가운데 정렬된 메시지 표시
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

            sortedIngredients.forEach { ingredient ->
                val dDay = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(ingredient.expirationDate)).toInt()

                // D-Day 색상 설정
                val dDayColor = when {
                    dDay == 0 -> Color(0xFFD32F2F) // 당일 (빨강)
                    dDay in 1..3 -> Color(0xFFFFA000) // 1~3일 (주황)
                    else -> Color(0xFF388E3C) // 4일 이상 (초록)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
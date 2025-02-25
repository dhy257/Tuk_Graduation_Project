package com.example.frontend
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun DDayBar() {
    val sortedIngredients = fridgeList
        .filter { it.state == IngredientState.FRESH }
        .sortedBy { it.expiryDate }
        .take(3)

    Log.d("FridgeListLog", "DDayBar에 전달된 fridgeList: $fridgeList")

    if (sortedIngredients.isEmpty()) {
        // ✅ 재료가 없을 때 가운데 정렬된 메시지 표시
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
                val dDay = ChronoUnit.DAYS.between(LocalDate.now(), ingredient.expiryDate).toInt()

                // ✅ D-Day 색상 설정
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
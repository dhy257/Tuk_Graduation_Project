package com.example.frontend

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frontend.model.FridgeItem
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun ShowFridgeItem(
    item: FridgeItem,
    onStateChange: (FridgeItem) -> Unit,
    showCreatedAt: Boolean
) {
    val dDay = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(item.expirationDate)).toInt()

//    // 유통기한이 지나면 자동으로 "버림" 상태로 변경
//    LaunchedEffect(dDay) {
//        if (dDay < 0 && item.status != "버림") {
//            onStateChange(item.copy(status = "버림"))
//        }
//    }

    val dDayColor = when {
        dDay == 0 -> Color(0xFFD32F2F)
        dDay in 1..3 -> Color(0xFFFFA000)
        else -> Color(0xFF388E3C)
    }

    val today = LocalDate.now()
    val createdAtDate = LocalDate.parse(item.createdAt.substring(0, 10))
    val daysSinceAdded = ChronoUnit.DAYS.between(createdAtDate, today).toInt()

    Card(
        modifier = Modifier
            .size(100.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = getImageForCategory(item.category)),
                    contentDescription = item.name,
                    modifier = Modifier.size(50.dp).padding(bottom = 4.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = item.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1045A1),
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(dDayColor, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
//                Text(
//                    text = "D-$dDay",
//                    fontSize = 10.sp,
//                    color = Color.White
//                )

//                Text(
//                    text = if (showCreatedAt) {
//                        item.createdAt.substring(0, 10) // createdAt(yyyy-MM-dd)만 잘라서
//                    } else {
//                        "D-$dDay"
//                    },
//                    fontSize = 10.sp,
//                    color = Color.White
//                )

                Text(
                    text = if (showCreatedAt) {
                        if (daysSinceAdded == 0) "오늘" else "+${daysSinceAdded}일"
                    } else {
                        "D-$dDay"
                    },
                    fontSize = 10.sp,
                    color = Color.White
                )
            }

            //상태 변경 버튼
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(Color(0xFF1976D2), RoundedCornerShape(4.dp))
                    .clickable { onStateChange(item) }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.status,
                    fontSize = 10.sp,
                    color = Color.White
                )
            }
        }
    }
}
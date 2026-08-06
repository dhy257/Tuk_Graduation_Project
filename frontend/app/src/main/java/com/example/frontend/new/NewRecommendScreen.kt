package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.background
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
import com.example.frontend.model.RecommendedIngredientsResponse
import com.example.frontend.model.RecommendedWastedIngredientsResponse
import com.example.frontend.screen.fetchAnalysisSummary
import com.example.frontend.util.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun NewRecommendScreen(navController: NavController) {
    val context = LocalContext.current
    val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1
    val wastedItems = remember { mutableStateListOf<String>() }
    val purchasedItems = remember { mutableStateListOf<String>() }

    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getRecommendedWastedItems(userId)
                .enqueue(object : Callback<RecommendedWastedIngredientsResponse> {
                    override fun onResponse(
                        call: Call<RecommendedWastedIngredientsResponse>,
                        response: Response<RecommendedWastedIngredientsResponse>
                    ) {
                        if (response.isSuccessful) {
                            val items = response.body()?.recommended_wasted_ingredients ?: emptyList()
                            wastedItems.clear()
                            wastedItems.addAll(items)
                        } else {
                            Log.e("NewRecommendScreen", "낭비 식재료 요청 실패: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<RecommendedWastedIngredientsResponse>, t: Throwable) {
                        Log.e("NewRecommendScreen", "낭비 식재료 요청 실패: ${t.message}")
                    }
                })

            RetrofitClient.instance.getRecommendedItems(userId)
                .enqueue(object : Callback<RecommendedIngredientsResponse> {
                    override fun onResponse(
                        call: Call<RecommendedIngredientsResponse>,
                        response: Response<RecommendedIngredientsResponse>
                    ) {
                        if (response.isSuccessful) {
                            val items = response.body()?.recommended_ingredients ?: emptyList()
                            purchasedItems.clear()
                            purchasedItems.addAll(items)
                        } else {
                            Log.e("NewRecommendScreen", "구매 식재료 요청 실패: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<RecommendedIngredientsResponse>, t: Throwable) {
                        Log.e("NewRecommendScreen", "구매 식재료 요청 실패: ${t.message}")
                    }
                })
        }
    }

    Scaffold(
        topBar = { NewTopBar(title = "추천 식재료", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color(0xFFF2F6FD)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // 많이 버린 식재료
            item {
                RecommendGroupCard(
                    title = " 가장 많이 버린 식재료",
                    items = wastedItems,
                    onMoreClick = {
                        navController.navigate("NewWastedAnalysisScreen")
                    }
                )
            }

            //  많이 구매한 식재료
            item {
                RecommendGroupCard(
                    title = " 최근 많이 구매한 식재료",
                    items = purchasedItems,
                    onMoreClick = {
                        navController.navigate("NewPurchasedAnalysisScreen")
                    }
                )
            }

            // 소비 분석 카드
            item {
                var totalScore by remember { mutableStateOf<Double?>(null) }
                val context = LocalContext.current
                val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1

                LaunchedEffect(userId) {
                    if (userId != -1) {
                        fetchAnalysisSummary(userId) { total, _ ->
                            totalScore = total
                        }
                    }
                }

                if (totalScore != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "소비 분석",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1045A1)
                                )
                                TextButton(onClick = { navController.navigate("NewScoreScreen") }) {
                                    Text("더보기", fontSize = 14.sp, color = Color(0xFF90CAF8))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "총 소비 점수: ${totalScore!!.toInt()}점",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }

            // 소비 분석 카드 밑에 추가할 부분
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "달력 보기",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1045A1)
                            )
                            TextButton(
                                onClick = { navController.navigate("NewCalendarScreen") }
                            ) {
                                Text("더보기", fontSize = 14.sp, color = Color(0xFF90CAF8))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "보유 중인 재료들의 유통기한을 달력으로 확인해보세요.",
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                    }
                }
            }

            // 스마트 소비 제안
            item {
                if (wastedItems.isNotEmpty()) {
                    val keyword = wastedItems.first()
                    RecommendSmartTipCard(
                        message = "최근 버린 ${keyword}이 많아요.\n소량 구매하거나 보관법을 확인해보세요."
                    )
                }
            }


        }
    }
}

@Composable
fun RecommendGroupCard(
    title: String,
    items: List<String>,
    onMoreClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 제목 + 더보기
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1045A1)
                )
                TextButton(
                    onClick = onMoreClick,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("더보기", fontSize = 14.sp, color = Color(0xFF90CAF8))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 최대 3개까지만 노출
            items.take(3).forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F6FD)),
                    shape = RoundedCornerShape(10.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Text(
                        text = item,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(12.dp),
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun RecommendSmartTipCard(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "💡 스마트 소비 제안",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF57C00),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = message,
                fontSize = 16.sp,
                color = Color.Black
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewRecommendScreen() {
    NewRecommendScreen(navController = rememberNavController())
}
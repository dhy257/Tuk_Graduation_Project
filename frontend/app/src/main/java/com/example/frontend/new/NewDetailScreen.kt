package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.AnalysisCategoryDetailResponse
import com.example.frontend.model.TrendReasonResponse
import com.example.frontend.screen.getColorForCategory
import com.example.frontend.util.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun NewDetailScreen(navController: NavController) {
    val context = LocalContext.current
    val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1
    val categoryName = navController.currentBackStackEntry?.arguments?.getString("category") ?: ""

    var detail by remember { mutableStateOf<AnalysisCategoryDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val trendResults = remember { mutableStateListOf<TrendReasonResponse>() }

    LaunchedEffect(userId, categoryName) {
        if (userId != -1 && categoryName.isNotBlank()) {
            RetrofitClient.instance.getCategoryDetail(userId, categoryName)
                .enqueue(object : Callback<AnalysisCategoryDetailResponse> {
                    override fun onResponse(
                        call: Call<AnalysisCategoryDetailResponse>,
                        response: Response<AnalysisCategoryDetailResponse>
                    ) {
                        if (response.isSuccessful) {
                            detail = response.body()
                            response.body()?.let { data ->
                                val ingredients = data.usedItems + data.wastedItems
                                ingredients.distinct().forEach { ingredient ->
                                    RetrofitClient.instance.getTrendReason(ingredient)
                                        .enqueue(object : Callback<TrendReasonResponse> {
                                            override fun onResponse(
                                                call: Call<TrendReasonResponse>,
                                                response: Response<TrendReasonResponse>
                                            ) {
                                                if (response.isSuccessful) {
                                                    response.body()?.let { result ->
                                                        trendResults.add(result)
                                                    }
                                                }
                                            }
                                            override fun onFailure(call: Call<TrendReasonResponse>, t: Throwable) {
                                                Log.e("DetailScreen", "증가율 정보 실패: ${t.message}")
                                            }
                                        })
                                }
                            }
                        } else {
                            Log.e("DetailScreen", "세부사항 요청 실패: ${response.code()}")
                        }
                        isLoading = false
                    }

                    override fun onFailure(call: Call<AnalysisCategoryDetailResponse>, t: Throwable) {
                        Log.e("DetailScreen", "네트워크 오류: ${t.message}")
                        isLoading = false
                    }
                })
        }
    }

    Scaffold(
        topBar = { NewTopBar(title = "$categoryName 소비 분석", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color(0xFFF2F6FD)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            item {
                Text("카테고리: $categoryName", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1045A1))
                Spacer(Modifier.height(12.dp))
            }

            if (isLoading) {
                item {
                    Text("불러오는 중...", color = Color.Gray)
                }
            } else {
                detail?.let { data ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("총 점수", fontSize = 16.sp, color = Color(0xFF1045A1), modifier = Modifier.padding(bottom = 8.dp))
                                ScoreCircle(score = data.categoryScore, category = categoryName)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("소비한 재료", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                    }

                    items(data.usedItems) { item ->
                        val result = trendResults.find { it.ingredientName == item }
                        AnalysisIngredientCard(item, result, Color(0xFF90CAF9))
                    }

                    item {
                        Spacer(Modifier.height(16.dp))
                        Text("버린 재료", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                    }

                    items(data.wastedItems) { item ->
                        val result = trendResults.find { it.ingredientName == item }
                        AnalysisIngredientCard(item, result, Color(0xFFEF9A9A))
                    }
                } ?: item {
                    Text("데이터 없음", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun AnalysisIngredientCard(
    name: String,
    result: TrendReasonResponse?,
    bgColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            if (result != null) {
                Text("저번달 수량: ${result.lastMonthCount}", fontSize = 13.sp, color = Color.White)
                Text("이번달 수량: ${result.thisMonthCount}", fontSize = 13.sp, color = Color.White)
                Text(
                    "증가율: ${"%.1f".format(result.growthRate)}%",
                    fontSize = 13.sp,
                    color = if (result.growthRate > 0) Color(0xFFD32F2F) else Color(0xFF1976D2)
                )
            }
        }
    }
}

@Composable
fun ScoreCircle(
    score: Double,
    category: String,
    modifier: Modifier = Modifier
) {
    val color = getColorForCategory(category)
    val consumedPercent = (score / 100f).coerceIn(0.0, 1.0)
    val wastedPercent = 1f - consumedPercent

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(120.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color(0xFFE0E0E0),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 20f)
            )
            drawArc(
                color = Color(0xFF90CAF9),
                startAngle = -90f,
                sweepAngle = (360f * consumedPercent).toFloat(),
                useCenter = false,
                style = Stroke(width = 20f)
            )
            drawArc(
                color = Color(0xFFEF9A9A),
                startAngle = (-90f + 360f * consumedPercent).toFloat(),
                sweepAngle = (360f * wastedPercent).toFloat(),
                useCenter = false,
                style = Stroke(width = 20f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("총 점수", fontSize = 14.sp, color = color)
            Text("${score.toInt()}점", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewDetailScreen() {
    NewDetailScreen(navController = rememberNavController())
}

@Preview(showBackground = true)
@Composable
fun PreviewScoreCircle() {
    ScoreCircle(score = 76.6, category = "가공식품")
}
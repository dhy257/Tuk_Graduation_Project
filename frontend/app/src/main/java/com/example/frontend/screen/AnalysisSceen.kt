package com.example.frontend.screen

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.AnalysisDetailDialog
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.api.RetrofitClient
import com.example.frontend.calculateCategoryScores
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.model.AnalysisSummaryResponse
import com.example.frontend.utils.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun AnalysisScreen(navController: NavController) {


    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }
    val userId = securePrefs.getLoginInfo().first ?: -1

    var totalScore by remember { mutableStateOf(0.0) }
    var categoryScores by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    // API 호출: 화면 진입 시 실행
    LaunchedEffect(userId) {
        fetchAnalysisSummary(userId) { total, categories ->
            totalScore = total
            categoryScores = categories
        }
    }
    // 가장 외부 배경색 맞추기 박스
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF90CAF8))
    ) {
        // 배경 이미지 박스
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                )
        ) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.main_screen),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 탑바 추가
            DynamicTopBar(navController = navController, currentRoute = "analysisScreen")

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 제목 위치 적용
                Text(
                    text = "소비 점수",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A72D3),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                // 자연스러운 배치를 위한 박스
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // 실제 내용물이 담기는 컬럼
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = WindowInsets.statusBars.asPaddingValues()
                                    .calculateTopPadding(),
                                bottom = WindowInsets.navigationBars.asPaddingValues()
                                    .calculateBottomPadding()
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            if (categoryScores.size <= 4) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(vertical = 16.dp)
                                ) {
                                    items(categoryScores.entries.toList()) { (category, score) ->
                                        CategoryCard(category, score, navController)
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(vertical = 16.dp)
                                ) {
                                    items(categoryScores.entries.toList()) { (category, score) ->
                                        CategoryCard(category, score, navController)
                                    }
                                }
                            }

                        }
                    }
                }
            }

            // 하단 네비게이션 바 추가
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                BottomNavigationBar(
                    selectedTab = "Main",
                    onTabSelected = { },
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun CategoryCard(category: String, score: Double, navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEAF6FF))
            .clickable {
                navController.navigate("analysis_detail/$category")
            }
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = category,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${score.toInt()}점",
                    fontSize = 14.sp,
                    color = getColorForCategory(category),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.LightGray)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(score.toFloat() / 100f)
                        .fillMaxHeight()
                        .background(getColorForCategory(category))
                )
            }
        }
    }
}

//
//@Composable
//fun CategoryCard(category: String, score: Double, navController: NavController) {
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(50.dp)
//            .clip(RoundedCornerShape(12.dp))
//            .background(Color(0xFFE0F2FF))  // 기본 배경
//            .clickable {
//                navController.navigate("analysis_detail/$category")
//            }
//    ) {
//        // 점수 비율만큼 배경 채우기
//        Box(
//            modifier = Modifier
//                .fillMaxHeight()
//                .fillMaxWidth(score.toFloat() / 100f)
//                .clip(RoundedCornerShape(12.dp))
//                .background(getColorForCategory(category))
//        )
//
//        // 텍스트 (카테고리명 + 점수)
//        Row(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(horizontal = 12.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = category,
//                fontSize = 16.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black,
//                modifier = Modifier.weight(1f)
//            )
//            Text(
//                text = "${score.toInt()}점",
//                fontSize = 16.sp,
//                fontWeight = FontWeight.Bold,
//                color = getColorForCategory(category)
//            )
//        }
//    }
//}

fun fetchAnalysisSummary(
    userId: Int,
    onResult: (Double, Map<String, Double>) -> Unit
) {
    RetrofitClient.instance.getUserSummary(userId)
        .enqueue(object : Callback<AnalysisSummaryResponse> {
            override fun onResponse(
                call: Call<AnalysisSummaryResponse>,
                response: Response<AnalysisSummaryResponse>
            ) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val filtered = body.categoryScores.filterValues { it > 0.0 }
                        onResult(body.totalScore, filtered)
                    }
                } else {
                    Log.e("AnalysisScreen", "요청 실패: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<AnalysisSummaryResponse>, t: Throwable) {
                Log.e("AnalysisScreen", "네트워크 오류: ${t.message}")
            }
        })
}

fun getColorForCategory(category: String): Color {
    return when (category) {
        "가공식품" -> Color(0xFFFFC107)
        "간식" -> Color(0xFF8BC34A)
        "신선식품" -> Color(0xFF03A9F4)
        "어패류" -> Color(0xFF00BCD4)
        "유제품" -> Color(0xFFE91E63)
        "육류" -> Color(0xFFF44336)
        "음료" -> Color(0xFF9C27B0)
        "조미식품" -> Color(0xFF795548)
        "즉석식품" -> Color(0xFF607D8B)
        else -> Color.Gray
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAnalysisScreen() {
    AnalysisScreen(navController = rememberNavController())
}

@Preview(showBackground = true)
@Composable
fun CategoryCardPreview() {
    val dummyNavController = rememberNavController()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF90CAF8))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryCard(category = "가공식품", score = 50.0, navController = dummyNavController)
        CategoryCard(category = "어패류", score = 90.0, navController = dummyNavController)
        CategoryCard(category = "음료", score = 30.0, navController = dummyNavController)
    }
}
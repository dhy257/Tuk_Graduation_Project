package com.example.frontend.screen

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

//@Composable
//fun AnalysisScreen(navController: NavController) {
//    val categoryScores = remember { calculateCategoryScores(fridgeList) }
//    var selectedCategory by remember { mutableStateOf<String?>(null) }
//
//    // 가장 외부 배경색 맞추기 박스
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(color = Color(0xFF90CAF8))
//    ) {
//        // 배경 이미지 박스
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(
//                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
//                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
//                )
//        ) {
//            Image(
//                modifier = Modifier.fillMaxSize(),
//                painter = painterResource(R.drawable.main_screen),
//                contentDescription = null,
//                contentScale = ContentScale.FillBounds
//            )
//
//            // 탑바 추가
//            DynamicTopBar(navController = navController, currentRoute = "analysisScreen")
//
//            // 내용물을 세로로 정렬하기 위한 박스1
//            Column(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.Center,
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                // 제목 위치 적용
//                Text(
//                    text = "소비 점수",
//                    fontSize = 30.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color(0xFF1A72D3),
//                    modifier = Modifier.fillMaxWidth(),
//                    textAlign = TextAlign.Center
//                )
//
//                // 자연스러운 배치를 위한 박스
//                Box(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    // 실제 내용물이 담기는 컬럼
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .padding(
//                                top = WindowInsets.statusBars.asPaddingValues()
//                                    .calculateTopPadding(),
//                                bottom = WindowInsets.navigationBars.asPaddingValues()
//                                    .calculateBottomPadding()
//                            ),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.Center
//                    ) {
//                        LazyColumn() {
//                            items(categoryScores) { categoryScore ->
//                                Card(
//                                    modifier = Modifier
//                                        .fillMaxWidth()
//                                        .padding(vertical = 8.dp)
//                                        .clickable {
//                                            selectedCategory = categoryScore.category
//                                        },
//                                    colors = CardDefaults.cardColors(
//                                        containerColor = Color(
//                                            0xFFE3F2FD
//                                        )
//                                    )
//                                ) {
//                                    Column(
//                                        modifier = Modifier.padding(16.dp)
//                                    ) {
//                                        Text(
//                                            text = categoryScore.category,
//                                            fontSize = 20.sp,
//                                            fontWeight = FontWeight.Bold
//                                        )
//                                        Spacer(modifier = Modifier.height(4.dp))
//                                        Text(text = "총 재료 수: ${categoryScore.totalItems}")
//                                        Text(text = "소비: ${categoryScore.consumedItems}, 낭비: ${categoryScore.wastedItems}, 신선: ${categoryScore.freshItems}")
//                                        Text(
//                                            text = "점수: ${categoryScore.score}점",
//                                            fontSize = 18.sp,
//                                            fontWeight = FontWeight.Bold,
//                                            color = Color(0xFF1E88E5)
//                                        )
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//
//            // 카테고리 다이얼로그 표시
//            selectedCategory?.let { category ->
//                AnalysisDetailDialog(
//                    category = category,
//                    ingredientList = fridgeList,
//                    onDismiss = { selectedCategory = null })
//            }
//
//            // 하단 네비게이션 바 추가
//            Column(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.Bottom
//            ) {
//                BottomNavigationBar(
//                    selectedTab = "Main",
//                    onTabSelected = { },
//                    navController = navController
//                )
//            }
//        }
//    }
//}

@Composable
fun AnalysisScreen(navController: NavController) {


    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }
    val userId = securePrefs.getLoginInfo().first ?: -1

    var totalScore by remember { mutableStateOf(0.0) }
    var categoryScores by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    // 🔄 API 호출: 화면 진입 시 실행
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
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(categoryScores.entries.toList()) { (category, score) ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                            .clickable {
                                                // 앞으로 상세 화면으로 넘길 로직
                                                navController.navigate("analysis_detail/$category")
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFE3F2FD)
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = category,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "점수: $score 점",
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1E88E5)
                                            )
                                        }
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

@Preview(showBackground = true)
@Composable
fun PreviewAnalysisScreen() {
    AnalysisScreen(navController = rememberNavController())
}
package com.example.frontend.screen

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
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
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.model.AnalysisCategoryDetailResponse
import com.example.frontend.utils.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun AnalysisDetailScreen(navController: NavController) {
    val context = LocalContext.current
    val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1
    val categoryName = navController.currentBackStackEntry?.arguments?.getString("category") ?: ""

    var detail by remember { mutableStateOf<AnalysisCategoryDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // 데이터 불러오기
    LaunchedEffect(userId, categoryName) {
        RetrofitClient.instance.getCategoryDetail(userId, categoryName).enqueue(object :
            Callback<AnalysisCategoryDetailResponse> {
            override fun onResponse(
                call: Call<AnalysisCategoryDetailResponse>,
                response: Response<AnalysisCategoryDetailResponse>
            ) {
                if (response.isSuccessful) {
                    detail = response.body()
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
                    top = WindowInsets.statusBars.asPaddingValues()
                        .calculateTopPadding(), // 상단바만큼 패딩
                    bottom = WindowInsets.navigationBars.asPaddingValues()
                        .calculateBottomPadding() // 하단바만큼 패딩
                )
        ) {
            // 배경 이미지 (꽉 채우기)
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.main_screen),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 탑바 추가
            DynamicTopBar(navController = navController, currentRoute = "userRecommendScreen")

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //제목 위치
                Text(
                    text = "제목",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A72D3),
                    modifier = Modifier
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                // 자연스러움을 위한 박스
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
                        verticalArrangement = Arrangement.Center // 세로 중앙
                    ) {
                        Text(
                            text = "카테고리: $categoryName",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A72D3),
                            modifier = Modifier.padding(vertical = 12.dp),
                            textAlign = TextAlign.Center
                        )

                        if (isLoading) {
                            Text("불러오는 중...", color = Color.White)
                        } else {
                            detail?.let {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF6FF)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "점수: ${it.categoryScore}점",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = getColorForCategory(categoryName),
                                            modifier = Modifier.padding(bottom = 16.dp)
                                        )

                                        Text(" 소비한 재료", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (it.usedItems.isEmpty()) {
                                            Text("• 없음", color = Color.DarkGray)
                                        } else {
                                            it.usedItems.forEach { item ->
                                                Text("• $item")
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider()

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(" 버린 재료", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (it.wastedItems.isEmpty()) {
                                            Text("• 없음", color = Color.DarkGray)
                                        } else {
                                            it.wastedItems.forEach { item ->
                                                Text("• $item")
                                            }
                                        }
                                    }
                                }
                            } ?: Text("데이터 없음", color = Color.White)
                        }

                    }
                }
            }

            // 하단 바 추가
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

@Preview
@Composable
fun PreviewAnalysisDetailScreen() {
    AnalysisDetailScreen(navController = rememberNavController())
}
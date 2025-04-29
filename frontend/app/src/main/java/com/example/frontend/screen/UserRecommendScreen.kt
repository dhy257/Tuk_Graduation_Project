package com.example.frontend.screen

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.RecommendedIngredientsResponse
import com.example.frontend.model.RecommendedWastedIngredientsResponse
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.utils.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.navigation.compose.rememberNavController

@Composable
fun UserRecommendScreen(navController: NavController) {
    val context = LocalContext.current
    val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1

    val wastedItems = remember { mutableStateListOf<String>() }
    val purchasedItems = remember { mutableStateListOf<String>() }

    // 서버에서 추천 정보 불러오기
    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getRecommendedItems(userId)
                .enqueue(object : Callback<RecommendedIngredientsResponse> {
                    override fun onResponse(
                        call: Call<RecommendedIngredientsResponse>,
                        response: Response<RecommendedIngredientsResponse>
                    ) {
                        if (response.isSuccessful) {
                            val ingredients = response.body()?.recommended_ingredients ?: emptyList()
                            purchasedItems.clear()
                            purchasedItems.addAll(ingredients)
                        } else {
                            Log.e("UserRecommendScreen", "구매 추천 실패: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<RecommendedIngredientsResponse>, t: Throwable) {
                        Log.e("UserRecommendScreen", "구매 추천 네트워크 오류: ${t.message}")
                    }
                })

            RetrofitClient.instance.getRecommendedWastedItems(userId)
                .enqueue(object : Callback<RecommendedWastedIngredientsResponse> {
                    override fun onResponse(
                        call: Call<RecommendedWastedIngredientsResponse>,
                        response: Response<RecommendedWastedIngredientsResponse>
                    ) {
                        if (response.isSuccessful) {
                            val wasted = response.body()?.recommended_wasted_ingredients ?: emptyList()
                            wastedItems.clear()
                            wastedItems.addAll(wasted)
                        } else {
                            Log.e("UserRecommendScreen", "낭비 추천 실패: ${response.code()}")
                        }
                    }

                    override fun onFailure(call: Call<RecommendedWastedIngredientsResponse>, t: Throwable) {
                        Log.e("UserRecommendScreen", "낭비 추천 네트워크 오류: ${t.message}")
                    }
                })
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
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "추천 시스템",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A72D3),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "나와 비슷한 사용자의 소비 패턴",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A72D3),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "❌ 많이 버린 식재료",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3FA4F4)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                wastedItems.forEachIndexed { index, item ->
                                    Text(text = "${index + 1}. $item", fontSize = 16.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "🛒 많이 구매한 식재료",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF3FA4F4)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                purchasedItems.forEachIndexed { index, item ->
                                    Text(text = "${index + 1}. $item", fontSize = 16.sp)
                                }
                            }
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
fun PreviewRecommendationScreen() {
    UserRecommendScreen(navController = rememberNavController())
}
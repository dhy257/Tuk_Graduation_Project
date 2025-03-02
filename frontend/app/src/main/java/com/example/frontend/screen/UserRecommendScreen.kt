package com.example.frontend.screen

import android.content.Context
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
import androidx.navigation.compose.rememberNavController
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.extrafunc.BottomNavigationBar

@Composable
fun UserRecommendScreen(navController: NavController) {
    val context = LocalContext.current
    val wastedItems = remember { mutableStateListOf<String>() }
    val purchasedItems = remember { mutableStateListOf<String>() }

    // 데이터 불러오기
    LaunchedEffect(Unit) {
        val topWasted = getTopWastedItems(context)
        val topPurchased = getTopPurchasedItems(context)
        wastedItems.addAll(topWasted)
        purchasedItems.addAll(topPurchased)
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
                // 제목
                Text(
                    text = "추천 시스템",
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

                        Text(
                            text = "나와 비슷한 사용자의 소비 패턴",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A72D3),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        // 많이 버린 식재료 TOP 5
                        Text(
                            text = "❌ 많이 버린 식재료",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3FA4F4)
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            wastedItems.forEachIndexed { index, item ->
                                Text(
                                    text = "${index + 1}. $item",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // 많이 구매한 식재료 TOP 5
                        Text(
                            text = "🛒 많이 구매한 식재료",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3FA4F4)
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            purchasedItems.forEachIndexed { index, item ->
                                Text(
                                    text = "${index + 1}. $item",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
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

// 사용자의 버린 항목 TOP 5 가져오기 (임시 데이터)
fun getTopWastedItems(context: Context): List<String> {
    val sampleWastedItems = listOf("양파", "우유", "상추", "치즈", "토마토")
    return sampleWastedItems
}

// 사용자의 구매 항목 TOP 5 가져오기 (임시 데이터)
fun getTopPurchasedItems(context: Context): List<String> {
    val samplePurchasedItems = listOf("닭가슴살", "우유", "바나나", "계란", "김치")
    return samplePurchasedItems
}

@Preview
@Composable
fun PreviewRecommendationScreen() {
    UserRecommendScreen(navController = rememberNavController())
}
package com.example.frontend.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.DDayBar
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.pretendard

@Preview(showBackground = true)
@Composable
fun PreviewMainScreen() {
    MainScreen(navController = rememberNavController())
}

@Composable
fun MainScreen(navController: NavController) {
    var selectedTab by remember { mutableStateOf("Main") }

    // 뒤로 가기 방지
    BackHandler { }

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
            DynamicTopBar(navController = navController, currentRoute = "mainScreen")

            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 제목 위치 적용
                Text(
                    text = "식재료 관리하기",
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
                        verticalArrangement = Arrangement.Center
                    ) {
                        // 냉장고 리스트 D-Day 바
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .background(color = Color(0xFFEAF6FF))
                        ) {
                            DDayBar()
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // 기능 버튼들 (Analysis, Calendar, Sharing, Ingredient)
                        Row {
                            FeatureButton("Analysis", R.drawable.analysis_icon) {
                                navController.navigate(Routes.AnalysisScreen)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            FeatureButton("Calendar", R.drawable.calendar_icon) {
                                navController.navigate(Routes.CalendarScreen)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row {
                            FeatureButton("Sharing", R.drawable.sharing_icon) {
                                navController.navigate(Routes.UserRecommendScreen)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            FeatureButton("Ingredient", R.drawable.ingredient_icon) {
                                navController.navigate(Routes.FridgeScreen)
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
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    navController = navController
                )
            }
        }
    }
}

//버튼 공통 컴포넌트
@Composable
fun FeatureButton(text: String, iconRes: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(115.dp)
            .background(color = Color(0xFFEAF6FF), shape = RoundedCornerShape(size = 20.dp))
            .clickable { onClick() }
    ) {
        Icon(
            modifier = Modifier
                .padding(horizontal = 29.71.dp, vertical = 16.05.dp)
                .width(60.8.dp)
                .height(72.08.dp),
            painter = painterResource(iconRes),
            contentDescription = text,
            tint = Color(0xFF3FA4F4)
        )
        Text(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(10.dp),
            text = text,
            fontSize = 15.sp,
            fontFamily = pretendard,
            fontWeight = FontWeight(700),
            color = Color(0xFF3FA4F4)
        )
    }
}
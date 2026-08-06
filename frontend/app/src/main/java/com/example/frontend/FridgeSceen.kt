package com.example.frontend

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavController
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.extrafunc.navigateSafely
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

val historyListState = mutableStateListOf<Ingredient>()  // 소비,낭비된 재료 리스트 추가

@Composable
fun FridgeScreen(
    navController: NavController
) {

    val groupedIngredients = fridgeList
        .filter { it.state == IngredientState.FRESH } // 신선 상태만 필터링
        .groupBy { it.category }


    // 유통기한이 지난 재료 자동 낭비 처리 (중복 방지 적용)
    LaunchedEffect(fridgeList) {
        fridgeList.forEach { ingredient ->
            if (ingredient.getDday() < 0 && ingredient.state != IngredientState.WASTED) {
                ingredient.waste()

                // 기존 ID가 존재하는 경우 제거 후 추가
                historyListState.removeIf { it.id == ingredient.id }
                historyListState.add(ingredient)

            }
        }
    }

    val context = LocalContext.current // ✅ `context`를 `LocalContext.current`로 가져옴
    LaunchedEffect(Unit) {
        checkAndScheduleAlarms(context, fridgeList)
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
            DynamicTopBar(navController = navController, currentRoute = "FridgeScreen")
            // 내용물을 세로로 정렬하기 위한 박스1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //제목 위치
                Text(
                    text = "냉장고",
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
                        Button(
                            onClick = { navController.navigate(Routes.HistoryListScreen) }, // 소비/낭비 내역 보기 화면으로 이동
                            modifier = Modifier
                                .wrapContentWidth()
                                .padding(bottom = 16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A72D3))
                        ) {
                            Text(
                                text = "소비/낭비 내역 보기",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontFamily = pretendard
                            )
                        }
                        if (groupedIngredients.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "냉장고가 비어 있습니다.",
                                    fontSize = 18.sp,
                                    fontFamily = pretendard,
                                    fontWeight = FontWeight(500),
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                groupedIngredients.forEach { (category, items) ->
                                    item {
                                        Column {

                                            Text(
                                                text = "$category (${items.size})",
                                                fontSize = 20.sp,
                                                fontFamily = pretendard,
                                                fontWeight = FontWeight(500),
                                                color = Color(0xFF1A72D3),
                                                modifier = Modifier.padding(8.dp)
                                            )

                                            LazyVerticalGrid(
                                                columns = GridCells.Fixed(3),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 8.dp)
                                                    .heightIn(max = 350.dp)
                                            ) {
                                                items(items.sortedBy { it.expiryDate }) { ingredient ->
                                                    FridgeItem(ingredient) {
                                                        // UI 업데이트를 위해 상태 변경 후 리스트 갱신
                                                        ingredient.consume()
                                                        //fridgeListState.remove(ingredient)
                                                        //fridgeListState.add(ingredient) // 변경된 상태 반영
                                                        fridgeList.remove(ingredient)
                                                        fridgeList.add(ingredient) // 변경된 상태 반영
                                                        if (ingredient.state == IngredientState.CONSUMED || ingredient.state == IngredientState.WASTED) {
                                                            historyListState.removeIf { it.id == ingredient.id }
                                                            historyListState.add(ingredient)
                                                        }

                                                    }
                                                }

                                            }
                                        }
                                    }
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

fun checkAndScheduleAlarms(context: Context, ingredients: List<Ingredient>) {
    ingredients.forEach { ingredient ->
        val dDay = ChronoUnit.DAYS.between(LocalDate.now(), ingredient.expiryDate).toInt()
        val sharedPreferences = context.getSharedPreferences("AlarmSettings", Context.MODE_PRIVATE)
        val daysBeforeAlarm = sharedPreferences.getInt("daysBeforeAlarm", 3)

        if (dDay == daysBeforeAlarm) {
            scheduleExpiryAlarm(context, ingredient)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFridgeScreen() {
    FridgeScreen(navController = rememberNavController())
}
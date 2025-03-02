package com.example.frontend.screen////package com.example.frontend
////
////import androidx.compose.foundation.Image
////import androidx.compose.foundation.background
////import androidx.compose.foundation.layout.Arrangement
////import androidx.compose.foundation.layout.Box
////import androidx.compose.foundation.layout.Column
////import androidx.compose.foundation.layout.WindowInsets
////import androidx.compose.foundation.layout.asPaddingValues
////import androidx.compose.foundation.layout.fillMaxSize
////import androidx.compose.foundation.layout.fillMaxWidth
////import androidx.compose.foundation.layout.heightIn
////import androidx.compose.foundation.layout.navigationBars
////import androidx.compose.foundation.layout.padding
////import androidx.compose.foundation.layout.statusBars
////import androidx.compose.foundation.lazy.LazyColumn
////import androidx.compose.foundation.lazy.grid.GridCells
////import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
////import androidx.compose.foundation.lazy.grid.items
////import androidx.compose.material3.Button
////import androidx.compose.material3.ButtonDefaults
////import androidx.compose.material3.Text
////import androidx.compose.runtime.Composable
////import androidx.compose.runtime.mutableStateListOf
////import androidx.compose.runtime.remember
////import androidx.compose.runtime.snapshots.SnapshotStateList
////import androidx.compose.ui.Alignment
////import androidx.compose.ui.Modifier
////import androidx.compose.ui.graphics.Color
////import androidx.compose.ui.layout.ContentScale
////import androidx.compose.ui.res.painterResource
////import androidx.compose.ui.text.font.FontWeight
////import androidx.compose.ui.text.style.TextAlign
////import androidx.compose.ui.tooling.preview.Preview
////import androidx.compose.ui.unit.dp
////import androidx.compose.ui.unit.sp
////import androidx.navigation.NavController
////import androidx.navigation.compose.rememberNavController
////import com.example.frontend.extrafunc.BottomNavigationBar
////import java.time.LocalDate
////
////@Preview(showBackground = true)
////@Composable
////fun PreviewConsumedListScreen() {
////    val sampleConsumedList = remember {
////        mutableStateListOf(
////            Ingredient(
////                name = "재료1",
////                addedDate = LocalDate.now().minusDays(5), // 5일 전에 추가
////                expiryDate = LocalDate.now().minusDays(1), // 1일 전에 유통기한 만료
////                category = "카테고리1",
////                state = IngredientState.CONSUMED
////            ),
////            Ingredient(
////                name = "재료1",
////                addedDate = LocalDate.now().minusDays(7), // 7일 전에 추가
////                expiryDate = LocalDate.now().minusDays(2),
////                category = "카테고리1",
////                state = IngredientState.WASTED
////            ),
////            Ingredient(
////                name = "재료3",
////                addedDate = LocalDate.now().minusDays(10), // 10일 전에 추가
////                expiryDate = LocalDate.now().minusDays(3),
////                category = "카테고리3",
////                state = IngredientState.WASTED
////            ),
////            Ingredient(
////                name = "재료4",
////                addedDate = LocalDate.now().minusDays(10), // 10일 전에 추가
////                expiryDate = LocalDate.now().minusDays(3),
////                category = "카테고리3",
////                state = IngredientState.WASTED
////            )
////        )
////    }
////    HistoryListScreen(
////        navController = rememberNavController(), historyList = sampleConsumedList
////    )
////}
////
////@Composable
////fun HistoryListScreen(navController: NavController, historyList: SnapshotStateList<Ingredient>) {
////
////    // 소비/낭비 상태인 재료만 필터링하여 카테고리별 그룹화
////    val groupedHistory = historyList
////        .filter { it.state == IngredientState.CONSUMED || it.state == IngredientState.WASTED }
////        .groupBy { it.category }
////
////
////    // 가장 외부 배경색 맞추기 박스
////    Box(
////        modifier = Modifier
////            .fillMaxSize()
////            .background(color = Color(0xFF90CAF8))
////    ) {
////        // 배경 이미지 박스
////        Box(
////            modifier = Modifier
////                .fillMaxSize()
////                .padding(
////                    top = WindowInsets.statusBars.asPaddingValues()
////                        .calculateTopPadding(), // 상단바만큼 패딩
////                    bottom = WindowInsets.navigationBars.asPaddingValues()
////                        .calculateBottomPadding() // 하단바만큼 패딩
////                )
////        ) {
////            // 배경 이미지 (꽉 채우기)
////            Image(
////                modifier = Modifier.fillMaxSize(),
////                painter = painterResource(R.drawable.main_screen),
////                contentDescription = null,
////                contentScale = ContentScale.FillBounds
////            )
////
////            // 탑바 추가
////            DynamicTopBar(navController = navController, currentRoute = "userRecommendScreen")
////
////            // 내용물을 세로로 정렬하기 위한 박스1
////            Column(
////                modifier = Modifier.fillMaxSize(),
////                verticalArrangement = Arrangement.Center,
////                horizontalAlignment = Alignment.CenterHorizontally
////            ) {
////                //제목 위치
////                Text(
////                    text = "소비/낭비 내역",
////                    fontSize = 30.sp,
////                    fontWeight = FontWeight.Bold,
////                    color = Color(0xFF1A72D3),
////                    modifier = Modifier
////                        .fillMaxWidth(),
////                    textAlign = TextAlign.Center
////                )
////
////                // 자연스러움을 위한 박스
////                Box(
////                    modifier = Modifier
////                        .fillMaxSize()
////                        .padding(16.dp),
////                    contentAlignment = Alignment.Center
////                ) {
////                    // 실제 내용물이 담기는 컬럼
////                    Column(
////                        modifier = Modifier
////                            .fillMaxSize()
////                            .padding(
////                                top = WindowInsets.statusBars.asPaddingValues()
////                                    .calculateTopPadding(),
////                                bottom = WindowInsets.navigationBars.asPaddingValues()
////                                    .calculateBottomPadding()
////                            ),
////                        horizontalAlignment = Alignment.CenterHorizontally,
////                        verticalArrangement = Arrangement.Center // 세로 중앙
////                    ) {
////                        if (groupedHistory.isEmpty()) {
////                            Box(
////                                modifier = Modifier.fillMaxSize(),
////                                contentAlignment = Alignment.Center
////                            ) {
////                                Text(
////                                    "소비/낭비된 재료가 없습니다.",
////                                    fontSize = 18.sp,
////                                    fontWeight = FontWeight(500),
////                                    color = Color.Gray
////                                )
////                            }
////                        } else {
////                            LazyColumn(modifier = Modifier.fillMaxSize()) {
////                                groupedHistory.forEach { (category, items) ->
////                                    item {
////                                        Column {
////                                            Text(
////                                                text = "$category (${items.size})",
////                                                fontSize = 20.sp,
////                                                fontWeight = FontWeight(500),
////                                                color = Color(0xFF1A72D3),
////                                                modifier = Modifier.padding(8.dp)
////                                            )
////
////                                            // LazyVerticalGrid를 사용하여 카드 형식으로 표시
////                                            Column(
////                                                modifier = Modifier
////                                                    .fillMaxWidth()
////                                                    .padding(top = 8.dp)
////                                            ) {
////                                                LazyVerticalGrid(
////                                                    columns = GridCells.Fixed(3),
////                                                    modifier = Modifier
////                                                        .fillMaxWidth()
////                                                        .heightIn(max = 350.dp) // 스크롤 가능
////                                                ) {
////                                                    // **카테고리별 아이템만 전달하여 중복 방지**
////                                                    items(
////                                                        items.sortedBy { it.expiryDate },
////                                                        key = { it.id }) { ingredient ->
////                                                        HistoryItem(ingredient)
////                                                    }
////                                                }
////                                            }
////                                        }
////                                    }
////                                }
////
////                            }
////
////                        }
////                    }
////                }
////            }
////
////            // 하단 바 추가
////            Column(
////                modifier = Modifier.fillMaxSize(),
////                verticalArrangement = Arrangement.Bottom
////            ) {
////                BottomNavigationBar(
////                    selectedTab = "Main",
////                    onTabSelected = { },
////                    navController = navController
////                )
////            }
////        }
////    }
////
////
////}
//
//package com.example.frontend
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.grid.GridCells
//import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
//import androidx.compose.foundation.lazy.grid.items
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.compose.rememberNavController
//import androidx.navigation.NavController
//import com.example.frontend.extrafunc.BottomNavigationBar
//import com.example.frontend.utils.SecurePreferences
//
//
//@Composable
//fun UsedFridgeScreen(
//    navController: NavController,
//) {
//    val context = LocalContext.current
//    val securePrefs = SecurePreferences.getInstance(context)
//    val userId = securePrefs.getLoginInfo().first ?: -1
//
//    val usedItems by viewModel.usedItems.collectAsState()
//    val groupedUsedItems by viewModel.groupedUsedItems.collectAsState()
//
//    // 화면 진입 시 데이터 로드
//    LaunchedEffect(userId) {
//        if (userId != -1) {
//            viewModel.loadUsedItems(userId)
//        }
//    }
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
//            // 배경 이미지
//            Image(
//                modifier = Modifier.fillMaxSize(),
//                painter = painterResource(R.drawable.main_screen),
//                contentDescription = null,
//                contentScale = ContentScale.FillBounds
//            )
//
//            // 탑바 추가
//            DynamicTopBar(navController = navController, currentRoute = "UsedFridgeScreen")
//
//            // 내용물 정렬을 위한 컬럼
//            Column(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.Center,
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                // 제목 텍스트
//                Text(
//                    text = "소비 / 낭비 내역",
//                    fontSize = 30.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color(0xFF1A72D3),
//                    modifier = Modifier.fillMaxWidth(),
//                    textAlign = TextAlign.Center
//                )
//
//                // 자연스러움을 위한 박스
//                Box(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(16.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .padding(
//                                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
//                                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
//                            ),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.Center
//                    ) {
//                        if (groupedUsedItems.isEmpty()) {
//                            Box(
//                                modifier = Modifier.fillMaxSize(),
//                                contentAlignment = Alignment.Center
//                            ) {
//                                Text(
//                                    text = "소비 / 낭비된 아이템이 없습니다.",
//                                    fontSize = 18.sp,
//                                    fontWeight = FontWeight(500),
//                                    color = Color.Gray,
//                                    textAlign = TextAlign.Center
//                                )
//                            }
//                        } else {
//                            LazyColumn(
//                                modifier = Modifier.fillMaxSize()
//                            ) {
//                                groupedUsedItems.forEach { (category, items) ->
//                                    item {
//                                        Column {
//                                            Text(
//                                                text = "$category (${items.size})",
//                                                fontSize = 20.sp,
//                                                fontWeight = FontWeight(500),
//                                                color = Color(0xFF1A72D3),
//                                                modifier = Modifier.padding(8.dp)
//                                            )
//
//                                            LazyVerticalGrid(
//                                                columns = GridCells.Fixed(3),
//                                                modifier = Modifier
//                                                    .fillMaxWidth()
//                                                    .padding(top = 8.dp)
//                                                    .heightIn(max = 350.dp)
//                                            ) {
//                                                items(items.sortedBy { it.expirationDate }) { ingredient ->
//                                                    ShowFridgeItem(
//                                                        item = ingredient,
//                                                        onStateChange = { viewModel.loadUsedItems(userId) }
//                                                    )
//                                                }
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//
//            // 하단 네비게이션 바 추가
//            Column(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.Bottom
//            ) {
//                BottomNavigationBar(
//                    selectedTab = "Used",
//                    onTabSelected = { },
//                    navController = navController
//                )
//            }
//        }
//    }
//}
//
//
//@Preview(showBackground = true)
//@Composable
//fun PreviewUsedFridgeScreen() {
//    UsedFridgeScreen(navController = rememberNavController(), viewModel = UsedFridgeViewModel())
//}
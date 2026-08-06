package com.example.frontend.screen

import android.util.Log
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
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.ShowFridgeItem
import com.example.frontend.api.RetrofitClient
import com.example.frontend.api.UpdateItemStatusRequest
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.model.FridgeItem
import com.example.frontend.utils.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.temporal.ChronoUnit


@Composable
fun FridgeScreen(navController: NavController) {
    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1  // 로그인된 유저 ID 가져오기
    val fridgeItems = remember { mutableStateListOf<FridgeItem>() }  // 냉장고 아이템 리스트
    val groupedIngredients = remember { mutableStateMapOf<String, MutableList<FridgeItem>>() } // 카테고리별 정렬 데이터

    var showCreatedAt by remember { mutableStateOf(false) }

//    // 서버에서 냉장고 데이터 가져오기
//    LaunchedEffect(userId) {
//        if (userId != -1) {
//            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : Callback<List<FridgeItem>> {
//                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
//                    if (response.isSuccessful) {
//                        response.body()?.let { items ->
//                            fridgeItems.clear()
//                            fridgeItems.addAll(items)
//                            groupedIngredients.clear()
//
//                            // 카테고리별로 분류
//                            items.groupBy { it.category }.forEach { (category, itemList) ->
//                                groupedIngredients[category] = itemList.toMutableList()
//                            }
//                        }
//                    }
//                    else {
//                        Log.e("FridgeScreen", "냉장고 아이템 불러오기 실패: ${response.code()}")
//                    }
//                }
//                override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
//                    Log.e("FridgeScreen", "네트워크 오류: ${t.message}")
//                }
//            })
//        }
//    }
    //임시 Dday -1 안보이게//
    // 서버에서 냉장고 데이터 가져오기
    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : Callback<List<FridgeItem>> {
                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
                    if (response.isSuccessful) {
                        response.body()?.let { items ->
                            fridgeItems.clear()

                            val today = LocalDate.now()

                            // 🔥 D-Day가 -1인 것들은 제외하고 추가
                            val filteredItems = items.filter {
                                val dDay = ChronoUnit.DAYS.between(today, LocalDate.parse(it.expirationDate))
                                dDay.toInt() != -1  // 🔥 -1인거 제거
                            }

                            fridgeItems.addAll(filteredItems)

                            groupedIngredients.clear()
                            filteredItems.groupBy { it.category }.forEach { (category, itemList) ->
                                groupedIngredients[category] = itemList.toMutableList()
                            }
                        }
                    } else {
                        Log.e("FridgeScreen", "냉장고 아이템 불러오기 실패: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
                    Log.e("FridgeScreen", "네트워크 오류: ${t.message}")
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
            // 배경 이미지
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.main_screen),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 탑바 추가
            DynamicTopBar(navController = navController, currentRoute = "FridgeScreen")

            // 내용물 정렬을 위한 컬럼
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 제목 텍스트
                Text(
                    text = "냉장고",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A72D3),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                // 자연스러움을 위한 박스
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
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
                        // 소비/낭비 내역 보기 버튼
                        Button(
                            onClick = {
                                //navController.navigate(Routes.UsedFridgeScreen)
                                showCreatedAt = !showCreatedAt
                                      },
                            modifier = Modifier
                                .wrapContentWidth()
                                .padding(bottom = 16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A72D3))
                        ) {
                            Text(
                                text = "변경",
                                color = Color.White,
                                fontSize = 18.sp
                            )
                        }

                        // 냉장고가 비어있을 경우
                        if (groupedIngredients.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "냉장고가 비어 있습니다.",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight(500),
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            // 냉장고 재료 리스트 출력
                            LazyColumn(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                groupedIngredients.forEach { (category, items) ->
                                    item {
                                        Column {
                                            Text(
                                                text = "$category (${items.size})",
                                                fontSize = 20.sp,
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
                                                items(items.sortedBy { it.expirationDate }) { ingredient ->
                                                    ShowFridgeItem(
                                                        item = ingredient,
                                                        onStateChange = { updatedItem ->
                                                            updateFridgeItemStatus(updatedItem,fridgeItems, groupedIngredients)
                                                        },
                                                        showCreatedAt = showCreatedAt
                                                    )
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

//fun updateFridgeItemStatus(
//    item: FridgeItem,
//    fridgeItems: MutableList<FridgeItem>,
//    groupedIngredients: MutableMap<String, MutableList<FridgeItem>>
//) {
//    val newStatus = when (item.status) {
//        "보관중" -> "사용"
//        "사용" -> "버림"
//        "버림" -> "보관중"
//        else -> "보관중"
//    }
//
//    val updatedItem = item.copy(status = newStatus)
//    val index = fridgeItems.indexOfFirst { it.id == item.id }
//
//    if (index != -1) {
//        fridgeItems.removeAt(index)
//
//        if (newStatus == "보관중") {
//            fridgeItems.add(updatedItem)
//        }
//    }
//
//    val updatedMap = groupedIngredients.toMutableMap()
//    val currentCategory = item.category
//
//    updatedMap[currentCategory]?.let { items ->
//        val itemIndex = items.indexOfFirst { it.id == item.id }
//        if (itemIndex != -1) {
//            items.removeAt(itemIndex)
//        }
//
//        if (newStatus == "보관중") {
//            items.add(updatedItem)
//        }
//
//        // 💣 여기서 0개면 아예 삭제
//        if (items.isEmpty()) {
//            updatedMap.remove(currentCategory)
//        } else {
//            updatedMap[currentCategory] = items.toList().toMutableList()
//        }
//    }
//
//    groupedIngredients.clear()
//    groupedIngredients.putAll(updatedMap)
//
//    // 서버 업데이트 요청
//    val request = UpdateItemStatusRequest(item.id, newStatus)
//    RetrofitClient.instance.updateItemStatus(request).enqueue(object : Callback<FridgeItem> {
//        override fun onResponse(call: Call<FridgeItem>, response: Response<FridgeItem>) {
//            if (!response.isSuccessful) {
//                Log.e("FridgeScreen", "상태 변경 실패: ${response.code()} - ${response.errorBody()?.string()}")
//            }
//        }
//
//        override fun onFailure(call: Call<FridgeItem>, t: Throwable) {
//            Log.e("FridgeScreen", "네트워크 오류: ${t.message}")
//        }
//    })
//}
fun updateFridgeItemStatus(
    item: FridgeItem,
    fridgeItems: MutableList<FridgeItem>,
    groupedIngredients: MutableMap<String, MutableList<FridgeItem>>
) {
    val newStatus = when (item.status) {
        "보관중" -> "사용"
        "사용" -> "버림"
        "버림" -> "보관중"
        else -> "보관중"
    }

    val updatedItem = item.copy(status = newStatus)
    val index = fridgeItems.indexOfFirst { it.id == item.id }

    if (index != -1) {
        fridgeItems.removeAt(index)

        if (newStatus == "보관중") {
            fridgeItems.add(updatedItem)
        }
    }

    val updatedMap = groupedIngredients.toMutableMap()
    val currentCategory = item.category

    updatedMap[currentCategory]?.let { items ->
        val itemIndex = items.indexOfFirst { it.id == item.id }
        if (itemIndex != -1) {
            items.removeAt(itemIndex)
        }

        if (newStatus == "보관중") {
            items.add(updatedItem)
        }

        if (items.isEmpty()) {
            updatedMap.remove(currentCategory)
        } else {
            updatedMap[currentCategory] = items.toList().toMutableList()
        }
    }

    groupedIngredients.clear()
    groupedIngredients.putAll(updatedMap)

    // 🔥 userId 추가해서 요청
    val request = UpdateItemStatusRequest(
        itemId = item.id,
        userId = item.userId,  // <- 여기서 userId 꺼내서 전송!
        status = newStatus
    )

    RetrofitClient.instance.updateItemStatus(request).enqueue(object : Callback<FridgeItem> {
        override fun onResponse(call: Call<FridgeItem>, response: Response<FridgeItem>) {
            if (!response.isSuccessful) {
                Log.e("FridgeScreen", "상태 변경 실패: ${response.code()} - ${response.errorBody()?.string()}")
            }
        }

        override fun onFailure(call: Call<FridgeItem>, t: Throwable) {
            Log.e("FridgeScreen", "네트워크 오류: ${t.message}")
        }
    })
}


@Preview(showBackground = true)
@Composable
fun PreviewFridgeScreen() {
    FridgeScreen(navController = rememberNavController())
}
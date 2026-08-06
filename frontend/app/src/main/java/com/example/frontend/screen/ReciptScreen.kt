package com.example.frontend.screen

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.frontend.extrafunc.DatePickerModal
import com.example.frontend.extrafunc.receiptfunc.EditableDropdown
import com.example.frontend.extrafunc.receiptfunc.EditableField
import com.example.frontend.model.FridgeItem
import com.example.frontend.model.ReceiptItem
import com.example.frontend.model.SaveReceiptItem
import com.example.frontend.model.SaveReceiptRequest
import com.example.frontend.utils.SecurePreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.Instant
import java.time.ZoneId

@Preview(showBackground = true)
@Composable
fun PreviewReciptScreen() {
    ReciptScreen(navController = rememberNavController())
}

@Composable
fun ReciptScreen(navController: NavController) {
    // 뒤로 가기 방지
    BackHandler { }


    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1  // 로그인된 유저 ID 가져오기

    val receiptDataJson =
        navController.previousBackStackEntry?.savedStateHandle?.get<String>("receiptData")
    val receiptList = remember { mutableStateListOf<ReceiptItem>() }
    LaunchedEffect(receiptDataJson) {
        if (!receiptDataJson.isNullOrEmpty()) {
            try {
                val dataList: List<ReceiptItem> = Gson().fromJson(
                    receiptDataJson,
                    object : TypeToken<List<ReceiptItem>>() {}.type
                )
                receiptList.clear()
//                receiptList.addAll(dataList)
                receiptList.addAll(dataList.map {
                    it.copy(
                        expirationDate = it.expirationDate ?: "2025-12-31"
                    )
                })
                Log.d("ReciptScreen", "✅ 파싱 성공: $receiptList")
            } catch (e: Exception) {
                Log.e("ReciptScreen", "❌ 데이터 파싱 실패", e)
            }
        } else {
            Log.e("ReciptScreen", "❌ 전달된 데이터 없음")
        }
    }

    val foodCategories = listOf("가공식품", "간식", "신선식품", "어패류", "유제품", "육류", "음료", "조미식품", "즉석식품")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF90CAF8))
    ) {
        //배경 이미지 박스
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = WindowInsets.statusBars.asPaddingValues()
                        .calculateTopPadding(), //상단바만큼 패딩
                    bottom = WindowInsets.navigationBars.asPaddingValues()
                        .calculateBottomPadding() //하단바만큼 패딩
                )
        ) {
            // 배경 이미지 (FillBounds 적용)
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.main_screen),
                contentDescription = null,
                contentScale = ContentScale.FillBounds
            )

            // 탑바 적용 (뒤로 가기 버튼 포함)
            DynamicTopBar(navController = navController, currentRoute = "receiptScreen")
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 제목
                Text(
                    text = "영수증 내역",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A72D3),
                    modifier = Modifier
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp), contentAlignment = Alignment.Center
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
                        var showDatePicker by remember { mutableStateOf(false) }
                        var datePickerTargetIndex by remember { mutableStateOf(-1) }
//                        LazyColumn(modifier = Modifier.weight(1f)) {
//                            itemsIndexed(receiptList) { index, item ->
//                                Row(
//                                    modifier = Modifier
//                                        .fillMaxWidth()
//                                        .padding(vertical = 8.dp),
//                                    horizontalArrangement = Arrangement.SpaceBetween
//                                ) {
//                                    EditableField(
//                                        index = index,
//                                        value = item.productName,
//                                        onUpdateItem = { idx, newName ->
//                                            receiptList[idx] =
//                                                item.copy(productName = newName)  // 이름 변경 즉시 반영
//                                        }
//                                    )
//
//                                    EditableDropdown(
//                                        index = index,
//                                        selected = item.category,
//                                        items = foodCategories,
//                                        onUpdateItem = { idx, newCategory ->
//                                            receiptList[idx] =
//                                                item.copy(category = newCategory)  // 카테고리 변경 즉시 반영
//                                        }
//                                    )
//
//                                    TextButton(onClick = {
//                                        datePickerTargetIndex = index
//                                        showDatePicker = true
//                                    }) {
//                                        Text(
//                                            item.expirationDate ?: "날짜 선택",
//                                            fontSize = 14.sp,
//                                            color = Color.Black
//                                        )
//                                    }
//                                }
//                            }
//                        }
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            itemsIndexed(receiptList) { index, item ->
                                ReceiptItemCard(
                                    item = item,
                                    index = index,
                                    onUpdateName = { idx, newName ->
                                        receiptList[idx] = receiptList[idx].copy(productName = newName)
                                    },
                                    onUpdateCategory = { idx, newCategory ->
                                        receiptList[idx] = receiptList[idx].copy(category = newCategory)
                                    },
                                    onDateClick = { idx ->
                                        datePickerTargetIndex = idx
                                        showDatePicker = true
                                    }
                                )
                            }
                        }
                        //val context = LocalContext.current
                        Button(
                            onClick = {
                                //saveReceiptItems(context, receiptList) { receiptList.clear() }
                                saveReceiptItems(context, userId, receiptList) { receiptList.clear() }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text("저장하기")
                        }

                        if (showDatePicker) {
                            DatePickerModal(
                                onDateSelected = { millis ->
                                    millis?.let {
                                        val date = Instant.ofEpochMilli(it)
                                            .atZone(ZoneId.systemDefault()).toLocalDate()
                                        if (datePickerTargetIndex >= 0) {
                                            receiptList[datePickerTargetIndex].expirationDate =
                                                date.toString()
                                        }
                                    }
                                    showDatePicker = false
                                },
                                onDismiss = { showDatePicker = false }
                            )
                        }

//
                    }
                }

            }

            // 하단 네비게이션 바
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                BottomNavigationBar(
                    selectedTab = "Ingredient",
                    onTabSelected = { },
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun ReceiptItemCard(
    item: ReceiptItem,
    index: Int,
    onUpdateName: (Int, String) -> Unit,
    onUpdateCategory: (Int, String) -> Unit,
    onDateClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            EditableField(
                index = index,
                value = item.productName,
                onUpdateItem = onUpdateName
            )

            Spacer(modifier = Modifier.height(8.dp))

            EditableDropdown(
                index = index,
                selected = item.category,
                items = listOf("가공식품", "간식", "신선식품", "어패류", "유제품", "육류", "음료", "조미식품", "즉석식품"),
                onUpdateItem = onUpdateCategory
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = { onDateClick(index) }) {
                Text(
                    text = item.expirationDate ?: "날짜 선택",
                    fontSize = 14.sp,
                    color = Color(0xFF1A72D3)
                )
            }
        }
    }
}

fun saveReceiptItems(
    context: Context,
    userId: Int, // 유저 ID 추가
    items: List<ReceiptItem>,
    onClearList: () -> Unit
) {
    if (items.isEmpty()) {
        Toast.makeText(context, "영수증의 재료들을 저장했습니다!", Toast.LENGTH_SHORT).apply {
            setGravity(android.view.Gravity.CENTER, 0, 0)
        }.show()
        Log.e("ReciptScreen", "❌ 저장할 항목이 없습니다.")
        return
    }

    val receiptId = items.first().receiptId
    Log.d("saveReceiptItems", "📄 저장 요청 - receiptId: $receiptId, userId: $userId, items: $items")

    val saveItems = items.map {
        SaveReceiptItem(
            productName = it.productName,
            category = it.category,
            expirationDate = it.expirationDate ?: "2025-12-31"
        )
    }

    // 요청 객체에 userId 추가
    val request = SaveReceiptRequest(receiptId, userId, saveItems)

    RetrofitClient.instance.saveReceiptItems(request).enqueue(object :
        Callback<List<FridgeItem>> {
        override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
            if (response.isSuccessful) {
                Log.d("saveReceiptItems", "✅ 저장 성공")
                Toast.makeText(context, "영수증을 저장했습니다!", Toast.LENGTH_SHORT).show()
                onClearList()
            } else {
                val errorMessage = "영수증 저장 실패: ${response.code()}"
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                Log.e("saveReceiptItems", errorMessage)
            }
        }

        override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
            val errorMessage = "네트워크 오류: ${t.message}"
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            Log.e("saveReceiptItems", errorMessage)
        }
    })
}
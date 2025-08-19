package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.*
import com.example.frontend.R
import com.example.frontend.api.RetrofitClient
import com.example.frontend.api.UpdateItemStatusRequest
import com.example.frontend.extrafunc.BottomNavigationBar
import com.example.frontend.model.FridgeItem
import com.example.frontend.screen.updateFridgeItemStatus
import com.example.frontend.util.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun SortOptionTabs(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.White,
        contentColor = Color(0xFF1045A1),
        modifier = Modifier.fillMaxWidth(),
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                color = Color(0xFF90CAF8),
                height = 4.dp
            )
        },
        divider = {}
    ) {
        Tab(
            selected = selectedIndex == 0,
            onClick = { onTabSelected(0) },
            text = {
                Text("유통기한 임박순", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        )
        Tab(
            selected = selectedIndex == 1,
            onClick = { onTabSelected(1) },
            text = {
                Text("구매일자 순", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        )
    }
}

@Composable
fun NewFridgeScreen(navController: NavController) {
    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1
    val fridgeItems = remember { mutableStateListOf<FridgeItem>() }
    val groupedIngredients = remember { mutableStateMapOf<String, MutableList<FridgeItem>>() }
    var sortIndex by remember { mutableStateOf(0) }

    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getFridgeItems(userId).enqueue(object : Callback<List<FridgeItem>> {
                override fun onResponse(call: Call<List<FridgeItem>>, response: Response<List<FridgeItem>>) {
                    if (response.isSuccessful) {
                        response.body()?.let { items ->
                            fridgeItems.clear()
                            val today = LocalDate.now()
                            val filteredItems = items.filter {
                                ChronoUnit.DAYS.between(today, LocalDate.parse(it.expirationDate)).toInt() != -1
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

    Scaffold(
        topBar = { NewTopBar(title = "냉장고", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color(0xFFF2F6FD)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SortOptionTabs(
                selectedIndex = sortIndex,
                onTabSelected = { sortIndex = it }
            )

            if (groupedIngredients.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("냉장고가 비어 있습니다.", fontSize = 18.sp, fontWeight = FontWeight(500), color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    groupedIngredients.forEach { (category, items) ->
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = category,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1045A1),
                                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                                )

                                val sortedItems = when (sortIndex) {
                                    0 -> items.sortedBy { it.expirationDate }
                                    1 -> items.sortedBy { it.createdAt }
                                    else -> items
                                }

//                                sortedItems.forEach { item ->
//                                    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(item.expirationDate)).toInt()
//                                    val textColor = if (sortIndex == 0) {
//                                        when {
//                                            daysLeft <= 3 -> Color.Red
//                                            daysLeft <= 7 -> Color(0xFFF57C00)
//                                            else -> Color(0xFF1045A1)
//                                        }
//                                    } else {
//                                        Color.DarkGray
//                                    }
//
//                                    Card(
//                                        modifier = Modifier
//                                            .fillMaxWidth()
//                                            .padding(vertical = 4.dp),
//                                        colors = CardDefaults.cardColors(containerColor = Color.White),
//                                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
//                                        shape = RoundedCornerShape(10.dp)
//                                    ) {
//                                        Row(
//                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Icon(
//                                                painter = painterResource(id = getImageForCategory(item.category)),
//                                                contentDescription = "category icon",
//                                                modifier = Modifier.size(32.dp).padding(end = 12.dp),
//                                                tint = Color.Unspecified
//                                            )
//                                            Column(modifier = Modifier.weight(1f)) {
//                                                Text(
//                                                    text = item.name,
//                                                    fontSize = 16.sp,
//                                                    fontWeight = FontWeight.Bold,
//                                                    color = Color.Black
//                                                )
//                                                Text(
//                                                    text = if (sortIndex == 0)
//                                                        "유통기한: ${item.expirationDate}"
//                                                    else
//                                                        "구매일자: ${item.createdAt.split("T")[0]}",
//                                                    fontSize = 14.sp,
//                                                    color = textColor
//                                                )
//                                            }
//                                        }
//                                    }
//                                }
                                sortedItems.forEach { item ->
                                    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(item.expirationDate)).toInt()
                                    val textColor = if (sortIndex == 0) {
                                        when {
                                            daysLeft <= 3 -> Color.Red
                                            daysLeft <= 7 -> Color(0xFFF57C00)
                                            else -> Color(0xFF1045A1)
                                        }
                                    } else {
                                        Color.DarkGray
                                    }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .padding(12.dp)
                                                .fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(
                                                    painter = painterResource(id = getImageForCategory(item.category)),
                                                    contentDescription = "category icon",
                                                    modifier = Modifier.size(32.dp).padding(end = 12.dp),
                                                    tint = Color.Unspecified
                                                )
                                                Column {
                                                    Text(
                                                        text = item.name,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Black
                                                    )
                                                    Text(
                                                        text = if (sortIndex == 0)
                                                            "유통기한: ${item.expirationDate}"
                                                        else
                                                            "구매일자: ${item.createdAt.split("T")[0]}",
                                                        fontSize = 14.sp,
                                                        color = textColor
                                                    )
                                                }
                                            }

//                                            Button(
//                                                onClick = {
//                                                    updateFridgeItemStatus(item, fridgeItems, groupedIngredients)
//                                                },
//                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A72D3)),
//                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
//                                            ) {
//                                                Text("소비", color = Color.White, fontSize = 12.sp)
//                                            }
                                            Button(
                                                shape = RoundedCornerShape(10.dp),
                                                onClick = {
                                                    setFridgeItemStatus(item, "사용", fridgeItems, groupedIngredients)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A72D3)),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Text("소비", color = Color.White, fontSize = 12.sp)
                                            }


                                            Spacer(Modifier.padding(3.dp))

                                            Button(
                                                shape = RoundedCornerShape(10.dp),
                                                onClick = {
                                                    setFridgeItemStatus(item, "버림", fridgeItems, groupedIngredients)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Text("버림", color = Color.White, fontSize = 12.sp)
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

fun setFridgeItemStatus(
    item: FridgeItem,
    newStatus: String,
    fridgeItems: MutableList<FridgeItem>,
    groupedIngredients: MutableMap<String, MutableList<FridgeItem>>
) {
    val index = fridgeItems.indexOfFirst { it.id == item.id }

    if (index != -1) fridgeItems.removeAt(index)

    val updatedMap = groupedIngredients.toMutableMap()
    val currentCategory = item.category

    updatedMap[currentCategory]?.let { items ->
        val itemIndex = items.indexOfFirst { it.id == item.id }
        if (itemIndex != -1) items.removeAt(itemIndex)

        if (items.isEmpty()) {
            updatedMap.remove(currentCategory)
        } else {
            updatedMap[currentCategory] = items.toMutableList()
        }
    }

    groupedIngredients.clear()
    groupedIngredients.putAll(updatedMap)

    // 서버 상태 업데이트
    val request = UpdateItemStatusRequest(item.id, item.userId, newStatus)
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
fun PreviewNewFridgeScreen() {
    NewFridgeScreen(navController = rememberNavController())
}

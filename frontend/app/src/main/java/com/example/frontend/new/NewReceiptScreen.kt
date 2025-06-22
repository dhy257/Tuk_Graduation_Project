package com.example.frontend.new

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.DatePickerModal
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

@Composable
fun NewReceiptScreen(navController: NavController) {
    BackHandler { }

    val context = LocalContext.current
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1

    val receiptDataJson = navController.previousBackStackEntry?.savedStateHandle?.get<String>("receiptData")
    val receiptList = remember { mutableStateListOf<ReceiptItem>() }

    var showDatePicker by remember { mutableStateOf(false) }
    var datePickerTargetIndex by remember { mutableStateOf(-1) }

    LaunchedEffect(receiptDataJson) {
        if (!receiptDataJson.isNullOrEmpty()) {
            try {
                val dataList: List<ReceiptItem> = Gson().fromJson(
                    receiptDataJson,
                    object : TypeToken<List<ReceiptItem>>() {}.type
                )
                receiptList.clear()
                receiptList.addAll(dataList.map {
                    it.copy(expirationDate = it.expirationDate ?: "2025-12-31")
                })
            } catch (e: Exception) {
                Log.e("NewReceiptScreen", "❌ 데이터 파싱 실패", e)
            }
        }
    }

    val foodCategories = listOf("가공식품", "간식", "신선식품", "어패류", "유제품", "육류", "음료", "조미식품", "즉석식품")

    Scaffold(
        bottomBar = { NewBottomNav(navController) },
        topBar = {
            NewTopBar(title = "스캔 결과", navController = navController)
        },
        containerColor = Color(0xFFF8F9FB)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FB))
        ) {
            Spacer(modifier = Modifier.height(16.dp))

//            Text(
//                text = "스캔 결과",
//                fontSize = 20.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 20.dp),
//                textAlign = TextAlign.Start
//            )


            Text(
                text = "영수증에서 인식된 항목들이에요.\n내용을 확인하고 저장해주세요.",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                itemsIndexed(receiptList) { index, item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "제품명",
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            EditableFieldOutlined(
                                index = index,
                                value = item.productName,
                                onUpdateItem = { idx, newName ->
                                    receiptList[idx] = receiptList[idx].copy(productName = newName)
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "카테고리",
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            EditableOutlinedDropdown(
                                index = index,
                                selected = item.category,
                                items = foodCategories,
                                onUpdateItem = { idx, newCategory ->
                                    receiptList[idx] = receiptList[idx].copy(category = newCategory)
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "유통기한",
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = item.expirationDate ?: "",
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        datePickerTargetIndex = index
                                        showDatePicker = true
                                    }) {
                                        Icon(
                                            Icons.Default.DateRange,
                                            contentDescription = "날짜 선택",
                                            tint = Color.DarkGray
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.DarkGray,
                                    unfocusedTextColor = Color.DarkGray,
                                    focusedBorderColor = Color(0xFF90CAF9),
                                    unfocusedBorderColor = Color.LightGray,
                                    focusedContainerColor = Color(0xFFF2F6FD),
                                    unfocusedContainerColor = Color(0xFFF2F6FD),
                                    focusedLabelColor = Color.Transparent,
                                    unfocusedLabelColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    saveReceiptItems(context, userId, receiptList) {
                        receiptList.clear()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63B4F6))
            ) {
                Text("내용 저장하기", color = Color.White, fontSize = 16.sp)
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
        }
    }
}

fun saveReceiptItems(
    context: Context,
    userId: Int,
    items: List<ReceiptItem>,
    onClearList: () -> Unit
) {
    if (items.isEmpty()) {
        Toast.makeText(context, "영수증의 재료들을 저장했습니다!", Toast.LENGTH_SHORT).show()
        return
    }

    val receiptId = items.first().receiptId
    val saveItems = items.map {
        SaveReceiptItem(
            productName = it.productName,
            category = it.category,
            expirationDate = it.expirationDate ?: "2025-12-31"
        )
    }
    val request = SaveReceiptRequest(receiptId, userId, saveItems)

    RetrofitClient.instance.saveReceiptItems(request).enqueue(object :
        Callback<List<FridgeItem>> {
        override fun onResponse(
            call: Call<List<FridgeItem>>,
            response: Response<List<FridgeItem>>
        ) {
            if (response.isSuccessful) {
                Toast.makeText(context, "영수증을 저장했습니다!", Toast.LENGTH_SHORT).show()
                onClearList()
            } else {
                Toast.makeText(context, "저장 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onFailure(call: Call<List<FridgeItem>>, t: Throwable) {
            Toast.makeText(context, "네트워크 오류: ${t.message}", Toast.LENGTH_SHORT).show()
        }
    })
}

@Preview(showBackground = true)
@Composable
fun PreviewNewReceiptScreen() {
    NewReceiptScreen(navController = rememberNavController())
}

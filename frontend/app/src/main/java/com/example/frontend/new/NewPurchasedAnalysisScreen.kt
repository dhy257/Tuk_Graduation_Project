package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
import com.example.frontend.model.RecommendedIngredientsResponse
import com.example.frontend.model.TrendReasonResponse
import com.example.frontend.util.SecurePreferences
import com.example.frontend.screen.sendCartAddRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@Composable
fun NewPurchasedAnalysisScreen(navController: NavController) {
    val context = LocalContext.current
    val userId = SecurePreferences.getInstance(context).getLoginInfo().first ?: -1
    val purchasedItems = remember { mutableStateListOf<String>() }
    val analysisResults = remember { mutableStateListOf<TrendReasonResponse>() }

    LaunchedEffect(userId) {
        if (userId != -1) {
            RetrofitClient.instance.getRecommendedItems(userId)
                .enqueue(object : Callback<RecommendedIngredientsResponse> {
                    override fun onResponse(
                        call: Call<RecommendedIngredientsResponse>,
                        response: Response<RecommendedIngredientsResponse>
                    ) {
                        if (response.isSuccessful) {
                            val items = response.body()?.recommended_ingredients ?: emptyList()
                            purchasedItems.clear()
                            purchasedItems.addAll(items)

                            items.forEach { ingredient ->
                                RetrofitClient.instance.getTrendReason(ingredient)
                                    .enqueue(object : Callback<TrendReasonResponse> {
                                        override fun onResponse(
                                            call: Call<TrendReasonResponse>,
                                            response: Response<TrendReasonResponse>
                                        ) {
                                            if (response.isSuccessful) {
                                                response.body()?.let { result ->
                                                    analysisResults.add(result)
                                                }
                                            }
                                        }

                                        override fun onFailure(call: Call<TrendReasonResponse>, t: Throwable) {
                                            Log.e("PurchasedAnalysis", "증가율 정보 로딩 실패: ${t.message}")
                                        }
                                    })
                            }
                        }
                    }

                    override fun onFailure(call: Call<RecommendedIngredientsResponse>, t: Throwable) {
                        Log.e("PurchasedAnalysis", "최근 많이 구매한 식재료 로딩 실패: ${t.message}")
                    }
                })
        }
    }

    Scaffold(
        topBar = { NewTopBar(title = "최근 많이 구매한 식재료 분석", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color(0xFFF2F6FD)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                "식재료별 구매 추이 현황",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1045A1),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(analysisResults) { result ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = result.ingredientName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                Text("저번달 수량: ${result.lastMonthCount}", fontSize = 13.sp, color = Color.Gray)
                                Text("이번달 수량: ${result.thisMonthCount}", fontSize = 13.sp, color = Color.Gray)
                            }

                            Text(
                                text = "증가율: ${"%.1f".format(result.growthRate)}%",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (result.growthRate > 0) Color(0xFFD32F2F) else Color(0xFF1976D2),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

//                            Button(
//                                onClick = {
//                                    if (userId != -1) {
//                                        sendCartAddRequest(context, userId, result.ingredientName) {}
//                                    }
//                                },
//                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63B4F6))
//                            ) {
//                                Text("담기", color = Color.White, fontSize = 12.sp)
//                            }
                            IconButton(onClick = {
                                sendCartAddRequest(context, userId, result.ingredientName) {
                                    Log.d("Cart", "${result.ingredientName} 장바구니 담기 성공")
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "장바구니에 담기",
                                    tint = Color(0xFF63B4F6)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewPurchasedAnalysisScreen() {
    NewPurchasedAnalysisScreen(navController = rememberNavController())
}
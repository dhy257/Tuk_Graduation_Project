package com.example.frontend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicTopBar(navController: NavController, currentRoute: String) {
    TopAppBar(
        title = { /* 제목 제거 → 아이콘만 표시 */ },
        navigationIcon = {
            when (currentRoute) {
                "mainScreen", "IngredientScreen" -> {
                    // 알람 버튼 (MainScreen, IngredientScreen)
                    IconButton(onClick = { /* 알람 설정 기능 (추후 추가) */ }) {
                        Icon(
                            painter = painterResource(R.drawable.alarm_icon),
                            contentDescription = "알람",
                            modifier = Modifier.size(40.dp), //아이콘 크기 키움 (기본 24dp → 40dp)
                            tint = Color.White
                        )
                    }
                }
                else -> {
                    // 뒤로 가기 버튼 (그 외 화면)
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(R.drawable.back_arrow),
                            modifier = Modifier.size(40.dp), //아이콘 크기 키움 (기본 24dp → 40dp)
                            contentDescription = "뒤로가기",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = Color.Transparent)
    )
}

// 📌 프리뷰 (배경 검정색으로 설정해 아이콘 가시성 확인 가능)
@Preview(showBackground = true)
@Composable
fun PreviewMainScreenTopBar() {
    Box(modifier = Modifier.background(Color.Black)) {
        DynamicTopBar(navController = rememberNavController(), currentRoute = "mainScreen")
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewIngredientScreenTopBar() {
    Box(modifier = Modifier.background(Color.Black)) {
        DynamicTopBar(navController = rememberNavController(), currentRoute = "ingredientScreen")
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewOtherScreenTopBar() {
    Box(modifier = Modifier.background(Color.Black)) {
        DynamicTopBar(navController = rememberNavController(), currentRoute = "otherScreen")
    }
}
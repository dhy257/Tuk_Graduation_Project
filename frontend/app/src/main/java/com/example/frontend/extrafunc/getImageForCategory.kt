package com.example.frontend

import androidx.compose.runtime.Composable

@Composable
fun getImageForCategory(category: String): Int {
    return when (category) {
        "즉석식품류" -> R.drawable.instant
        "음료류" -> R.drawable.drink
        "가공식품류" -> R.drawable.processed_food
        "조미식품류" -> R.drawable.season_food
        "유제품류" -> R.drawable.milk
        "신선식품류" -> R.drawable.fresh_food
        "어패류" -> R.drawable.fish
        "육류" -> R.drawable.meat
        "간식류" -> R.drawable.snack
        else -> R.drawable.alarm_icon // 기본 아이콘
    }
}
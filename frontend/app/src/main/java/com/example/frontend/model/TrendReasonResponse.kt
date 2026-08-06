package com.example.frontend.model

data class TrendReasonResponse(
    val ingredientName: String,
    val lastMonthCount: Int,
    val thisMonthCount: Int,
    val growthRate: Double
)
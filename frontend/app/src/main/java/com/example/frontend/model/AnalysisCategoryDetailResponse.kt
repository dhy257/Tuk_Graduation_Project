package com.example.frontend.model

data class AnalysisCategoryDetailResponse(
    val category: String,               // 예: "육류"
    val categoryScore: Double,          // 예: 50.0
    val usedItems: List<String>,        // 소비된 품목 목록
    val wastedItems: List<String>       // 버려진 품목 목록
)
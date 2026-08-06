package com.example.frontend.model

data class AnalysisSummaryResponse(
    val totalScore: Double,
    val categoryScores: Map<String, Double>
)
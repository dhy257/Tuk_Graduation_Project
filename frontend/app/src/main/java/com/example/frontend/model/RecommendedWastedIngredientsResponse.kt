package com.example.frontend.model

data class RecommendedWastedIngredientsResponse(
    val recommended_wasted_ingredients: List<String>,
    val user_id: Int
)
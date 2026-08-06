package com.example.frontend.model

data class RecommendedIngredientsResponse(
    val recommended_ingredients: List<String>,
    val user_id: Int
)
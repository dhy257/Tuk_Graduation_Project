package com.example.frontend.model

data class FridgeItem(
    val id: Int,
    val name: String,
    val category: String,
    val expirationDate: String,
    var status: String,
    val userId: Int,
    val createdAt: String
)
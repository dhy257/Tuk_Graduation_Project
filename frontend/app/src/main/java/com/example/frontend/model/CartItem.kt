package com.example.frontend.model

// 장바구니 아이템 조회 응답
data class CartItem(
    val cartItemId: Int, // 장바구니 아이템 ID
    val itemName: String
)
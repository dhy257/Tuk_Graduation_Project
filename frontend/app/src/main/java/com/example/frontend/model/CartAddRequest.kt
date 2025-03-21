package com.example.frontend.model

// 장바구니 아이템 추가 요청
data class CartAddRequest(
    val userId: Int,
    val itemName: String
)
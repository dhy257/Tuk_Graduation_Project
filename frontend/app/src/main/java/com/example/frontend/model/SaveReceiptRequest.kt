package com.example.frontend.model

data class SaveReceiptRequest(
    val receiptId: Int,
    val userId: Int, // 유저 ID 추가
    val items: List<SaveReceiptItem>
)
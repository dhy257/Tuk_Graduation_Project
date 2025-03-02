package com.example.frontend.model

data class ReceiptItem(
    val receiptId: Int,
    var productName: String,
    var category: String,
    var expirationDate: String
)
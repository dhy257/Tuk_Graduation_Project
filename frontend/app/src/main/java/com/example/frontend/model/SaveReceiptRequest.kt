package com.example.frontend.model

data class SaveReceiptRequest(
    val receiptId: Int,
    val items: List<SaveReceiptItem>
)
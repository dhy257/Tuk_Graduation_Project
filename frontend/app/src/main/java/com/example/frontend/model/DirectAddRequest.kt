package com.example.frontend.model

data class DirectAddRequest(
    val userId: Int,
    val items: List<DirectAddItem>
)
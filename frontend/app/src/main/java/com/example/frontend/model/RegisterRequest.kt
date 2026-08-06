package com.example.frontend.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)
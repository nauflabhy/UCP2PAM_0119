package com.example.ucp2.data.model

data class LoginResponse(
    val message: String,
    val token: String,
    val user: User
)
package com.example.ucp2.data.model

data class LoginRequest(
    val email: String,       // backend login memakai email, bukan username
    val password: String
)
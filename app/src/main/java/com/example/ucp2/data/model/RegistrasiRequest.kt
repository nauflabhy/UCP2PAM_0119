package com.example.ucp2.data.model

data class RegisterRequest(
    val username: String,   // minimal 3 karakter, tanpa spasi
    val email: String,      // harus format email valid
    val password: String    // minimal 8 karakter
)
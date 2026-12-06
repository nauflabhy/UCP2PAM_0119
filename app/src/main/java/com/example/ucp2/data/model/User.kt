package com.example.ucp2.data.model

data class User(
    val id: String,          // UUID dari tabel Accounts
    val username: String,
    val email: String? = null  // hanya ada di respons register, tidak ada di respons login
)
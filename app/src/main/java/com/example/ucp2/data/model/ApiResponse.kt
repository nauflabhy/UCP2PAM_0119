package com.example.ucp2.data.model

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null    // null untuk respons delete yang tidak punya data
)
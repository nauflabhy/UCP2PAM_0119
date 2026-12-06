package com.example.ucp2.data.repository

import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.RegisterResponse
import com.example.ucp2.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService
) {

    /** Login memakai email (bukan username). Gagal -> HttpException 401 dari backend. */
    suspend fun login(email: String, password: String): LoginResponse =
        apiService.login(LoginRequest(email = email, password = password))

    /** Opsional: hanya dipakai kalau kamu membuat layar register. */
    suspend fun register(username: String, email: String, password: String): RegisterResponse =
        apiService.register(
            RegisterRequest(username = username, email = email, password = password)
        )
}
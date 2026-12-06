package com.example.ucp2.data.remote

import com.example.ucp2.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menempelkan header "Authorization: Bearer <token>" ke setiap request
 * kalau token tersedia. Backend memvalidasinya lewat auth.middleware.js.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // Interceptor berjalan di thread background OkHttp (bukan main thread),
        // jadi runBlocking di sini aman.
        val token = runBlocking { tokenManager.token.first() }

        val request = if (token.isNullOrBlank()) {
            original   // belum login (misalnya saat request login/register)
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        return chain.proceed(request)
    }
}
package com.example.ucp2.data.container

import android.content.Context
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.KatalogRepository

interface AppContainer {
    val tokenManager: TokenManager
    val authRepository: AuthRepository
    val katalogRepository: KatalogRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val retrofitClient: RetrofitClient by lazy {
        RetrofitClient(tokenManager)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(retrofitClient.apiService)
    }

    override val katalogRepository: KatalogRepository by lazy {
        KatalogRepository(retrofitClient.apiService)
    }
}

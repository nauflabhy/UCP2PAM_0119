package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.KatalogRepository

class ViewModelFactory(
    private val authRepository: AuthRepository,
    private val katalogRepository: KatalogRepository,
    private val tokenManager: TokenManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(authRepository, tokenManager) as T
        modelClass.isAssignableFrom(KatalogViewModel::class.java) ->
            KatalogViewModel(katalogRepository) as T
        else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}
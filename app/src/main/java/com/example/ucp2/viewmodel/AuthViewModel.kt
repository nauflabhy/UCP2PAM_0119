package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.R
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // null = idle (belum ada percobaan login)
    private val _loginState = MutableStateFlow<UiState<Unit>?>(null)
    val loginState: StateFlow<UiState<Unit>?> = _loginState.asStateFlow()

    fun login(email: String, password: String) {
        if (_loginState.value is UiState.Loading) return   // cegah klik ganda

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            _loginState.value = try {
                val response = authRepository.login(email, password)
                tokenManager.saveToken(response.token)
                UiState.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                // Di login, 4xx berarti kredensial salah, bukan "sesi habis"
                if (e.code() in 400..499) UiState.Error(R.string.login_failed)
                else UiState.Error(R.string.error_unknown)
            } catch (e: Exception) {
                UiState.Error(e.toErrorRes())
            }
        }
    }

    // ---------- REGISTER ----------
    private val _registerState = MutableStateFlow<UiState<Unit>?>(null)
    val registerState: StateFlow<UiState<Unit>?> = _registerState.asStateFlow()

    fun register(username: String, email: String, password: String) {
        if (_registerState.value is UiState.Loading) return

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            _registerState.value = try {
                authRepository.register(username, email, password)
                UiState.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                // 400 = email/username sudah dipakai atau validasi backend gagal
                if (e.code() == 400) UiState.Error(R.string.register_failed)
                else UiState.Error(R.string.error_unknown)
            } catch (e: Exception) {
                UiState.Error(e.toErrorRes())
            }
        }
    }

    fun resetRegisterState() {
        _registerState.value = null
    }

    fun resetLoginState() {
        _loginState.value = null
    }

    /** Dipakai AppNavHost untuk menentukan halaman awal. */
    suspend fun checkLoggedIn(): Boolean = !tokenManager.token.first().isNullOrBlank()

    fun logout() {
        viewModelScope.launch { tokenManager.clearToken() }
    }
}
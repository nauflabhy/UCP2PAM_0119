package com.example.ucp2.viewmodel

import androidx.annotation.StringRes
import com.example.ucp2.R
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(@StringRes val messageRes: Int) : UiState<Nothing>
}

/** Terjemahkan exception menjadi ID string resource (ViewModel tidak menyimpan Context). */
@StringRes
fun Throwable.toErrorRes(): Int = when (this) {
    is HttpException -> when (code()) {
        401, 403 -> R.string.error_session_expired
        else -> R.string.error_unknown
    }
    is IOException -> R.string.error_network
    else -> R.string.error_unknown
}

/** Jalankan [block] dan bungkus hasilnya jadi Success atau Error. */
suspend fun <T> safeCall(block: suspend () -> T): UiState<T> =
    try {
        UiState.Success(block())
    } catch (e: CancellationException) {
        throw e   // jangan telan pembatalan coroutine
    } catch (e: Exception) {
        UiState.Error(e.toErrorRes())
    }
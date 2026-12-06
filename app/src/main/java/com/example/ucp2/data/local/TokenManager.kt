package com.example.ucp2.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Wajib dideklarasikan di level file (top-level) dan hanya SEKALI per nama file DataStore.
// Membuat dua instance untuk file yang sama akan membuat aplikasi crash.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ternakku_prefs")

class TokenManager(private val context: Context) {

    private companion object {
        val TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    /** Token saat ini, atau null kalau belum login. Flow ini memancarkan ulang setiap token berubah. */
    val token: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    suspend fun clearToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
        }
    }
}
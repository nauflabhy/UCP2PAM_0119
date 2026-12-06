package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.Katalog
import com.example.ucp2.data.repository.KatalogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KatalogViewModel(
    private val repository: KatalogRepository
) : ViewModel() {

    // ---------- DAFTAR + SEARCH ----------
    private val _allKatalog = MutableStateFlow<UiState<List<Katalog>>>(UiState.Loading)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** Daftar yang sudah difilter berdasarkan nama atau jenis (huruf "S" di CRUDS). */
    val katalogList: StateFlow<UiState<List<Katalog>>> =
        combine(_allKatalog, _searchQuery) { state, query ->
            if (state is UiState.Success && query.isNotBlank()) {
                val q = query.trim()
                UiState.Success(
                    state.data.filter {
                        it.nama.contains(q, ignoreCase = true) ||
                                it.jenis.contains(q, ignoreCase = true)
                    }
                )
            } else {
                state
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    fun onSearchChange(query: String) {
        _searchQuery.value = query
    }

    fun loadKatalog() {
        viewModelScope.launch {
            // Kalau data sudah tampil, refresh diam-diam tanpa kedip loading
            if (_allKatalog.value !is UiState.Success) {
                _allKatalog.value = UiState.Loading
            }
            val result = safeCall { repository.getAll() }
            // Gagal saat refresh: pertahankan data lama kecuali sesi habis
            if (result is UiState.Error &&
                _allKatalog.value is UiState.Success &&
                result.messageRes != com.example.ucp2.R.string.error_session_expired
            ) return@launch
            _allKatalog.value = result
        }
    }

    // ---------- DETAIL ----------
    private val _detailState = MutableStateFlow<UiState<Katalog>>(UiState.Loading)
    val detailState: StateFlow<UiState<Katalog>> = _detailState.asStateFlow()

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            _detailState.value = safeCall { repository.getById(id) }
        }
    }

    // ---------- SIMPAN (CREATE / UPDATE) DAN HAPUS ----------
    // null = idle. Dipakai bersama oleh save() dan delete().
    private val _actionState = MutableStateFlow<UiState<Unit>?>(null)
    val actionState: StateFlow<UiState<Unit>?> = _actionState.asStateFlow()

    /** id == null -> tambah data, id != null -> ubah data. */
    fun save(katalog: Katalog) {
        if (_actionState.value is UiState.Loading) return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = safeCall {
                val id = katalog.id
                if (id == null) repository.create(katalog)
                else repository.update(id, katalog)
                Unit
            }
        }
    }

    fun delete(id: Int) {
        if (_actionState.value is UiState.Loading) return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            _actionState.value = safeCall {
                repository.delete(id)
                Unit
            }
        }
    }

    fun resetAction() {
        _actionState.value = null
    }
}
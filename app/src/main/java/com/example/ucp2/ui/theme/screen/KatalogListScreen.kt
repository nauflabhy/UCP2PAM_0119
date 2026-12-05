package com.example.ucp2.ui.theme.screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogListScreen(
    viewModel: KatalogViewModel,
    onItemClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.katalogList.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()

    // Muat ulang setiap layar ini tampil (misalnya setelah tambah/edit/hapus)
    LaunchedEffect(Unit) { viewModel.loadKatalog() }

    // Token ditolak backend (401/403) -> kembali ke login
    LaunchedEffect(state) {
        val s = state
        if (s is UiState.Error && s.messageRes == R.string.error_session_expired) onLogout()
    }
package com.example.ucp2.ui.theme.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.R
import com.example.ucp2.data.model.Katalog
import com.example.ucp2.ui.component.ErrorView
import com.example.ucp2.ui.component.LoadingView
import com.example.ucp2.ui.component.formatRupiah
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogDetailScreen(
    id: Int,
    viewModel: KatalogViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit
) {
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val actionError = (actionState as? UiState.Error)?.let { stringResource(it.messageRes) }
    val isDeleting = actionState is UiState.Loading

    LaunchedEffect(id) { viewModel.loadDetail(id) }

    LaunchedEffect(actionState) {
        if (actionState is UiState.Success) {
            viewModel.resetAction()
            onDeleted()
        }
    }

    LaunchedEffect(actionError) {
        actionError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.resetAction()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.hewan_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(id) }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = stringResource(R.string.action_edit)
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }, enabled = !isDeleting) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.action_delete)
                        )
                    }
                }
            )
        }

    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val s = detailState) {
                is UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(
                    message = stringResource(s.messageRes),
                    onRetry = { viewModel.loadDetail(id) }
                )
                is UiState.Success -> {
                    DetailContent(katalog = s.data)

                    if (showDeleteDialog) {
                        AlertDialog(
                            onDismissRequest = { showDeleteDialog = false },
                            title = { Text(stringResource(R.string.delete_title)) },
                            text = {
                                Text(stringResource(R.string.delete_message, s.data.nama))
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    showDeleteDialog = false
                                    viewModel.delete(id)
                                }) { Text(stringResource(R.string.action_delete)) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteDialog = false }) {
                                    Text(stringResource(R.string.action_cancel))
                                }
                            }
                        )
                    }
                }
            }

            if (isDeleting) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DetailContent(katalog: Katalog) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_padding))
    ) {
        Text(
            text = katalog.nama,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.space_md)))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(dimensionResource(R.dimen.card_elevation))
        ) {
            Column(Modifier.padding(dimensionResource(R.dimen.space_md))) {
                DetailRow(stringResource(R.string.label_jenis), katalog.jenis)
                DetailRow(stringResource(R.string.label_harga), formatRupiah(katalog.harga))
                DetailRow(
                    stringResource(R.string.label_tanggal_lahir),
                    katalog.tanggalLahir ?: "-"
                )
                DetailRow(
                    stringResource(R.string.label_status),
                    stringResource(
                        if (katalog.status == "terjual") R.string.status_terjual
                        else R.string.status_tersedia
                    )
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(Modifier.padding(vertical = dimensionResource(R.dimen.space_sm))) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

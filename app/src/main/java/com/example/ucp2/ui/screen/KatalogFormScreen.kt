package com.example.ucp2.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.R
import com.example.ucp2.data.model.Katalog
import com.example.ucp2.ui.component.ErrorView
import com.example.ucp2.ui.component.LoadingView
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogFormScreen(
    id: Int?,
    viewModel: KatalogViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val actionState by viewModel.actionState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEdit = id != null

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var prefilled by rememberSaveable { mutableStateOf(false) }

    var namaError by remember { mutableStateOf<String?>(null) }
    var jenisError by remember { mutableStateOf<String?>(null) }
    var hargaError by remember { mutableStateOf<String?>(null) }
    var tanggalError by remember { mutableStateOf<String?>(null) }

    val isSaving = actionState is UiState.Loading
    val actionError = (actionState as? UiState.Error)?.let { stringResource(it.messageRes) }

    // Mode edit: ambil data lalu isi form satu kali
    LaunchedEffect(id) { if (id != null) viewModel.loadDetail(id) }
    LaunchedEffect(detailState) {
        val s = detailState
        if (isEdit && !prefilled && s is UiState.Success && s.data.id == id) {
            nama = s.data.nama
            jenis = s.data.jenis
            harga = s.data.harga.toString()
            tanggalLahir = s.data.tanggalLahir.orEmpty()
            status = s.data.status
            prefilled = true
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is UiState.Success) {
            viewModel.resetAction()
            onSaved()
        }
    }

    LaunchedEffect(actionError) {
        actionError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.resetAction()
        }
    }

    fun required(labelRes: Int) =
        context.getString(R.string.error_required, context.getString(labelRes))

    fun validate(): Boolean {
        namaError = if (nama.isBlank()) required(R.string.label_nama) else null
        jenisError = if (jenis.isBlank()) required(R.string.label_jenis) else null
        hargaError = if ((harga.toIntOrNull() ?: 0) <= 0)
            context.getString(R.string.error_harga_invalid) else null
        tanggalError = if (tanggalLahir.isNotBlank() && !isValidDate(tanggalLahir.trim()))
            context.getString(R.string.error_date_invalid) else null
        return listOf(namaError, jenisError, hargaError, tanggalError).all { it == null }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.hewan_edit_title else R.string.hewan_add_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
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
            if (isEdit && !prefilled) {
                when (val s = detailState) {
                    is UiState.Error -> ErrorView(
                        message = stringResource(s.messageRes),
                        onRetry = { id?.let(viewModel::loadDetail) }
                    )
                    else -> LoadingView()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.screen_padding)),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.space_sm)
                    )
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it; namaError = null },
                        label = { Text(stringResource(R.string.label_nama)) },
                        singleLine = true,
                        isError = namaError != null,
                        supportingText = { namaError?.let { Text(it) } },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { jenis = it; jenisError = null },
                        label = { Text(stringResource(R.string.label_jenis)) },
                        singleLine = true,
                        isError = jenisError != null,
                        supportingText = { jenisError?.let { Text(it) } },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it.filter(Char::isDigit); hargaError = null },
                        label = { Text(stringResource(R.string.label_harga)) },
                        singleLine = true,
                        isError = hargaError != null,
                        supportingText = { hargaError?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it; tanggalError = null },
                        label = { Text(stringResource(R.string.label_tanggal_lahir)) },
                        singleLine = true,
                        isError = tanggalError != null,
                        supportingText = { tanggalError?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = stringResource(R.string.label_status),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = status == "tersedia",
                            onClick = { status = "tersedia" },
                            label = { Text(stringResource(R.string.status_tersedia)) },
                            enabled = !isSaving
                        )
                        FilterChip(
                            selected = status == "terjual",
                            onClick = { status = "terjual" },
                            label = { Text(stringResource(R.string.status_terjual)) },
                            enabled = !isSaving
                        )
                    }

                    Spacer(Modifier.height(dimensionResource(R.dimen.space_md)))
                    Button(
                        onClick = {
                            if (validate()) {
                                viewModel.save(
                                    Katalog(
                                        id = id,
                                        nama = nama.trim(),
                                        jenis = jenis.trim(),
                                        tanggalLahir = tanggalLahir.trim().ifBlank { null },
                                        harga = harga.toInt(),
                                        status = status
                                    )
                                )
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            }
        }
    }
}

private fun isValidDate(value: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) return false
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .apply { isLenient = false }
            .parse(value) != null
    } catch (e: ParseException) {
        false
    }
}
package com.example.ucp2.ui.theme.screen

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
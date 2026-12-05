package com.example.ucp2.ui.theme.screen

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


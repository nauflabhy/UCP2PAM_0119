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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.hewan_list_title)) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.action_logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_hewan))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = dimensionResource(R.dimen.screen_padding))
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_md)))

            when (val s = state) {
                is UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(
                    message = stringResource(s.messageRes),
                    onRetry = viewModel::loadKatalog
                )
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(
                                    if (query.isBlank()) R.string.hewan_empty
                                    else R.string.hewan_search_empty
                                ),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.space_sm)
                            ),
                            contentPadding = PaddingValues(
                                bottom = dimensionResource(R.dimen.space_xl) * 3
                            )
                        ) {
                            items(s.data, key = { it.id ?: it.hashCode() }) { katalog ->
                                KatalogItem(
                                    katalog = katalog,
                                    onClick = { katalog.id?.let(onItemClick) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
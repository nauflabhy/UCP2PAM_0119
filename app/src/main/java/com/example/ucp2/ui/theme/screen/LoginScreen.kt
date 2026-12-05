package com.example.ucp2.ui.theme.screen

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val isLoading = loginState is UiState.Loading
    val errorMessage = (loginState as? UiState.Error)?.let { stringResource(it.messageRes) }

    LaunchedEffect(loginState) {
        if (loginState is UiState.Success) {
            viewModel.resetLoginState()
            onLoginSuccess()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.resetLoginState()
        }
    }

    fun validate(): Boolean {
        emailError = when {
            email.isBlank() -> context.getString(
                R.string.error_required, context.getString(R.string.label_email)
            )
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                context.getString(R.string.error_email_invalid)
            else -> null
        }
        passwordError = if (password.isBlank()) {
            context.getString(
                R.string.error_required, context.getString(R.string.label_password)
            )
        } else null
        return emailError == null && passwordError == null
    }
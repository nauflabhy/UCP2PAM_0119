package com.example.ucp2.ui.screen

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.R
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.UiState

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val context = LocalContext.current
    val registerState by viewModel.registerState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val isLoading = registerState is UiState.Loading
    val errorMessage = (registerState as? UiState.Error)?.let { stringResource(it.messageRes) }

    LaunchedEffect(registerState) {
        if (registerState is UiState.Success) {
            viewModel.resetRegisterState()
            Toast.makeText(context, context.getString(R.string.register_success), Toast.LENGTH_LONG).show()
            onRegisterSuccess()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.resetRegisterState()
        }
    }

    // Bersihkan state kalau layar ditinggalkan lewat tombol Back
    DisposableEffect(Unit) {
        onDispose { viewModel.resetRegisterState() }
    }

    fun required(labelRes: Int) =
        context.getString(R.string.error_required, context.getString(labelRes))

    fun validate(): Boolean {
        usernameError = when {
            username.isBlank() -> required(R.string.label_username)
            username.trim().length < 3 -> context.getString(R.string.error_username_min)
            username.any { it.isWhitespace() } -> context.getString(R.string.error_username_space)
            else -> null
        }
        emailError = when {
            email.isBlank() -> required(R.string.label_email)
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                context.getString(R.string.error_email_invalid)
            else -> null
        }
        passwordError = when {
            password.isBlank() -> required(R.string.label_password)
            password.length < 8 -> context.getString(R.string.error_password_min)
            else -> null
        }
        return listOf(usernameError, emailError, passwordError).all { it == null }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.register_title),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_sm)))
            Text(
                text = stringResource(R.string.register_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_xl)))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it; usernameError = null },
                label = { Text(stringResource(R.string.label_username)) },
                singleLine = true,
                isError = usernameError != null,
                supportingText = { usernameError?.let { Text(it) } },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_sm)))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; emailError = null },
                label = { Text(stringResource(R.string.label_email)) },
                singleLine = true,
                isError = emailError != null,
                supportingText = { emailError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_sm)))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; passwordError = null },
                label = { Text(stringResource(R.string.label_password)) },
                singleLine = true,
                isError = passwordError != null,
                supportingText = { passwordError?.let { Text(it) } },
                visualTransformation = if (passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff
                            else Icons.Default.Visibility,
                            contentDescription = stringResource(
                                if (passwordVisible) R.string.hide_password
                                else R.string.show_password
                            )
                        )
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.space_lg)))

            Button(
                onClick = {
                    if (validate()) {
                        // Email disamakan ke huruf kecil agar cocok dengan hasil
                        // normalizeEmail() di backend dan tidak bermasalah saat login.
                        viewModel.register(
                            username = username.trim(),
                            email = email.trim().lowercase(),
                            password = password
                        )
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.register_button))
                }
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.space_sm)))
            TextButton(onClick = onBackToLogin, enabled = !isLoading) {
                Text(stringResource(R.string.go_to_login))
            }
        }
    }
}
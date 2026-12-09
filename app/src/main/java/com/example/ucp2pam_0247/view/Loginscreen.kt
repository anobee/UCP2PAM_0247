package com.example.ucp2pam_0247.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.ucp2pam_0247.R
import com.example.ucp2pam_0247.viewmodel.AkunViewModel
import com.example.ucp2pam_0247.viewmodel.LoginUiState
import com.example.ucp2pam_0247.viewmodel.RegisterUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    akunViewModel: AkunViewModel,
    onLoginSuccess: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val loginState by akunViewModel.loginState.collectAsState()
    val registerState by akunViewModel.registerState.collectAsState()

    val mediumPadding = dimensionResource(R.dimen.medium_padding)
    val largePadding = dimensionResource(R.dimen.large_padding)

    LaunchedEffect(loginState) {
        if (loginState is LoginUiState.Success) {
            onLoginSuccess()
        }
    }

    LaunchedEffect(registerState) {
        if (registerState is RegisterUiState.Success) {
            isRegisterMode = false
            akunViewModel.resetRegisterState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.login_title)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(largePadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isRegisterMode) "Daftar Akun Baru" else stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(mediumPadding))

            if (isRegisterMode) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.login_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(mediumPadding))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.login_email)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(mediumPadding))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.login_password)) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(largePadding))

            val isLoading = loginState is LoginUiState.Loading || registerState is RegisterUiState.Loading

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (isRegisterMode) {
                            akunViewModel.register(username, email, password)
                        } else {
                            akunViewModel.login(email, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isRegisterMode) "Daftar" else stringResource(R.string.login_button))
                }

                Spacer(modifier = Modifier.height(mediumPadding))

                TextButton(
                    onClick = {
                        isRegisterMode = !isRegisterMode
                        akunViewModel.resetLoginState()
                        akunViewModel.resetRegisterState()
                    }
                ) {
                    Text(if (isRegisterMode) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar")
                }
            }

            val errorMessage = when (val state = if (isRegisterMode) registerState else loginState) {
                is LoginUiState.Error -> state.message
                is RegisterUiState.Error -> state.message
                else -> null
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(mediumPadding))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

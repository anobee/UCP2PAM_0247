package com.example.ucp2pam_0247.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0247.local.TokenManager
import com.example.ucp2pam_0247.modeldata.LoginRequest
import com.example.ucp2pam_0247.modeldata.RegisterRequest
import com.example.ucp2pam_0247.repositori.AkunRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    data class Success(val message: String, val token: String?) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

sealed interface RegisterUiState {
    object Idle : RegisterUiState
    object Loading : RegisterUiState
    data class Success(val message: String) : RegisterUiState
    data class Error(val message: String) : RegisterUiState
}

class AkunViewModel(
    private val akunRepository: AkunRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginUiState.Error("Email dan password tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginUiState.Loading
            val result = akunRepository.login(LoginRequest(email = email, password = password, username = email))
            result.onSuccess { response ->
                val token = response.token
                if (!token.isNullOrEmpty()) {
                    tokenManager.saveToken(token)
                }
                _loginState.value = LoginUiState.Success(
                    message = response.message ?: "Login berhasil",
                    token = token
                )
            }.onFailure { error ->
                _loginState.value = LoginUiState.Error(error.message ?: "Login gagal")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _registerState.value = RegisterUiState.Error("Semua kolom harus diisi")
            return
        }

        viewModelScope.launch {
            _registerState.value = RegisterUiState.Loading
            val result = akunRepository.register(RegisterRequest(username = username, email = email, password = password))
            result.onSuccess { response ->
                _registerState.value = RegisterUiState.Success(response.message ?: "Registrasi berhasil")
            }.onFailure { error ->
                _registerState.value = RegisterUiState.Error(error.message ?: "Registrasi gagal")
            }
        }
    }

    fun logout(onLogoutDone: () -> Unit) {
        viewModelScope.launch {
            tokenManager.deleteToken()
            _loginState.value = LoginUiState.Idle
            onLogoutDone()
        }
    }

    fun resetLoginState() {
        _loginState.value = LoginUiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = RegisterUiState.Idle
    }

    companion object {
        fun Factory(
            akunRepository: AkunRepository,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AkunViewModel::class.java)) {
                    return AkunViewModel(akunRepository, tokenManager) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}

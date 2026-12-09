package com.example.ucp2pam_0247.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0247.local.TokenManager
import com.example.ucp2pam_0247.modeldata.Hewan
import com.example.ucp2pam_0247.modeldata.HewanRequest
import com.example.ucp2pam_0247.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

sealed interface KatalogUiState {
    object Loading : KatalogUiState
    data class Success(val hewanList: List<Hewan>) : KatalogUiState
    data class Error(val message: String) : KatalogUiState
}

sealed interface FormUiState {
    object Idle : FormUiState
    object Loading : FormUiState
    object Success : FormUiState
    data class Error(val message: String) : FormUiState
}

class TernakViewModel(
    private val ternakRepository: TernakRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _katalogUiState = MutableStateFlow<KatalogUiState>(KatalogUiState.Loading)
    val katalogUiState: StateFlow<KatalogUiState> = _katalogUiState.asStateFlow()

    private val _formUiState = MutableStateFlow<FormUiState>(FormUiState.Idle)
    val formUiState: StateFlow<FormUiState> = _formUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var originalList: List<Hewan> = emptyList()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        filterList(query)
    }

    private fun filterList(query: String) {
        if (query.isBlank()) {
            _katalogUiState.value = KatalogUiState.Success(originalList)
        } else {
            val filtered = originalList.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.jenis.contains(query, ignoreCase = true)
            }
            _katalogUiState.value = KatalogUiState.Success(filtered)
        }
    }

    fun getHewanList() {
        viewModelScope.launch {
            _katalogUiState.value = KatalogUiState.Loading
            val token = tokenManager.token.firstOrNull() ?: ""
            val result = ternakRepository.getAllHewan(token)

            result.onSuccess { list ->
                originalList = list
                filterList(_searchQuery.value)
            }.onFailure { error ->
                _katalogUiState.value = KatalogUiState.Error(error.message ?: "Gagal memuat data ternak")
            }
        }
    }

    fun insertHewan(nama: String, jenis: String, tanggalLahir: String?, hargaStr: String, status: String) {
        val harga = hargaStr.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null) {
            _formUiState.value = FormUiState.Error("Nama, jenis, dan harga valid wajib diisi")
            return
        }

        viewModelScope.launch {
            _formUiState.value = FormUiState.Loading
            val token = tokenManager.token.firstOrNull() ?: ""
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggal_lahir = if (tanggalLahir.isNullOrBlank()) null else tanggalLahir,
                harga = harga,
                status = status
            )
            val result = ternakRepository.insertHewan(token, request)
            result.onSuccess {
                _formUiState.value = FormUiState.Success
                getHewanList()
            }.onFailure { error ->
                _formUiState.value = FormUiState.Error(error.message ?: "Gagal menambahkan data ternak")
            }
        }
    }

    fun updateHewan(id: Int, nama: String, jenis: String, tanggalLahir: String?, hargaStr: String, status: String) {
        val harga = hargaStr.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null) {
            _formUiState.value = FormUiState.Error("Nama, jenis, dan harga valid wajib diisi")
            return
        }

        viewModelScope.launch {
            _formUiState.value = FormUiState.Loading
            val token = tokenManager.token.firstOrNull() ?: ""
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggal_lahir = if (tanggalLahir.isNullOrBlank()) null else tanggalLahir,
                harga = harga,
                status = status
            )
            val result = ternakRepository.updateHewan(token, id, request)
            result.onSuccess {
                _formUiState.value = FormUiState.Success
                getHewanList()
            }.onFailure { error ->
                _formUiState.value = FormUiState.Error(error.message ?: "Gagal memperbarui data ternak")
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            val token = tokenManager.token.firstOrNull() ?: ""
            val result = ternakRepository.deleteHewan(token, id)
            result.onSuccess {
                getHewanList()
            }.onFailure { error ->
                _katalogUiState.value = KatalogUiState.Error(error.message ?: "Gagal menghapus ternak")
            }
        }
    }

    fun resetFormState() {
        _formUiState.value = FormUiState.Idle
    }

    fun getHewanByIdFromMemory(id: Int): Hewan? {
        return originalList.find { it.id == id }
    }

    companion object {
        fun Factory(
            ternakRepository: TernakRepository,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TernakViewModel::class.java)) {
                    return TernakViewModel(ternakRepository, tokenManager) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}

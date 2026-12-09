package com.example.ucp2pam_0247.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.ucp2pam_0247.R
import com.example.ucp2pam_0247.viewmodel.FormUiState
import com.example.ucp2pam_0247.viewmodel.TernakViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    ternakViewModel: TernakViewModel,
    hewanId: Int? = null,
    onSimpan: () -> Unit,
    onKembali: () -> Unit
) {
    val isEditMode = hewanId != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    val formState by ternakViewModel.formUiState.collectAsState()

    val mediumPadding = dimensionResource(R.dimen.medium_padding)

    LaunchedEffect(hewanId) {
        if (isEditMode && hewanId != null) {
            val existing = ternakViewModel.getHewanByIdFromMemory(hewanId)
            if (existing != null) {
                nama = existing.nama
                jenis = existing.jenis
                tanggalLahir = existing.tanggal_lahir.orEmpty()
                harga = existing.harga.toString()
                status = existing.status
            }
        }
    }

    LaunchedEffect(formState) {
        if (formState is FormUiState.Success) {
            ternakViewModel.resetFormState()
            onSimpan()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditMode) R.string.form_edit_title else R.string.form_add_title
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(mediumPadding),
            verticalArrangement = Arrangement.spacedBy(mediumPadding)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(stringResource(R.string.form_nama)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text(stringResource(R.string.form_jenis)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text(stringResource(R.string.form_tanggal_lahir)) },
                placeholder = { Text("YYYY-MM-DD") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text(stringResource(R.string.form_harga)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.form_status),
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(mediumPadding)
            ) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text(stringResource(R.string.status_tersedia)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text(stringResource(R.string.status_terjual)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (formState is FormUiState.Loading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Button(
                    onClick = {
                        if (isEditMode && hewanId != null) {
                            ternakViewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, harga, status)
                        } else {
                            ternakViewModel.insertHewan(nama, jenis, tanggalLahir, harga, status)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(
                            if (isEditMode) R.string.form_update else R.string.form_save
                        )
                    )
                }

                TextButton(
                    onClick = onKembali,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.form_cancel))
                }
            }

            if (formState is FormUiState.Error) {
                Text(
                    text = (formState as FormUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

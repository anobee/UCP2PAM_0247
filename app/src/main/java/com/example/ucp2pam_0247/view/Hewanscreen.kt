package com.example.ucp2pam_0247.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0247.R
import com.example.ucp2pam_0247.modeldata.Hewan
import com.example.ucp2pam_0247.viewmodel.AkunViewModel
import com.example.ucp2pam_0247.viewmodel.KatalogUiState
import com.example.ucp2pam_0247.viewmodel.TernakViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanScreen(
    ternakViewModel: TernakViewModel,
    akunViewModel: AkunViewModel,
    onTambahHewan: () -> Unit,
    onEditHewan: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val katalogState by ternakViewModel.katalogUiState.collectAsState()
    val searchQuery by ternakViewModel.searchQuery.collectAsState()

    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    val smallPadding = dimensionResource(R.dimen.small_padding)
    val mediumPadding = dimensionResource(R.dimen.medium_padding)

    LaunchedEffect(Unit) {
        ternakViewModel.getHewanList()
    }

    if (hewanToDelete != null) {
        AlertDialog(
            onDismissRequest = { hewanToDelete = null },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        hewanToDelete?.let { ternakViewModel.deleteHewan(it.id) }
                        hewanToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.delete_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { hewanToDelete = null }) {
                    Text(stringResource(R.string.delete_cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.hewan_title)) },
                actions = {
                    IconButton(onClick = { akunViewModel.logout(onLogout) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.button_logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambahHewan) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.hewan_add)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(mediumPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { ternakViewModel.onSearchQueryChange(it) },
                label = { Text(stringResource(R.string.hewan_search)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(mediumPadding))

            when (val state = katalogState) {
                is KatalogUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is KatalogUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(mediumPadding))
                        Button(onClick = { ternakViewModel.getHewanList() }) {
                            Text(stringResource(R.string.button_retry))
                        }
                    }
                }
                is KatalogUiState.Success -> {
                    if (state.hewanList.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(R.string.hewan_empty))
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(smallPadding)
                        ) {
                            items(state.hewanList, key = { it.id }) { hewan ->
                                HewanCard(
                                    hewan = hewan,
                                    onEdit = { onEditHewan(hewan.id) },
                                    onDelete = { hewanToDelete = hewan }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HewanCard(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusChip(status = hewan.status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "${stringResource(R.string.detail_jenis)}: ${hewan.jenis}")
            hewan.tanggal_lahir?.let {
                Text(text = "${stringResource(R.string.detail_tanggal_lahir)}: $it")
            }

            val formatRupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(hewan.harga)
            Text(
                text = "${stringResource(R.string.detail_harga)}: $formatRupiah",
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.detail_edit))
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.detail_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val isTersedia = status.equals("tersedia", ignoreCase = true)
    val bgColor = if (isTersedia) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val textColor = if (isTersedia) Color(0xFF2E7D32) else Color(0xFFC62828)

    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = status.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.theme.*
import com.example.ternakku.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeHewanScreen(
    hewanViewModel: HewanViewModel,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val state by hewanViewModel.uiState.collectAsState()
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }
    var selectedStatus by remember { mutableStateOf("semua") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        hewanViewModel.loadHewan()
    }

    LaunchedEffect(state.actionSuccessMessage) {
        state.actionSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            hewanViewModel.clearMessage()
        }
    }

    val displayedList = remember(state.filteredHewan, selectedStatus) {
        when (selectedStatus) {
            "tersedia" -> state.filteredHewan.filter { it.status == "tersedia" }
            "terjual" -> state.filteredHewan.filter { it.status == "terjual" }
            else -> state.filteredHewan
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                        Text(stringResource(R.string.title_katalog))
                    }
                },
                actions = {
                    IconButton(onClick = { hewanViewModel.loadHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.cd_refresh))
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(R.string.cd_logout))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = dimensionResource(R.dimen.padding_default))
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { hewanViewModel.onSearchQueryChange(it) },
                label = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                FilterChip(
                    selected = selectedStatus == "semua",
                    onClick = { selectedStatus = "semua" },
                    label = { Text(stringResource(R.string.filter_all, state.allHewan.size)) }
                )
                FilterChip(
                    selected = selectedStatus == "tersedia",
                    onClick = { selectedStatus = "tersedia" },
                    label = {
                        Text(stringResource(R.string.filter_tersedia, state.allHewan.count { it.status == "tersedia" }))
                    }
                )
                FilterChip(
                    selected = selectedStatus == "terjual",
                    onClick = { selectedStatus = "terjual" },
                    label = {
                        Text(stringResource(R.string.filter_terjual, state.allHewan.count { it.status == "terjual" }))
                    }
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (displayedList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.empty_hewan))
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_large))
                ) {
                    items(displayedList, key = { it.id }) { hewan ->
                        val hargaFormatted = hewan.harga.toString().reversed().chunked(3).joinToString(".").reversed()
                        val isTersedia = hewan.status == "tersedia"

                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner)),
                            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_card)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_default)),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_tiny))
                                ) {
                                    Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                                    Text("${hewan.jenis} • Rp $hargaFormatted", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "Lahir: ${hewan.tanggalLahir ?: "-"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = if (isTersedia) StatusAvailableBg else StatusSoldBg,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = hewan.status.replaceFirstChar { it.uppercase() },
                                            color = if (isTersedia) StatusAvailableText else StatusSoldText,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(
                                                horizontal = dimensionResource(R.dimen.pill_horizontal),
                                                vertical = dimensionResource(R.dimen.padding_tiny)
                                            )
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onEditClick(hewan.id) }) {
                                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit))
                                    }
                                    IconButton(onClick = { hewanToDelete = hewan }) {
                                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    hewanToDelete?.let { hewan ->
        AlertDialog(
            onDismissRequest = { hewanToDelete = null },
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = { Text(stringResource(R.string.dialog_delete_confirm, hewan.nama)) },
            confirmButton = {
                TextButton(onClick = {
                    hewanViewModel.deleteHewan(hewan.id)
                    hewanToDelete = null
                }) { Text(stringResource(R.string.btn_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { hewanToDelete = null }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }
}
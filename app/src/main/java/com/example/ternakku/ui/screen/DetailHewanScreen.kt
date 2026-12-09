package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ternakku.R
import com.example.ternakku.ui.theme.*
import com.example.ternakku.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onEditClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val state by hewanViewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.loadDetail(hewanId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_detail_hewan)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(dimensionResource(R.dimen.padding_default))
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.errorMessage != null && state.selectedHewan == null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                state.selectedHewan?.let { hewan ->
                    val hargaFormatted = hewan.harga.toString().reversed().chunked(3).joinToString(".").reversed()
                    val isTersedia = hewan.status == "tersedia"

                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_default))
                    ) {
                        Card(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner)),
                            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.elevation_card)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(dimensionResource(R.dimen.padding_default)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                            ) {
                                Text(hewan.nama, style = MaterialTheme.typography.headlineSmall)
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
                                HorizontalDivider()
                                Text("Jenis: ${hewan.jenis}", style = MaterialTheme.typography.bodyLarge)
                                Text("Harga: Rp $hargaFormatted", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "Tanggal Lahir: ${hewan.tanggalLahir ?: "-"}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                        ) {
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
                                Text(stringResource(R.string.btn_delete))
                            }
                            Button(
                                onClick = { onEditClick(hewan.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
                                Text(stringResource(R.string.cd_edit))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = {
                Text(stringResource(R.string.dialog_delete_confirm, state.selectedHewan?.nama ?: ""))
            },
            confirmButton = {
                TextButton(onClick = {
                    hewanViewModel.deleteHewan(hewanId, onSuccess = onBack)
                    showDeleteDialog = false
                }) { Text(stringResource(R.string.btn_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }
}
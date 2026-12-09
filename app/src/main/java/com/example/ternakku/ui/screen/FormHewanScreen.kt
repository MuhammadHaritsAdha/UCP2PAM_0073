package com.example.ternakku.ui.screen

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ternakku.R
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit
) {
    val state by hewanViewModel.uiState.collectAsState()
    val existing = remember(hewanId, state.allHewan) {
        state.allHewan.find { it.id == hewanId }
    }

    val jenisOptions = remember {
        listOf(
            "Angsa", "Ayam", "Babi", "Bebek (Itik)", "Belut",
            "Burung Merpati", "Burung Puyuh", "Burung Walet", "Cacing Tanah",
            "Domba", "Entog", "Ikan Bandeng", "Ikan Gurame", "Ikan Kakap",
            "Ikan Kerapu", "Ikan Lele", "Ikan Mas", "Ikan Mujair", "Ikan Nila",
            "Ikan Patin", "Jangkrik", "Kambing", "Kelinci", "Kepiting",
            "Kerbau", "Kuda", "Lebah Madu", "Lobster", "Maggot",
            "Sapi", "Udang", "Ulat Hongkong", "Lainnya"
        )
    }

    var nama by remember(existing) { mutableStateOf(existing?.nama ?: "") }
    var selectedJenisOption by remember(existing) {
        mutableStateOf(
            when {
                existing == null -> ""
                existing.jenis in jenisOptions && existing.jenis != "Lainnya" -> existing.jenis
                else -> "Lainnya"
            }
        )
    }
    var customJenis by remember(existing) {
        mutableStateOf(
            if (existing != null && (existing.jenis !in jenisOptions || existing.jenis == "Lainnya")) {
                existing.jenis
            } else ""
        )
    }
    var tanggalLahir by remember(existing) { mutableStateOf(existing?.tanggalLahir ?: "") }
    var harga by remember(existing) { mutableStateOf(existing?.harga?.toString() ?: "") }
    var status by remember(existing) { mutableStateOf(existing?.status ?: "tersedia") }

    var showJenisDropdown by remember { mutableStateOf(false) }
    val jenisInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(jenisInteractionSource) {
        jenisInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                showJenisDropdown = true
            }
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val dateInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(dateInteractionSource) {
        dateInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                showDatePicker = true
            }
        }
    }

    val finalJenis = if (selectedJenisOption == "Lainnya") customJenis.trim() else selectedJenisOption

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (hewanId == null) R.string.title_add_hewan else R.string.title_edit_hewan
                        )
                    )
                },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_default)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(stringResource(R.string.label_nama_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedJenisOption,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_jenis_hewan)) },
                    trailingIcon = {
                        IconButton(onClick = { showJenisDropdown = !showJenisDropdown }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    },
                    interactionSource = jenisInteractionSource,
                    modifier = Modifier.fillMaxWidth()
                )

                DropdownMenu(
                    expanded = showJenisDropdown,
                    onDismissRequest = { showJenisDropdown = false },
                    modifier = Modifier
                        .heightIn(max = dimensionResource(R.dimen.dropdown_max_height))
                        .fillMaxWidth(0.85f)
                ) {
                    jenisOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedJenisOption = option
                                if (option != "Lainnya") customJenis = ""
                                showJenisDropdown = false
                            }
                        )
                    }
                }
            }

            if (selectedJenisOption == "Lainnya") {
                OutlinedTextField(
                    value = customJenis,
                    onValueChange = { customJenis = it },
                    label = { Text(stringResource(R.string.label_jenis_lainnya)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.label_tanggal_lahir)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                    }
                },
                interactionSource = dateInteractionSource,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it.filter { ch -> ch.isDigit() } },
                label = { Text(stringResource(R.string.label_harga)) },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = remember { ThousandSeparatorTransformation() },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.label_status),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                listOf("tersedia", "terjual").forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { status = option },
                        label = { Text(option) }
                    )
                }
            }

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val req = HewanRequest(
                        nama = nama.trim(),
                        jenis = finalJenis,
                        tanggalLahir = tanggalLahir.trim().ifBlank { null },
                        harga = harga.toIntOrNull() ?: 0,
                        status = status
                    )
                    if (hewanId == null) {
                        hewanViewModel.createHewan(req, onSuccess = onBack)
                    } else {
                        hewanViewModel.updateHewan(hewanId, req, onSuccess = onBack)
                    }
                },
                enabled = !state.isLoading && nama.isNotBlank() && finalJenis.isNotBlank() && harga.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(if (hewanId == null) R.string.btn_save else R.string.btn_update))
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        tanggalLahir = sdf.format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

class ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val formatted = original.reversed()
            .chunked(3)
            .joinToString(".")
            .reversed()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, original.length)
                if (clamped == 0) return 0
                var digits = 0
                for (i in formatted.indices) {
                    if (formatted[i] != '.') {
                        digits++
                        if (digits == clamped) return i + 1
                    }
                }
                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                var digits = 0
                for (i in 0 until clamped) {
                    if (formatted[i] != '.') digits++
                }
                return digits.coerceIn(0, original.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
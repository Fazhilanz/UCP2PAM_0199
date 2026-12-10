package com.example.ternaku.ui.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ternaku.data.model.Hewan
import com.example.ternaku.data.model.HewanRequest
import com.example.ternaku.ui.navigation.Routes
import com.example.ternaku.ui.theme.TernakuTheme
import androidx.compose.ui.text.input.KeyboardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    navController: NavController,
    hewanId: Int? = null,
    isEditMode: Boolean = false,
    viewModel: HewanViewModel = viewModel()
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle()
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var hargaBy = remember { mutableStateOf(0L) }
    var status by remember { mutableStateOf("tersedia") }
    var error by remember { mutableStateOf<String?>(null) }

    // Jika mode edit, ambil data dari ViewModel
    LaunchedEffect(hewanId) {
        if (isEditMode && hewanId != null) {
            viewModel.loadHewanForEdit(hewanId)?.let { hewan ->
                nama = hewan.nama
                jenis = hewan.jenis
                tanggalLahir = hewan.tanggal_lahir ?: ""
                hargaBy.value = hewan.harga
                status = hewan.status
            }
        }
    }

    val saveLabel = if (isEditMode) "Simpan" else "Tambah"

    fun validateInput(): Boolean {
        if (nama.isBlank()) {
            error = "Nama hewan wajib diisi"
            return false
        }
        if (jenis.isBlank()) {
            error = "Jenis hewan wajib diisi"
            return false
        }
        if (tanggalLahir.isBlank()) {
            error = "Tanggal lahir wajib diisi"
            return false
        }
        if (hargaBy.value <= 0L) {
            error = "Harga harus lebih dari 0"
            return false
        }
        if (status.isBlank()) {
            error = "Status wajib diisi"
            return false
        }
        error = null
        return true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    if (isEditMode) {
                        Text("Edit Hewan")
                    } else {
                        Text("Tambah Hewan")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        TernakuTheme {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(Modifier.height(16.dp))

                // Form fields
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; error = null },
                    label = { Text("Nama Hewan") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it; error = null },
                    label = { Text("Jenis") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = { tanggalLahir = it; error = null },
                    label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = hargaBy.value.toString(),
                    onValueChange = {
                        it.toLongOrNull()?.let { hargaBy.value = it; error = null }
                    },
                    label = { Text("Harga") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = status,
                    onValueChange = { status = it; error = null },
                    label = { Text("Status") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                Spacer(Modifier.height(12.dp))

                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(16.dp))

                // Button bar at bottom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Text("Batal")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (validateInput()) {
                                val request = HewanRequest(
                                    nama = nama,
                                    jenis = jenis,
                                    tanggal_lahir = if (tanggalLahir.isBlank()) null else tanggalLahir,
                                    harga = hargaBy.value,
                                    status = status
                                )
                                if (isEditMode) {
                                    viewModel.updateHewan(hewanId!!, request)
                                } else {
                                    viewModel.createHewan(request)
                                }
                                // Navigasi kembali ke list setelah sukses
                                // Pesan akan ditampilkan di list screen
                                navController.popBackStack()
                            }
                        },
                        enabled = !state.value.loading
                    ) {
                        if (state.value.loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(saveLabel)
                    }
                }
            }
        }
    }
}
package com.example.gascucimotor.ui.karyawan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.data.model.Karyawan
import com.example.gascucimotor.data.model.KaryawanBody
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*
import com.example.gascucimotor.util.isDigits

@Composable
fun KaryawanListScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    vm: KaryawanListViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Karyawan?>(null) }

    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(
        title = "Karyawan",
        onBack = onBack,
        snackbarHostState = snack,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah karyawan") }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            SearchField(state.query, vm::setQuery, "Cari nama karyawan")
            ListContent(state, onRetry = vm::load, emptyText = "Belum ada karyawan") { item ->
                ItemCard(
                    title = item.nama,
                    onClick = { onOpen(item.id) },
                    lines = listOf(item.noHp.orEmpty()),
                    badge = if (item.isAktif) "Aktif" else "Nonaktif",
                    onEdit = { onEdit(item.id) },
                    onDelete = { toDelete = item }
                )
            }
        }
    }

    toDelete?.let { item ->
        ConfirmDialog(
            title = "Hapus karyawan",
            text = "Hapus karyawan \"${item.nama}\"? Jika sudah pernah ditugaskan, nonaktifkan saja.",
            confirmLabel = "Hapus",
            onConfirm = {
                vm.delete(item)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
fun KaryawanFormScreen(
    id: Int,
    onBack: () -> Unit,
    vm: KaryawanFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    val item = state.item

    var nama by remember(item) { mutableStateOf(item?.nama ?: "") }
    var noHp by remember(item) { mutableStateOf(item?.noHp ?: "") }
    var aktif by remember(item) { mutableStateOf(item?.isAktif ?: true) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }

    LaunchedEffect(id) { vm.load(id) }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (id == 0) "Tambah Karyawan" else "Ubah Karyawan",
        onBack = onBack,
        snackbarHostState = snack
    ) { pad ->
        if (state.loading) {
            LoadingBox(Modifier.padding(pad))
        } else {
            Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
                FormTextField(nama, { nama = it }, "Nama karyawan", error = errors["nama"])
                FormTextField(noHp, { noHp = it }, "No HP (opsional)", error = errors["no_hp"], keyboardType = KeyboardType.Phone)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = aktif, onCheckedChange = { aktif = it })
                    Spacer(Modifier.width(8.dp))
                    Text(if (aktif) "Aktif (bisa ditugaskan)" else "Nonaktif")
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val e = mutableMapOf<String, String>()
                        if (nama.isBlank()) e["nama"] = "Nama karyawan wajib diisi"
                        if (noHp.isNotBlank() && !isDigits(noHp.trim())) e["no_hp"] = "No HP hanya boleh berisi angka"
                        errors = e
                        if (e.isEmpty()) vm.save(id, KaryawanBody(nama.trim(), noHp.trim(), aktif))
                    }
                ) { Text(if (state.saving) "Menyimpan..." else "Simpan") }
            }
        }
    }
}

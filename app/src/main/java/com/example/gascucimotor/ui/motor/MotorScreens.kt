package com.example.gascucimotor.ui.motor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.data.model.Motor
import com.example.gascucimotor.data.model.MotorBody
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*

@Composable
fun MotorListScreen(
    isAdmin: Boolean,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    vm: MotorListViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Motor?>(null) }

    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (isAdmin) "Motor" else "Motor Saya",
        onBack = onBack,
        snackbarHostState = snack,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah motor") }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            SearchField(state.query, vm::setQuery, "Cari plat / merk")
            ListContent(state, onRetry = vm::load, emptyText = "Belum ada motor") { item ->
                ItemCard(
                    title = item.plat,
                    lines = listOf(
                        listOfNotNull(item.merk, item.tipe, item.warna).filter { it.isNotBlank() }.joinToString(" • "),
                        if (isAdmin) "Pemilik: ${item.namaCustomer.orEmpty()}" else ""
                    ),
                    onEdit = { onEdit(item.id) },
                    onDelete = { toDelete = item }
                )
            }
        }
    }

    toDelete?.let { item ->
        ConfirmDialog(
            title = "Hapus motor",
            text = "Hapus motor ${item.plat}?",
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
fun MotorFormScreen(
    id: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    vm: MotorFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val customers by vm.customers.collectAsState()
    val snack = remember { SnackbarHostState() }
    val item = state.item

    var plat by remember(item) { mutableStateOf(item?.plat ?: "") }
    var merk by remember(item) { mutableStateOf(item?.merk ?: "") }
    var tipe by remember(item) { mutableStateOf(item?.tipe ?: "") }
    var warna by remember(item) { mutableStateOf(item?.warna ?: "") }
    var ownerId by rememberSaveable { mutableStateOf(0) }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }

    LaunchedEffect(id) {
        vm.load(id)
        if (isAdmin && id == 0) vm.loadCustomers()
    }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (id == 0) "Tambah Motor" else "Ubah Motor",
        onBack = onBack,
        snackbarHostState = snack
    ) { pad ->
        if (state.loading) {
            LoadingBox(Modifier.padding(pad))
        } else {
            Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
                if (isAdmin && id == 0) {
                    DropdownField(
                        label = "Pemilik (customer)",
                        options = customers,
                        selected = customers.find { it.id == ownerId },
                        optionLabel = { it.nama },
                        onSelected = { ownerId = it.id },
                        error = errors["owner"]
                    )
                } else if (isAdmin && item != null) {
                    Text("Pemilik: ${item.namaCustomer.orEmpty()}", modifier = Modifier.padding(bottom = 12.dp))
                }
                FormTextField(plat, { plat = it }, "Plat nomor", error = errors["plat"])
                FormTextField(merk, { merk = it }, "Merk (opsional)")
                FormTextField(tipe, { tipe = it }, "Tipe (opsional)")
                FormTextField(warna, { warna = it }, "Warna (opsional)")
                Spacer(Modifier.height(16.dp))
                Button(
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val e = mutableMapOf<String, String>()
                        if (plat.isBlank()) e["plat"] = "Plat nomor wajib diisi"
                        if (isAdmin && id == 0 && ownerId == 0) e["owner"] = "Pilih pemilik motor"
                        errors = e
                        if (e.isEmpty()) {
                            vm.save(
                                id,
                                MotorBody(
                                    plat = plat.trim(),
                                    merk = merk.trim(),
                                    tipe = tipe.trim(),
                                    warna = warna.trim(),
                                    userId = if (isAdmin && id == 0) ownerId else null
                                )
                            )
                        }
                    }
                ) { Text(if (state.saving) "Menyimpan..." else "Simpan") }
            }
        }
    }
}

package com.example.gascucimotor.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.data.model.Customer
import com.example.gascucimotor.data.model.CustomerBody
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*
import com.example.gascucimotor.util.isDigits
import com.example.gascucimotor.util.isEmail

@Composable
fun CustomerListScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    vm: CustomerListViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Customer?>(null) }

    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(
        title = "Customer",
        onBack = onBack,
        snackbarHostState = snack,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah customer") }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            SearchField(state.query, vm::setQuery, "Cari nama / no HP")
            ListContent(state, onRetry = vm::load, emptyText = "Belum ada customer") { item ->
                ItemCard(
                    title = item.nama,
                    onClick = { onOpen(item.id) },
                    lines = listOf(item.email, item.noHp.orEmpty(), item.alamat.orEmpty()),
                    onEdit = { onEdit(item.id) },
                    onDelete = { toDelete = item }
                )
            }
        }
    }

    toDelete?.let { item ->
        ConfirmDialog(
            title = "Hapus customer",
            text = "Hapus customer \"${item.nama}\"?",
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
fun CustomerFormScreen(
    id: Int,
    onBack: () -> Unit,
    vm: CustomerFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    val item = state.item

    var nama by remember(item) { mutableStateOf(item?.nama ?: "") }
    var email by remember(item) { mutableStateOf(item?.email ?: "") }
    var noHp by remember(item) { mutableStateOf(item?.noHp ?: "") }
    var alamat by remember(item) { mutableStateOf(item?.alamat ?: "") }
    var password by remember(item) { mutableStateOf("") }
    var errors by remember { mutableStateOf(mapOf<String, String>()) }

    LaunchedEffect(id) { vm.load(id) }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (id == 0) "Tambah Customer" else "Ubah Customer",
        onBack = onBack,
        snackbarHostState = snack
    ) { pad ->
        if (state.loading) {
            LoadingBox(Modifier.padding(pad))
        } else {
            Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
                FormTextField(nama, { nama = it }, "Nama", error = errors["nama"])
                FormTextField(email, { email = it }, "Email", error = errors["email"], keyboardType = KeyboardType.Email)
                FormTextField(noHp, { noHp = it }, "No HP (opsional)", error = errors["no_hp"], keyboardType = KeyboardType.Phone)
                FormTextField(alamat, { alamat = it }, "Alamat (opsional)")
                FormTextField(
                    password, { password = it },
                    if (id == 0) "Password (kosong = gascuci123)" else "Password baru (kosongkan jika tidak diubah)",
                    error = errors["password"], isPassword = true
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val e = mutableMapOf<String, String>()
                        if (nama.isBlank()) e["nama"] = "Nama wajib diisi"
                        if (email.isBlank()) e["email"] = "Email wajib diisi"
                        else if (!isEmail(email.trim())) e["email"] = "Format email tidak valid"
                        if (noHp.isNotBlank() && !isDigits(noHp.trim())) e["no_hp"] = "No HP hanya boleh berisi angka"
                        if (password.isNotEmpty() && password.length < 6) e["password"] = "Password minimal 6 karakter"
                        errors = e
                        if (e.isEmpty()) {
                            vm.save(
                                id,
                                CustomerBody(nama.trim(), email.trim(), noHp.trim(), alamat.trim(), password.ifEmpty { null })
                            )
                        }
                    }
                ) { Text(if (state.saving) "Menyimpan..." else "Simpan") }
            }
        }
    }
}

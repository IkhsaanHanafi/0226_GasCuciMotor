package com.example.gascucimotor.ui.customer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.DetailScaffold

@Composable
fun CustomerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    vm: CustomerFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(id) { vm.load(id, force = true) }
    val item = state.item
    DetailScaffold(
        title = "Detail Customer",
        onBack = onBack,
        loading = state.loading,
        message = state.message,
        onMessageShown = vm::clearMessage,
        onEdit = onEdit,
        rows = if (item == null) emptyList() else listOf(
            "Nama" to item.nama,
            "Email" to item.email,
            "No HP" to (item.noHp?.ifBlank { null } ?: "-"),
            "Alamat" to (item.alamat?.ifBlank { null } ?: "-")
        )
    )
}

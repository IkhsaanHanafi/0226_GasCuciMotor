package com.example.gascucimotor.ui.karyawan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.DetailScaffold

@Composable
fun KaryawanDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    vm: KaryawanFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(id) { vm.load(id, force = true) }
    val item = state.item
    DetailScaffold(
        title = "Detail Karyawan",
        onBack = onBack,
        loading = state.loading,
        message = state.message,
        onMessageShown = vm::clearMessage,
        onEdit = onEdit,
        rows = if (item == null) emptyList() else listOf(
            "Nama" to item.nama,
            "No HP" to (item.noHp?.ifBlank { null } ?: "-"),
            "Status" to if (item.isAktif) "Aktif (bisa ditugaskan)" else "Nonaktif"
        )
    )
}

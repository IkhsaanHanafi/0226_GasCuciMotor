@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gascucimotor.ui.laporan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*
import com.example.gascucimotor.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ======================= LAPORAN HARIAN =======================
@Composable
fun LaporanScreen(
    onBack: () -> Unit,
    onOpenFiles: () -> Unit,
    vm: LaporanViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(title = "Laporan Harian", onBack = onBack, snackbarHostState = snack) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DatePickerField(label = "Tanggal laporan", value = state.tanggal, onValueChange = vm::setTanggal)

            val data = state.data
            val error = state.error
            when {
                state.loading -> Box(Modifier.fillMaxWidth().height(120.dp)) { LoadingBox() }
                error != null -> ErrorBox(error, onRetry = vm::load)
                data != null -> {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Motor selesai dicuci", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${data.jumlahMotorSelesai}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Total pendapatan (lunas)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                formatRupiah(data.totalPendapatan),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Rekap per karyawan", fontWeight = FontWeight.SemiBold)
                            if (data.perKaryawan.isEmpty()) {
                                Text("Belum ada pekerjaan selesai pada tanggal ini")
                            } else {
                                data.perKaryawan.forEach {
                                    Row(Modifier.fillMaxWidth()) {
                                        Text(it.nama, Modifier.weight(1f))
                                        Text("${it.jumlahMotor} motor")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = vm::export,
                enabled = state.data != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Ekspor ke file CSV") }
            OutlinedButton(onClick = onOpenFiles, modifier = Modifier.fillMaxWidth()) {
                Text("Lihat file laporan tersimpan")
            }
        }
    }
}

// ======================= FILE LAPORAN LOKAL =======================
@Composable
fun ReportFilesScreen(
    onBack: () -> Unit,
    vm: ReportFilesViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }

    AppScaffold(title = "File Laporan", onBack = onBack) { pad ->
        if (state.files.isEmpty()) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada file laporan. Ekspor dari halaman Laporan Harian.", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                Modifier.padding(pad),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.files) { f ->
                    Card(onClick = { vm.open(f.name) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(f.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${f.length()} byte • " + SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date(f.lastModified())),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    state.selectedName?.let { name ->
        AlertDialog(
            onDismissRequest = vm::close,
            title = { Text(name) },
            text = {
                val content = state.content
                if (content != null) {
                    Text(content, fontFamily = FontFamily.Monospace, modifier = Modifier.verticalScroll(rememberScrollState()))
                } else {
                    Text(state.error ?: "File laporan tidak ditemukan", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = { TextButton(onClick = vm::close) { Text("Tutup") } }
        )
    }
}

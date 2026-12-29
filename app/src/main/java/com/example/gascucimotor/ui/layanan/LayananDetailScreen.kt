@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gascucimotor.ui.layanan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*

@Composable
fun LayananDetailScreen(
    id: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    vm: LayananDetailViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val item by vm.item.collectAsState()
    val loading by vm.loading.collectAsState()
    val message by vm.message.collectAsState()
    val snack = remember { SnackbarHostState() }

    LaunchedEffect(id) { vm.load(id) }
    MessageEffect(message, snack) { vm.clearMessage() }

    AppScaffold(title = "Detail Layanan", onBack = onBack, snackbarHostState = snack) { pad ->
        when {
            loading -> LoadingBox(Modifier.padding(pad))
            item == null -> Box(
                Modifier.padding(pad).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Data tidak ditemukan", color = MaterialTheme.colorScheme.outline) }
            else -> {
                val l = item!!
                Column(
                    Modifier
                        .padding(pad)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFE3F2FD)),
                                    contentAlignment = Alignment.Center
                                ) { Text("🚿", fontSize = 24.sp) }

                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(l.nama, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    Text(
                                        if (l.isAktif) "Aktif" else "Nonaktif",
                                        fontSize = 11.sp,
                                        color = if (l.isAktif) Color(0xFF16A34A) else Color(0xFFDC2626)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth()) {
                                Text("Deskripsi", Modifier.width(110.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(l.deskripsi ?: "-", Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth()) {
                                Text("Harga", Modifier.width(110.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Rp${l.harga}", Modifier.weight(1f), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Row(Modifier.fillMaxWidth()) {
                                Text("Durasi", Modifier.width(110.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${l.durasiMenit} menit", Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth()) {
                                Text("Status", Modifier.width(110.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (l.isAktif) "Aktif" else "Nonaktif", Modifier.weight(1f))
                            }
                        }
                    }

                    if (isAdmin) {
                        Button(
                            onClick = onEdit,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Ubah Layanan", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
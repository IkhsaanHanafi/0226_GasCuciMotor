@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gascucimotor.ui.layanan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.data.model.Layanan
import com.example.gascucimotor.data.model.LayananBody
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*

// ======================= LIST =======================
@Composable
fun LayananListScreen(
    isAdmin: Boolean,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    vm: LayananListViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val message by vm.message.collectAsState()
    var search by remember { mutableStateOf("") }
    var confirmId by remember { mutableStateOf<Int?>(null) }
    val snack = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(state.error, snack) { vm.load() }
    MessageEffect(message, snack) { vm.clearMessage() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF1E88E5), Color(0xFF0D47A1))),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(top = 36.dp, bottom = 22.dp, start = 20.dp, end = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = .2f))
                    ) {
                        Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Layanan", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            if (isAdmin) "Kelola paket cuci motor" else "Pilih paket cuci favoritmu",
                            color = Color.White.copy(alpha = .85f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = onAdd,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
            }
        },
        snackbarHost = { SnackbarHost(snack) }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it; vm.search(it) },
                placeholder = { Text("Cari layanan...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )

            ListContent(
                state = state,
                onRetry = { vm.load() },
                emptyText = "Belum ada layanan"
            ) { item ->
                Card(
                    onClick = { onOpen(item.id) },
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFFE3F2FD)),
                                contentAlignment = Alignment.Center
                            ) { Text("🚿", fontSize = 22.sp) }

                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.nama, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFF0F172A))
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = if (item.isAktif) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            if (item.isAktif) "Aktif" else "Nonaktif",
                                            color = if (item.isAktif) Color(0xFF16A34A) else Color(0xFFDC2626),
                                            fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                item.deskripsi?.takeIf { it.isNotBlank() }?.let {
                                    Text(it, fontSize = 11.sp, color = Color(0xFF64748B))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Rp${item.harga}", color = Color(0xFF1E88E5), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    if (isAdmin) {
                                        Spacer(Modifier.width(8.dp))
                                        Text("• ${item.durasiMenit} mnt", fontSize = 11.sp, color = Color(0xFF64748B))
                                    }
                                }
                            }
                        }

                        if (isAdmin) {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { onEdit(item.id) }) {
                                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit", fontSize = 12.sp)
                                }
                                TextButton(onClick = { confirmId = item.id }) {
                                    Icon(Icons.Default.Delete, null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Hapus", color = Color(0xFFDC2626), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    confirmId?.let { id ->
        ConfirmDialog(
            title = "Hapus Layanan",
            text = "Layanan akan dihapus permanen. Lanjutkan?",
            confirmLabel = "Hapus",
            onConfirm = { vm.delete(id) { confirmId = null }; confirmId = null },
            onDismiss = { confirmId = null }
        )
    }
}

// ======================= FORM =======================
@Composable
fun LayananFormScreen(
    id: Int,
    onBack: () -> Unit,
    vm: LayananFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val loading by vm.loading.collectAsState()
    val message by vm.message.collectAsState()
    val done by vm.done.collectAsState()
    val snack = remember { SnackbarHostState() }

    var nama by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var durasi by rememberSaveable { mutableStateOf("") }
    var aktif by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(done) { if (done) { vm.consumeDone(); onBack() } }
    MessageEffect(message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (id == 0) "Tambah Layanan" else "Ubah Layanan",
        onBack = onBack,
        snackbarHostState = snack
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormTextField(nama, { nama = it }, "Nama Layanan")
            FormTextField(deskripsi, { deskripsi = it }, "Deskripsi", singleLine = false)
            FormTextField(harga, { harga = it }, "Harga (Rp)")
            FormTextField(durasi, { durasi = it }, "Durasi (menit)")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Aktif", Modifier.weight(1f))
                Switch(checked = aktif, onCheckedChange = { aktif = it })
            }
            Button(
                onClick = {
                    vm.save(
                        id = id,
                        body = LayananBody(
                            nama = nama.trim(),
                            deskripsi = deskripsi.trim().takeIf { it.isNotEmpty() },
                            harga = harga.toIntOrNull() ?: 0,
                            durasiMenit = durasi.toIntOrNull() ?: 0,
                            isAktif = aktif
                        )
                    )
                },
                enabled = !loading && nama.isNotBlank() && harga.isNotBlank() && durasi.isNotBlank(),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("SIMPAN", fontWeight = FontWeight.Bold)
            }
        }
    }
}
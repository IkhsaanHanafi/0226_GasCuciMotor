package com.example.gascucimotor.ui.pesanan

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.data.model.Karyawan
import com.example.gascucimotor.data.model.Layanan
import com.example.gascucimotor.data.model.Motor
import com.example.gascucimotor.data.model.Pesanan
import com.example.gascucimotor.data.model.PesananBody
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.*

// ==================== LIST ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananListScreen(
    riwayat: Boolean,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onAdd: (() -> Unit)?,
    onOpen: (Int) -> Unit,
    vm: PesananListViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val karyawan by vm.karyawan.collectAsState()
    val message by vm.message.collectAsState()
    val snack = remember { SnackbarHostState() }
    var search by remember { mutableStateOf("") }
    var chip by remember { mutableStateOf<String?>(if (riwayat) "selesai" else null) }
    var assignTarget by remember { mutableStateOf<Pesanan?>(null) }

    LaunchedEffect(riwayat) { vm.filterStatus(chip) }
    LaunchedEffect(isAdmin) { if (isAdmin) vm.loadKaryawan() }
    MessageEffect(state.error, snack) { vm.load() }
    MessageEffect(message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (riwayat) "Riwayat Transaksi" else "Pesanan & Antrian",
        onBack = onBack,
        snackbarHostState = snack,
        floatingActionButton = {
            if (!riwayat && onAdd != null) {
                FloatingActionButton(onClick = onAdd) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            SearchField(search, { search = it; vm.search(it) }, "Cari plat / customer...")

            if (!riwayat) {
                Row(
                    Modifier
                        .padding(horizontal = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        null to "Semua",
                        "menunggu" to "Menunggu",
                        "dicuci" to "Dicuci",
                        "selesai" to "Selesai",
                        "batal" to "Batal"
                    ).forEach { (v, label) ->
                        FilterChip(
                            selected = chip == v,
                            onClick = { chip = v; vm.filterStatus(v) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            ListContent(
                state = state,
                onRetry = { vm.load() },
                emptyText = if (riwayat) "Belum ada riwayat transaksi" else "Belum ada pesanan"
            ) { p ->
                Card(
                    onClick = { onOpen(p.id) },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "#${p.nomorAntrian}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${p.plat} • ${p.namaCustomer}", fontWeight = FontWeight.Bold)
                                Text(
                                    "${p.namaLayanan} • Rp${p.totalHarga}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Karyawan: ${p.namaKaryawan ?: "-"} • ${p.tanggal}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(p.status)
                        }

                        if (isAdmin && !riwayat && p.status == "menunggu") {
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { assignTarget = p },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.fillMaxWidth().height(40.dp)
                            ) {
                                Text("Tugaskan Karyawan", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    assignTarget?.let { target ->
        AssignKaryawanSheet(
            pesanan = target,
            karyawanList = karyawan,
            onDismiss = { assignTarget = null },
            onChoose = { k ->
                vm.assignKaryawan(target.id, k.id)
                assignTarget = null
            }
        )
    }
}

// ==================== DETAIL ====================
@Composable
fun PesananDetailScreen(
    id: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    vm: PesananDetailViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val loading by vm.loading.collectAsState()
    val pesanan by vm.pesanan.collectAsState()
    val karyawan by vm.karyawan.collectAsState()
    val message by vm.message.collectAsState()
    val snack = remember { SnackbarHostState() }
    var showAssign by remember { mutableStateOf(false) }

    LaunchedEffect(id) { vm.load(id, isAdmin) }
    MessageEffect(message, snack) { vm.clearMessage() }

    val p = pesanan

    AppScaffold(
        title = "Detail Pesanan",
        onBack = onBack,
        snackbarHostState = snack
    ) { pad ->
        when {
            loading || p == null -> LoadingBox(Modifier.padding(pad))
            else -> Column(
                Modifier
                    .padding(pad)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Antrian #${p.nomorAntrian}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        StatusBadge(p.status)
                        DetailRow("Customer", p.namaCustomer)
                        DetailRow("Motor", "${p.plat} ${p.merk ?: ""} ${p.tipe ?: ""}")
                        DetailRow("Layanan", p.namaLayanan)
                        DetailRow("Karyawan", p.namaKaryawan ?: "Belum ditugaskan")
                        DetailRow("Tanggal", p.tanggal)
                        DetailRow("Total", "Rp${p.totalHarga}")
                        DetailRow("Status Bayar", p.statusBayar)
                        p.catatan?.takeIf { it.isNotBlank() }?.let {
                            DetailRow("Catatan", it)
                        }
                    }
                }

                TimelinePencucian(p.status, p.namaKaryawan)

                if (isAdmin) {
                    if (p.status == "menunggu") {
                        Button(
                            onClick = { showAssign = true },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Tugaskan Karyawan") }
                    }
                    if (p.status == "dicuci") {
                        Button(
                            onClick = { vm.setStatus(id, "selesai") },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Tandai Selesai") }
                    }
                    if (p.statusBayar != "lunas" && p.status != "batal") {
                        Button(
                            onClick = { vm.bayar(id) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Tandai Lunas (Tunai)") }
                    }
                    if (p.status == "menunggu") {
                        OutlinedButton(
                            onClick = { vm.setStatus(id, "batal") },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Batalkan Pesanan") }
                    }
                } else {
                    if (p.status == "menunggu") {
                        OutlinedButton(
                            onClick = { vm.setStatus(id, "batal") },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Batalkan Pesanan") }
                    }
                }
            }
        }
    }

    if (showAssign && p != null) {
        AssignKaryawanSheet(
            pesanan = p,
            karyawanList = karyawan,
            onDismiss = { showAssign = false },
            onChoose = { k ->
                vm.assign(id, k.id)
                showAssign = false
            }
        )
    }
}

// ==================== FORM ====================
@Composable
fun PesananFormScreen(
    id: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onAddMotor: () -> Unit,
    vm: PesananFormViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val loading by vm.loading.collectAsState()
    val message by vm.message.collectAsState()
    val done by vm.done.collectAsState()
    val motors by vm.motors.collectAsState()
    val layanan by vm.layanan.collectAsState()
    val snack = remember { SnackbarHostState() }

    var motor by remember { mutableStateOf<Motor?>(null) }
    var layananSel by remember { mutableStateOf<Layanan?>(null) }
    var tanggal by rememberSaveable { mutableStateOf("") }
    var catatan by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadMaster() }
    LaunchedEffect(done) { if (done) { vm.consumeDone(); onBack() } }
    MessageEffect(message, snack) { vm.clearMessage() }

    AppScaffold(
        title = if (id == 0) "Buat Pesanan" else "Ubah Pesanan",
        onBack = onBack,
        snackbarHostState = snack
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            if (motors.isEmpty()) {
                OutlinedButton(onClick = onAddMotor, modifier = Modifier.fillMaxWidth()) {
                    Text("+ Tambah Motor dulu")
                }
                Spacer(Modifier.height(8.dp))
            }
            DropdownField(
                label = "Motor",
                options = motors,
                selected = motor,
                optionLabel = { "${it.plat} ${it.merk ?: ""}" },
                onSelected = { motor = it }
            )
            Spacer(Modifier.height(8.dp))
            DropdownField(
                label = "Layanan",
                options = layanan,
                selected = layananSel,
                optionLabel = { "${it.nama} • Rp${it.harga}" },
                onSelected = { layananSel = it }
            )
            Spacer(Modifier.height(8.dp))
            DatePickerField(label = "Tanggal", value = tanggal, onValueChange = { tanggal = it })
            Spacer(Modifier.height(8.dp))
            FormTextField(catatan, { catatan = it }, "Catatan (opsional)", singleLine = false)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val m = motor
                    val l = layananSel
                    if (m != null && l != null && tanggal.isNotBlank()) {
                        vm.save(
                            id = id,
                            body = PesananBody(
                                motorId = m.id,
                                layananId = l.id,
                                tanggal = tanggal,
                                catatan = catatan.trim().takeIf { it.isNotEmpty() }
                            )
                        )
                    }
                },
                enabled = !loading && motor != null && layananSel != null && tanggal.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Simpan Pesanan")
            }
        }
    }
}

// ==================== COMPONENTS ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignKaryawanSheet(
    pesanan: Pesanan,
    karyawanList: List<Karyawan>,
    onDismiss: () -> Unit,
    onChoose: (Karyawan) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Tugaskan Karyawan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Pilih karyawan untuk pesanan #${pesanan.nomorAntrian} (${pesanan.plat})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            if (karyawanList.isEmpty()) {
                Text(
                    "Belum ada karyawan aktif.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                karyawanList.forEach { k ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    k.nama.take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(k.nama, fontWeight = FontWeight.SemiBold)
                            Text(k.noHp ?: "-", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { onChoose(k) }) { Text("Pilih") }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Batal") }
        }
    }
}

@Composable
private fun TimelinePencucian(status: String, namaKaryawan: String?) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Status Pencucian", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            TimelineItem("Pesanan diterima", "Antrian dibuat", true)
            TimelineItem(
                "Motor sedang dicuci",
                if (status == "menunggu") "Menunggu penugasan"
                else "Karyawan: ${namaKaryawan ?: "-"}",
                status == "dicuci" || status == "selesai"
            )
            TimelineItem(
                "Siap diambil",
                if (status == "selesai") "Sudah selesai" else "Menunggu proses selesai",
                status == "selesai"
            )
        }
    }
}

@Composable
private fun TimelineItem(title: String, subtitle: String, done: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (done) Color(0xFF22C55E) else Color(0xFFCBD5E1)),
            contentAlignment = Alignment.Center
        ) {
            if (done) Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            label,
            modifier = Modifier.width(110.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, modifier = Modifier.weight(1f))
    }
}
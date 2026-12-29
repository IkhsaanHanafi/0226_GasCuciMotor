@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.gascucimotor.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.gascucimotor.ui.common.ListState
import com.example.gascucimotor.ui.theme.AppSurface
import com.example.gascucimotor.ui.theme.HeaderTint
import com.example.gascucimotor.ui.theme.Indigo
import com.example.gascucimotor.ui.theme.InkPrimary
import com.example.gascucimotor.ui.theme.StatusError
import com.example.gascucimotor.ui.theme.StatusSuccess
import com.example.gascucimotor.ui.theme.StatusWarning
import com.example.gascucimotor.util.statusLabel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun AppScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState? = null,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = HeaderTint,
                    titleContentColor = InkPrimary,
                    navigationIconContentColor = InkPrimary,
                    actionIconContentColor = InkPrimary
                )
            )
        },
        snackbarHost = { if (snackbarHostState != null) SnackbarHost(snackbarHostState) },
        floatingActionButton = floatingActionButton,
        content = content
    )
}

/** Menampilkan pesan satu kali sebagai snackbar. */
@Composable
fun MessageEffect(message: String?, host: SnackbarHostState, onShown: () -> Unit) {
    LaunchedEffect(message) {
        if (message != null) {
            host.showSnackbar(message)
            onShown()
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRetry) { Text("Coba lagi") }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String = "Ya",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

/** Field form dengan pesan error tepat di bawah field (REQ validasi). */
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        singleLine = singleLine,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = modifier
    )
}

@Composable
fun <T> DropdownField(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    error: String? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected?.let(optionLabel) ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = error != null,
            supportingText = { if (error != null) Text(error) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Pemilih tanggal; nilai berformat YYYY-MM-DD sesuai kebutuhan backend. */
@Composable
fun DatePickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var show by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            isError = error != null,
            supportingText = { if (error != null) Text(error) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { show = true })
    }
    if (show) {
        val initial = runCatching {
            LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrNull()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        onValueChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    show = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Batal") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** Daftar dengan indikator loading optimal, pesan error, dan pesan kosong. */
@Composable
fun <T> ListContent(
    state: ListState<T>,
    onRetry: () -> Unit,
    emptyText: String = "Data tidak ditemukan",
    itemContent: @Composable (T) -> Unit
) {
    val error = state.error
    Column(Modifier.fillMaxSize()) {
        if (state.loading && state.items.isNotEmpty()) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        when {
            state.loading && state.items.isEmpty() -> LoadingBox()
            error != null && state.items.isEmpty() -> ErrorBox(error, onRetry)
            state.items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(emptyText, color = MaterialTheme.colorScheme.outline)
                    TextButton(onClick = onRetry) { Text("Muat Ulang") }
                }
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.items) { itemContent(it) }
            }
        }
    }
}

@Composable
fun ItemCard(
    title: String,
    lines: List<String>,
    onClick: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    badge: String? = null
) {
    val body: @Composable ColumnScope.() -> Unit = {
        Row(
            Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        Badge2(badge, MaterialTheme.colorScheme.secondary)
                    }
                }
                lines.filter { it.isNotBlank() }.forEach {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Ubah") }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    val cardShape = RoundedCornerShape(18.dp)
    val cardColors = CardDefaults.cardColors(containerColor = AppSurface)
    val cardElevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = cardShape,
            colors = cardColors,
            elevation = cardElevation,
            content = body
        )
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = cardShape,
            colors = cardColors,
            elevation = cardElevation,
            content = body
        )
    }
}

@Composable
fun Badge2(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
        Text(
            text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

fun statusColor(status: String): Color = when (status) {
    "menunggu" -> StatusWarning
    "dicuci" -> Indigo
    "selesai" -> StatusSuccess
    "batal" -> StatusError
    else -> Color.Gray
}

@Composable
fun StatusBadge(status: String) {
    Badge2(statusLabel(status), statusColor(status))
}

/** Kerangka halaman detail (REQ-2.2, 3.2, 6.2): daftar label-nilai, loading, tombol kembali, dan tombol Ubah. */
@Composable
fun DetailScaffold(
    title: String,
    onBack: () -> Unit,
    loading: Boolean,
    rows: List<Pair<String, String>>,
    message: String?,
    onMessageShown: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    val snack = remember { SnackbarHostState() }
    MessageEffect(message, snack, onMessageShown)
    AppScaffold(title = title, onBack = onBack, snackbarHostState = snack) { pad ->
        when {
            loading -> LoadingBox(Modifier.padding(pad))
            rows.isEmpty() -> Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Data tidak ditemukan", color = MaterialTheme.colorScheme.outline)
            }
            else -> Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { (label, value) ->
                            Row(Modifier.fillMaxWidth()) {
                                Text(label, modifier = Modifier.width(110.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(value, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                if (onEdit != null) {
                    Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Ubah") }
                }
            }
        }
    }
}

/** Helper validasi input form secara umum */
fun validateFormInput(vararg fields: Pair<String, String>): String? {
    for ((name, value) in fields) {
        if (value.isBlank()) {
            return "Field $name tidak boleh kosong"
        }
    }
    return null
}
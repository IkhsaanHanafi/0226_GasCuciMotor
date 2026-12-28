package com.example.gascucimotor.ui.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCarWash
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.components.AppScaffold
import com.example.gascucimotor.ui.components.FormTextField
import com.example.gascucimotor.ui.components.MessageEffect
import com.example.gascucimotor.ui.theme.AppBg
import com.example.gascucimotor.ui.theme.AppSurface
import com.example.gascucimotor.ui.theme.HeaderTint
import com.example.gascucimotor.ui.theme.Indigo
import com.example.gascucimotor.ui.theme.IndigoDark
import com.example.gascucimotor.ui.theme.InkSecondary

private val AuthBackground = Brush.verticalGradient(listOf(HeaderTint, AppBg))

// ==================== KOMPONEN BERSAMA ====================
@Composable
private fun AuthLogo(size: Int) {
    Box(
        Modifier
            .size(size.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .background(AppSurface, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Default.LocalCarWash,
            contentDescription = null,
            tint = Indigo,
            modifier = Modifier.size((size * 0.55f).dp)
        )
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?
) {
    var showPassword by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Lock, null) },
        trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = "Tampilkan password"
                )
            }
        },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PrimaryPillButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !loading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Indigo,
            disabledContainerColor = Indigo.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Memproses...", color = Color.White, fontWeight = FontWeight.Bold)
        } else {
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

// ==================== LOGIN ====================
@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) {
            vm.consumeFlags()
            onLoggedIn()
        }
    }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(title = "", snackbarHostState = snack) { pad ->
        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .background(AuthBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AuthLogo(size = 84)
            Spacer(Modifier.height(16.dp))
            Text("GasCuciMotor", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = IndigoDark)
            Text("Pesan cuci motor tanpa antre panjang", fontSize = 13.sp, color = InkSecondary)
            Spacer(Modifier.height(28.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = AppSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    FormTextField(
                        email, { email = it }, "Email",
                        error = state.fieldErrors["email"],
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(Modifier.height(4.dp))
                    PasswordField(password, { password = it }, "Password", state.fieldErrors["password"])
                    Spacer(Modifier.height(16.dp))
                    PrimaryPillButton("Login", state.loading) { vm.login(email, password) }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Belum punya akun? ", color = InkSecondary, fontSize = 14.sp)
                TextButton(onClick = onRegister) {
                    Text("Daftar", fontWeight = FontWeight.Bold, color = Indigo)
                }
            }
            Text("v1.0.0", fontSize = 11.sp, color = InkSecondary)
        }
    }
}

// ==================== REGISTER ====================
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val state by vm.state.collectAsState()
    val snack = remember { SnackbarHostState() }
    val context = LocalContext.current

    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var noHp by rememberSaveable { mutableStateOf("") }
    var alamat by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.registered) {
        if (state.registered) {
            vm.consumeFlags()
            Toast.makeText(context, "Registrasi berhasil, silakan login", Toast.LENGTH_LONG).show()
            onRegistered()
        }
    }
    MessageEffect(state.message, snack) { vm.clearMessage() }

    AppScaffold(title = "Daftar Akun", onBack = onBack, snackbarHostState = snack) { pad ->
        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .background(AuthBackground)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthLogo(size = 64)
            Spacer(Modifier.height(12.dp))
            Text("Buat Akun Baru", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = IndigoDark)
            Text("Gabung GasCuciMotor sekarang", fontSize = 13.sp, color = InkSecondary)
            Spacer(Modifier.height(20.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = AppSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    FormTextField(nama, { nama = it }, "Nama", error = state.fieldErrors["nama"])
                    Spacer(Modifier.height(4.dp))
                    FormTextField(email, { email = it }, "Email", error = state.fieldErrors["email"], keyboardType = KeyboardType.Email)
                    Spacer(Modifier.height(4.dp))
                    FormTextField(noHp, { noHp = it }, "No HP (opsional)", error = state.fieldErrors["no_hp"], keyboardType = KeyboardType.Phone)
                    Spacer(Modifier.height(4.dp))
                    FormTextField(alamat, { alamat = it }, "Alamat (opsional)")
                    Spacer(Modifier.height(4.dp))
                    PasswordField(password, { password = it }, "Password (min. 6)", state.fieldErrors["password"])
                    Spacer(Modifier.height(16.dp))
                    PrimaryPillButton("Daftar", state.loading) {
                        vm.register(nama, email, noHp, alamat, password)
                    }
                }
            }
        }
    }
}
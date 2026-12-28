package com.example.gascucimotor.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalCarWash
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gascucimotor.ui.navigation.Routes
import com.example.gascucimotor.ui.theme.AppBg
import com.example.gascucimotor.ui.theme.AppSurface
import com.example.gascucimotor.ui.theme.HeaderTint
import com.example.gascucimotor.ui.theme.Indigo
import com.example.gascucimotor.ui.theme.IndigoDark
import com.example.gascucimotor.ui.theme.IndigoSoft
import com.example.gascucimotor.ui.theme.InkPrimary
import com.example.gascucimotor.ui.theme.InkSecondary
import com.example.gascucimotor.ui.theme.StatusError

private data class MenuItem(
    val icon: ImageVector,
    val title: String,
    val sub: String,
    val route: String
)

@Composable
fun HomeScreen(
    isAdmin: Boolean,
    nama: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val menus = buildList {
        add(MenuItem(Icons.Default.LocalCarWash, "Layanan", "Lihat paket cuci", Routes.LAYANAN))
        add(MenuItem(Icons.Default.CalendarMonth, "Pesanan", if (isAdmin) "Kelola pesanan" else "Pesanan saya", Routes.PESANAN))
        add(MenuItem(Icons.Default.History, "Riwayat", "Riwayat pesanan", Routes.RIWAYAT))
        add(MenuItem(Icons.Default.TwoWheeler, "Motor", "Data motor", Routes.MOTOR))
        if (isAdmin) {
            add(MenuItem(Icons.Default.People, "Customer", "Data customer", Routes.CUSTOMER))
            add(MenuItem(Icons.Default.Engineering, "Karyawan", "Data karyawan", Routes.KARYAWAN))
            add(MenuItem(Icons.Default.BarChart, "Laporan", "Laporan harian", Routes.LAPORAN))
        }
    }
    val displayName = nama.ifBlank { "User" }

    Scaffold(containerColor = AppBg) { pad ->
        LazyColumn(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header lavender + sapaan
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(HeaderTint, AppBg)))
                        .statusBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Welcome back,", fontSize = 13.sp, color = InkSecondary)
                        Text(displayName, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                    }
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Indigo),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            displayName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // Kartu utama
            item {
                Box(
                    Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Indigo, IndigoDark)))
                ) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 30.dp, y = (-30).dp)
                            .size(130.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                    )
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            if (isAdmin) "Panel Admin" else "Cuci motor tanpa antre",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isAdmin) "Kelola layanan, pesanan, dan laporan harian"
                            else "Pilih layanan, ambil nomor antrian, dan pantau status cucianmu",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { onNavigate(Routes.PESANAN) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = IndigoDark)
                        ) {
                            Text(if (isAdmin) "Lihat pesanan" else "Pesan sekarang", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    "Menu",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InkPrimary,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
                )
            }

            // Grid 2 kolom
            items(menus.chunked(2)) { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { m ->
                        MenuTile(m, Modifier.weight(1f)) { onNavigate(m.route) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            item {
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MenuTile(item: MenuItem, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        modifier = modifier
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(IndigoSoft, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = Indigo)
            }
            Spacer(Modifier.height(12.dp))
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkPrimary)
            Text(item.sub, fontSize = 12.sp, color = InkSecondary)
        }
    }
}
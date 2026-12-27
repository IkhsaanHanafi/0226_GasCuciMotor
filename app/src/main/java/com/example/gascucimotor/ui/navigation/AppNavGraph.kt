package com.example.gascucimotor.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gascucimotor.AppContainer
import com.example.gascucimotor.data.local.SessionEvents
import com.example.gascucimotor.ui.AppViewModelFactory
import com.example.gascucimotor.ui.auth.AuthViewModel
import com.example.gascucimotor.ui.auth.LoginScreen
import com.example.gascucimotor.ui.auth.RegisterScreen
import com.example.gascucimotor.ui.customer.CustomerDetailScreen
import com.example.gascucimotor.ui.customer.CustomerFormScreen
import com.example.gascucimotor.ui.customer.CustomerListScreen
import com.example.gascucimotor.ui.home.HomeScreen
import com.example.gascucimotor.ui.karyawan.KaryawanDetailScreen
import com.example.gascucimotor.ui.karyawan.KaryawanFormScreen
import com.example.gascucimotor.ui.karyawan.KaryawanListScreen
import com.example.gascucimotor.ui.laporan.LaporanScreen
import com.example.gascucimotor.ui.laporan.ReportFilesScreen
import com.example.gascucimotor.ui.layanan.LayananDetailScreen
import com.example.gascucimotor.ui.layanan.LayananFormScreen
import com.example.gascucimotor.ui.layanan.LayananListScreen
import com.example.gascucimotor.ui.motor.MotorFormScreen
import com.example.gascucimotor.ui.motor.MotorListScreen
import com.example.gascucimotor.ui.pesanan.PesananDetailScreen
import com.example.gascucimotor.ui.pesanan.PesananFormScreen
import com.example.gascucimotor.ui.pesanan.PesananListScreen

private val idArg = listOf(navArgument("id") { type = NavType.IntType })

private fun NavBackStackEntry.id(): Int = arguments?.getInt("id") ?: 0

private fun NavHostController.toLoginClearingStack() {
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
fun AppNavGraph(container: AppContainer) {
    val nav = rememberNavController()
    val context = LocalContext.current

    // REQ-1.6: refresh token gagal -> kembali ke Login
    LaunchedEffect(Unit) {
        SessionEvents.expired.collect {
            Toast.makeText(context, "Sesi berakhir, silakan login kembali", Toast.LENGTH_LONG).show()
            nav.toLoginClearingStack()
        }
    }

    val start = if (container.tokenStore.isLoggedIn) Routes.HOME else Routes.LOGIN

    NavHost(navController = nav, startDestination = start) {

        // ---------- Auth ----------
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = {
                    nav.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onRegister = { nav.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { nav.popBackStack() },
                onRegistered = { nav.popBackStack() }
            )
        }

        // ---------- Home ----------
        composable(Routes.HOME) {
            val authVm: AuthViewModel = viewModel(factory = AppViewModelFactory.Factory)
            HomeScreen(
                isAdmin = container.tokenStore.role == "admin",
                nama = container.tokenStore.nama.orEmpty(),
                onNavigate = { nav.navigate(it) },
                onLogout = { authVm.logout { nav.toLoginClearingStack() } }
            )
        }

        // ---------- Layanan ----------
        composable(Routes.LAYANAN) {
            LayananListScreen(
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate(Routes.layananForm(0)) },
                onEdit = { nav.navigate(Routes.layananForm(it)) },
                onOpen = { nav.navigate(Routes.layananDetail(it)) }
            )
        }
        composable(Routes.LAYANAN_DETAIL, arguments = idArg) { e ->
            val id = e.id()
            LayananDetailScreen(
                id = id,
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.layananForm(id)) }
            )
        }
        composable(Routes.LAYANAN_FORM, arguments = idArg) { e ->
            LayananFormScreen(id = e.id(), onBack = { nav.popBackStack() })
        }

        // ---------- Customer (Admin) ----------
        composable(Routes.CUSTOMER) {
            CustomerListScreen(
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate(Routes.customerForm(0)) },
                onEdit = { nav.navigate(Routes.customerForm(it)) },
                onOpen = { nav.navigate(Routes.customerDetail(it)) }
            )
        }
        composable(Routes.CUSTOMER_DETAIL, arguments = idArg) { e ->
            val id = e.id()
            CustomerDetailScreen(
                id = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.customerForm(id)) }
            )
        }
        composable(Routes.CUSTOMER_FORM, arguments = idArg) { e ->
            CustomerFormScreen(id = e.id(), onBack = { nav.popBackStack() })
        }

        // ---------- Motor ----------
        composable(Routes.MOTOR) {
            MotorListScreen(
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate(Routes.motorForm(0)) },
                onEdit = { nav.navigate(Routes.motorForm(it)) }
            )
        }
        composable(Routes.MOTOR_FORM, arguments = idArg) { e ->
            MotorFormScreen(
                id = e.id(),
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() }
            )
        }

        // ---------- Karyawan (Admin) ----------
        composable(Routes.KARYAWAN) {
            KaryawanListScreen(
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate(Routes.karyawanForm(0)) },
                onEdit = { nav.navigate(Routes.karyawanForm(it)) },
                onOpen = { nav.navigate(Routes.karyawanDetail(it)) }
            )
        }
        composable(Routes.KARYAWAN_DETAIL, arguments = idArg) { e ->
            val id = e.id()
            KaryawanDetailScreen(
                id = id,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.karyawanForm(id)) }
            )
        }
        composable(Routes.KARYAWAN_FORM, arguments = idArg) { e ->
            KaryawanFormScreen(id = e.id(), onBack = { nav.popBackStack() })
        }

        // ---------- Pesanan ----------
        composable(Routes.PESANAN) {
            val isAdmin = container.tokenStore.role == "admin"
            PesananListScreen(
                riwayat = false,
                isAdmin = isAdmin,
                onBack = { nav.popBackStack() },
                onAdd = { nav.navigate(Routes.pesananForm(0)) },
                onOpen = { nav.navigate(Routes.pesananDetail(it)) }
            )
        }
        composable(Routes.RIWAYAT) {
            PesananListScreen(
                riwayat = true,
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() },
                onAdd = null,
                onOpen = { nav.navigate(Routes.pesananDetail(it)) }
            )
        }
        composable(Routes.PESANAN_DETAIL, arguments = idArg) { e ->
            val id = e.id()
            PesananDetailScreen(
                id = id,
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(Routes.pesananForm(id)) }
            )
        }
        composable(Routes.PESANAN_FORM, arguments = idArg) { e ->
            PesananFormScreen(
                id = e.id(),
                isAdmin = container.tokenStore.role == "admin",
                onBack = { nav.popBackStack() },
                onAddMotor = { nav.navigate(Routes.motorForm(0)) }
            )
        }

        // ---------- Laporan (Admin) ----------
        composable(Routes.LAPORAN) {
            LaporanScreen(
                onBack = { nav.popBackStack() },
                onOpenFiles = { nav.navigate(Routes.LAPORAN_FILES) }
            )
        }
        composable(Routes.LAPORAN_FILES) {
            ReportFilesScreen(onBack = { nav.popBackStack() })
        }
    }
}

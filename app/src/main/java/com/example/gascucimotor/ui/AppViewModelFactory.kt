package com.example.gascucimotor.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gascucimotor.AppContainer
import com.example.gascucimotor.GasCuciApp
import com.example.gascucimotor.ui.auth.AuthViewModel
import com.example.gascucimotor.ui.customer.CustomerFormViewModel
import com.example.gascucimotor.ui.customer.CustomerListViewModel
import com.example.gascucimotor.ui.karyawan.KaryawanFormViewModel
import com.example.gascucimotor.ui.karyawan.KaryawanListViewModel
import com.example.gascucimotor.ui.laporan.LaporanViewModel
import com.example.gascucimotor.ui.laporan.ReportFilesViewModel
import com.example.gascucimotor.ui.layanan.LayananDetailViewModel
import com.example.gascucimotor.ui.layanan.LayananFormViewModel
import com.example.gascucimotor.ui.layanan.LayananListViewModel
import com.example.gascucimotor.ui.motor.MotorFormViewModel
import com.example.gascucimotor.ui.motor.MotorListViewModel
import com.example.gascucimotor.ui.pesanan.PesananDetailViewModel
import com.example.gascucimotor.ui.pesanan.PesananFormViewModel
import com.example.gascucimotor.ui.pesanan.PesananListViewModel

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GasCuciApp).container

object AppViewModelFactory {
    val Factory: ViewModelProvider.Factory = viewModelFactory {

        // ---- Auth ----
        initializer {
            AuthViewModel(repo = container().authRepository)
        }

        // ---- Layanan ----
        initializer {
            LayananListViewModel(repo = container().layananRepository)
        }
        initializer {
            LayananFormViewModel(repo = container().layananRepository)
        }
        initializer {
            LayananDetailViewModel(repo = container().layananRepository)
        }

        // ---- Customer ----
        initializer {
            CustomerListViewModel(repo = container().customerRepository)
        }
        initializer {
            CustomerFormViewModel(repo = container().customerRepository)
        }

        // ---- Motor ----
        initializer {
            MotorListViewModel(repo = container().motorRepository)
        }
        initializer {
            MotorFormViewModel(
                repo = container().motorRepository,
                customerRepo = container().customerRepository
            )
        }

        // ---- Karyawan ----
        initializer {
            KaryawanListViewModel(repo = container().karyawanRepository)
        }
        initializer {
            KaryawanFormViewModel(repo = container().karyawanRepository)
        }

        // ---- Pesanan ----
        initializer {
            PesananListViewModel(
                pesananRepo = container().pesananRepository,
                karyawanRepo = container().karyawanRepository
            )
        }
        initializer {
            PesananDetailViewModel(
                pesananRepo = container().pesananRepository,
                karyawanRepo = container().karyawanRepository
            )
        }
        initializer {
            PesananFormViewModel(
                pesananRepo = container().pesananRepository,
                motorRepo = container().motorRepository,
                layananRepo = container().layananRepository
            )
        }

        // ---- Laporan ----
        initializer {
            LaporanViewModel(
                repo = container().laporanRepository,
                files = container().fileStore
            )
        }
        initializer {
            ReportFilesViewModel(files = container().fileStore)
        }
    }
}
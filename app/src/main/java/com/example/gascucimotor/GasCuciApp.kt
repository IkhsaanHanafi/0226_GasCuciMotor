package com.example.gascucimotor

import android.app.Application
import android.content.Context
import com.example.gascucimotor.data.local.ReportFileStore
import com.example.gascucimotor.data.local.TokenStore
import com.example.gascucimotor.data.remote.ApiClient
import com.example.gascucimotor.data.repository.*

/** Penyedia dependensi sederhana (tanpa library DI). */
class AppContainer(context: Context) {
    val tokenStore = TokenStore(context)
    val fileStore = ReportFileStore(context)
    private val api = ApiClient.create(BuildConfig.BASE_URL, tokenStore)

    val authRepository = AuthRepository(api, tokenStore)
    val layananRepository = LayananRepository(api)
    val customerRepository = CustomerRepository(api)
    val motorRepository = MotorRepository(api)
    val karyawanRepository = KaryawanRepository(api)
    val pesananRepository = PesananRepository(api)
    val laporanRepository = LaporanRepository(api)
}

class GasCuciApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

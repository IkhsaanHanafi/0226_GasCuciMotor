package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.safeApi

class LaporanRepository(private val api: ApiService) {
    suspend fun harian(tanggal: String?) = safeApi { api.getLaporanHarian(tanggal) }
}

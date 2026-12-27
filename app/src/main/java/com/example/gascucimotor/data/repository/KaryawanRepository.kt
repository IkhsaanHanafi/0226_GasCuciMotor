package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.model.KaryawanBody
import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.safeApi

class KaryawanRepository(private val api: ApiService) {
    suspend fun list(search: String?) = safeApi { api.getKaryawan(search?.trim()?.takeIf { it.isNotEmpty() }) }
    suspend fun get(id: Int) = safeApi { api.getKaryawanById(id) }
    suspend fun create(body: KaryawanBody) = safeApi { api.createKaryawan(body) }
    suspend fun update(id: Int, body: KaryawanBody) = safeApi { api.updateKaryawan(id, body) }
    suspend fun delete(id: Int) = safeApi { api.deleteKaryawan(id) }
}

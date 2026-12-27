package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.model.KaryawanAssignBody
import com.example.gascucimotor.data.model.PesananBody
import com.example.gascucimotor.data.model.StatusBody
import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.safeApi

class PesananRepository(private val api: ApiService) {
    suspend fun list(search: String?, status: String?) =
        safeApi { api.getPesanan(search?.trim()?.takeIf { it.isNotEmpty() }, status, null) }

    suspend fun get(id: Int) = safeApi { api.getPesananById(id) }
    suspend fun create(body: PesananBody) = safeApi { api.createPesanan(body) }
    suspend fun update(id: Int, body: PesananBody) = safeApi { api.updatePesanan(id, body) }
    suspend fun delete(id: Int) = safeApi { api.deletePesanan(id) }
    suspend fun setStatus(id: Int, status: String) = safeApi { api.setStatusPesanan(id, StatusBody(status)) }
    suspend fun setKaryawan(id: Int, karyawanId: Int) = safeApi { api.setKaryawanPesanan(id, KaryawanAssignBody(karyawanId)) }
    suspend fun bayar(id: Int) = safeApi { api.bayarPesanan(id) }
}

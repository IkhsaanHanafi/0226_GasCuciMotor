package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.model.LayananBody
import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.safeApi

class LayananRepository(private val api: ApiService) {
    suspend fun list(search: String?) = safeApi { api.getLayanan(search?.trim()?.takeIf { it.isNotEmpty() }) }
    suspend fun get(id: Int) = safeApi { api.getLayananById(id) }
    suspend fun create(body: LayananBody) = safeApi { api.createLayanan(body) }
    suspend fun update(id: Int, body: LayananBody) = safeApi { api.updateLayanan(id, body) }
    suspend fun delete(id: Int) = safeApi { api.deleteLayanan(id) }
}

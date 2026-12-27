package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.model.MotorBody
import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.safeApi

class MotorRepository(private val api: ApiService) {
    suspend fun list(search: String?) = safeApi { api.getMotor(search?.trim()?.takeIf { it.isNotEmpty() }) }
    suspend fun get(id: Int) = safeApi { api.getMotorById(id) }
    suspend fun create(body: MotorBody) = safeApi { api.createMotor(body) }
    suspend fun update(id: Int, body: MotorBody) = safeApi { api.updateMotor(id, body) }
    suspend fun delete(id: Int) = safeApi { api.deleteMotor(id) }
}

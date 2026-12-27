package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.model.CustomerBody
import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.safeApi

class CustomerRepository(private val api: ApiService) {
    suspend fun list(search: String?) = safeApi { api.getCustomer(search?.trim()?.takeIf { it.isNotEmpty() }) }
    suspend fun get(id: Int) = safeApi { api.getCustomerById(id) }
    suspend fun create(body: CustomerBody) = safeApi { api.createCustomer(body) }
    suspend fun update(id: Int, body: CustomerBody) = safeApi { api.updateCustomer(id, body) }
    suspend fun delete(id: Int) = safeApi { api.deleteCustomer(id) }
}

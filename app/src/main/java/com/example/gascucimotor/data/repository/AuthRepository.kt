package com.example.gascucimotor.data.repository

import com.example.gascucimotor.data.local.TokenStore
import com.example.gascucimotor.data.model.LoginRequest
import com.example.gascucimotor.data.model.LoginResponse
import com.example.gascucimotor.data.model.RefreshRequest
import com.example.gascucimotor.data.model.RegisterRequest
import com.example.gascucimotor.data.model.RegisterResponse
import com.example.gascucimotor.data.remote.ApiService
import com.example.gascucimotor.data.remote.Resource
import com.example.gascucimotor.data.remote.safeApi

class AuthRepository(private val api: ApiService, private val tokenStore: TokenStore) {

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        val result = safeApi { api.login(LoginRequest(email, password)) }
        if (result is Resource.Success) tokenStore.saveLogin(result.data)
        return result
    }

    suspend fun register(nama: String, email: String, noHp: String, alamat: String, password: String): Resource<RegisterResponse> =
        safeApi { api.register(RegisterRequest(nama, email, noHp, alamat, password)) }

    /** REQ-1.7: refresh token dicabut di server, lalu data sesi lokal dihapus. */
    suspend fun logout() {
        val refresh = tokenStore.refreshToken
        if (!refresh.isNullOrEmpty()) {
            safeApi { api.logout(RefreshRequest(refresh)) }
        }
        tokenStore.clear()
    }
}

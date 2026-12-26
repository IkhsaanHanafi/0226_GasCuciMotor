package com.example.gascucimotor.data.remote

import com.example.gascucimotor.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

/** Menambahkan header Authorization: Bearer <access token> pada setiap request. */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenStore.accessToken
        val request = if (token.isNullOrEmpty()) {
            chain.request()
        } else {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        }
        return chain.proceed(request)
    }
}

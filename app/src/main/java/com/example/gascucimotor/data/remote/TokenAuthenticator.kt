package com.example.gascucimotor.data.remote

import com.example.gascucimotor.data.local.SessionEvents
import com.example.gascucimotor.data.local.TokenStore
import com.example.gascucimotor.data.model.RefreshRequest
import com.example.gascucimotor.data.model.RefreshResponse
import com.google.gson.Gson
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * REQ-1.5 dan REQ-1.6: saat server membalas 401, access token diperbarui otomatis memakai
 * refresh token lalu request diulang. Jika refresh gagal, sesi dihapus dan pengguna diarahkan ke Login.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val baseUrl: String
) : Authenticator {

    private val plainClient = OkHttpClient()
    private val gson = Gson()

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        // 401 pada login/register/refresh bukan karena token kedaluwarsa
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }
        if (responseCount(response) >= 2) return null

        val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
        val current = tokenStore.accessToken
        // request lain sudah berhasil me-refresh token saat kita menunggu giliran
        if (!current.isNullOrEmpty() && current != sentToken) {
            return response.request.newBuilder().header("Authorization", "Bearer $current").build()
        }

        val refresh = tokenStore.refreshToken
        if (refresh.isNullOrEmpty()) {
            expire()
            return null
        }

        val body = gson.toJson(RefreshRequest(refresh)).toRequestBody("application/json".toMediaType())
        val refreshRequest = Request.Builder().url(baseUrl + "auth/refresh").post(body).build()

        return try {
            plainClient.newCall(refreshRequest).execute().use { res ->
                if (!res.isSuccessful) {
                    expire()
                    null
                } else {
                    val parsed = gson.fromJson(res.body?.string(), RefreshResponse::class.java)
                    tokenStore.accessToken = parsed.accessToken
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${parsed.accessToken}")
                        .build()
                }
            }
        } catch (e: IOException) {
            null
        }
    }

    private fun expire() {
        tokenStore.clear()
        SessionEvents.notifyExpired()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}

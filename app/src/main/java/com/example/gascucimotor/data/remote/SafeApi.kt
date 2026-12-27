package com.example.gascucimotor.data.remote

import com.example.gascucimotor.data.model.MessageResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}

/** Membungkus panggilan API: hasil sukses atau pesan error yang siap ditampilkan ke pengguna. */
suspend fun <T> safeApi(block: suspend () -> T): Resource<T> =
    try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resource.Error(httpMessage(e))
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan")
    }

private fun httpMessage(e: HttpException): String {
    val body = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
    val msg = try { Gson().fromJson(body, MessageResponse::class.java)?.message } catch (_: Exception) { null }
    return msg ?: when (e.code()) {
        401 -> "Sesi tidak valid, silakan login kembali"
        403 -> "Anda tidak memiliki akses"
        404 -> "Data tidak ditemukan"
        else -> "Terjadi kesalahan (kode ${e.code()})"
    }
}

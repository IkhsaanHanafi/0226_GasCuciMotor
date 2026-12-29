package com.example.gascucimotor.data.remote

import com.example.gascucimotor.data.model.MessageResponse
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}

/** Membungkus panggilan API: hasil sukses atau pesan error yang siap ditampilkan ke pengguna dengan penanganan khusus. */
suspend fun <T> safeApi(block: suspend () -> T): Resource<T> =
    try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: SocketTimeoutException) {
        Resource.Error("Koneksi timeout. Waktu permintaan habis, silakan coba lagi.")
    } catch (e: HttpException) {
        Resource.Error(httpMessage(e))
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan yang tidak diketahui")
    }

private fun httpMessage(e: HttpException): String {
    val body = try { e.response()?.errorBody()?.string() } catch (_: Exception) { null }
    val msg = try { Gson().fromJson(body, MessageResponse::class.java)?.message } catch (_: Exception) { null }
    return msg ?: when (e.code()) {
        400 -> "Permintaan tidak valid (Bad Request)"
        401 -> "Sesi telah kedaluwarsa atau tidak valid, silakan login kembali"
        403 -> "Akses ditolak (Unauthorized)"
        404 -> "Sumber data atau endpoint tidak ditemukan (404)"
        500 -> "Terjadi kesalahan internal pada server (500)"
        else -> "Terjadi kesalahan pada server (kode ${e.code()})"
    }
}

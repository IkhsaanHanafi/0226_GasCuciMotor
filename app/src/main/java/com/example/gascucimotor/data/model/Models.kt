package com.example.gascucimotor.data.model

import com.google.gson.annotations.SerializedName

data class MessageResponse(val message: String? = null)

// ---------- Auth ----------
data class User(val id: Int, val nama: String, val email: String, val role: String)

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val accessToken: String, val refreshToken: String, val user: User)

data class RegisterRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String?,
    val alamat: String?,
    val password: String
)

data class RegisterResponse(val id: Int, val nama: String, val email: String, val role: String)

data class RefreshRequest(val refreshToken: String)

data class RefreshResponse(val accessToken: String)

// ---------- Layanan ----------
data class Layanan(
    val id: Int,
    val nama: String,
    val deskripsi: String?,
    val harga: Int,
    @SerializedName("durasi_menit") val durasiMenit: Int,
    @SerializedName("is_aktif") val isAktif: Boolean
)

data class LayananBody(
    val nama: String,
    val deskripsi: String?,
    val harga: Int,
    @SerializedName("durasi_menit") val durasiMenit: Int,
    @SerializedName("is_aktif") val isAktif: Boolean
)

// ---------- Customer ----------
data class Customer(
    val id: Int,
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String?,
    val alamat: String?
)

data class CustomerBody(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String?,
    val alamat: String?,
    val password: String? = null
)

// ---------- Motor ----------
data class Motor(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("nama_customer") val namaCustomer: String?,
    val plat: String,
    val merk: String?,
    val tipe: String?,
    val warna: String?
)

data class MotorBody(
    val plat: String,
    val merk: String?,
    val tipe: String?,
    val warna: String?,
    @SerializedName("user_id") val userId: Int? = null
)

// ---------- Karyawan ----------
data class Karyawan(
    val id: Int,
    val nama: String,
    @SerializedName("no_hp") val noHp: String?,
    @SerializedName("is_aktif") val isAktif: Boolean
)

data class KaryawanBody(
    val nama: String,
    @SerializedName("no_hp") val noHp: String?,
    @SerializedName("is_aktif") val isAktif: Boolean
)

// ---------- Pesanan ----------
data class Pesanan(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("nama_customer") val namaCustomer: String,
    @SerializedName("motor_id") val motorId: Int,
    val plat: String,
    val merk: String?,
    val tipe: String?,
    @SerializedName("layanan_id") val layananId: Int,
    @SerializedName("nama_layanan") val namaLayanan: String,
    @SerializedName("karyawan_id") val karyawanId: Int?,
    @SerializedName("nama_karyawan") val namaKaryawan: String?,
    val tanggal: String,
    @SerializedName("nomor_antrian") val nomorAntrian: Int,
    val status: String,
    val catatan: String?,
    @SerializedName("total_harga") val totalHarga: Int,
    @SerializedName("status_bayar") val statusBayar: String,
    @SerializedName("tanggal_bayar") val tanggalBayar: String?,
    @SerializedName("posisi_antrian") val posisiAntrian: Int?
)

data class PesananBody(
    @SerializedName("motor_id") val motorId: Int,
    @SerializedName("layanan_id") val layananId: Int,
    val tanggal: String,
    val catatan: String?
)

data class StatusBody(val status: String)

data class KaryawanAssignBody(@SerializedName("karyawan_id") val karyawanId: Int)

// ---------- Laporan ----------
data class RekapKaryawan(
    @SerializedName("karyawan_id") val karyawanId: Int,
    val nama: String,
    @SerializedName("jumlah_motor") val jumlahMotor: Int
)

data class LaporanHarian(
    val tanggal: String,
    @SerializedName("jumlah_motor_selesai") val jumlahMotorSelesai: Int,
    @SerializedName("total_pendapatan") val totalPendapatan: Long,
    @SerializedName("per_karyawan") val perKaryawan: List<RekapKaryawan>
)

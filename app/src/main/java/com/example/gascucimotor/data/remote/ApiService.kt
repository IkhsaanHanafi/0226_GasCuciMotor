package com.example.gascucimotor.data.remote

import com.example.gascucimotor.data.model.*
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Daftar endpoint sama dengan tabel 4.3 pada SRS. */
interface ApiService {
    // ----- Auth -----
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): RegisterResponse
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): LoginResponse
    @POST("auth/logout") suspend fun logout(@Body body: RefreshRequest): MessageResponse

    // ----- Layanan -----
    @GET("layanan") suspend fun getLayanan(@Query("search") search: String?): List<Layanan>
    @GET("layanan/{id}") suspend fun getLayananById(@Path("id") id: Int): Layanan
    @POST("layanan") suspend fun createLayanan(@Body body: LayananBody): Layanan
    @PUT("layanan/{id}") suspend fun updateLayanan(@Path("id") id: Int, @Body body: LayananBody): Layanan
    @DELETE("layanan/{id}") suspend fun deleteLayanan(@Path("id") id: Int): MessageResponse

    // ----- Customer -----
    @GET("customer") suspend fun getCustomer(@Query("search") search: String?): List<Customer>
    @GET("customer/{id}") suspend fun getCustomerById(@Path("id") id: Int): Customer
    @POST("customer") suspend fun createCustomer(@Body body: CustomerBody): Customer
    @PUT("customer/{id}") suspend fun updateCustomer(@Path("id") id: Int, @Body body: CustomerBody): Customer
    @DELETE("customer/{id}") suspend fun deleteCustomer(@Path("id") id: Int): MessageResponse

    // ----- Motor -----
    @GET("motor") suspend fun getMotor(@Query("search") search: String?): List<Motor>
    @GET("motor/{id}") suspend fun getMotorById(@Path("id") id: Int): Motor
    @POST("motor") suspend fun createMotor(@Body body: MotorBody): Motor
    @PUT("motor/{id}") suspend fun updateMotor(@Path("id") id: Int, @Body body: MotorBody): Motor
    @DELETE("motor/{id}") suspend fun deleteMotor(@Path("id") id: Int): MessageResponse

    // ----- Karyawan -----
    @GET("karyawan") suspend fun getKaryawan(@Query("search") search: String?): List<Karyawan>
    @GET("karyawan/{id}") suspend fun getKaryawanById(@Path("id") id: Int): Karyawan
    @POST("karyawan") suspend fun createKaryawan(@Body body: KaryawanBody): Karyawan
    @PUT("karyawan/{id}") suspend fun updateKaryawan(@Path("id") id: Int, @Body body: KaryawanBody): Karyawan
    @DELETE("karyawan/{id}") suspend fun deleteKaryawan(@Path("id") id: Int): MessageResponse

    // ----- Pesanan -----
    @GET("pesanan") suspend fun getPesanan(
        @Query("search") search: String?,
        @Query("status") status: String?,
        @Query("tanggal") tanggal: String?
    ): List<Pesanan>
    @GET("pesanan/{id}") suspend fun getPesananById(@Path("id") id: Int): Pesanan
    @POST("pesanan") suspend fun createPesanan(@Body body: PesananBody): Pesanan
    @PUT("pesanan/{id}") suspend fun updatePesanan(@Path("id") id: Int, @Body body: PesananBody): Pesanan
    @DELETE("pesanan/{id}") suspend fun deletePesanan(@Path("id") id: Int): MessageResponse
    @PATCH("pesanan/{id}/status") suspend fun setStatusPesanan(@Path("id") id: Int, @Body body: StatusBody): Pesanan
    @PATCH("pesanan/{id}/karyawan") suspend fun setKaryawanPesanan(@Path("id") id: Int, @Body body: KaryawanAssignBody): Pesanan
    @PATCH("pesanan/{id}/bayar") suspend fun bayarPesanan(@Path("id") id: Int): Pesanan

    // ----- Laporan -----
    @GET("laporan/harian") suspend fun getLaporanHarian(@Query("tanggal") tanggal: String?): LaporanHarian
}

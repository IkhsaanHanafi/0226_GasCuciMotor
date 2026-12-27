package com.example.gascucimotor.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val LAYANAN = "layanan"
    const val LAYANAN_FORM = "layanan_form/{id}"
    fun layananForm(id: Int = 0) = "layanan_form/$id"
    const val LAYANAN_DETAIL = "layanan_detail/{id}"
    fun layananDetail(id: Int) = "layanan_detail/$id"

    const val CUSTOMER = "customer"
    const val CUSTOMER_FORM = "customer_form/{id}"
    fun customerForm(id: Int = 0) = "customer_form/$id"
    const val CUSTOMER_DETAIL = "customer_detail/{id}"
    fun customerDetail(id: Int) = "customer_detail/$id"

    const val MOTOR = "motor"
    const val MOTOR_FORM = "motor_form/{id}"
    fun motorForm(id: Int = 0) = "motor_form/$id"

    const val KARYAWAN = "karyawan"
    const val KARYAWAN_FORM = "karyawan_form/{id}"
    fun karyawanForm(id: Int = 0) = "karyawan_form/$id"
    const val KARYAWAN_DETAIL = "karyawan_detail/{id}"
    fun karyawanDetail(id: Int) = "karyawan_detail/$id"

    const val PESANAN = "pesanan"
    const val RIWAYAT = "riwayat"
    const val PESANAN_DETAIL = "pesanan_detail/{id}"
    fun pesananDetail(id: Int) = "pesanan_detail/$id"
    const val PESANAN_FORM = "pesanan_form/{id}"
    fun pesananForm(id: Int = 0) = "pesanan_form/$id"

    const val LAPORAN = "laporan"
    const val LAPORAN_FILES = "laporan_files"
}

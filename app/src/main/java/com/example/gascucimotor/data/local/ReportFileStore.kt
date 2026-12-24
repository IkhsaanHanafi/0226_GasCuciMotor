package com.example.gascucimotor.data.local

import android.content.Context
import com.example.gascucimotor.data.model.LaporanHarian
import com.example.gascucimotor.data.remote.Resource
import java.io.File
import java.io.IOException

/** Penyimpanan file lokal (REQ-9.x): ekspor laporan harian ke CSV di penyimpanan internal aplikasi. */
class ReportFileStore(context: Context) {
    private val dir = File(context.filesDir, "laporan").apply { mkdirs() }

    fun save(d: LaporanHarian): File {
        val file = File(dir, "laporan_${d.tanggal}.csv")
        val sb = StringBuilder()
        sb.appendLine("Laporan Harian GasCuciMotor")
        sb.appendLine("Tanggal,${d.tanggal}")
        sb.appendLine("Jumlah motor selesai,${d.jumlahMotorSelesai}")
        sb.appendLine("Total pendapatan,${d.totalPendapatan}")
        sb.appendLine()
        sb.appendLine("Karyawan,Jumlah motor")
        d.perKaryawan.forEach { sb.appendLine("${csv(it.nama)},${it.jumlahMotor}") }
        file.writeText(sb.toString())
        return file
    }

    fun list(): List<File> =
        dir.listFiles { f -> f.isFile && f.extension == "csv" }
            ?.sortedByDescending { it.name }
            .orEmpty()

    fun read(name: String): Resource<String> {
        val file = File(dir, File(name).name)
        if (!file.exists()) return Resource.Error("File laporan tidak ditemukan")
        return try {
            Resource.Success(file.readText())
        } catch (e: IOException) {
            Resource.Error("Gagal membaca file: ${e.message}")
        }
    }

    private fun csv(s: String): String =
        if (s.any { it == ',' || it == '"' || it == '\n' }) "\"" + s.replace("\"", "\"\"") + "\"" else s
}

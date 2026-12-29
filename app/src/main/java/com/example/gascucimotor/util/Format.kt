package com.example.gascucimotor.util

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Number): String =
    "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(value.toLong())

fun isEmail(s: String): Boolean = Regex("^\\S+@\\S+\\.\\S+$").matches(s)

fun isDigits(s: String): Boolean = s.isNotEmpty() && s.all { it.isDigit() }

fun isPositiveInt(s: String): Boolean = (s.toIntOrNull() ?: 0) > 0

fun statusLabel(status: String): String = when (status) {
    "menunggu" -> "Menunggu"
    "dicuci" -> "Dicuci"
    "selesai" -> "Selesai"
    "batal" -> "Batal"
    else -> status
}

package com.example.gascucimotor

import com.example.gascucimotor.util.formatRupiah
import com.example.gascucimotor.util.isEmail
import com.example.gascucimotor.util.isDigits
import com.example.gascucimotor.util.statusLabel
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for formatting and validation utilities in GasCuciMotor.
 */
class ExampleUnitTest {
    @Test
    fun testFormatRupiah() {
        assertEquals("Rp 50.000", formatRupiah(50000))
    }

    @Test
    fun testIsEmail() {
        assertTrue(isEmail("admin@gascruci.com"))
        assertFalse(isEmail("invalid-email"))
    }

    @Test
    fun testIsDigits() {
        assertTrue(isDigits("08123456789"))
        assertFalse(isDigits("08123abc"))
    }

    @Test
    fun testStatusLabel() {
        assertEquals("Selesai", statusLabel("selesai"))
        assertEquals("Menunggu", statusLabel("menunggu"))
    }
}

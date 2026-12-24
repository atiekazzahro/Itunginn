package com.kelompok.itungin

import com.kelompok.itungin.util.BillCalculator
import com.kelompok.itungin.util.NotifikasiHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BillCalculatorTest {

    @Test
    fun hitungPerOrang_habisDibagi_tidakDibulatkan() {
        val hasil = BillCalculator.hitungPerOrang(60_000L, 3)
        assertEquals(20_000L, hasil)
        assertFalse(BillCalculator.isDibulatkan(60_000L, 3, hasil))
    }

    @Test
    fun hitungPerOrang_tidakHabisDibagi_dibulatkanKeAtasKelipatan100() {
        val hasil = BillCalculator.hitungPerOrang(50_000L, 3)
        assertEquals(16_700L, hasil)
        assertTrue(BillCalculator.isDibulatkan(50_000L, 3, hasil))
    }

    @Test
    fun hitungPerOrang_inputTidakValid_mengembalikanNol() {
        assertEquals(0L, BillCalculator.hitungPerOrang(0L, 3))
        assertEquals(0L, BillCalculator.hitungPerOrang(-10_000L, 3))
        assertEquals(0L, BillCalculator.hitungPerOrang(50_000L, 0))
    }

    @Test
    fun formatRupiah_memformatPemisahRibuanDenganTitik() {
        assertEquals("Rp0", BillCalculator.formatRupiah(0L))
        assertEquals("Rp16.700", BillCalculator.formatRupiah(16_700L))
        assertEquals("Rp1.250.000", BillCalculator.formatRupiah(1_250_000L))
    }

    @Test
    fun formatProgres_menampilkanRingkasanSesuaiStatus() {
        assertEquals("0/3 Lunas", BillCalculator.formatProgres(0, 3))
        assertEquals("3/5 Lunas", BillCalculator.formatProgres(3, 5))
        assertEquals("Lunas Semua", BillCalculator.formatProgres(5, 5))
    }

    @Test
    fun formatPesanPengingat_sesuaiJumlahBelumBayar() {
        assertNull(NotifikasiHelper.formatPesanPengingat("Nongkrong Kopi", emptyList()))
        assertEquals(
            "Nongkrong Kopi: Bima belum bayar",
            NotifikasiHelper.formatPesanPengingat("Nongkrong Kopi", listOf("Bima"))
        )
        assertEquals(
            "Nongkrong Kopi: Bima & Rani belum bayar",
            NotifikasiHelper.formatPesanPengingat("Nongkrong Kopi", listOf("Bima", "Rani"))
        )
        assertEquals(
            "Nongkrong Kopi: Bima, Rani & Dito belum bayar",
            NotifikasiHelper.formatPesanPengingat("Nongkrong Kopi", listOf("Bima", "Rani", "Dito"))
        )
    }
}

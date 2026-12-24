package com.kelompok.itungin.util

object BillCalculator {

    /**
     * Menghitung patungan per orang dalam bilangan bulat Long.
     * Jika tidak habis dibagi rata, hasil dibulatkan ke atas ke kelipatan Rp100 terdekat
     * agar tidak terjadi kekurangan saat menagih.
     */
    fun hitungPerOrang(totalTagihan: Long, jumlahOrang: Int): Long {
        if (totalTagihan <= 0L || jumlahOrang <= 0) return 0L
        val jumlahLong = jumlahOrang.toLong()
        val murniKeAtas = (totalTagihan + jumlahLong - 1L) / jumlahLong
        return ((murniKeAtas + 99L) / 100L) * 100L
    }

    fun isDibulatkan(totalTagihan: Long, jumlahOrang: Int, hasilPerOrang: Long): Boolean {
        if (totalTagihan <= 0L || jumlahOrang <= 0 || hasilPerOrang <= 0L) return false
        return hasilPerOrang * jumlahOrang.toLong() != totalTagihan
    }

    fun formatRupiah(nominal: Long): String {
        val isNegative = nominal < 0L
        val digits = if (isNegative) nominal.toString().substring(1) else nominal.toString()
        val builder = StringBuilder()
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                builder.append('.')
            }
            builder.append(digits[i])
            count++
        }
        val formatted = builder.reverse().toString()
        return if (isNegative) "-Rp$formatted" else "Rp$formatted"
    }

    fun formatProgres(jumlahLunas: Int, jumlahOrang: Int): String {
        return if (jumlahOrang > 0 && jumlahLunas >= jumlahOrang) {
            "Lunas Semua"
        } else {
            "$jumlahLunas/$jumlahOrang Lunas"
        }
    }
}

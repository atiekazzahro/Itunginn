package com.kelompok.itungin.data

import androidx.room.ColumnInfo

data class BillSummary(
    val id: Int,
    val judul: String,
    @ColumnInfo(name = "total_tagihan")
    val totalTagihan: Long,
    @ColumnInfo(name = "jumlah_orang")
    val jumlahOrang: Int,
    @ColumnInfo(name = "hasil_per_orang")
    val hasilPerOrang: Long,
    @ColumnInfo(name = "jumlah_lunas")
    val jumlahLunas: Int
) {
    val isLunasSemua: Boolean
        get() = jumlahOrang > 0 && jumlahLunas >= jumlahOrang

    fun formatProgres(): String {
        return if (isLunasSemua) {
            "Lunas Semua"
        } else {
            "$jumlahLunas/$jumlahOrang Lunas"
        }
    }
}

package com.kelompok.itungin.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    @ColumnInfo(name = "total_tagihan")
    val totalTagihan: Long,
    @ColumnInfo(name = "jumlah_orang")
    val jumlahOrang: Int,
    @ColumnInfo(name = "hasil_per_orang")
    val hasilPerOrang: Long
)

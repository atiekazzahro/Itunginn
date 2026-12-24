package com.kelompok.itungin.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface BillDao {

    @Insert
    suspend fun insertBill(bill: BillEntity): Long

    @Insert
    suspend fun insertPesertaList(pesertaList: List<PesertaEntity>)

    @Transaction
    suspend fun insertBillWithPeserta(bill: BillEntity, namaPeserta: List<String>): Long {
        val billId = insertBill(bill).toInt()
        val pesertaList = namaPeserta.map { nama ->
            PesertaEntity(
                billId = billId,
                nama = nama,
                sudahBayar = false
            )
        }
        insertPesertaList(pesertaList)
        return billId.toLong()
    }

    @Query(
        """
        SELECT b.id,
               b.judul,
               b.total_tagihan,
               b.jumlah_orang,
               b.hasil_per_orang,
               COUNT(CASE WHEN p.sudah_bayar = 1 THEN 1 END) AS jumlah_lunas
        FROM bills b
        LEFT JOIN peserta p ON b.id = p.bill_id
        GROUP BY b.id
        ORDER BY b.id DESC
        """
    )
    suspend fun getAllBillSummaries(): List<BillSummary>

    @Query("SELECT * FROM bills WHERE id = :billId LIMIT 1")
    suspend fun getBillById(billId: Int): BillEntity?

    @Query("SELECT * FROM peserta WHERE bill_id = :billId ORDER BY id ASC")
    suspend fun getPesertaByBillId(billId: Int): List<PesertaEntity>

    @Update
    suspend fun updatePeserta(peserta: PesertaEntity)

    @Delete
    suspend fun deleteBill(bill: BillEntity)
}

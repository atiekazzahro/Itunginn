package com.kelompok.itungin.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.kelompok.itungin.R
import com.kelompok.itungin.data.AppDatabase
import com.kelompok.itungin.data.BillEntity
import com.kelompok.itungin.data.PesertaEntity
import com.kelompok.itungin.databinding.ActivityDetailBillBinding
import com.kelompok.itungin.util.BillCalculator
import com.kelompok.itungin.util.NotifikasiHelper
import kotlinx.coroutines.launch

class DetailBillActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBillBinding
    private val billDao by lazy { AppDatabase.getDatabase(this).billDao() }
    private lateinit var pesertaAdapter: PesertaAdapter

    private var billId: Int = -1
    private var currentBill: BillEntity? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            kirimNotifikasiBelumBayar()
        } else {
            Toast.makeText(
                this,
                R.string.msg_izin_notifikasi_ditolak,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBillBinding.inflate(layoutInflater)
        setContentView(binding.root)

        billId = intent.getIntExtra(EXTRA_BILL_ID, -1)
        if (billId == -1) {
            Toast.makeText(this, R.string.msg_tagihan_tidak_ditemukan, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        setupListeners()
        muatDetail()
    }

    private fun setupRecyclerView() {
        pesertaAdapter = PesertaAdapter { updatedPeserta ->
            simpanPerubahanPeserta(updatedPeserta)
        }
        binding.rvPeserta.apply {
            layoutManager = LinearLayoutManager(this@DetailBillActivity)
            adapter = pesertaAdapter
        }
    }

    private fun setupListeners() {
        binding.btnIngatkan.setOnClickListener {
            tanganiTombolIngatkan()
        }

        binding.btnHapusRiwayat.setOnClickListener {
            tampilkanDialogHapus()
        }

        binding.btnKembaliDetail.setOnClickListener {
            finish()
        }
    }

    private fun muatDetail() {
        lifecycleScope.launch {
            val bill = billDao.getBillById(billId)
            if (bill == null) {
                Toast.makeText(
                    this@DetailBillActivity,
                    R.string.msg_tagihan_tidak_ditemukan,
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }

            currentBill = bill
            val pesertaList = billDao.getPesertaByBillId(bill.id)

            binding.tvJudulDetail.text = bill.judul
            binding.tvTotalTagihanDetail.text = BillCalculator.formatRupiah(bill.totalTagihan)
            binding.tvJumlahOrangDetail.text = "${bill.jumlahOrang} orang"
            binding.tvHasilPerOrangDetail.text = BillCalculator.formatRupiah(bill.hasilPerOrang)

            val dibulatkan = BillCalculator.isDibulatkan(
                bill.totalTagihan,
                bill.jumlahOrang,
                bill.hasilPerOrang
            )
            binding.tvNotePembulatanDetail.visibility = if (dibulatkan) View.VISIBLE else View.GONE

            pesertaAdapter.submitList(pesertaList)
            updateBadgeProgres(pesertaList)
        }
    }

    private fun simpanPerubahanPeserta(updated: PesertaEntity) {
        lifecycleScope.launch {
            billDao.updatePeserta(updated)
            updateBadgeProgres(pesertaAdapter.getCurrentList())
        }
    }

    private fun updateBadgeProgres(pesertaList: List<PesertaEntity>) {
        val total = pesertaList.size
        val sudahBayar = pesertaList.count { it.sudahBayar }
        val isLunasSemua = total > 0 && sudahBayar >= total

        binding.tvBadgeProgresDetail.text = BillCalculator.formatProgres(sudahBayar, total)
        if (isLunasSemua) {
            binding.tvBadgeProgresDetail.setBackgroundResource(R.drawable.bg_badge_lunas)
            binding.tvBadgeProgresDetail.setTextColor(
                ContextCompat.getColor(this, R.color.badge_done_text)
            )
        } else {
            binding.tvBadgeProgresDetail.setBackgroundResource(R.drawable.bg_badge_progress)
            binding.tvBadgeProgresDetail.setTextColor(
                ContextCompat.getColor(this, R.color.badge_pending_text)
            )
        }
    }

    private fun tanganiTombolIngatkan() {
        val belumBayar = pesertaAdapter.getCurrentList().filter { !it.sudahBayar }
        if (belumBayar.isEmpty()) {
            Toast.makeText(this, R.string.msg_semua_lunas, Toast.LENGTH_SHORT).show()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotifikasiHelper.hasNotificationPermission(this)
        ) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            kirimNotifikasiBelumBayar()
        }
    }

    private fun kirimNotifikasiBelumBayar() {
        val bill = currentBill ?: return
        val namaBelumBayar = pesertaAdapter.getCurrentList()
            .filter { !it.sudahBayar }
            .map { it.nama }

        if (namaBelumBayar.isEmpty()) {
            Toast.makeText(this, R.string.msg_semua_lunas, Toast.LENGTH_SHORT).show()
            return
        }

        val terkirim = NotifikasiHelper.kirimPengingat(
            context = this,
            billId = bill.id,
            judul = bill.judul,
            namaBelumBayar = namaBelumBayar
        )

        val messageRes = if (terkirim) {
            R.string.msg_notifikasi_terkirim
        } else {
            R.string.msg_izin_notifikasi_ditolak
        }
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    private fun tampilkanDialogHapus() {
        val bill = currentBill ?: return
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_hapus_title)
            .setMessage(R.string.dialog_hapus_message)
            .setPositiveButton(R.string.dialog_hapus_ya) { _, _ ->
                lifecycleScope.launch {
                    billDao.deleteBill(bill)
                    Toast.makeText(
                        this@DetailBillActivity,
                        R.string.msg_tagihan_dihapus,
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
            .setNegativeButton(R.string.dialog_batal, null)
            .show()
    }

    companion object {
        const val EXTRA_BILL_ID = "extra_bill_id"
    }
}

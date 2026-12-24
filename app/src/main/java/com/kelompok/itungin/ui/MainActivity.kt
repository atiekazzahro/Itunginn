package com.kelompok.itungin.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.kelompok.itungin.R
import com.kelompok.itungin.data.AppDatabase
import com.kelompok.itungin.data.BillEntity
import com.kelompok.itungin.databinding.ActivityMainBinding
import com.kelompok.itungin.util.BillCalculator
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val billDao by lazy { AppDatabase.getDatabase(this).billDao() }
    private val daftarPesertaSementara = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState != null) {
            val savedPeserta = savedInstanceState.getStringArrayList(KEY_DAFTAR_PESERTA)
            if (savedPeserta != null) {
                daftarPesertaSementara.clear()
                daftarPesertaSementara.addAll(savedPeserta)
            }
        }

        setupListeners()
        renderDaftarPeserta()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_DAFTAR_PESERTA, daftarPesertaSementara)
    }

    private fun setupListeners() {
        binding.btnTambahPeserta.setOnClickListener {
            tambahPeserta()
        }

        binding.etNamaPeserta.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tambahPeserta()
                true
            } else {
                false
            }
        }

        binding.btnHitung.setOnClickListener {
            val valid = validasiInput() ?: return@setOnClickListener
            tampilkanHasil(valid.totalTagihan, valid.pesertaList.size)
        }

        binding.btnSimpan.setOnClickListener {
            val valid = validasiInput() ?: return@setOnClickListener
            simpanPatungan(valid)
        }

        binding.btnLihatRiwayat.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun tambahPeserta() {
        val nama = binding.etNamaPeserta.text?.toString()?.trim().orEmpty()
        if (nama.isEmpty()) {
            binding.tilNamaPeserta.error = getString(R.string.err_nama_kosong)
            return
        }

        binding.tilNamaPeserta.error = null
        daftarPesertaSementara.add(nama)
        binding.etNamaPeserta.text?.clear()
        renderDaftarPeserta()
    }

    private fun renderDaftarPeserta() {
        binding.chipGroupPeserta.removeAllViews()
        binding.tvJumlahPeserta.text = "${daftarPesertaSementara.size} orang"
        binding.tvPesertaKosong.visibility =
            if (daftarPesertaSementara.isEmpty()) View.VISIBLE else View.GONE

        daftarPesertaSementara.forEachIndexed { index, nama ->
            val chip = Chip(this).apply {
                text = nama
                isCloseIconVisible = true
                setOnCloseIconClickListener {
                    if (index in daftarPesertaSementara.indices) {
                        daftarPesertaSementara.removeAt(index)
                        renderDaftarPeserta()
                    }
                }
            }
            binding.chipGroupPeserta.addView(chip)
        }
    }

    private fun validasiInput(): ValidBillInput? {
        binding.tilJudul.error = null
        binding.tilTotalTagihan.error = null
        binding.tilNamaPeserta.error = null

        val judul = binding.etJudul.text?.toString()?.trim().orEmpty()
        val totalText = binding.etTotalTagihan.text?.toString()?.trim().orEmpty()
        val totalTagihan = totalText.toLongOrNull()

        var isValid = true

        if (judul.isEmpty()) {
            binding.tilJudul.error = getString(R.string.err_judul_kosong)
            isValid = false
        }

        if (totalTagihan == null || totalTagihan <= 0L) {
            binding.tilTotalTagihan.error = getString(R.string.err_total_tidak_valid)
            isValid = false
        }

        if (daftarPesertaSementara.isEmpty()) {
            binding.tilNamaPeserta.error = getString(R.string.err_peserta_kosong)
            Toast.makeText(this, R.string.err_peserta_kosong, Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (!isValid || totalTagihan == null) {
            return null
        }

        return ValidBillInput(
            judul = judul,
            totalTagihan = totalTagihan,
            pesertaList = daftarPesertaSementara.toList()
        )
    }

    private fun tampilkanHasil(totalTagihan: Long, jumlahOrang: Int): Long {
        val hasilPerOrang = BillCalculator.hitungPerOrang(totalTagihan, jumlahOrang)
        binding.tvHasilPerOrang.text = BillCalculator.formatRupiah(hasilPerOrang)
        val dibulatkan = BillCalculator.isDibulatkan(totalTagihan, jumlahOrang, hasilPerOrang)
        binding.tvInfoPembulatan.visibility = if (dibulatkan) View.VISIBLE else View.GONE
        return hasilPerOrang
    }

    private fun simpanPatungan(input: ValidBillInput) {
        val jumlahOrang = input.pesertaList.size
        val hasilPerOrang = tampilkanHasil(input.totalTagihan, jumlahOrang)
        val bill = BillEntity(
            judul = input.judul,
            totalTagihan = input.totalTagihan,
            jumlahOrang = jumlahOrang,
            hasilPerOrang = hasilPerOrang
        )

        binding.btnSimpan.isEnabled = false
        lifecycleScope.launch {
            try {
                billDao.insertBillWithPeserta(bill, input.pesertaList)
                Toast.makeText(
                    this@MainActivity,
                    R.string.msg_patungan_tersimpan,
                    Toast.LENGTH_SHORT
                ).show()
                resetForm()
            } finally {
                binding.btnSimpan.isEnabled = true
            }
        }
    }

    private fun resetForm() {
        binding.etJudul.text?.clear()
        binding.etTotalTagihan.text?.clear()
        binding.etNamaPeserta.text?.clear()
        binding.tilJudul.error = null
        binding.tilTotalTagihan.error = null
        binding.tilNamaPeserta.error = null
        daftarPesertaSementara.clear()
        renderDaftarPeserta()
        binding.tvHasilPerOrang.text = getString(R.string.default_rupiah)
        binding.tvInfoPembulatan.visibility = View.GONE
    }

    private data class ValidBillInput(
        val judul: String,
        val totalTagihan: Long,
        val pesertaList: List<String>
    )

    companion object {
        private const val KEY_DAFTAR_PESERTA = "key_daftar_peserta"
    }
}

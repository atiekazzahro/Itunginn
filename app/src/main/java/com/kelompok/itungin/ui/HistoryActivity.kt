package com.kelompok.itungin.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.kelompok.itungin.data.AppDatabase
import com.kelompok.itungin.databinding.ActivityHistoryBinding
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val billDao by lazy { AppDatabase.getDatabase(this).billDao() }
    private lateinit var billAdapter: BillAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        binding.btnKembali.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        muatRiwayat()
    }

    private fun setupRecyclerView() {
        billAdapter = BillAdapter { summary ->
            val intent = Intent(this, DetailBillActivity::class.java).apply {
                putExtra(DetailBillActivity.EXTRA_BILL_ID, summary.id)
            }
            startActivity(intent)
        }
        binding.rvRiwayat.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = billAdapter
        }
    }

    private fun muatRiwayat() {
        lifecycleScope.launch {
            val summaries = billDao.getAllBillSummaries()
            billAdapter.submitList(summaries)

            val kosong = summaries.isEmpty()
            binding.tvRiwayatKosong.visibility = if (kosong) View.VISIBLE else View.GONE
            binding.rvRiwayat.visibility = if (kosong) View.GONE else View.VISIBLE
        }
    }
}

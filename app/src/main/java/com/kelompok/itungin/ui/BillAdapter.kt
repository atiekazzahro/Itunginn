package com.kelompok.itungin.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kelompok.itungin.R
import com.kelompok.itungin.data.BillSummary
import com.kelompok.itungin.databinding.ItemBillBinding
import com.kelompok.itungin.util.BillCalculator

class BillAdapter(
    private val onItemClick: (BillSummary) -> Unit
) : ListAdapter<BillSummary, BillAdapter.BillViewHolder>(BillDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillViewHolder {
        val binding = ItemBillBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BillViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BillViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BillViewHolder(
        private val binding: ItemBillBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: BillSummary) {
            val context = binding.root.context
            binding.tvJudulItem.text = item.judul
            binding.tvNominalPerOrang.text = "${BillCalculator.formatRupiah(item.hasilPerOrang)} / orang"
            binding.tvInfoJumlah.text = "${item.jumlahOrang} peserta"

            binding.tvBadgeProgres.text = item.formatProgres()
            if (item.isLunasSemua) {
                binding.tvBadgeProgres.setBackgroundResource(R.drawable.bg_badge_lunas)
                binding.tvBadgeProgres.setTextColor(
                    ContextCompat.getColor(context, R.color.badge_done_text)
                )
            } else {
                binding.tvBadgeProgres.setBackgroundResource(R.drawable.bg_badge_progress)
                binding.tvBadgeProgres.setTextColor(
                    ContextCompat.getColor(context, R.color.badge_pending_text)
                )
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    private object BillDiffCallback : DiffUtil.ItemCallback<BillSummary>() {
        override fun areItemsTheSame(oldItem: BillSummary, newItem: BillSummary): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: BillSummary, newItem: BillSummary): Boolean {
            return oldItem == newItem
        }
    }
}

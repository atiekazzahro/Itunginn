package com.kelompok.itungin.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.kelompok.itungin.R
import com.kelompok.itungin.data.PesertaEntity
import com.kelompok.itungin.databinding.ItemPesertaBinding

class PesertaAdapter(
    private val onStatusChanged: (PesertaEntity) -> Unit
) : RecyclerView.Adapter<PesertaAdapter.PesertaViewHolder>() {

    private val items = mutableListOf<PesertaEntity>()

    fun submitList(newItems: List<PesertaEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun getCurrentList(): List<PesertaEntity> = items.toList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PesertaViewHolder {
        val binding = ItemPesertaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PesertaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PesertaViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class PesertaViewHolder(
        private val binding: ItemPesertaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(peserta: PesertaEntity) {
            // Lepas listener lama terlebih dahulu agar daur ulang View tidak memicu update salah
            binding.cbPeserta.setOnCheckedChangeListener(null)
            binding.cbPeserta.text = peserta.nama
            binding.cbPeserta.isChecked = peserta.sudahBayar
            updateBadgeStatus(peserta.sudahBayar)

            binding.cbPeserta.setOnCheckedChangeListener { _, isChecked ->
                val currentPos = bindingAdapterPosition
                if (currentPos == RecyclerView.NO_POSITION) return@setOnCheckedChangeListener
                val updated = items[currentPos].copy(sudahBayar = isChecked)
                items[currentPos] = updated
                updateBadgeStatus(isChecked)
                onStatusChanged(updated)
            }
        }

        private fun updateBadgeStatus(sudahBayar: Boolean) {
            val context = binding.root.context
            if (sudahBayar) {
                binding.tvStatusBayar.text = "Lunas"
                binding.tvStatusBayar.setBackgroundResource(R.drawable.bg_badge_lunas)
                binding.tvStatusBayar.setTextColor(
                    ContextCompat.getColor(context, R.color.badge_done_text)
                )
            } else {
                binding.tvStatusBayar.text = "Belum Bayar"
                binding.tvStatusBayar.setBackgroundResource(R.drawable.bg_badge_progress)
                binding.tvStatusBayar.setTextColor(
                    ContextCompat.getColor(context, R.color.badge_pending_text)
                )
            }
        }
    }
}

package com.example.myapplication.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.model.LabelPerawatan
import com.example.myapplication.databinding.ItemPanduanBinding

class PanduanAdapter(private var items: List<LabelPerawatan>) :
    RecyclerView.Adapter<PanduanAdapter.ViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newItems: List<LabelPerawatan>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun getItems(): List<LabelPerawatan> = items

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPanduanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class ViewHolder(private val binding: ItemPanduanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LabelPerawatan) {
            binding.tvNamaPanduan.text = item.nama
            binding.tvKodePanduan.text = item.kode
            binding.tvDeskripsiPanduan.text = item.deskripsi
            binding.tvKategoriPanduan.text = item.kategori.name.replace("_", " ")
            binding.ivPanduanIcon.setImageResource(item.iconResId)
        }
    }
}

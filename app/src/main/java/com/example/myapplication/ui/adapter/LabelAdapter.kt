package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.model.LabelPerawatan
import com.example.myapplication.databinding.ItemLabelPerawatanBinding

class LabelAdapter : ListAdapter<LabelPerawatan, LabelAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLabelPerawatanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemLabelPerawatanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LabelPerawatan) {
            binding.tvNamaLabel.text = item.nama
            binding.tvKodeLabel.text = item.kode
            binding.tvDeskripsiLabel.text = item.deskripsi
            binding.tvKategori.text = item.kategori.name.replace("_", " ")
            binding.ivLabelIcon.setImageResource(item.iconResId)
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<LabelPerawatan>() {
            override fun areItemsTheSame(a: LabelPerawatan, b: LabelPerawatan) = a.kode == b.kode
            override fun areContentsTheSame(a: LabelPerawatan, b: LabelPerawatan) = a == b
        }
    }
}

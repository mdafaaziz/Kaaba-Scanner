package com.example.myapplication.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.db.entity.DeteksiEntity
import com.example.myapplication.databinding.ItemRiwayatBinding
import com.example.myapplication.util.DateUtil
import com.example.myapplication.util.DeteksiEngine
import com.example.myapplication.util.ImageUtil

class RiwayatAdapter(
    private val onItemClick: (DeteksiEntity) -> Unit,
    private val onPrintClick: (DeteksiEntity) -> Unit,
    private val onDeleteClick: (DeteksiEntity) -> Unit,
    private val isAdmin: Boolean = true
) : ListAdapter<DeteksiEntity, RiwayatAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRiwayatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemRiwayatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DeteksiEntity) {
            binding.tvTanggal.text = DateUtil.formatFull(item.tanggal)

            val parsedLabels = DeteksiEngine.parseHasilDeteksi(item.hasilDeteksi)
            if (parsedLabels.isNotEmpty()) {
                binding.tvHasilKode.text = parsedLabels.joinToString(", ") { it.nama }
            } else {
                binding.tvHasilKode.text = "Kode: ${item.hasilDeteksi}"
            }

            binding.tvOcr.text = if (item.metodeOcr.startsWith("OCR:")) item.metodeOcr else "OCR: ${item.metodeOcr}"
            binding.tvSvm.text = if (item.metodeSvm.startsWith("SVM:")) item.metodeSvm else "SVM: ${item.metodeSvm}"

            val bitmap = ImageUtil.decodeSampledBitmap(item.imagePath, 160, 160)
            if (bitmap != null) {
                binding.ivThumbnail.setImageBitmap(bitmap)
                binding.ivThumbnail.visibility = View.VISIBLE
                binding.ivPlaceholder.visibility = View.GONE
            } else {
                binding.ivThumbnail.setImageDrawable(null)
                binding.ivThumbnail.visibility = View.GONE
                binding.ivPlaceholder.visibility = View.VISIBLE
            }

            binding.root.setOnClickListener { onItemClick(item) }
            binding.btnPrint.setOnClickListener { onPrintClick(item) }

            if (isAdmin) {
                binding.btnHapus.visibility = View.VISIBLE
                binding.btnHapus.setOnClickListener { onDeleteClick(item) }
            } else {
                binding.btnHapus.visibility = View.GONE
                binding.btnHapus.setOnClickListener(null)
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<DeteksiEntity>() {
            override fun areItemsTheSame(a: DeteksiEntity, b: DeteksiEntity) = a.id == b.id
            override fun areContentsTheSame(a: DeteksiEntity, b: DeteksiEntity) = a == b
        }
    }
}

package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.data.model.KategoriLabel
import com.example.myapplication.data.model.LabelPerawatan
import com.example.myapplication.databinding.DialogTambahSimbolBinding
import com.example.myapplication.databinding.FragmentPanduanBinding
import com.example.myapplication.ui.adapter.PanduanAdapter
import com.example.myapplication.util.DeteksiEngine
import com.example.myapplication.util.PdfGenerator
import com.example.myapplication.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PanduanFragment : Fragment() {

    private var _binding: FragmentPanduanBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PanduanAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentPanduanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val initialList = DeteksiEngine.getAllLabel(requireContext())
        adapter = PanduanAdapter(initialList)

        binding.rvPanduan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@PanduanFragment.adapter
        }

        updateTotalSimbol(initialList.size)

        val sessionManager = SessionManager(requireContext())
        val isAdmin = sessionManager.isAdmin()

        // Tombol Cetak PDF Katalog Simbol (dapat diakses oleh semua pengguna)
        binding.btnCetak.setOnClickListener {
            cetakKatalogSimbol()
        }

        // Tombol Tambah Simbol Baru (hanya untuk akun Administrator)
        binding.btnTambah.visibility = if (isAdmin) View.VISIBLE else View.GONE
        binding.btnTambah.setOnClickListener {
            if (sessionManager.isAdmin()) {
                showTambahSimbolDialog()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Hanya akun Administrator yang dapat menambahkan simbol",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateTotalSimbol(count: Int) {
        binding.tvTotalSimbol.text = getString(R.string.total_simbol_format, count)
    }

    private fun refreshData() {
        val updatedList = DeteksiEngine.getAllLabel(requireContext())
        adapter.updateData(updatedList)
        updateTotalSimbol(updatedList.size)
    }

    private fun cetakKatalogSimbol() {
        val items = adapter.getItems()
        if (items.isEmpty()) {
            Toast.makeText(requireContext(), "Tidak ada simbol untuk dicetak", Toast.LENGTH_SHORT).show()
            return
        }

        val sessionManager = SessionManager(requireContext())
        val operatorName = sessionManager.getUsername().ifEmpty { "Petugas Laundry" }

        Toast.makeText(requireContext(), "Menyiapkan berkas PDF...", Toast.LENGTH_SHORT).show()

        val pdfFile = PdfGenerator.generateKatalogSimbolPdf(
            context = requireContext(),
            labelList = items,
            operatorName = operatorName,
        )

        if ((pdfFile != null) && pdfFile.exists()) {
            PdfGenerator.showPdfActionDialog(
                context = requireContext(),
                pdfFile = pdfFile,
                jobName = "Katalog_Simbol_Perawatan_Kaaba"
            )
        } else {
            Toast.makeText(requireContext(), "Gagal membuat dokumen PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showTambahSimbolDialog() {
        val dialogBinding = DialogTambahSimbolBinding.inflate(LayoutInflater.from(requireContext()))
        var dialog: AlertDialog? = null

        // Opsi Kategori
        val kategoriOptions = listOf(
            "MENCUCI (Cuci Air)",
            "MEMUTIHKAN (Bleach)",
            "MENGERINGKAN (Pengering)",
            "MENYETRIKA (Setrika)",
            "PERAWATAN PROFESIONAL (Dry/Wet Clean)"
        )
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            kategoriOptions
        )
        dialogBinding.actKategori.setAdapter(spinnerAdapter)
        dialogBinding.actKategori.setText(kategoriOptions[0], false)

        // Hapus pesan error saat mengetik
        dialogBinding.etKode.doOnTextChanged { _, _, _, _ -> dialogBinding.tilKode.error = null }
        dialogBinding.etNama.doOnTextChanged { _, _, _, _ -> dialogBinding.tilNama.error = null }
        dialogBinding.etDeskripsi.doOnTextChanged { _, _, _, _ -> dialogBinding.tilDeskripsi.error = null }

        dialogBinding.btnBatal.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.btnSimpan.setOnClickListener {
            val kode = dialogBinding.etKode.text?.toString()?.trim() ?: ""
            val nama = dialogBinding.etNama.text?.toString()?.trim() ?: ""
            val deskripsi = dialogBinding.etDeskripsi.text?.toString()?.trim() ?: ""
            val kategoriSelected = dialogBinding.actKategori.text?.toString() ?: ""

            var isValid = true

            if (kode.isEmpty()) {
                dialogBinding.tilKode.error = "Kode simbol tidak boleh kosong"
                isValid = false
            }

            if (nama.isEmpty()) {
                dialogBinding.tilNama.error = "Nama simbol tidak boleh kosong"
                isValid = false
            }

            if (deskripsi.isEmpty()) {
                dialogBinding.tilDeskripsi.error = "Deskripsi tidak boleh kosong"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            // Tentukan Kategori & Ikon
            val kategori = when {
                kategoriSelected.startsWith("MEMUTIHKAN") -> KategoriLabel.MEMUTIHKAN
                kategoriSelected.startsWith("MENGERINGKAN") -> KategoriLabel.MENGERINGKAN
                kategoriSelected.startsWith("MENYETRIKA") -> KategoriLabel.MENYETRIKA
                kategoriSelected.startsWith("PERAWATAN") -> KategoriLabel.PERAWATAN_PROFESIONAL
                else -> KategoriLabel.MENCUCI
            }

            val iconResId = when (kategori) {
                KategoriLabel.MENCUCI -> R.drawable.ic_wash
                KategoriLabel.MEMUTIHKAN -> R.drawable.ic_bleach
                KategoriLabel.MENGERINGKAN -> R.drawable.ic_dry
                KategoriLabel.MENYETRIKA -> R.drawable.ic_iron
                KategoriLabel.PERAWATAN_PROFESIONAL -> R.drawable.ic_professional
            }

            val newLabel = LabelPerawatan(
                kode = kode.uppercase(),
                nama = nama,
                deskripsi = deskripsi,
                iconResId = iconResId,
                kategori = kategori
            )

            DeteksiEngine.addCustomLabel(requireContext(), newLabel)
            refreshData()

            Toast.makeText(
                requireContext(),
                "Simbol $kode ($nama) berhasil ditambahkan!",
                Toast.LENGTH_SHORT
            ).show()

            dialog?.dismiss()
        }

        dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

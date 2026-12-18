package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.FragmentRiwayatBinding
import com.example.myapplication.ui.adapter.RiwayatAdapter
import com.example.myapplication.ui.viewmodel.DeteksiViewModel
import com.example.myapplication.util.DeteksiEngine
import com.example.myapplication.util.PdfGenerator
import com.example.myapplication.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DeteksiViewModel by activityViewModels()
    private lateinit var riwayatAdapter: RiwayatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())
        val isAdmin = sessionManager.isAdmin()

        riwayatAdapter = RiwayatAdapter(
            onItemClick = { entity ->
                val detailSheet = DetailRiwayatBottomSheet.newInstance(entity)
                detailSheet.show(childFragmentManager, DetailRiwayatBottomSheet.TAG)
            },
            onPrintClick = { entity ->
                val labelList = DeteksiEngine.parseHasilDeteksi(entity.hasilDeteksi)
                val pdfFile = PdfGenerator.generatePdf(
                    context = requireContext(),
                    imagePath = entity.imagePath,
                    labelList = labelList,
                    ocrKonfidens = entity.metodeOcr,
                    svmKonfidens = entity.metodeSvm,
                    tanggal = entity.tanggal,
                    catatan = entity.catatan
                )
                if (pdfFile != null) {
                    PdfGenerator.showPdfActionDialog(
                        context = requireContext(),
                        pdfFile = pdfFile,
                        jobName = "Laporan_Deteksi_${entity.id}"
                    )
                } else {
                    Snackbar.make(binding.root, "Gagal membuat dokumen PDF", Snackbar.LENGTH_SHORT).show()
                }
            },
            onDeleteClick = { entity ->
                if (sessionManager.isAdmin()) {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Hapus Riwayat")
                        .setMessage("Hapus riwayat deteksi ini?")
                        .setPositiveButton("Hapus") { _, _ -> viewModel.hapusDeteksi(entity) }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            },
            isAdmin = isAdmin
        )

        binding.rvRiwayat.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = riwayatAdapter
        }

        viewModel.allDeteksi.observe(viewLifecycleOwner) { list ->
            riwayatAdapter.submitList(list)
            binding.tvKosong.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        // FAB Hapus Semua hanya tampil untuk Administrator
        binding.fabHapusSemua.visibility = if (isAdmin) View.VISIBLE else View.GONE
        binding.fabHapusSemua.setOnClickListener {
            if (sessionManager.isAdmin()) {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Hapus Semua Riwayat")
                    .setMessage("Semua riwayat deteksi akan dihapus permanen. Lanjutkan?")
                    .setPositiveButton("Ya, Hapus Semua") { _, _ -> viewModel.hapusSemua() }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }

        viewModel.snackbarMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                viewModel.clearSnackbar()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

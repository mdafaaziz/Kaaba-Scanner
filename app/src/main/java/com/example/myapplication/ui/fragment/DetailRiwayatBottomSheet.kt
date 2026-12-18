package com.example.myapplication.ui.fragment

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.data.db.entity.DeteksiEntity
import com.example.myapplication.databinding.BottomSheetDetailRiwayatBinding
import com.example.myapplication.ui.adapter.LabelAdapter
import com.example.myapplication.ui.viewmodel.DeteksiViewModel
import com.example.myapplication.util.DateUtil
import com.example.myapplication.util.DeteksiEngine
import com.example.myapplication.util.ImageUtil
import com.example.myapplication.util.PdfGenerator
import com.example.myapplication.util.SessionManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Date

class DetailRiwayatBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetDetailRiwayatBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DeteksiViewModel by activityViewModels()
    private lateinit var labelAdapter: LabelAdapter

    private var deteksiId: Long = 0
    private var imagePath: String = ""
    private var hasilDeteksi: String = ""
    private var metodeSvm: String = ""
    private var metodeOcr: String = ""
    private var catatan: String = ""
    private var tanggalMillis: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            deteksiId = it.getLong(ARG_ID)
            imagePath = it.getString(ARG_IMAGE_PATH, "")
            hasilDeteksi = it.getString(ARG_HASIL_DETEKSI, "")
            metodeSvm = it.getString(ARG_METODE_SVM, "-")
            metodeOcr = it.getString(ARG_METODE_OCR, "-")
            catatan = it.getString(ARG_CATATAN, "")
            tanggalMillis = it.getLong(ARG_TANGGAL, System.currentTimeMillis())
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<FrameLayout>(
                com.google.android.material.R.id.design_bottom_sheet
            )
            bottomSheet?.let { sheet ->
                val behavior = BottomSheetBehavior.from(sheet)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
            }
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetDetailRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        // Tanggal
        val tanggal = Date(tanggalMillis)
        binding.tvTanggalDetail.text = DateUtil.formatFull(tanggal)

        // Akurasi OCR & SVM
        binding.tvOcrDetail.text = if (metodeOcr.startsWith("OCR:")) metodeOcr else "OCR: $metodeOcr"
        binding.tvSvmDetail.text = if (metodeSvm.startsWith("SVM:")) metodeSvm else "SVM: $metodeSvm"

        // Gambar
        val bitmap = ImageUtil.decodeSampledBitmap(imagePath, 800, 800)
        if (bitmap != null) {
            binding.ivGambarDetail.setImageBitmap(bitmap)
            binding.ivGambarDetail.visibility = View.VISIBLE
            binding.layoutNoImage.visibility = View.GONE
        } else {
            binding.ivGambarDetail.visibility = View.GONE
            binding.layoutNoImage.visibility = View.VISIBLE
        }

        // Label Perawatan & Keterangan
        labelAdapter = LabelAdapter()
        binding.rvLabelDetail.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = labelAdapter
        }

        val labelList = DeteksiEngine.parseHasilDeteksi(hasilDeteksi)
        if (labelList.isNotEmpty()) {
            labelAdapter.submitList(labelList)
            binding.tvJumlahSimbol.text = "${labelList.size} Simbol"
            binding.tvEmptyLabel.visibility = View.GONE
            binding.rvLabelDetail.visibility = View.VISIBLE
        } else {
            binding.tvJumlahSimbol.text = "0 Simbol"
            binding.tvEmptyLabel.visibility = View.VISIBLE
            binding.rvLabelDetail.visibility = View.GONE
        }

        // Catatan
        if (catatan.isNotBlank()) {
            binding.layoutCatatan.visibility = View.VISIBLE
            binding.tvCatatanDetail.text = catatan
        } else {
            binding.layoutCatatan.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        val sessionManager = SessionManager(requireContext())
        val isAdmin = sessionManager.isAdmin()

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnTutup.setOnClickListener { dismiss() }

        binding.btnCetakDetail.setOnClickListener {
            cetakPdf()
        }

        binding.btnHapusDetail.visibility = if (isAdmin) View.VISIBLE else View.GONE
        if (isAdmin) {
            binding.btnHapusDetail.setOnClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Hapus Riwayat")
                    .setMessage("Hapus riwayat deteksi ini?")
                    .setPositiveButton("Hapus") { _, _ ->
                        val entity = DeteksiEntity(
                            id = deteksiId,
                            imagePath = imagePath,
                            hasilDeteksi = hasilDeteksi,
                            metodeSvm = metodeSvm,
                            metodeOcr = metodeOcr,
                            catatan = catatan,
                            tanggal = Date(tanggalMillis)
                        )
                        viewModel.hapusDeteksi(entity)
                        dismiss()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun cetakPdf() {
        val labelList = DeteksiEngine.parseHasilDeteksi(hasilDeteksi)
        val pdfFile = PdfGenerator.generatePdf(
            context = requireContext(),
            imagePath = imagePath,
            labelList = labelList,
            ocrKonfidens = metodeOcr,
            svmKonfidens = metodeSvm,
            tanggal = Date(tanggalMillis),
            catatan = catatan
        )

        if (pdfFile != null) {
            PdfGenerator.showPdfActionDialog(
                context = requireContext(),
                pdfFile = pdfFile,
                jobName = "Laporan_Deteksi_${deteksiId}_${System.currentTimeMillis()}"
            )
        } else {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Gagal")
                .setMessage("Gagal membuat dokumen PDF laporan deteksi.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "DetailRiwayatBottomSheet"

        private const val ARG_ID = "arg_id"
        private const val ARG_IMAGE_PATH = "arg_image_path"
        private const val ARG_HASIL_DETEKSI = "arg_hasil_deteksi"
        private const val ARG_METODE_SVM = "arg_metode_svm"
        private const val ARG_METODE_OCR = "arg_metode_ocr"
        private const val ARG_CATATAN = "arg_catatan"
        private const val ARG_TANGGAL = "arg_tanggal"

        fun newInstance(entity: DeteksiEntity): DetailRiwayatBottomSheet {
            val fragment = DetailRiwayatBottomSheet()
            fragment.arguments = Bundle().apply {
                putLong(ARG_ID, entity.id)
                putString(ARG_IMAGE_PATH, entity.imagePath)
                putString(ARG_HASIL_DETEKSI, entity.hasilDeteksi)
                putString(ARG_METODE_SVM, entity.metodeSvm)
                putString(ARG_METODE_OCR, entity.metodeOcr)
                putString(ARG_CATATAN, entity.catatan)
                putLong(ARG_TANGGAL, entity.tanggal.time)
            }
            return fragment
        }
    }
}

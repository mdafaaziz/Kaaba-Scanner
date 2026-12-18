package com.example.myapplication.ui.fragment

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.data.db.entity.DeteksiEntity
import com.example.myapplication.databinding.FragmentDeteksiBinding
import com.example.myapplication.ui.adapter.LabelAdapter
import com.example.myapplication.ui.viewmodel.DeteksiViewModel
import com.example.myapplication.util.DeteksiEngine
import com.example.myapplication.util.PdfGenerator
import com.google.android.material.snackbar.Snackbar
import org.json.JSONArray
import java.util.Date

class DeteksiFragment : Fragment() {

    private var _binding: FragmentDeteksiBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DeteksiViewModel by activityViewModels()
    private lateinit var labelAdapter: LabelAdapter
    private var capturedBitmap: Bitmap? = null

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) bukaKamera()
        else Snackbar.make(binding.root, "Izin kamera diperlukan", Snackbar.LENGTH_SHORT).show()
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            bitmap?.let { prosesGambar(it) }
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { u ->
            val bitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, u)
            prosesGambar(bitmap)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeteksiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        labelAdapter = LabelAdapter()
        binding.rvHasilLabel.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = labelAdapter
        }

        // Buttons
        binding.btnKamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) bukaKamera()
            else requestCameraPermission.launch(Manifest.permission.CAMERA)
        }

        binding.btnGaleri.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.btnDemo.setOnClickListener {
            val sampleBitmap = buatSampleBitmap()
            prosesGambar(sampleBitmap)
        }

        binding.btnSimpan.setOnClickListener {
            simpanHasil()
        }

        binding.btnCetak.setOnClickListener {
            cetakHasilPdf()
        }

        binding.btnUlang.setOnClickListener {
            resetUI()
        }

        // Observe
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            if (loading) {
                binding.groupHasil.visibility = View.GONE
            }
            binding.btnSimpan.isEnabled = !loading
            binding.btnCetak.isEnabled = !loading
        }

        viewModel.hasilDeteksi.observe(viewLifecycleOwner) { hasil ->
            if (hasil == null) return@observe
            if (hasil.sukses) {
                labelAdapter.submitList(hasil.labelList)
                binding.tvKonfidensOcr.text = "OCR: ${"%.1f".format(hasil.konfidensOcr * 100)}%"
                binding.tvKonfidensSvm.text = "SVM: ${"%.1f".format(hasil.konfidensSvm * 100)}%"
                binding.groupHasil.visibility = View.VISIBLE
                binding.tvError.visibility = View.GONE
            } else {
                binding.tvError.text = hasil.pesanError
                binding.tvError.visibility = View.VISIBLE
                binding.groupHasil.visibility = View.GONE
            }
        }

        viewModel.snackbarMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                viewModel.clearSnackbar()
            }
        }
    }

    private fun bukaKamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(intent)
    }

    private fun prosesGambar(bitmap: Bitmap) {
        capturedBitmap = bitmap
        binding.ivPreview.setImageBitmap(bitmap)
        binding.ivPreview.visibility = View.VISIBLE
        binding.tvPlaceholder.visibility = View.GONE
        viewModel.prosesDeteksi(bitmap)
    }

    private fun simpanHasil() {
        val hasil = viewModel.hasilDeteksi.value ?: return
        val imgPath = viewModel.savedImagePath.value?.takeIf { it.isNotBlank() }
            ?: capturedBitmap?.let { DeteksiEngine.saveBitmapToFile(requireContext(), it) }
            ?: ""
        val kodeLabelJson = JSONArray(hasil.labelList.map { it.kode }).toString()

        val entity = DeteksiEntity(
            imagePath = imgPath,
            hasilDeteksi = kodeLabelJson,
            metodeSvm = "${"%.1f".format(hasil.konfidensSvm * 100)}%",
            metodeOcr = "${"%.1f".format(hasil.konfidensOcr * 100)}%",
            tanggal = Date()
        )
        viewModel.simpanHasilDeteksi(entity)
    }

    private fun cetakHasilPdf() {
        val hasil = viewModel.hasilDeteksi.value ?: return
        if (!hasil.sukses || hasil.labelList.isEmpty()) {
            Snackbar.make(binding.root, "Tidak ada hasil deteksi untuk dicetak", Snackbar.LENGTH_SHORT).show()
            return
        }

        val ocrStr = "${"%.1f".format(hasil.konfidensOcr * 100)}%"
        val svmStr = "${"%.1f".format(hasil.konfidensSvm * 100)}%"
        val imgPath = viewModel.savedImagePath.value

        val pdfFile = PdfGenerator.generatePdf(
            context = requireContext(),
            imageBitmap = capturedBitmap,
            imagePath = imgPath,
            labelList = hasil.labelList,
            ocrKonfidens = ocrStr,
            svmKonfidens = svmStr,
            tanggal = Date()
        )

        if (pdfFile != null) {
            PdfGenerator.showPdfActionDialog(
                context = requireContext(),
                pdfFile = pdfFile,
                jobName = "Laporan_Deteksi_${System.currentTimeMillis()}"
            )
        } else {
            Snackbar.make(binding.root, "Gagal membuat dokumen PDF", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun resetUI() {
        capturedBitmap = null
        binding.ivPreview.visibility = View.GONE
        binding.tvPlaceholder.visibility = View.VISIBLE
        binding.groupHasil.visibility = View.GONE
        binding.tvError.visibility = View.GONE
        viewModel.clearHasilDeteksi()
        labelAdapter.submitList(emptyList())
    }

    private fun buatSampleBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(400, 240, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val bgPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
        }
        canvas.drawRect(0f, 0f, 400f, 240f, bgPaint)

        val borderPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.LTGRAY
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(12f, 12f, 388f, 228f, 16f, 16f, borderPaint)

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 24f
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        canvas.drawText("100% COTTON - WASH LABEL", 200f, 65f, textPaint)

        val symbolPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 34f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        canvas.drawText("W30   BL   DT   I2", 200f, 130f, symbolPaint)

        val subPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 18f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        canvas.drawText("MADE IN INDONESIA", 200f, 185f, subPaint)
        return bitmap
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

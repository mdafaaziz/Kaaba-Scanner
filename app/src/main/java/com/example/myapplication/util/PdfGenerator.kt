package com.example.myapplication.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.myapplication.data.model.KategoriLabel
import com.example.myapplication.data.model.LabelPerawatan
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 Width in points
    private const val PAGE_HEIGHT = 842  // A4 Height in points
    private const val MARGIN = 36f

    fun generatePdf(
        context: Context,
        imageBitmap: Bitmap? = null,
        imagePath: String? = null,
        labelList: List<LabelPerawatan>,
        ocrKonfidens: String,
        svmKonfidens: String,
        tanggal: Date = Date(),
        catatan: String = ""
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.BLACK
            strokeWidth = 1f
        }

        // ==========================================
        // 1. JUDUL LAPORAN (HEADER)
        // ==========================================
        paint.color = Color.BLACK
        paint.textSize = 15f
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("LAPORAN ANALISIS LABEL PAKAIAN", PAGE_WIDTH / 2f, 44f, paint)

        // Garis Ganda di Bawah Judul
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawLine(MARGIN, 52f, PAGE_WIDTH - MARGIN, 52f, paint)

        paint.strokeWidth = 0.8f
        canvas.drawLine(MARGIN, 55f, PAGE_WIDTH - MARGIN, 55f, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT

        // ==========================================
        // 2. BAGIAN FOTO & INFORMASI ANALISIS
        // ==========================================
        var currentY = 74f

        // Label judul foto
        paint.textSize = 11f
        paint.isFakeBoldText = true
        paint.color = Color.BLACK
        canvas.drawText("Foto Label Pakaian", MARGIN, currentY, paint)

        // Bingkai Foto
        val boxTop = currentY + 7f
        val boxWidth = 145f
        val boxHeight = 165f
        val boxRect = RectF(MARGIN, boxTop, MARGIN + boxWidth, boxTop + boxHeight)

        // Ambil dan gambar bitmap foto
        val bitmap = imageBitmap ?: ImageUtil.decodeSampledBitmap(imagePath, 500, 500)
        if (bitmap != null) {
            canvas.save()
            canvas.clipRect(boxRect)

            val scale = maxOf(boxWidth / bitmap.width.toFloat(), boxHeight / bitmap.height.toFloat())
            val drawW = bitmap.width * scale
            val drawH = bitmap.height * scale
            val drawLeft = MARGIN + (boxWidth - drawW) / 2f
            val drawTop = boxTop + (boxHeight - drawH) / 2f

            val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
            val dstRect = RectF(drawLeft, drawTop, drawLeft + drawW, drawTop + drawH)
            canvas.drawBitmap(bitmap, srcRect, dstRect, null)
            canvas.restore()
        } else {
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#F1F5F9")
            canvas.drawRect(boxRect, paint)

            paint.color = Color.parseColor("#94A3B8")
            paint.textSize = 9f
            paint.isFakeBoldText = false
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Foto tidak tersedia", boxRect.centerX(), boxRect.centerY(), paint)
            paint.textAlign = Paint.Align.LEFT
        }

        // Garis tepi bingkai foto
        strokePaint.color = Color.parseColor("#CCCCCC")
        strokePaint.strokeWidth = 1f
        canvas.drawRect(boxRect, strokePaint)

        // Informasi Analisis di sebelah kanan foto
        val infoX = MARGIN + boxWidth + 16f
        val localeId = Locale.forLanguageTag("id-ID")
        val sdfAnalisis = SimpleDateFormat("dd MMMM yyyy, HH:mm", localeId)
        val tglAnalisisStr = sdfAnalisis.format(tanggal)

        val ocrFormatted = formatPercent(ocrKonfidens)
        val svmFormatted = formatPercent(svmKonfidens)

        var infoY = boxTop + 14f
        val infoTextSize = 10.5f

        // Tanggal Analisis
        paint.color = Color.BLACK
        paint.textSize = infoTextSize
        paint.isFakeBoldText = true
        canvas.drawText("Tanggal Analisis: ", infoX, infoY, paint)
        val labelW1 = paint.measureText("Tanggal Analisis: ")
        paint.isFakeBoldText = false
        canvas.drawText(tglAnalisisStr, infoX + labelW1, infoY, paint)

        // Akurasi OCR
        infoY += 24f
        paint.isFakeBoldText = true
        canvas.drawText("Akurasi OCR: ", infoX, infoY, paint)
        val labelW2 = paint.measureText("Akurasi OCR: ")
        paint.isFakeBoldText = false
        canvas.drawText(ocrFormatted, infoX + labelW2, infoY, paint)

        // Akurasi SVM
        infoY += 24f
        paint.isFakeBoldText = true
        canvas.drawText("Akurasi SVM: ", infoX, infoY, paint)
        val labelW3 = paint.measureText("Akurasi SVM: ")
        paint.isFakeBoldText = false
        canvas.drawText(svmFormatted, infoX + labelW3, infoY, paint)

        // ==========================================
        // 3. JUDUL TABEL SIMBOL
        // ==========================================
        currentY = boxTop + boxHeight + 26f
        paint.color = Color.BLACK
        paint.textSize = 12.5f
        paint.isFakeBoldText = true
        canvas.drawText("Keterangan Label Terdeteksi (${labelList.size} Simbol)", MARGIN, currentY, paint)

        // ==========================================
        // 4. TABEL HASIL DETEKSI (GRID RESMI)
        // ==========================================
        val tableTop = currentY + 10f
        val tableWidth = PAGE_WIDTH - 2 * MARGIN

        val colNoW = 34f
        val colSimbolW = 66f
        val colKodeW = 48f
        val colKategoriW = 105f
        val colInstruksiW = 95f
        val colKeteranganW = tableWidth - (colNoW + colSimbolW + colKodeW + colKategoriW + colInstruksiW) // 175f

        val col0 = MARGIN
        val col1 = col0 + colNoW
        val col2 = col1 + colSimbolW
        val col3 = col2 + colKodeW
        val col4 = col3 + colKategoriW
        val col5 = col4 + colInstruksiW

        // Header Tabel
        val headerH = 24f
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#1B4F72") // Biru gelap resmi sesuai contoh
        canvas.drawRect(MARGIN, tableTop, MARGIN + tableWidth, tableTop + headerH, paint)

        // Garis tepi header
        strokePaint.color = Color.BLACK
        strokePaint.strokeWidth = 1f
        canvas.drawRect(MARGIN, tableTop, MARGIN + tableWidth, tableTop + headerH, strokePaint)

        // Garis vertikal antar kolom header
        canvas.drawLine(col1, tableTop, col1, tableTop + headerH, strokePaint)
        canvas.drawLine(col2, tableTop, col2, tableTop + headerH, strokePaint)
        canvas.drawLine(col3, tableTop, col3, tableTop + headerH, strokePaint)
        canvas.drawLine(col4, tableTop, col4, tableTop + headerH, strokePaint)
        canvas.drawLine(col5, tableTop, col5, tableTop + headerH, strokePaint)

        // Teks Header
        paint.color = Color.WHITE
        paint.textSize = 9.5f
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.CENTER
        val headerTextY = tableTop + 15.5f

        canvas.drawText("No.", col0 + colNoW / 2f, headerTextY, paint)
        canvas.drawText("Simbol", col1 + colSimbolW / 2f, headerTextY, paint)
        canvas.drawText("Kode", col2 + colKodeW / 2f, headerTextY, paint)
        canvas.drawText("Kategori", col3 + colKategoriW / 2f, headerTextY, paint)
        canvas.drawText("Instruksi", col4 + colInstruksiW / 2f, headerTextY, paint)
        canvas.drawText("Keterangan", col5 + colKeteranganW / 2f, headerTextY, paint)

        // Baris Isi Tabel
        var rowTop = tableTop + headerH
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8.5f
            color = Color.BLACK
        }

        labelList.forEachIndexed { index, label ->
            val instruksiLines = wrapText(label.nama, textPaint, colInstruksiW - 12f)
            val keteranganLines = wrapText(label.deskripsi, textPaint, colKeteranganW - 12f)

            val maxLines = maxOf(instruksiLines.size, keteranganLines.size)
            val rowH = maxOf(46f, maxLines * 11f + 16f)

            // Latar belakang putih
            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            canvas.drawRect(MARGIN, rowTop, MARGIN + tableWidth, rowTop + rowH, paint)

            // Garis bingkai luar baris
            strokePaint.color = Color.BLACK
            strokePaint.strokeWidth = 1f
            canvas.drawRect(MARGIN, rowTop, MARGIN + tableWidth, rowTop + rowH, strokePaint)

            // Garis vertikal antar kolom baris
            canvas.drawLine(col1, rowTop, col1, rowTop + rowH, strokePaint)
            canvas.drawLine(col2, rowTop, col2, rowTop + rowH, strokePaint)
            canvas.drawLine(col3, rowTop, col3, rowTop + rowH, strokePaint)
            canvas.drawLine(col4, rowTop, col4, rowTop + rowH, strokePaint)
            canvas.drawLine(col5, rowTop, col5, rowTop + rowH, strokePaint)

            val midY = rowTop + rowH / 2f - (textPaint.descent() + textPaint.ascent()) / 2f

            // 1. No
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.isFakeBoldText = false
            canvas.drawText("${index + 1}", col0 + colNoW / 2f, midY, textPaint)

            // 2. Simbol (Gambar Vector Drawable beresolusi tajam)
            val drawable = ContextCompat.getDrawable(context, label.iconResId)
            if (drawable != null) {
                val iconSize = 28
                val iconLeft = (col1 + (colSimbolW - iconSize) / 2f).toInt()
                val iconTop = (rowTop + (rowH - iconSize) / 2f).toInt()
                drawable.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
                drawable.setTint(Color.parseColor("#0284C7"))
                drawable.draw(canvas)
            }

            // 3. Kode
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(label.kode, col2 + colKodeW / 2f, midY, textPaint)

            // 4. Kategori
            canvas.drawText(label.kategori.name.replace("_", " "), col3 + colKategoriW / 2f, midY, textPaint)

            // 5. Instruksi
            textPaint.textAlign = Paint.Align.LEFT
            val instStartY = rowTop + (rowH - instruksiLines.size * 11f) / 2f + 9f
            instruksiLines.forEachIndexed { lineIdx, line ->
                canvas.drawText(line, col4 + 6f, instStartY + lineIdx * 11f, textPaint)
            }

            // 6. Keterangan
            val ketStartY = rowTop + (rowH - keteranganLines.size * 11f) / 2f + 9f
            keteranganLines.forEachIndexed { lineIdx, line ->
                canvas.drawText(line, col5 + 6f, ketStartY + lineIdx * 11f, textPaint)
            }

            rowTop += rowH
        }

        // Catatan Tambahan (jika ada)
        if (catatan.isNotBlank()) {
            rowTop += 12f
            paint.textAlign = Paint.Align.LEFT
            paint.color = Color.BLACK
            paint.textSize = 9.5f
            paint.isFakeBoldText = true
            canvas.drawText("Catatan Tambahan:", MARGIN, rowTop, paint)

            rowTop += 12f
            paint.textSize = 8.5f
            paint.isFakeBoldText = false
            val noteLines = wrapText(catatan, paint, tableWidth)
            noteLines.forEach { line ->
                canvas.drawText(line, MARGIN, rowTop, paint)
                rowTop += 11f
            }
        }

        // ==========================================
        // 5. FOOTER RESMI
        // ==========================================
        val footerY = PAGE_HEIGHT - 36f
        val sdfCetak = SimpleDateFormat("dd MMMM yyyy, HH:mm 'WIB'", localeId)
        val tglCetakStr = sdfCetak.format(Date())

        paint.color = Color.parseColor("#333333")
        paint.textSize = 8.5f
        paint.isFakeBoldText = false
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Dicetak pada: $tglCetakStr", MARGIN, footerY, paint)

        val pageText = "Halaman 1 dari 1"
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(pageText, PAGE_WIDTH - MARGIN, footerY, paint)

        pdfDocument.finishPage(page)

        // Simpan dokumen PDF ke cache
        val reportsDir = File(context.cacheDir, "reports").also { it.mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(tanggal)
        val file = File(reportsDir, "Laporan_Deteksi_$timeStamp.pdf")

        return try {
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            file
        } catch (_: Exception) {
            pdfDocument.close()
            null
        }
    }

    private fun formatPercent(raw: String): String {
        val clean = raw.replace("OCR:", "").replace("SVM:", "").replace("%", "").trim()
        val num = clean.replace(',', '.').toDoubleOrNull()
        return if (num != null) {
            String.format(Locale.forLanguageTag("id-ID"), "%.1f%%", num)
        } else {
            if (clean.endsWith("%")) clean else "$clean%"
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                if (currentLine.isNotEmpty()) lines.add(currentLine)
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine)
        return lines
    }

    fun generateKatalogSimbolPdf(
        context: Context,
        labelList: List<LabelPerawatan>,
        operatorName: String = "Petugas Laundry",
        tanggal: Date = Date()
    ): File? {
        val pdfDocument = PdfDocument()
        val localeId = Locale.forLanguageTag("id-ID")
        val sdfCetak = SimpleDateFormat("dd MMMM yyyy, HH:mm 'WIB'", localeId)
        val tglCetakStr = sdfCetak.format(tanggal)
        val sdfHariIni = SimpleDateFormat("dd MMMM yyyy", localeId)
        val tglHariIniStr = sdfHariIni.format(tanggal)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.BLACK
            strokeWidth = 0.8f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8.5f
            color = Color.BLACK
        }

        val tableWidth = PAGE_WIDTH - 2 * MARGIN
        val colNoW = 28f
        val colSimbolW = 48f
        val colKodeW = 46f
        val colKategoriW = 100f
        val colInstruksiW = 115f
        val colKeteranganW = tableWidth - (colNoW + colSimbolW + colKodeW + colKategoriW + colInstruksiW)

        val col0 = MARGIN
        val col1 = col0 + colNoW
        val col2 = col1 + colSimbolW
        val col3 = col2 + colKodeW
        val col4 = col3 + colKategoriW
        val col5 = col4 + colInstruksiW

        var pageIndex = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        fun drawPageHeader(isFirstPage: Boolean) {
            paint.textAlign = Paint.Align.CENTER
            if (isFirstPage) {
                paint.color = Color.parseColor("#0284C7")
                paint.textSize = 10f
                paint.isFakeBoldText = true
                canvas.drawText("KAABA COIN LAUNDRY", PAGE_WIDTH / 2f, 32f, paint)

                paint.color = Color.parseColor("#0F172A")
                paint.textSize = 14f
                paint.isFakeBoldText = true
                canvas.drawText("KATALOG & DAFTAR SIMBOL PERAWATAN PAKAIAN", PAGE_WIDTH / 2f, 48f, paint)

                paint.color = Color.parseColor("#64748B")
                paint.textSize = 8.5f
                paint.isFakeBoldText = false
                canvas.drawText("Standar Internasional ISO 3758 • Panduan Resmi Label Tekstil", PAGE_WIDTH / 2f, 60f, paint)

                paint.style = Paint.Style.STROKE
                paint.color = Color.parseColor("#0369A1")
                paint.strokeWidth = 1.8f
                canvas.drawLine(MARGIN, 67f, PAGE_WIDTH - MARGIN, 67f, paint)

                paint.strokeWidth = 0.8f
                paint.color = Color.parseColor("#94A3B8")
                canvas.drawLine(MARGIN, 70f, PAGE_WIDTH - MARGIN, 70f, paint)
                paint.style = Paint.Style.FILL
            } else {
                paint.color = Color.parseColor("#0F172A")
                paint.textSize = 11f
                paint.isFakeBoldText = true
                canvas.drawText("KATALOG SIMBOL PERAWATAN PAKAIAN (Lanjutan)", PAGE_WIDTH / 2f, 36f, paint)

                paint.style = Paint.Style.STROKE
                paint.color = Color.parseColor("#CBD5E1")
                paint.strokeWidth = 1f
                canvas.drawLine(MARGIN, 44f, PAGE_WIDTH - MARGIN, 44f, paint)
                paint.style = Paint.Style.FILL
            }
            paint.textAlign = Paint.Align.LEFT
        }

        fun drawTableHeader(topY: Float): Float {
            val headerH = 22f
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#1B4F72")
            canvas.drawRect(MARGIN, topY, MARGIN + tableWidth, topY + headerH, paint)

            strokePaint.color = Color.parseColor("#0C4A6E")
            strokePaint.strokeWidth = 1f
            canvas.drawRect(MARGIN, topY, MARGIN + tableWidth, topY + headerH, strokePaint)

            paint.color = Color.WHITE
            paint.textSize = 8.5f
            paint.isFakeBoldText = true

            val hTextY = topY + 14.5f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("NO", col0 + colNoW / 2f, hTextY, paint)
            canvas.drawText("SIMBOL", col1 + colSimbolW / 2f, hTextY, paint)
            canvas.drawText("KODE", col2 + colKodeW / 2f, hTextY, paint)
            canvas.drawText("KATEGORI", col3 + colKategoriW / 2f, hTextY, paint)
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("NAMA / INSTRUKSI", col4 + 6f, hTextY, paint)
            canvas.drawText("KETERANGAN PERAWATAN", col5 + 6f, hTextY, paint)

            return topY + headerH
        }

        fun drawPageFooter(pageNum: Int) {
            val footerY = PAGE_HEIGHT - 32f
            paint.color = Color.parseColor("#64748B")
            paint.textSize = 8f
            paint.isFakeBoldText = false
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Kaaba Coin Laundry • Petugas: $operatorName • $tglCetakStr", MARGIN, footerY, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Halaman $pageNum", PAGE_WIDTH - MARGIN, footerY, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        // Gambar header halaman pertama
        drawPageHeader(true)

        // ==========================================
        // 2. KOTAK STATISTIK & RINGKASAN SIMBOL
        // ==========================================
        val statsBoxTop = 78f
        val statsBoxH = 88f
        val statsBoxRect = RectF(MARGIN, statsBoxTop, MARGIN + tableWidth, statsBoxTop + statsBoxH)

        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#F8FAFC")
        canvas.drawRoundRect(statsBoxRect, 6f, 6f, paint)

        strokePaint.color = Color.parseColor("#CBD5E1")
        strokePaint.strokeWidth = 1f
        canvas.drawRoundRect(statsBoxRect, 6f, 6f, strokePaint)

        val bandRect = RectF(MARGIN, statsBoxTop, MARGIN + tableWidth, statsBoxTop + 20f)
        paint.color = Color.parseColor("#E2E8F0")
        canvas.drawRoundRect(bandRect, 6f, 6f, paint)
        canvas.drawRect(MARGIN, statsBoxTop + 10f, MARGIN + tableWidth, statsBoxTop + 20f, paint)

        paint.color = Color.parseColor("#1E293B")
        paint.textSize = 9f
        paint.isFakeBoldText = true
        canvas.drawText("RINGKASAN & STATISTIK SIMBOL", MARGIN + 10f, statsBoxTop + 14f, paint)

        val jmlMencuci = labelList.count { it.kategori == KategoriLabel.MENCUCI }
        val jmlMemutihkan = labelList.count { it.kategori == KategoriLabel.MEMUTIHKAN }
        val jmlMengeringkan = labelList.count { it.kategori == KategoriLabel.MENGERINGKAN }
        val jmlMenyetrika = labelList.count { it.kategori == KategoriLabel.MENYETRIKA }
        val jmlProf = labelList.count { it.kategori == KategoriLabel.PERAWATAN_PROFESIONAL }

        val leftX = MARGIN + 12f
        var sY = statsBoxTop + 36f

        paint.textSize = 8.5f
        paint.color = Color.parseColor("#475569")
        paint.isFakeBoldText = false
        canvas.drawText("Total Simbol:", leftX, sY, paint)
        paint.isFakeBoldText = true
        paint.color = Color.parseColor("#0284C7")
        paint.textSize = 10f
        canvas.drawText("${labelList.size} Simbol Terdaftar", leftX + 64f, sY, paint)

        sY += 16f
        paint.textSize = 8.5f
        paint.color = Color.parseColor("#475569")
        paint.isFakeBoldText = false
        canvas.drawText("Tanggal Cetak:", leftX, sY, paint)
        paint.color = Color.parseColor("#0F172A")
        paint.isFakeBoldText = true
        canvas.drawText(tglHariIniStr, leftX + 64f, sY, paint)

        sY += 16f
        paint.color = Color.parseColor("#475569")
        paint.isFakeBoldText = false
        canvas.drawText("Operator/Petugas:", leftX, sY, paint)
        paint.color = Color.parseColor("#0F172A")
        paint.isFakeBoldText = true
        canvas.drawText(operatorName, leftX + 78f, sY, paint)

        val midDivX = MARGIN + 230f
        strokePaint.color = Color.parseColor("#E2E8F0")
        canvas.drawLine(midDivX, statsBoxTop + 24f, midDivX, statsBoxTop + statsBoxH - 6f, strokePaint)

        val rightX = midDivX + 14f
        var rY = statsBoxTop + 34f
        paint.textSize = 8f
        paint.color = Color.parseColor("#1E293B")
        paint.isFakeBoldText = true
        canvas.drawText("Rincian Kategori:", rightX, rY, paint)

        val rightCol1 = rightX
        val rightCol2 = rightX + 130f

        rY += 14f
        paint.isFakeBoldText = false
        paint.color = Color.parseColor("#334155")
        canvas.drawText("• Mencuci (Wash): $jmlMencuci simbol", rightCol1, rY, paint)
        canvas.drawText("• Menyetrika (Iron): $jmlMenyetrika simbol", rightCol2, rY, paint)

        rY += 13f
        canvas.drawText("• Memutihkan (Bleach): $jmlMemutihkan simbol", rightCol1, rY, paint)
        canvas.drawText("• Perawatan Prof.: $jmlProf simbol", rightCol2, rY, paint)

        rY += 13f
        canvas.drawText("• Mengeringkan (Dry): $jmlMengeringkan simbol", rightCol1, rY, paint)

        // ==========================================
        // 3. TABEL SIMBOL (PAGINASI OTOMATIS)
        // ==========================================
        var currentY = statsBoxTop + statsBoxH + 12f
        currentY = drawTableHeader(currentY)

        labelList.forEachIndexed { index, label ->
            val instruksiLines = wrapText(label.nama, textPaint, colInstruksiW - 12f)
            val keteranganLines = wrapText(label.deskripsi, textPaint, colKeteranganW - 12f)
            val maxLines = maxOf(instruksiLines.size, keteranganLines.size)
            val rowH = maxOf(34f, maxLines * 11f + 14f)

            if (currentY + rowH > PAGE_HEIGHT - 55f) {
                drawPageFooter(pageIndex)
                pdfDocument.finishPage(page)

                pageIndex++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas

                drawPageHeader(false)
                currentY = drawTableHeader(52f)
            }

            paint.style = Paint.Style.FILL
            paint.color = if (index % 2 == 0) Color.WHITE else Color.parseColor("#F8FAFC")
            canvas.drawRect(MARGIN, currentY, MARGIN + tableWidth, currentY + rowH, paint)

            strokePaint.color = Color.parseColor("#CBD5E1")
            strokePaint.strokeWidth = 0.8f
            canvas.drawRect(MARGIN, currentY, MARGIN + tableWidth, currentY + rowH, strokePaint)

            canvas.drawLine(col1, currentY, col1, currentY + rowH, strokePaint)
            canvas.drawLine(col2, currentY, col2, currentY + rowH, strokePaint)
            canvas.drawLine(col3, currentY, col3, currentY + rowH, strokePaint)
            canvas.drawLine(col4, currentY, col4, currentY + rowH, strokePaint)
            canvas.drawLine(col5, currentY, col5, currentY + rowH, strokePaint)

            val midY = currentY + rowH / 2f - (textPaint.descent() + textPaint.ascent()) / 2f

            textPaint.textAlign = Paint.Align.CENTER
            textPaint.isFakeBoldText = false
            textPaint.color = Color.parseColor("#64748B")
            canvas.drawText("${index + 1}", col0 + colNoW / 2f, midY, textPaint)

            val drawable = ContextCompat.getDrawable(context, label.iconResId)
            if (drawable != null) {
                val iconSize = 22
                val iconLeft = (col1 + (colSimbolW - iconSize) / 2f).toInt()
                val iconTop = (currentY + (rowH - iconSize) / 2f).toInt()
                drawable.setBounds(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
                drawable.setTint(Color.parseColor("#0284C7"))
                drawable.draw(canvas)
            }

            textPaint.color = Color.parseColor("#0F172A")
            textPaint.isFakeBoldText = true
            canvas.drawText(label.kode, col2 + colKodeW / 2f, midY, textPaint)

            textPaint.isFakeBoldText = false
            textPaint.color = Color.parseColor("#0D9488")
            canvas.drawText(label.kategori.name.replace("_", " "), col3 + colKategoriW / 2f, midY, textPaint)

            textPaint.textAlign = Paint.Align.LEFT
            textPaint.color = Color.parseColor("#0F172A")
            textPaint.isFakeBoldText = true
            val instStartY = currentY + (rowH - instruksiLines.size * 11f) / 2f + 8.5f
            instruksiLines.forEachIndexed { lIdx, line ->
                canvas.drawText(line, col4 + 6f, instStartY + lIdx * 11f, textPaint)
            }

            textPaint.color = Color.parseColor("#334155")
            textPaint.isFakeBoldText = false
            val ketStartY = currentY + (rowH - keteranganLines.size * 11f) / 2f + 8.5f
            keteranganLines.forEachIndexed { lIdx, line ->
                canvas.drawText(line, col5 + 6f, ketStartY + lIdx * 11f, textPaint)
            }

            currentY += rowH
        }

        drawPageFooter(pageIndex)
        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").also { it.mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(tanggal)
        val file = File(reportsDir, "Katalog_Simbol_$timeStamp.pdf")

        return try {
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            file
        } catch (_: Exception) {
            pdfDocument.close()
            null
        }
    }

    fun printPdf(context: Context, pdfFile: File, jobName: String = "Laporan_Deteksi_Label") {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Layanan cetak tidak tersedia di perangkat", Toast.LENGTH_SHORT).show()
            return
        }

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                var input: FileInputStream? = null
                var output: FileOutputStream? = null
                try {
                    input = FileInputStream(pdfFile)
                    output = FileOutputStream(destination?.fileDescriptor)
                    val buf = ByteArray(2048)
                    var bytesRead: Int
                    while (input.read(buf).also { bytesRead = it } > 0) {
                        output.write(buf, 0, bytesRead)
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                } finally {
                    try { input?.close() } catch (_: Exception) {}
                    try { output?.close() } catch (_: Exception) {}
                }
            }
        }

        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun openPdf(context: Context, pdfFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka Laporan PDF dengan"))
        } catch (_: Exception) {
            Toast.makeText(context, "Tidak ada aplikasi pembaca PDF ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    fun sharePdf(context: Context, pdfFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Analisis Label Pakaian")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Laporan PDF via"))
        } catch (_: Exception) {
            Toast.makeText(context, "Gagal membagikan berkas PDF", Toast.LENGTH_SHORT).show()
        }
    }

    fun showPdfActionDialog(
        context: Context,
        pdfFile: File,
        jobName: String = "Laporan_Deteksi_Label"
    ) {
        val options = arrayOf(
            "🖨️ Cetak Dokumen (Print / Simpan PDF)",
            "📄 Buka Berkas PDF",
            "↗️ Bagikan Berkas PDF (WhatsApp / Email)"
        )

        MaterialAlertDialogBuilder(context)
            .setTitle("Hasil Laporan PDF")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> printPdf(context, pdfFile, jobName)
                    1 -> openPdf(context, pdfFile)
                    2 -> sharePdf(context, pdfFile)
                }
            }
            .setNegativeButton("Tutup", null)
            .show()
    }
}

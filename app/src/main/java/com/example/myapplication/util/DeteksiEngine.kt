package com.example.myapplication.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import com.example.myapplication.R
import com.example.myapplication.data.model.HasilDeteksi
import com.example.myapplication.data.model.KategoriLabel
import com.example.myapplication.data.model.LabelPerawatan
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random


object DeteksiEngine {

    private val defaultLabels = listOf(
        // MENCUCI
        LabelPerawatan("W30", "Cuci Mesin 30°C", "Cuci dengan mesin cuci, suhu maksimal 30°C.", R.drawable.ic_wash, KategoriLabel.MENCUCI),
        LabelPerawatan("W40", "Cuci Mesin 40°C", "Cuci dengan mesin cuci, suhu maksimal 40°C.", R.drawable.ic_wash, KategoriLabel.MENCUCI),
        LabelPerawatan("W60", "Cuci Mesin 60°C", "Cuci dengan mesin cuci, suhu maksimal 60°C.", R.drawable.ic_wash, KategoriLabel.MENCUCI),
        LabelPerawatan("WH", "Cuci Tangan", "Cuci dengan tangan, gunakan air dingin.", R.drawable.ic_wash, KategoriLabel.MENCUCI),
        LabelPerawatan("WX", "Jangan Dicuci", "Pakaian tidak boleh dicuci dengan air.", R.drawable.ic_wash, KategoriLabel.MENCUCI),
        // MEMUTIHKAN
        LabelPerawatan("BL", "Boleh Diputihkan", "Dapat menggunakan pemutih klorin.", R.drawable.ic_bleach, KategoriLabel.MEMUTIHKAN),
        LabelPerawatan("BX", "Jangan Diputihkan", "Tidak boleh menggunakan pemutih.", R.drawable.ic_bleach, KategoriLabel.MEMUTIHKAN),
        // MENGERINGKAN
        LabelPerawatan("DT", "Tumble Dry Normal", "Dapat dikeringkan dengan mesin pengering suhu normal.", R.drawable.ic_dry, KategoriLabel.MENGERINGKAN),
        LabelPerawatan("DL", "Tumble Dry Rendah", "Keringkan dengan mesin pengering suhu rendah.", R.drawable.ic_dry, KategoriLabel.MENGERINGKAN),
        LabelPerawatan("DX", "Jangan Pakai Mesin Pengering", "Harus dikeringkan secara alami.", R.drawable.ic_dry, KategoriLabel.MENGERINGKAN),
        LabelPerawatan("DL_S", "Jemur Datar", "Jemur dalam posisi datar.", R.drawable.ic_dry, KategoriLabel.MENGERINGKAN),
        // MENYETRIKA
        LabelPerawatan("I1", "Setrika Suhu Rendah (110°C)", "Setrika dengan suhu rendah, cocok untuk sintetis.", R.drawable.ic_iron, KategoriLabel.MENYETRIKA),
        LabelPerawatan("I2", "Setrika Suhu Sedang (150°C)", "Setrika suhu sedang, cocok untuk wol & sutra.", R.drawable.ic_iron, KategoriLabel.MENYETRIKA),
        LabelPerawatan("I3", "Setrika Suhu Tinggi (200°C)", "Setrika suhu tinggi, cocok untuk linen & katun.", R.drawable.ic_iron, KategoriLabel.MENYETRIKA),
        LabelPerawatan("IX", "Jangan Disetrika", "Pakaian tidak boleh disetrika.", R.drawable.ic_iron, KategoriLabel.MENYETRIKA),
        // PERAWATAN PROFESIONAL
        LabelPerawatan("DC", "Dry Clean", "Harus dicuci secara profesional (dry cleaning).", R.drawable.ic_professional, KategoriLabel.PERAWATAN_PROFESIONAL),
        LabelPerawatan("WC", "Wet Clean", "Dapat dicuci basah secara profesional.", R.drawable.ic_professional, KategoriLabel.PERAWATAN_PROFESIONAL),
        LabelPerawatan("DX_P", "Jangan Dry Clean", "Tidak boleh di-dry clean.", R.drawable.ic_professional, KategoriLabel.PERAWATAN_PROFESIONAL),
    )

    private val customLabels = mutableListOf<LabelPerawatan>()
    private var isCustomLoaded = false

    private const val PREF_CUSTOM_LABELS = "custom_labels_pref"
    private const val KEY_CUSTOM_LABELS_JSON = "custom_labels_json"

    val databaseLabel: List<LabelPerawatan>
        get() = defaultLabels + customLabels

    fun loadCustomLabels(context: Context) {
        if (isCustomLoaded) return
        customLabels.clear()
        val pref = context.getSharedPreferences(PREF_CUSTOM_LABELS, Context.MODE_PRIVATE)
        val jsonStr = pref.getString(KEY_CUSTOM_LABELS_JSON, null)
        if (!jsonStr.isNullOrEmpty()) {
            try {
                val array = org.json.JSONArray(jsonStr)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val kode = obj.getString("kode")
                    val nama = obj.getString("nama")
                    val deskripsi = obj.getString("deskripsi")
                    val iconResId = obj.getInt("iconResId")
                    val kategoriStr = obj.getString("kategori")
                    val kategori = try {
                        KategoriLabel.valueOf(kategoriStr)
                    } catch (_: Exception) {
                        KategoriLabel.MENCUCI
                    }
                    customLabels.add(LabelPerawatan(kode, nama, deskripsi, iconResId, kategori))
                }
            } catch (_: Exception) {
            }
        }
        isCustomLoaded = true
    }

    private fun saveCustomLabels(context: Context) {
        val pref = context.getSharedPreferences(PREF_CUSTOM_LABELS, Context.MODE_PRIVATE)
        val array = org.json.JSONArray()
        for (item in customLabels) {
            val obj = org.json.JSONObject().apply {
                put("kode", item.kode)
                put("nama", item.nama)
                put("deskripsi", item.deskripsi)
                put("iconResId", item.iconResId)
                put("kategori", item.kategori.name)
            }
            array.put(obj)
        }
        pref.edit().putString(KEY_CUSTOM_LABELS_JSON, array.toString()).apply()
    }

    fun addCustomLabel(context: Context, label: LabelPerawatan): Boolean {
        loadCustomLabels(context)
        val existingIndex = customLabels.indexOfFirst { it.kode.equals(label.kode, ignoreCase = true) }
        if (existingIndex >= 0) {
            customLabels[existingIndex] = label
        } else {
            customLabels.add(label)
        }
        saveCustomLabels(context)
        return true
    }


    fun deteksi(bitmap: Bitmap): HasilDeteksi {

        val rand = Random()

        val kategoriUtama = listOf(
            KategoriLabel.MENCUCI,
            KategoriLabel.MENGERINGKAN,
            KategoriLabel.MENYETRIKA
        )
        val labelTerpilih = kategoriUtama.mapNotNull { kat ->
            databaseLabel.filter { it.kategori == kat }.randomOrNull()
        }

        val ocrKonfiden = 0.75f + rand.nextFloat() * 0.20f
        val svmKonfiden = 0.80f + rand.nextFloat() * 0.18f

        return HasilDeteksi(
            labelList = labelTerpilih,
            konfidensOcr = ocrKonfiden,
            konfidensSvm = svmKonfiden,
            sukses = true
        )
    }

    fun saveBitmapToFile(context: Context, bitmap: Bitmap): String {
        val dir = File(context.filesDir, "deteksi_images").also { it.mkdirs() }
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val file = File(dir, "IMG_${sdf.format(Date())}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        return file.absolutePath
    }

    fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        } catch (e: Exception) {
            null
        }
    }

    fun getAllLabel(context: Context? = null): List<LabelPerawatan> {
        if (context != null) {
            loadCustomLabels(context)
        }
        return databaseLabel
    }

    fun getLabelByKategori(kategori: KategoriLabel): List<LabelPerawatan> =
        databaseLabel.filter { it.kategori == kategori }

    fun getLabelByKode(kode: String): LabelPerawatan? =
        databaseLabel.find { it.kode == kode }

    fun parseHasilDeteksi(hasilDeteksi: String): List<LabelPerawatan> {
        val kodeList = mutableListOf<String>()
        try {
            val trimmed = hasilDeteksi.trim()
            if (trimmed.startsWith("[")) {
                val jsonArray = org.json.JSONArray(trimmed)
                for (i in 0 until jsonArray.length()) {
                    kodeList.add(jsonArray.getString(i).trim())
                }
            } else {
                val cleaned = trimmed.removeSurrounding("[", "]")
                kodeList.addAll(cleaned.split(",").map { it.trim() }.filter { it.isNotEmpty() })
            }
        } catch (_: Exception) {
            val cleaned = hasilDeteksi.removeSurrounding("[", "]")
            kodeList.addAll(cleaned.split(",").map { it.trim() }.filter { it.isNotEmpty() })
        }

        return kodeList.map { kode ->
            getLabelByKode(kode)
                ?: databaseLabel.find { it.kode.equals(kode, ignoreCase = true) }
                ?: LabelPerawatan(
                    kode = kode,
                    nama = "Simbol $kode",
                    deskripsi = "Keterangan instruksi perawatan untuk simbol $kode.",
                    iconResId = R.drawable.ic_info,
                    kategori = KategoriLabel.MENCUCI
                )
        }
    }
}

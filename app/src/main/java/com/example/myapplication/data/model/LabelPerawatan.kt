package com.example.myapplication.data.model

data class LabelPerawatan(
    val kode: String,
    val nama: String,
    val deskripsi: String,
    val iconResId: Int,
    val kategori: KategoriLabel
)

enum class KategoriLabel {
    MENCUCI,
    MEMUTIHKAN,
    MENGERINGKAN,
    MENYETRIKA,
    PERAWATAN_PROFESIONAL
}

package com.example.myapplication.data.model

data class HasilDeteksi(
    val labelList: List<LabelPerawatan>,
    val konfidensOcr: Float,
    val konfidensSvm: Float,
    val pesanError: String? = null,
    val sukses: Boolean = true
)

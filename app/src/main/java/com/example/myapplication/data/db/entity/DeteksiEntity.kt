package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "riwayat_deteksi")
data class DeteksiEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imagePath: String,
    val hasilDeteksi: String,
    val metodeSvm: String,
    val metodeOcr: String,
    val catatan: String = "",
    val tanggal: Date = Date()
)

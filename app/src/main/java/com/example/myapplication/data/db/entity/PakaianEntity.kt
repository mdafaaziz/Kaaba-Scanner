package com.example.myapplication.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "pakaian")
data class PakaianEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val namaPakaian: String,
    val pemilik: String,
    val deskripsi: String = "",
    val imagePath: String = "",
    val instruksiPerawatan: String = "",   // JSON string of care instructions
    val tanggalMasuk: Date = Date()
)

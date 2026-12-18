package com.example.myapplication.data.repository

import androidx.lifecycle.LiveData
import com.example.myapplication.data.db.dao.DeteksiDao
import com.example.myapplication.data.db.entity.DeteksiEntity

class DeteksiRepository(private val dao: DeteksiDao) {

    val allDeteksi: LiveData<List<DeteksiEntity>> = dao.getAllDeteksi()

    suspend fun insert(deteksi: DeteksiEntity): Long = dao.insert(deteksi)

    suspend fun delete(deteksi: DeteksiEntity) = dao.delete(deteksi)

    suspend fun deleteAll() = dao.deleteAll()

    suspend fun getById(id: Long): DeteksiEntity? = dao.getDeteksiById(id)

    suspend fun getCount(): Int = dao.getCount()
}

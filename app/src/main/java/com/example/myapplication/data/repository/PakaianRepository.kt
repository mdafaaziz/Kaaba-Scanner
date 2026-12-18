package com.example.myapplication.data.repository

import androidx.lifecycle.LiveData
import com.example.myapplication.data.db.dao.PakaianDao
import com.example.myapplication.data.db.entity.PakaianEntity

class PakaianRepository(private val dao: PakaianDao) {

    val allPakaian: LiveData<List<PakaianEntity>> = dao.getAllPakaian()

    suspend fun insert(pakaian: PakaianEntity): Long = dao.insert(pakaian)

    suspend fun update(pakaian: PakaianEntity) = dao.update(pakaian)

    suspend fun delete(pakaian: PakaianEntity) = dao.delete(pakaian)

    suspend fun getById(id: Long): PakaianEntity? = dao.getPakaianById(id)

    fun search(query: String): LiveData<List<PakaianEntity>> = dao.searchPakaian(query)

    suspend fun getCount(): Int = dao.getCount()
}

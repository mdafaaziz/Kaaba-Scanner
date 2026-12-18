package com.example.myapplication.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.data.db.entity.PakaianEntity

@Dao
interface PakaianDao {
    @Query("SELECT * FROM pakaian ORDER BY tanggalMasuk DESC")
    fun getAllPakaian(): LiveData<List<PakaianEntity>>

    @Query("SELECT * FROM pakaian WHERE id = :id")
    suspend fun getPakaianById(id: Long): PakaianEntity?

    @Query("SELECT * FROM pakaian WHERE namaPakaian LIKE '%' || :query || '%' OR pemilik LIKE '%' || :query || '%'")
    fun searchPakaian(query: String): LiveData<List<PakaianEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pakaian: PakaianEntity): Long

    @Update
    suspend fun update(pakaian: PakaianEntity)

    @Delete
    suspend fun delete(pakaian: PakaianEntity)

    @Query("SELECT COUNT(*) FROM pakaian")
    suspend fun getCount(): Int
}

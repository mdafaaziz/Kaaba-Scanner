package com.example.myapplication.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.myapplication.data.db.entity.DeteksiEntity

@Dao
interface DeteksiDao {
    @Query("SELECT * FROM riwayat_deteksi ORDER BY tanggal DESC")
    fun getAllDeteksi(): LiveData<List<DeteksiEntity>>

    @Query("SELECT * FROM riwayat_deteksi WHERE id = :id")
    suspend fun getDeteksiById(id: Long): DeteksiEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deteksi: DeteksiEntity): Long

    @Delete
    suspend fun delete(deteksi: DeteksiEntity)

    @Query("DELETE FROM riwayat_deteksi")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM riwayat_deteksi")
    suspend fun getCount(): Int
}

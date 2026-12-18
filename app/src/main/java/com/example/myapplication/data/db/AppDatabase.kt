package com.example.myapplication.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myapplication.data.db.dao.DeteksiDao
import com.example.myapplication.data.db.dao.PakaianDao
import com.example.myapplication.data.db.entity.DeteksiEntity
import com.example.myapplication.data.db.entity.PakaianEntity

@Database(
    entities = [DeteksiEntity::class, PakaianEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun deteksiDao(): DeteksiDao
    abstract fun pakaianDao(): PakaianDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "laundry_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

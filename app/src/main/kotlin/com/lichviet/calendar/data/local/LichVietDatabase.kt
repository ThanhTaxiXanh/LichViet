package com.lichviet.calendar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EventEntity::class, WeatherCacheEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LichVietDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {
        @Volatile
        private var instance: LichVietDatabase? = null

        fun get(context: Context): LichVietDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                LichVietDatabase::class.java,
                "lichviet.db",
            ).build().also { instance = it }
        }
    }
}

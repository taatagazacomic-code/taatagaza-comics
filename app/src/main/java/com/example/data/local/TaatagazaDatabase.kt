package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ComicEntity::class,
        BookmarkEntity::class,
        ReadingProgressEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class TaatagazaDatabase : RoomDatabase() {
    abstract fun dao(): TaatagazaDao

    companion object {
        @Volatile
        private var instance: TaatagazaDatabase? = null

        fun getInstance(context: Context): TaatagazaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaatagazaDatabase::class.java,
                    "taatagaza_local.db",
                ).build().also { instance = it }
            }
        }
    }
}

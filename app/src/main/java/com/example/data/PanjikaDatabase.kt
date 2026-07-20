package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PanjikaNote::class], version = 1, exportSchema = false)
abstract class PanjikaDatabase : RoomDatabase() {
    abstract fun panjikaNoteDao(): PanjikaNoteDao

    companion object {
        @Volatile
        private var INSTANCE: PanjikaDatabase? = null

        fun getDatabase(context: Context): PanjikaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PanjikaDatabase::class.java,
                    "panjika_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

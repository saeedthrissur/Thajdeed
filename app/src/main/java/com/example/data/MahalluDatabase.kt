package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Family::class,
        Member::class,
        RegistryRecord::class,
        FinancialTransaction::class,
        MeetingRecord::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MahalluDatabase : RoomDatabase() {
    abstract fun mahalluDao(): MahalluDao

    companion object {
        @Volatile
        private var INSTANCE: MahalluDatabase? = null

        fun getDatabase(context: Context): MahalluDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MahalluDatabase::class.java,
                    "mahallu_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

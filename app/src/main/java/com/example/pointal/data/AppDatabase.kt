package com.example.pointal.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HomeAppEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun homeAppDao(): HomeAppDao

    companion object {
        @Volatile
        private var privateInstance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            privateInstance ?: synchronized(this) {
                val instance =
                    Room
                        .databaseBuilder(
                            context.applicationContext,
                            AppDatabase::class.java,
                            "app_database",
                        ).fallbackToDestructiveMigration()
                        .build()
                privateInstance = instance
                instance
            }
    }
}

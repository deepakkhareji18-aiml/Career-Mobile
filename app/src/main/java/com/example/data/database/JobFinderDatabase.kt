package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.UserProfile
import com.example.data.model.JobMatch

@Database(entities = [UserProfile::class, JobMatch::class], version = 1, exportSchema = false)
abstract class JobFinderDatabase : RoomDatabase() {
    abstract fun jobFinderDao(): JobFinderDao

    companion object {
        @Volatile
        private var INSTANCE: JobFinderDatabase? = null

        fun getDatabase(context: Context): JobFinderDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JobFinderDatabase::class.java,
                    "job_finder_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

package com.example.tasksocial.core.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.tasksocial.core.data.local.database.dao.PomodoroDao
import com.example.tasksocial.core.data.local.database.dao.TaskDao
import com.example.tasksocial.core.data.local.database.dao.UserDao
import com.example.tasksocial.core.data.local.database.entities.PomodoroEntity
import com.example.tasksocial.core.data.local.database.entities.TaskEntity
import com.example.tasksocial.core.data.local.database.entities.UserEntity

@Database(
    entities = [UserEntity::class, TaskEntity::class, PomodoroEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
    abstract fun pomodoroDao(): PomodoroDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tasksocial_database"
                )
                    .fallbackToDestructiveMigration() // For development - remove in production
                    .allowMainThreadQueries() // For development - remove in production
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

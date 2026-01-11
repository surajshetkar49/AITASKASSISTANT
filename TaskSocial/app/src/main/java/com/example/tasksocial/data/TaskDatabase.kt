package com.example.tasksocial.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        private val instances = mutableMapOf<String, TaskDatabase>()

        fun getDatabase(context: Context, userId: String): TaskDatabase {
            return instances[userId] ?: synchronized(this) {
                instances.getOrPut(userId) {
                    buildDatabase(context, userId)
                }
            }
        }

        private fun buildDatabase(context: Context, userId: String): TaskDatabase {
            val dbName = "task_database_$userId"
            return Room.databaseBuilder(
                context.applicationContext,
                TaskDatabase::class.java,
                dbName
            ).build()
        }

        fun closeDatabase(userId: String) {
            instances[userId]?.let {
                if (it.isOpen) {
                    it.close()
                }
                instances.remove(userId)
            }
        }

        fun deleteDatabase(context: Context, userId: String) {
            val dbName = "task_database_$userId"
            closeDatabase(userId)
            context.deleteDatabase(dbName)
        }
    }
}

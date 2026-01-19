package com.example.tasksocial.core.data.local.database

import android.content.Context
import com.example.tasksocial.core.data.local.repository.LocalPomodoroRepository
import com.example.tasksocial.core.data.local.repository.LocalTaskRepository
import com.example.tasksocial.core.data.local.repository.LocalUserRepository

object DatabaseProvider {
    @Volatile
    private var database: AppDatabase? = null
    @Volatile
    private var userRepository: LocalUserRepository? = null
    @Volatile
    private var taskRepository: LocalTaskRepository? = null
    @Volatile
    private var pomodoroRepository: LocalPomodoroRepository? = null
    
    fun initialize(context: Context) {
        if (database == null) {
            synchronized(this) {
                if (database == null) {
                    database = AppDatabase.getDatabase(context)
                    userRepository = LocalUserRepository(database!!)
                    taskRepository = LocalTaskRepository(database!!)
                    pomodoroRepository = LocalPomodoroRepository(database!!)
                }
            }
        }
    }
    
    fun getUserRepository(): LocalUserRepository {
        return userRepository ?: throw IllegalStateException("Database not initialized. Call DatabaseProvider.initialize(context) first.")
    }
    
    fun getTaskRepository(): LocalTaskRepository {
        return taskRepository ?: throw IllegalStateException("Database not initialized. Call DatabaseProvider.initialize(context) first.")
    }
    
    fun getPomodoroRepository(): LocalPomodoroRepository {
        return pomodoroRepository ?: throw IllegalStateException("Database not initialized. Call DatabaseProvider.initialize(context) first.")
    }
}

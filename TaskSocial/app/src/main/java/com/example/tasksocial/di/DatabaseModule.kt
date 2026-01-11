package com.example.tasksocial.di

import android.content.Context
import com.example.tasksocial.core.auth.AuthManager
import com.example.tasksocial.data.TaskDao
import com.example.tasksocial.data.TaskDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(ActivityRetainedComponent::class)
object DatabaseModule {

    @Provides
    fun provideTaskDatabase(@ApplicationContext context: Context): TaskDatabase {
        val userId = AuthManager.getCurrentUser()?.id ?: "guest_user"
        return TaskDatabase.getDatabase(context, userId)
    }

    @Provides
    fun provideTaskDao(taskDatabase: TaskDatabase): TaskDao {
        return taskDatabase.taskDao()
    }

    @Provides
    fun provideTaskRepository(taskDao: TaskDao): com.example.tasksocial.features.task_panel.data.TaskRepository {
        return com.example.tasksocial.features.task_panel.data.TaskRepository(taskDao)
    }
}

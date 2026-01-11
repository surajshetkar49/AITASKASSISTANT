package com.example.aitaskassistant.repository

import com.example.tasksocial.data.TaskDao
import com.example.tasksocial.data.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Repository for handling data operations on tasks.
 * It abstracts the data source from the rest of the app and provides a clean API for data access.
 * This repository is responsible for local database operations and relies on SyncRepository for cloud sync.
 *
 * @param taskDao The Data Access Object for the local Room database.
 */
class TaskRepository @Inject constructor(private val taskDao: TaskDao) {

    /**
     * Retrieves a real-time stream of all tasks from the local database.
     * The returned Flow will automatically update the UI whenever the data changes.
     *
     * @return A Flow emitting a list of all tasks.
     */
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    /**
     * Adds a new task to the local database.
     * The task is marked as not synced, so the SyncRepository can upload it later.
     *
     * @param task The task to be added.
     */
    suspend fun addTask(task: Task) {
        withContext(Dispatchers.IO) {
            // Set the last updated timestamp and mark as not synced
            task.updatedAt = System.currentTimeMillis()
            task.isSynced = false
            taskDao.insertTask(task)
        }
    }

    /**
     * Updates an existing task in the local database.
     * The task is marked as not synced to trigger an update to the cloud by the SyncRepository.
     *
     * @param task The task to be updated.
     */
    suspend fun updateTask(task: Task) {
        withContext(Dispatchers.IO) {
            // Update the timestamp and mark as not synced
            task.updatedAt = System.currentTimeMillis()
            task.isSynced = false
            taskDao.updateTask(task)
        }
    }

    /**
     * Deletes a task from the local database.
     * Note: Deletion handling in a two-way sync system can be complex.
     * This implementation simply deletes the local record. The SyncRepository will need
     * to handle the corresponding deletion from Firestore.
     *
     * @param task The task to be deleted.
     */
    suspend fun deleteTask(task: Task) {
        withContext(Dispatchers.IO) {
            taskDao.deleteTask(task)
            // The SyncRepository will later detect that this task is missing locally
            // and will need a mechanism to delete it from Firestore.
        }
    }
}

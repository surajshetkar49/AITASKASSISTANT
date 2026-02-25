package com.example.aitaskassistant.repository

import android.util.Log
import com.example.tasksocial.data.TaskDao
import com.example.aitaskassistant.data.remote.FirestoreService
import com.example.tasksocial.data.Task
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Repository responsible for handling the two-way synchronization between the local
 * Room database and the remote Firebase Firestore database.
 *
 * @param taskDao The DAO for local database operations.
 * @param firestoreService The service for remote Firestore operations.
 * @param auth The Firebase Authentication instance to check for a logged-in user.
 */
class SyncRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val firestoreService: FirestoreService,
    private val auth: FirebaseAuth
) {

    private val TAG = "SyncRepository"

    /**
     * Executes the full synchronization process.
     * This function should be called from a background thread (e.g., via WorkManager).
     */
    suspend fun sync() {
        withContext(Dispatchers.IO) {
            // Do not attempt to sync if there is no authenticated user.
            if (auth.currentUser == null) {
                Log.d(TAG, "Sync skipped: No authenticated user.")
                return@withContext
            }

            try {
                Log.d(TAG, "Sync started for user: ${auth.currentUser?.uid}")

                // Step 1: Upload local changes to Firestore
                handleLocalChanges()

                // Step 2: Download remote changes and resolve conflicts
                handleRemoteChanges()

                Log.d(TAG, "Sync completed successfully.")
            } catch (e: Exception) {
                Log.e(TAG, "Sync failed: ${e.message}", e)
                // In a real app, you might want to handle the error more gracefully,
                // e.g., by logging it to a remote service or notifying the user.
            }
        }
    }

    /**
     * Handles uploading local changes (new and updated tasks) to Firestore.
     */
    private suspend fun handleLocalChanges() {
        val unsyncedTasks = taskDao.getUnsyncedTasks()
        Log.d(TAG, "Found ${unsyncedTasks.size} unsynced tasks to upload.")

        for (task in unsyncedTasks) {
            try {
                if (task.firestoreId == null) {
                    // New task: upload to Firestore and get the new ID
                    val newFirestoreId = firestoreService.uploadTask(task)
                    task.firestoreId = newFirestoreId
                } else {
                    // Existing task: update in Firestore
                    firestoreService.updateTask(task)
                }

                // Mark the task as synced in the local database
                task.isSynced = true
                taskDao.updateTask(task)
                Log.d(TAG, "Successfully uploaded and marked task ${task.id} as synced.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to upload task ${task.id}: ${e.message}", e)
            }
        }
    }

    /**
     * Fetches remote tasks from Firestore and synchronizes them with the local database.
     */
    private suspend fun handleRemoteChanges() {
        val remoteTasks = firestoreService.fetchTasks()
        Log.d(TAG, "Fetched ${remoteTasks.size} tasks from Firestore.")

        for (remoteTask in remoteTasks) {
            val localTask = remoteTask.firestoreId?.let { taskDao.getTaskByFirestoreId(it) }

            if (localTask == null) {
                // Task exists in Firestore but not locally -> insert it
                Log.d(TAG, "Inserting new remote task with Firestore ID ${remoteTask.firestoreId} into local DB.")
                remoteTask.isSynced = true // It's already in Firestore, so it's synced.
                taskDao.insertTask(remoteTask)
            } else {
                // Task exists in both places -> conflict resolution
                if (remoteTask.updatedAt > localTask.updatedAt) {
                    // Remote is newer -> update local
                    Log.d(TAG, "Remote task ${remoteTask.firestoreId} is newer. Updating local task ${localTask.id}.")
                    // Preserve the local primary key
                    val updatedTask = remoteTask.copy(
                        id = localTask.id,
                        isSynced = true
                    )
                    taskDao.updateTask(updatedTask)
                }
                // Note: If local is newer, it would have been handled by `handleLocalChanges()` already.
            }
        }

        // Optional: Handle deletions. A robust way is to use a `isDeleted` flag.
        // For simplicity, this example doesn't handle deletions from Firestore propagating to local.
        // A full implementation would require fetching all local firestoreIds, comparing with remote ones,
        // and deleting local tasks that no longer exist remotely (unless they are unsynced local creations).
    }
}

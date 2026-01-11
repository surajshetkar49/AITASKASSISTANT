package com.example.aitaskassistant.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.aitaskassistant.repository.SyncRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * A background worker that handles the synchronization of tasks between the local database and Firestore.
 * This worker is managed by WorkManager and is designed to run periodically and under specific constraints,
 * such as when the device has an active network connection.
 *
 * @param appContext The application context.
 * @param workerParams Parameters for the worker.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val syncRepository: SyncRepository
) : CoroutineWorker(appContext, workerParams) {

    private val TAG = "SyncWorker"

    /**
     * The main work to be performed by this worker.
     * It triggers the sync process and returns a result indicating success or failure.
     *
     * @return The result of the work: Result.success() if sync completes, Result.retry() if there's a transient
     *         issue (like no network), or Result.failure() for a permanent error.
     */
    override suspend fun doWork(): Result {
        Log.d(TAG, "SyncWorker started.")

        return try {
            // Execute the synchronization logic from the repository
            syncRepository.sync()
            Log.d(TAG, "SyncWorker finished successfully.")
            Result.success()
        } catch (e: Exception) {
            // Check for network-related exceptions to decide whether to retry
            Log.e(TAG, "SyncWorker failed: ${e.message}", e)
            if (isNetworkException(e)) {
                Log.d(TAG, "Network issue detected, retrying sync later.")
                Result.retry()
            } else {
                Log.d(TAG, "A non-retriable error occurred.")
                Result.failure()
            }
        }
    }

    /**
     * A helper function to determine if an exception is likely network-related.
     * This is a simplified check. A more robust implementation would inspect specific exception types.
     */
    private fun isNetworkException(e: Exception): Boolean {
        // A more specific check for network-related exceptions is recommended.
        // For example, checking for `java.net.UnknownHostException` or `java.io.IOException`.
        return e.message?.contains("network", ignoreCase = true) == true ||
               e.message?.contains("timeout", ignoreCase = true) == true
    }
}

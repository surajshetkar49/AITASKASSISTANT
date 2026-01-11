package com.example.aitaskassistant.data.remote

import com.example.tasksocial.data.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * A service class to handle all interactions with the Firebase Firestore database.
 * It provides methods for creating, reading, updating, and deleting tasks for the current user.
 */
class FirestoreService {

    // Get an instance of the Firestore database
    private val db = FirebaseFirestore.getInstance()
    // Get an instance of FirebaseAuth to retrieve the current user's ID
    private val auth = FirebaseAuth.getInstance()

    /**
     * Retrieves the current user's ID.
     * Throws an exception if the user is not authenticated.
     */
    private fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: throw IllegalStateException("User not authenticated")
    }

    /**
     * Returns the Firestore collection reference for the current user's tasks.
     */
    private fun getTasksCollection() = db.collection("users").document(getCurrentUserId()).collection("tasks")

    /**
     * Uploads a new task to Firestore.
     * After a successful upload, it returns the auto-generated Firestore document ID.
     *
     * @param task The TaskEntity to upload.
     * @return The Firestore document ID of the newly created task.
     */
        suspend fun uploadTask(task: Task): String {
        val documentReference = getTasksCollection().add(task).await()
        return documentReference.id
    }

    /**
     * Updates an existing task in Firestore.
     * The task must have a valid `firestoreId`.
     *
     * @param task The TaskEntity with updated data.
     */
        suspend fun updateTask(task: Task) {
        val firestoreId = task.firestoreId ?: throw IllegalArgumentException("Firestore ID cannot be null for an update")
        getTasksCollection().document(firestoreId).set(task).await()
    }

    /**
     * Deletes a task from Firestore using its document ID.
     *
     * @param firestoreId The unique ID of the task's document in Firestore.
     */
    suspend fun deleteTask(firestoreId: String) {
        getTasksCollection().document(firestoreId).delete().await()
    }

    /**
     * Fetches all tasks for the current user from Firestore.
     * It deserializes the Firestore documents into a list of TaskEntity objects.
     *
     * @return A list of TaskEntity objects from the cloud.
     */
        suspend fun fetchTasks(): List<Task> {
        val snapshot = getTasksCollection().get().await()
        return snapshot.documents.mapNotNull { document ->
            // Deserialize the document into a TaskEntity
                        val task = document.toObject(Task::class.java)
            // Assign the document ID to the firestoreId field
            task?.apply { firestoreId = document.id }
        }
    }
}

package com.example.aitaskassistant.data.local

import androidx.room.*
import com.example.aitaskassistant.model.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the Task entity.
 * Defines the database interactions for tasks, including create, read, update, and delete operations.
 */
@Dao
interface TaskDao {

    /**
     * Inserts a new task into the database. If the task already exists, it will be replaced.
     * This is a suspend function, so it must be called from a coroutine or another suspend function.
     *
     * @param task The TaskEntity to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    /**
     * Updates an existing task in the database.
     * This is a suspend function.
     *
     * @param task The TaskEntity to be updated.
     */
    @Update
    suspend fun updateTask(task: TaskEntity)

    /**
     * Deletes a task from the database.
     * This is a suspend function.
     *
     * @param task The TaskEntity to be deleted.
     */
    @Delete
    suspend fun deleteTask(task: TaskEntity)

    /**
     * Retrieves all tasks from the database, ordered by their due date.
     * Returns a Flow, which will automatically emit new values whenever the data changes.
     *
     * @return A Flow emitting a list of all TaskEntity objects.
     */
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    /**
     * Retrieves all tasks that have not yet been synced to the cloud (Firestore).
     * This is a synchronous operation and should be called on a background thread.
     *
     * @return A list of unsynced TaskEntity objects.
     */
    @Query("SELECT * FROM tasks WHERE isSynced = 0")
    fun getUnsyncedTasks(): List<TaskEntity>

    /**
     * Retrieves a single task by its local database ID.
     * This is a synchronous operation and should be called on a background thread.
     *
     * @param id The local ID of the task to retrieve.
     * @return The TaskEntity if found, otherwise null.
     */
    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTaskById(id: Int): TaskEntity?

    /**
     * Retrieves a single task by its Firestore document ID.
     * This is useful for finding a local task that corresponds to a remote one during sync.
     *
     * @param firestoreId The Firestore document ID.
     * @return The corresponding TaskEntity if it exists locally, otherwise null.
     */
    @Query("SELECT * FROM tasks WHERE firestoreId = :firestoreId")
    suspend fun getTaskByFirestoreId(firestoreId: String): TaskEntity?

}

package com.example.tasksocial.core.data.local.database.dao

import androidx.room.*
import com.example.tasksocial.core.data.local.database.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate DESC")
    fun getTasksByUserId(userId: String): Flow<List<TaskEntity>>
    
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate DESC")
    suspend fun getTasksByUserIdSync(userId: String): List<TaskEntity>
    
    @Query("SELECT * FROM tasks WHERE userId = :userId AND dueDate = :date ORDER BY dueTime ASC")
    suspend fun getTasksByDate(userId: String, date: String): List<TaskEntity>
    
    @Query("SELECT * FROM tasks WHERE userId = :userId AND status = :status ORDER BY dueDate ASC")
    suspend fun getTasksByStatus(userId: String, status: String): List<TaskEntity>
    
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)
    
    @Update
    suspend fun updateTask(task: TaskEntity)
    
    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt, isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: String, status: String, completedAt: String?, isCompleted: Boolean)
    
    @Delete
    suspend fun deleteTask(task: TaskEntity)
    
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)
    
    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1")
    suspend fun getCompletedTasks(userId: String): List<TaskEntity>
}

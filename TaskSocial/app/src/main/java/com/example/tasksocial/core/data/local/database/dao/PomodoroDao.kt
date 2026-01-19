package com.example.tasksocial.core.data.local.database.dao

import androidx.room.*
import com.example.tasksocial.core.data.local.database.entities.PomodoroEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PomodoroDao {
    
    @Query("SELECT * FROM pomodoro_sessions WHERE userId = :userId ORDER BY completedAt DESC")
    fun getSessionsByUserId(userId: String): Flow<List<PomodoroEntity>>
    
    @Query("SELECT * FROM pomodoro_sessions WHERE userId = :userId ORDER BY completedAt DESC")
    suspend fun getSessionsByUserIdSync(userId: String): List<PomodoroEntity>
    
    @Query("SELECT * FROM pomodoro_sessions WHERE userId = :userId AND date = :date ORDER BY completedAt DESC")
    suspend fun getSessionsByDate(userId: String, date: String): List<PomodoroEntity>
    
    @Query("SELECT * FROM pomodoro_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: String): PomodoroEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PomodoroEntity)
    
    @Update
    suspend fun updateSession(session: PomodoroEntity)
    
    @Delete
    suspend fun deleteSession(session: PomodoroEntity)
    
    @Query("DELETE FROM pomodoro_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: String)
    
    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE userId = :userId AND date = :date")
    suspend fun getSessionCountByDate(userId: String, date: String): Int
}

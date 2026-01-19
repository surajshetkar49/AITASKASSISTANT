package com.example.tasksocial.core.data.local.repository

import com.example.tasksocial.core.data.local.database.AppDatabase
import com.example.tasksocial.core.data.local.database.entities.PomodoroEntity
import com.example.tasksocial.core.data.model.PomodoroSession
import com.example.tasksocial.core.data.model.PomodoroMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class LocalPomodoroRepository(private val database: AppDatabase) {
    
    private val pomodoroDao = database.pomodoroDao()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    
    fun getSessions(userId: String): Flow<List<PomodoroSession>> {
        return pomodoroDao.getSessionsByUserId(userId).map { entities ->
            entities.mapNotNull { it.toPomodoroSession() }
        }
    }
    
    suspend fun getSessionsSync(userId: String): List<PomodoroSession> {
        return pomodoroDao.getSessionsByUserIdSync(userId).mapNotNull { it.toPomodoroSession() }
    }
    
    suspend fun getSessionsByDate(userId: String, date: LocalDate): List<PomodoroSession> {
        return pomodoroDao.getSessionsByDate(userId, date.format(dateFormatter)).mapNotNull { it.toPomodoroSession() }
    }
    
    suspend fun insertSession(session: PomodoroSession, userId: String) {
        pomodoroDao.insertSession(session.toEntity(userId))
    }
    
    suspend fun deleteSession(sessionId: String) {
        pomodoroDao.deleteSessionById(sessionId)
    }
    
    suspend fun getSessionCountByDate(userId: String, date: LocalDate): Int {
        return pomodoroDao.getSessionCountByDate(userId, date.format(dateFormatter))
    }
    
    private fun PomodoroEntity.toPomodoroSession(): PomodoroSession? {
        return try {
            val mode = when (this.mode) {
                "FOCUS" -> PomodoroMode.FOCUS
                "SHORT_BREAK" -> PomodoroMode.SHORT_BREAK
                "LONG_BREAK" -> PomodoroMode.LONG_BREAK
                else -> PomodoroMode.FOCUS // Default fallback
            }
            PomodoroSession(
                id = this.id,
                mode = mode,
                duration = this.duration,
                completedAt = this.completedAt
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun PomodoroSession.toEntity(userId: String): PomodoroEntity {
        val now = java.time.LocalDateTime.now()
        val date = now.format(dateFormatter)
        val completedAtStr = now.format(dateTimeFormatter)
        
        return PomodoroEntity(
            id = this.id,
            userId = userId,
            mode = this.mode.name,
            duration = this.duration,
            completed = true,
            date = date,
            completedAt = this.completedAt.ifEmpty { completedAtStr }
        )
    }
}

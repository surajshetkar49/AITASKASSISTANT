package com.example.tasksocial.core.database.repositories

import com.example.tasksocial.core.data.local.FirebaseClient
import com.example.tasksocial.core.data.model.DailyStats
import com.example.tasksocial.core.data.model.PomodoroSession
import com.example.tasksocial.core.data.model.PomodoroSettings
import com.example.tasksocial.core.data.model.PomodoroMode
import com.example.tasksocial.core.database.models.FirestorePomodoroDailyStats
import com.example.tasksocial.core.database.models.FirestorePomodoroSession
import com.example.tasksocial.core.database.models.FirestorePomodoroSettings
import com.example.tasksocial.core.database.models.toDailyStats
import com.example.tasksocial.core.database.models.toFirestorePomodoroDailyStats
import com.example.tasksocial.core.database.models.toFirestorePomodoroSession
import com.example.tasksocial.core.database.models.toFirestorePomodoroSettings
import com.example.tasksocial.core.database.models.toPomodoroSession
import com.example.tasksocial.core.database.models.toPomodoroSettings
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Repository for managing Pomodoro sessions and settings in Firestore
 * Collections: "pomodoro_sessions", "pomodoro_settings", "pomodoro_daily_stats"
 */
class PomodoroRepository {

    private val db = FirebaseClient.firestore
    private val sessionsCollection = "pomodoro_sessions"
    private val settingsCollection = "pomodoro_settings"
    private val dailyStatsCollection = "pomodoro_daily_stats"
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // ============ Pomodoro Sessions ============

    /**
     * Get all sessions for a user
     */
    suspend fun getSessions(userId: String): List<PomodoroSession> {
        return try {
            val snapshot = db.collection(sessionsCollection)
                .whereEqualTo("userId", userId)
                .orderBy("completedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestorePomodoroSession>()?.toPomodoroSession()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get sessions for a specific date
     */
    suspend fun getSessionsByDate(userId: String, date: LocalDate): List<PomodoroSession> {
        val dateStr = date.format(dateFormatter)
        return try {
            val snapshot = db.collection(sessionsCollection)
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("completedAt", dateStr)
                .whereLessThan("completedAt", date.plusDays(1).format(dateFormatter))
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestorePomodoroSession>()?.toPomodoroSession()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Add a new session
     */
    suspend fun addSession(session: PomodoroSession, userId: String): Result<Unit> {
        return try {
            val firestoreSession = session.toFirestorePomodoroSession(userId)
            db.collection(sessionsCollection)
                .document(session.id)
                .set(firestoreSession)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete a session
     */
    suspend fun deleteSession(sessionId: String): Result<Unit> {
        return try {
            db.collection(sessionsCollection).document(sessionId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ============ Pomodoro Settings ============

    /**
     * Get settings for a user
     */
    suspend fun getSettings(userId: String): PomodoroSettings? {
        return try {
            val document = db.collection(settingsCollection).document(userId).get().await()
            document.toObject<FirestorePomodoroSettings>()?.toPomodoroSettings()
                ?: PomodoroSettings() // Return default settings if not found
        } catch (e: Exception) {
            e.printStackTrace()
            PomodoroSettings() // Return default settings on error
        }
    }

    /**
     * Save settings for a user
     */
    suspend fun saveSettings(settings: PomodoroSettings, userId: String): Result<Unit> {
        return try {
            val firestoreSettings = settings.toFirestorePomodoroSettings(userId)
            db.collection(settingsCollection)
                .document(userId)
                .set(firestoreSettings)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ============ Daily Statistics ============

    /**
     * Get daily stats for a user
     */
    suspend fun getDailyStats(userId: String, date: LocalDate): DailyStats? {
        val dateStr = date.format(dateFormatter)
        val statsId = "${userId}_${dateStr}"
        return try {
            val document = db.collection(dailyStatsCollection).document(statsId).get().await()
            document.toObject<FirestorePomodoroDailyStats>()?.toDailyStats()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get daily stats for a date range
     */
    suspend fun getDailyStatsRange(userId: String, startDate: LocalDate, endDate: LocalDate): List<DailyStats> {
        return try {
            val startDateStr = startDate.format(dateFormatter)
            val endDateStr = endDate.format(dateFormatter)
            val snapshot = db.collection(dailyStatsCollection)
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startDateStr)
                .whereLessThanOrEqualTo("date", endDateStr)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestorePomodoroDailyStats>()?.toDailyStats()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Save or update daily stats
     */
    suspend fun saveDailyStats(stats: DailyStats, userId: String): Result<Unit> {
        return try {
            val firestoreStats = stats.toFirestorePomodoroDailyStats(userId)
            db.collection(dailyStatsCollection)
                .document(firestoreStats.id)
                .set(firestoreStats)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Get total focus time for a user
     */
    suspend fun getTotalFocusTime(userId: String, startDate: LocalDate, endDate: LocalDate): Int {
        val stats = getDailyStatsRange(userId, startDate, endDate)
        return stats.sumOf { it.focusTimeMinutes }
    }
}

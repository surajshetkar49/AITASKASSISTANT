package com.example.tasksocial.core.database.models

import com.example.tasksocial.core.data.model.PomodoroMode
import com.example.tasksocial.core.data.model.PomodoroSession
import com.example.tasksocial.core.data.model.PomodoroSettings
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Firestore models for Pomodoro features
 * Collections: "pomodoro_sessions", "pomodoro_settings", "pomodoro_daily_stats"
 */

// Pomodoro Session
data class FirestorePomodoroSession(
    val id: String = "",
    val userId: String = "",
    val mode: String = PomodoroMode.FOCUS.name,
    val duration: Int = 25, // in minutes
    val completedAt: String = "",
    val createdAt: String = ""
)

// Pomodoro Settings
data class FirestorePomodoroSettings(
    val userId: String = "",
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val autoStartNext: Boolean = false,
    val focusDuration: Int = 25,
    val shortBreakDuration: Int = 5,
    val longBreakDuration: Int = 15,
    val sessionsUntilLongBreak: Int = 4,
    val updatedAt: String = ""
)

// Daily Pomodoro Statistics
data class FirestorePomodoroDailyStats(
    val id: String = "",
    val userId: String = "",
    val date: String = "",
    val sessionsCompleted: Int = 0,
    val focusTimeMinutes: Int = 0,
    val breakTimeMinutes: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

// Extension functions for PomodoroSession
fun FirestorePomodoroSession.toPomodoroSession(): PomodoroSession? {
    return try {
        PomodoroSession(
            id = this.id,
            mode = PomodoroMode.valueOf(this.mode),
            duration = this.duration,
            completedAt = this.completedAt
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun PomodoroSession.toFirestorePomodoroSession(userId: String): FirestorePomodoroSession {
    return FirestorePomodoroSession(
        id = this.id,
        userId = userId,
        mode = this.mode.name,
        duration = this.duration,
        completedAt = this.completedAt,
        createdAt = LocalDateTime.now().format(dateTimeFormatter)
    )
}

// Extension functions for PomodoroSettings
fun FirestorePomodoroSettings.toPomodoroSettings(): PomodoroSettings {
    return PomodoroSettings(
        soundEnabled = this.soundEnabled,
        notificationsEnabled = this.notificationsEnabled,
        autoStartNext = this.autoStartNext,
        focusDuration = this.focusDuration,
        shortBreakDuration = this.shortBreakDuration,
        longBreakDuration = this.longBreakDuration,
        sessionsUntilLongBreak = this.sessionsUntilLongBreak
    )
}

fun PomodoroSettings.toFirestorePomodoroSettings(userId: String): FirestorePomodoroSettings {
    return FirestorePomodoroSettings(
        userId = userId,
        soundEnabled = this.soundEnabled,
        notificationsEnabled = this.notificationsEnabled,
        autoStartNext = this.autoStartNext,
        focusDuration = this.focusDuration,
        shortBreakDuration = this.shortBreakDuration,
        longBreakDuration = this.longBreakDuration,
        sessionsUntilLongBreak = this.sessionsUntilLongBreak,
        updatedAt = LocalDateTime.now().format(dateTimeFormatter)
    )
}

// Extension functions for DailyStats
fun FirestorePomodoroDailyStats.toDailyStats(): com.example.tasksocial.core.data.model.DailyStats? {
    return try {
        com.example.tasksocial.core.data.model.DailyStats(
            date = this.date,
            sessionsCompleted = this.sessionsCompleted,
            focusTimeMinutes = this.focusTimeMinutes,
            breakTimeMinutes = this.breakTimeMinutes
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun com.example.tasksocial.core.data.model.DailyStats.toFirestorePomodoroDailyStats(userId: String): FirestorePomodoroDailyStats {
    val now = LocalDateTime.now()
    return FirestorePomodoroDailyStats(
        id = "${userId}_${this.date}", // Unique ID combining userId and date
        userId = userId,
        date = this.date,
        sessionsCompleted = this.sessionsCompleted,
        focusTimeMinutes = this.focusTimeMinutes,
        breakTimeMinutes = this.breakTimeMinutes,
        createdAt = now.format(dateTimeFormatter),
        updatedAt = now.format(dateTimeFormatter)
    )
}

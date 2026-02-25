package com.example.tasksocial.core.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// Pomodoro Timer Models
data class PomodoroUiState(
    val currentMode: PomodoroMode = PomodoroMode.FOCUS,
    val timeRemaining: Int = 25 * 60, // 25 minutes in seconds
    val progress: Float = 0f,
    val isRunning: Boolean = false,
    val isDarkTheme: Boolean = false,
    val showSettings: Boolean = false,
    val showHistory: Boolean = false,
    val cyclesCompletedToday: Int = 0,
    val totalFocusTimeToday: Int = 0,
    val currentStreak: Int = 0,
    val sessionProgress: Int = 0, // 0-3 for tracking 4 focus sessions
    val achievements: List<PomodoroAchievement> = emptyList(),
    val sessionHistory: List<PomodoroSession> = emptyList(),
    val settings: PomodoroSettings = PomodoroSettings()
)

enum class PomodoroMode(
    val displayName: String,
    val defaultDuration: Int, // in minutes
    val color: Color,
    val icon: ImageVector
) {
    FOCUS(
        displayName = "Focus",
        defaultDuration = 25,
        color = Color(0xFF4CAF50),
        icon = Icons.Default.Psychology
    ),
    SHORT_BREAK(
        displayName = "Short Break",
        defaultDuration = 5,
        color = Color(0xFF2196F3),
        icon = Icons.Default.Coffee
    ),
    LONG_BREAK(
        displayName = "Long Break",
        defaultDuration = 15,
        color = Color(0xFF9C27B0),
        icon = Icons.Default.SelfImprovement
    )
}

data class PomodoroSession(
    val mode: PomodoroMode,
    val duration: Int, // in minutes
    val completedAt: String, // formatted time string
    val id: String = java.util.UUID.randomUUID().toString()
)

data class PomodoroAchievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isUnlocked: Boolean = false
)

data class PomodoroSettings(
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val autoStartNext: Boolean = false,
    val focusDuration: Int = 25,
    val shortBreakDuration: Int = 5,
    val longBreakDuration: Int = 15,
    val sessionsUntilLongBreak: Int = 4
)

// Statistics Models
data class PomodoroStats(
    val totalSessions: Int = 0,
    val totalFocusTime: Int = 0, // in minutes
    val averageSessionLength: Int = 0,
    val longestStreak: Int = 0,
    val currentStreak: Int = 0,
    val todaysSessions: Int = 0,
    val thisWeekSessions: Int = 0,
    val thisMonthSessions: Int = 0
)

data class DailyStats(
    val date: String,
    val sessionsCompleted: Int,
    val focusTimeMinutes: Int,
    val breakTimeMinutes: Int
)

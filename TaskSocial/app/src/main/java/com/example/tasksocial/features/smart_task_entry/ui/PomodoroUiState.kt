package com.example.tasksocial.features.smart_task_entry.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import java.time.LocalDateTime

data class PomodoroUiState(
    val currentMode: PomodoroMode = PomodoroMode.FOCUS,
    val isRunning: Boolean = false,
    val timeRemaining: Long = 25 * 60 * 1000L, // 25 minutes in milliseconds
    val totalTime: Long = 25 * 60 * 1000L,
    val currentCycle: Int = 1,
    val totalCycles: Int = 4,
    val completedToday: Int = 0,
    val totalFocusTime: Long = 0L, // in milliseconds
    val currentStreak: Int = 0,
    val achievements: List<Achievement> = emptyList(),
    val sessionHistory: List<PomodoroSession> = emptyList(),
    val settings: PomodoroSettings = PomodoroSettings(),
    val isDarkMode: Boolean = false,
    val showSettings: Boolean = false,
    val showHistory: Boolean = false,
    val showCustomTimer: Boolean = false,
    val showPresetSelector: Boolean = false,
    val isEditingDuration: Boolean = false,
    val editingMode: PomodoroMode? = null
)

// Data classes for Pomodoro functionality
enum class PomodoroMode(val displayName: String, val color: androidx.compose.ui.graphics.Color, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    FOCUS("Focus", androidx.compose.ui.graphics.Color(0xFF4CAF50), Icons.Default.Psychology),
    SHORT_BREAK("Short Break", androidx.compose.ui.graphics.Color(0xFF2196F3), Icons.Default.Coffee),
    LONG_BREAK("Long Break", androidx.compose.ui.graphics.Color(0xFFFF9800), Icons.Default.Weekend)
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val isUnlocked: Boolean
)

data class PomodoroSettings(
    val focusDuration: Int = 25, // minutes
    val shortBreakDuration: Int = 5, // minutes
    val longBreakDuration: Int = 15, // minutes
    val sessionsUntilLongBreak: Int = 4,
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val autoStartNext: Boolean = false,
    val currentPreset: String = "Default",
    val savedPresets: List<TimerPreset> = listOf(
        TimerPreset("Default", 25, 5, 15),
        TimerPreset("Short Focus", 15, 3, 10),
        TimerPreset("Long Focus", 45, 10, 20)
    )
)

data class TimerPreset(
    val name: String,
    val focusDuration: Int,
    val shortBreakDuration: Int,
    val longBreakDuration: Int
)

data class PomodoroSession(
    val id: String = "",
    val mode: PomodoroMode,
    val duration: Long, // in milliseconds
    val completedAt: LocalDateTime
)

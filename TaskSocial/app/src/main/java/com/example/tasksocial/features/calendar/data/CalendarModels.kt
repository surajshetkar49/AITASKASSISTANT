package com.example.tasksocial.features.calendar.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Calendar View Types
enum class CalendarViewType {
    MONTHLY, WEEKLY, DAILY
}

// Task Categories with colors and icons
enum class TaskCategory(
    val displayName: String,
    val color: Color,
    val icon: ImageVector
) {
    STUDY("Study", Color(0xFF2196F3), Icons.Default.School),
    WORK("Work", Color(0xFF4CAF50), Icons.Default.Work),
    PERSONAL("Personal", Color(0xFFFF9800), Icons.Default.Person),
    GYM("Gym", Color(0xFFE91E63), Icons.Default.FitnessCenter),
    HEALTH("Health", Color(0xFF9C27B0), Icons.Default.LocalHospital),
    SOCIAL("Social", Color(0xFF00BCD4), Icons.Default.Group),
    SHOPPING("Shopping", Color(0xFFFFEB3B), Icons.Default.ShoppingCart),
    OTHER("Other", Color(0xFF607D8B), Icons.Default.Category)
}

// Task Priority levels
enum class TaskPriority(
    val displayName: String,
    val color: Color,
    val level: Int
) {
    LOW("Low", Color(0xFF4CAF50), 1),
    MEDIUM("Medium", Color(0xFFFF9800), 2),
    HIGH("High", Color(0xFFF44336), 3)
}

// Task Status
enum class TaskStatus {
    PENDING, COMPLETED, OVERDUE, IN_PROGRESS
}

// Calendar Task/Event Model
data class CalendarTask(
    val id: String,
    val title: String,
    val description: String = "",
    val category: TaskCategory,
    val priority: TaskPriority,
    val status: TaskStatus = TaskStatus.PENDING,
    val dueDate: LocalDate,
    val dueTime: LocalTime? = null,
    val reminderTime: LocalDateTime? = null,
    val estimatedDuration: Int? = null, // minutes
    val isAllDay: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val completedAt: LocalDateTime? = null,
    val tags: List<String> = emptyList()
)

// Calendar Event (different from tasks)
data class CalendarEvent(
    val id: String,
    val title: String,
    val description: String = "",
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val category: TaskCategory,
    val isAllDay: Boolean = false,
    val location: String = "",
    val attendees: List<String> = emptyList(),
    val reminderMinutes: Int = 15
)

// Daily Productivity Data
data class DayProductivity(
    val date: LocalDate,
    val tasksCompleted: Int,
    val tasksTotal: Int,
    val focusTimeMinutes: Int,
    val productivityScore: Float, // 0.0 to 1.0
    val streak: Int = 0
)

// AI Suggestion Types
enum class AISuggestionType {
    SCHEDULE_TASK, RESCHEDULE_CONFLICT, BREAK_REMINDER, PRODUCTIVITY_TIP
}

// AI Smart Suggestions
data class AISuggestion(
    val id: String,
    val type: AISuggestionType,
    val title: String,
    val description: String,
    val suggestedTime: LocalDateTime? = null,
    val taskId: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

// Daily Agenda Summary
data class DailyAgenda(
    val date: LocalDate,
    val tasks: List<CalendarTask>,
    val events: List<CalendarEvent>,
    val suggestions: List<AISuggestion>,
    val totalEstimatedTime: Int, // minutes
    val freeTimeSlots: List<Pair<LocalTime, LocalTime>>,
    val motivationalMessage: String
)

// Weekly/Monthly Insights
data class ProductivityInsight(
    val id: String,
    val title: String,
    val description: String,
    val type: InsightType,
    val value: String,
    val trend: TrendDirection,
    val generatedAt: LocalDateTime = LocalDateTime.now()
)

enum class InsightType {
    PRODUCTIVITY_PATTERN, BEST_TIME, CATEGORY_ANALYSIS, STREAK_INFO, COMPLETION_RATE
}

enum class TrendDirection {
    UP, DOWN, STABLE
}

// Filter Options
data class CalendarFilter(
    val categories: Set<TaskCategory> = TaskCategory.values().toSet(),
    val priorities: Set<TaskPriority> = TaskPriority.values().toSet(),
    val statuses: Set<TaskStatus> = TaskStatus.values().toSet(),
    val dateRange: Pair<LocalDate, LocalDate>? = null,
    val showCompletedTasks: Boolean = true,
    val showEvents: Boolean = true
)

// Achievement/Badge System
data class ProductivityBadge(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val isUnlocked: Boolean = false,
    val unlockedAt: LocalDateTime? = null,
    val requirement: String
)

// Notification Settings
data class NotificationSettings(
    val dailyAgendaEnabled: Boolean = true,
    val dailyAgendaTime: LocalTime = LocalTime.of(8, 0),
    val taskRemindersEnabled: Boolean = true,
    val defaultReminderMinutes: Int = 15,
    val weeklyReportEnabled: Boolean = true,
    val weeklyReportDay: Int = 1, // Monday
    val motivationalNotificationsEnabled: Boolean = true
)

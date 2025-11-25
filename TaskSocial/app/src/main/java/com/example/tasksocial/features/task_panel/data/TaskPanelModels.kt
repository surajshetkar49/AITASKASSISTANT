package com.example.tasksocial.features.task_panel.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.tasksocial.features.calendar.data.CalendarTask
import com.example.tasksocial.features.calendar.data.TaskCategory
import com.example.tasksocial.features.calendar.data.TaskPriority
import com.example.tasksocial.features.calendar.data.TaskStatus
import java.time.LocalDate
import java.time.LocalDateTime

// Task Panel View Types
enum class TaskPanelViewType(
    val displayName: String,
    val icon: ImageVector
) {
    DAY("Day", Icons.Default.Today),
    WEEK("Week", Icons.Default.DateRange),
    YEAR("Year", Icons.Default.CalendarMonth)
}

// Task Panel Filter Options
data class TaskPanelFilter(
    val categories: Set<TaskCategory> = TaskCategory.values().toSet(),
    val priorities: Set<TaskPriority> = TaskPriority.values().toSet(),
    val statuses: Set<TaskStatus> = TaskStatus.values().toSet(),
    val showCompletedTasks: Boolean = true,
    val showPendingTasks: Boolean = true,
    val searchQuery: String = ""
)

// Task Summary for different time periods
data class TaskSummary(
    val totalTasks: Int,
    val completedTasks: Int,
    val pendingTasks: Int,
    val overdueTasks: Int,
    val completionRate: Float,
    val categoryBreakdown: Map<TaskCategory, Int>,
    val priorityBreakdown: Map<TaskPriority, Int>
) {
    val progressPercentage: Float
        get() = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks.toFloat()) else 0f
}

// Daily Task Data
data class DayTaskData(
    val date: LocalDate,
    val tasks: List<CalendarTask>,
    val summary: TaskSummary
)

// Weekly Task Data
data class WeekTaskData(
    val weekStartDate: LocalDate,
    val weekEndDate: LocalDate,
    val dailyData: List<DayTaskData>,
    val weekSummary: TaskSummary
)

// Monthly Task Data
data class MonthTaskData(
    val month: Int,
    val year: Int,
    val monthName: String,
    val tasks: List<CalendarTask>,
    val summary: TaskSummary
)

// Yearly Task Data
data class YearTaskData(
    val year: Int,
    val monthlyData: List<MonthTaskData>,
    val yearSummary: TaskSummary
)

// Task Analytics
data class TaskAnalytics(
    val mostProductiveDay: String,
    val mostProductiveTime: String,
    val averageTasksPerDay: Float,
    val completionTrend: List<Float>, // Last 7 days completion rates
    val categoryPerformance: Map<TaskCategory, Float>,
    val streakDays: Int,
    val totalFocusTime: Int // in minutes
)

// Task Panel Statistics
data class TaskPanelStats(
    val period: String,
    val totalTasks: Int,
    val completedTasks: Int,
    val completionRate: Float,
    val averageCompletionTime: Float, // days
    val mostActiveCategory: TaskCategory,
    val productivityScore: Float
)

package com.example.tasksocial.features.calendar.ui

import com.example.tasksocial.features.calendar.data.*
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val currentViewType: CalendarViewType = CalendarViewType.MONTHLY,
    val selectedDate: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.now(),
    val currentWeekStart: LocalDate = LocalDate.now().minusDays(LocalDate.now().dayOfWeek.value - 1L),
    
    // Data
    val tasks: List<CalendarTask> = emptyList(),
    val events: List<CalendarEvent> = emptyList(),
    val productivityData: Map<LocalDate, DayProductivity> = emptyMap(),
    val dailyAgenda: DailyAgenda? = null,
    val aiSuggestions: List<AISuggestion> = emptyList(),
    val insights: List<ProductivityInsight> = emptyList(),
    val badges: List<ProductivityBadge> = emptyList(),
    
    // UI State
    val isLoading: Boolean = false,
    val showTaskCreationDialog: Boolean = false,
    val showEventCreationDialog: Boolean = false,
    val showTaskDetailsDialog: Boolean = false,
    val showDateDetailsDialog: Boolean = false,
    val showFiltersDialog: Boolean = false,
    val showInsightsDialog: Boolean = false,
    val showAIAgendaDialog: Boolean = false,
    val selectedTask: CalendarTask? = null,
    val tasksForSelectedDate: List<CalendarTask> = emptyList(),
    val eventsForSelectedDate: List<CalendarEvent> = emptyList(),
    
    // Filters and Settings
    val activeFilter: CalendarFilter = CalendarFilter(),
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val showProductivityHeatmap: Boolean = false,
    val currentStreak: Int = 0,
    val weeklyCompletionRate: Float = 0f,
    val monthlyCompletionRate: Float = 0f,
    
    // AI Features
    val isGeneratingAgenda: Boolean = false,
    val isGeneratingInsights: Boolean = false,
    val lastInsightUpdate: LocalDate? = null,
    val motivationalMessage: String = "Ready to make today productive!",
    
    // Error handling
    val errorMessage: String? = null
)

// UI Events for the Calendar
sealed class CalendarUiEvent {
    object LoadCalendarData : CalendarUiEvent()
    object RefreshData : CalendarUiEvent()
    
    // View Navigation
    data class ChangeViewType(val viewType: CalendarViewType) : CalendarUiEvent()
    data class SelectDate(val date: LocalDate) : CalendarUiEvent()
    data class NavigateToMonth(val month: YearMonth) : CalendarUiEvent()
    data class NavigateToWeek(val weekStart: LocalDate) : CalendarUiEvent()
    object NavigateToToday : CalendarUiEvent()
    object NavigateToPrevious : CalendarUiEvent()
    object NavigateToNext : CalendarUiEvent()
    
    // Task Management
    data class CreateTask(val task: CalendarTask) : CalendarUiEvent()
    data class UpdateTask(val task: CalendarTask) : CalendarUiEvent()
    data class DeleteTask(val taskId: String) : CalendarUiEvent()
    data class CompleteTask(val taskId: String) : CalendarUiEvent()
    data class MarkTaskInProgress(val taskId: String) : CalendarUiEvent()
    data class RescheduleTask(val taskId: String, val newDate: LocalDate, val newTime: java.time.LocalTime?) : CalendarUiEvent()
    
    // Event Management
    data class CreateEvent(val event: CalendarEvent) : CalendarUiEvent()
    data class UpdateEvent(val event: CalendarEvent) : CalendarUiEvent()
    data class DeleteEvent(val eventId: String) : CalendarUiEvent()
    
    // AI Features
    object GenerateDailyAgenda : CalendarUiEvent()
    object GenerateWeeklyInsights : CalendarUiEvent()
    data class AcceptAISuggestion(val suggestion: AISuggestion) : CalendarUiEvent()
    data class DismissAISuggestion(val suggestionId: String) : CalendarUiEvent()
    
    // UI Actions
    object ShowTaskCreationDialog : CalendarUiEvent()
    object HideTaskCreationDialog : CalendarUiEvent()
    data object ShowEventCreationDialog : CalendarUiEvent()
    data object HideEventCreationDialog : CalendarUiEvent()
    data class ShowTaskDetails(val task: CalendarTask) : CalendarUiEvent()
    object HideTaskDetailsDialog : CalendarUiEvent()
    data class ShowDateDetailsDialog(val date: LocalDate) : CalendarUiEvent()
    object HideDateDetailsDialog : CalendarUiEvent()
    object ShowFiltersDialog : CalendarUiEvent()
    object HideFiltersDialog : CalendarUiEvent()
    object ShowInsightsDialog : CalendarUiEvent()
    object HideInsightsDialog : CalendarUiEvent()
    object ShowAIAgendaDialog : CalendarUiEvent()
    object HideAIAgendaDialog : CalendarUiEvent()
    object ToggleProductivityHeatmap : CalendarUiEvent()
    
    // Filters
    data class UpdateFilter(val filter: CalendarFilter) : CalendarUiEvent()
    object ClearFilters : CalendarUiEvent()
    
    // Notifications
    data class UpdateNotificationSettings(val settings: NotificationSettings) : CalendarUiEvent()
    data class ScheduleReminder(val taskId: String, val reminderTime: java.time.LocalDateTime) : CalendarUiEvent()
    data class SnoozeReminder(val taskId: String, val snoozeMinutes: Int) : CalendarUiEvent()
    
    // Error Handling
    data class ShowError(val message: String) : CalendarUiEvent()
    object ClearError : CalendarUiEvent()
}

// Helper data classes for UI components
data class CalendarDay(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val taskCount: Int,
    val eventCount: Int,
    val productivityScore: Float,
    val hasOverdueTasks: Boolean
)

data class WeekData(
    val weekStart: LocalDate,
    val days: List<CalendarDay>
)

data class MonthData(
    val month: YearMonth,
    val weeks: List<WeekData>
)

// Task creation form state
data class TaskCreationState(
    val title: String = "",
    val description: String = "",
    val category: TaskCategory = TaskCategory.PERSONAL,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate = LocalDate.now(),
    val dueTime: java.time.LocalTime? = null,
    val isAllDay: Boolean = true,
    val estimatedDuration: Int = 60,
    val reminderEnabled: Boolean = false,
    val reminderMinutes: Int = 15,
    val tags: List<String> = emptyList(),
    val isValid: Boolean = false
)

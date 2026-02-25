package com.example.tasksocial.features.task_panel.ui

import com.example.tasksocial.features.calendar.data.CalendarTask
import com.example.tasksocial.features.task_panel.data.*
import java.time.LocalDate

data class TaskPanelUiState(
    val isLoading: Boolean = false,
    val currentViewType: TaskPanelViewType = TaskPanelViewType.DAY,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedWeekStart: LocalDate = LocalDate.now().minusDays(LocalDate.now().dayOfWeek.value - 1L),
    val selectedYear: Int = LocalDate.now().year,
    
    // Task data for different views
    val dayTaskData: DayTaskData? = null,
    val weekTaskData: WeekTaskData? = null,
    val yearTaskData: YearTaskData? = null,
    
    // Current filtered tasks
    val filteredTasks: List<CalendarTask> = emptyList(),
    val currentSummary: TaskSummary = TaskSummary(0, 0, 0, 0, 0f, emptyMap(), emptyMap()),
    
    // Filter and search
    val filter: TaskPanelFilter = TaskPanelFilter(),
    val showFilterDialog: Boolean = false,
    val searchQuery: String = "",
    
    // Analytics and insights
    val analytics: TaskAnalytics? = null,
    val stats: TaskPanelStats? = null,
    
    // UI state
    val showTaskDetails: Boolean = false,
    val selectedTask: CalendarTask? = null,
    val showDatePicker: Boolean = false,
    val showStatsDialog: Boolean = false,
    
    // Error handling
    val error: String? = null,
    val showError: Boolean = false
)

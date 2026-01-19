package com.example.tasksocial.features.task_panel.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.tasksocial.features.calendar.data.*
import com.example.tasksocial.features.task_panel.data.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.random.Random

import android.content.Context
import com.example.tasksocial.core.auth.AuthManager
import com.example.tasksocial.core.data.local.database.DatabaseProvider
import com.example.tasksocial.core.data.local.repository.LocalTaskRepository
import com.example.tasksocial.features.calendar.data.DayProductivity
import com.google.firebase.auth.FirebaseAuth

class TaskPanelViewModel(application: Application) : AndroidViewModel(application) {

    private val taskRepository: LocalTaskRepository? = 
        try {
            DatabaseProvider.initialize(getApplication())
            DatabaseProvider.getTaskRepository()
        } catch (e: Exception) {
            android.util.Log.e("TaskPanelViewModel", "Failed to initialize database", e)
            null
        }
    
    private val _uiState = MutableStateFlow(TaskPanelUiState())
    val uiState: StateFlow<TaskPanelUiState> = _uiState.asStateFlow()

    private var _allTasks = mutableListOf<CalendarTask>()

    /**
     * Get current user ID from Firebase Auth or AuthManager
     * Returns null for guest mode or if not logged in
     */
    private fun getCurrentUserId(): String? {
        return try {
            // Try Firebase Auth first
            val firebaseUser = FirebaseAuth.getInstance().currentUser
            if (firebaseUser != null && firebaseUser.uid.isNotBlank()) {
                return firebaseUser.uid
            }
            
            // Fallback to AuthManager
            val user = AuthManager.getCurrentUser()
            val userId = user?.id
            if (userId.isNullOrBlank()) {
                null
            } else {
                userId
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    init {
        loadInitialData()
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val userId = getCurrentUserId()
            if (userId == null) {
                // Guest mode or not logged in - use empty list
                _allTasks = mutableListOf()
                handleTaskUpdates(emptyList())
                _uiState.value = _uiState.value.copy(isLoading = false)
                return@launch
            }

            taskRepository?.getTasks(userId)?.collect { userTasks ->
                handleTaskUpdates(userTasks)
            }
        }
    }

    private fun handleTaskUpdates(userTasks: List<CalendarTask>) {
        _allTasks = userTasks.toMutableList()
        loadAllSummaries()

        // Load data based on current view
        when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> loadDayData(_uiState.value.selectedDate, userTasks)
            TaskPanelViewType.WEEK -> loadWeekData(_uiState.value.selectedWeekStart, userTasks)
            TaskPanelViewType.YEAR -> loadYearData(_uiState.value.selectedYear, userTasks)
        }

        _uiState.value = _uiState.value.copy(isLoading = false)
    }
    
    fun changeViewType(viewType: TaskPanelViewType) {
        if (_uiState.value.currentViewType != viewType) {
            _uiState.value = _uiState.value.copy(currentViewType = viewType)
        }
        // Trigger data refresh for the new view
        loadInitialData()
    }
    
    fun setSelectedDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        if (_uiState.value.currentViewType == TaskPanelViewType.DAY) {
            loadInitialData()
        }
    }
    
    fun setSelectedWeek(weekStart: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedWeekStart = weekStart)
        if (_uiState.value.currentViewType == TaskPanelViewType.WEEK) {
            loadInitialData()
        }
    }
    
    fun setSelectedYear(year: Int) {
        _uiState.value = _uiState.value.copy(selectedYear = year)
        if (_uiState.value.currentViewType == TaskPanelViewType.YEAR) {
            loadInitialData()
        }
    }
    
    fun updateFilter(filter: TaskPanelFilter) {
        _uiState.value = _uiState.value.copy(filter = filter)
        applyFilters()
    }
    
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }
    
    fun toggleFilterDialog() {
        _uiState.value = _uiState.value.copy(showFilterDialog = !_uiState.value.showFilterDialog)
    }
    
    fun toggleDatePicker() {
        _uiState.value = _uiState.value.copy(showDatePicker = !_uiState.value.showDatePicker)
    }
    
    fun toggleStatsDialog() {
        _uiState.value = _uiState.value.copy(showStatsDialog = !_uiState.value.showStatsDialog)
    }
    
    fun selectTask(task: CalendarTask) {
        _uiState.value = _uiState.value.copy(
            selectedTask = task,
            showTaskDetails = true
        )
    }
    
    fun closeTaskDetails() {
        _uiState.value = _uiState.value.copy(
            selectedTask = null,
            showTaskDetails = false
        )
    }
    
    fun toggleTaskCompletion(taskId: String) {
        viewModelScope.launch {
            try {
                val userId = getCurrentUserId()
                
                val taskIndex = _allTasks.indexOfFirst { it.id == taskId }
                if (taskIndex != -1) {
                        val task = _allTasks[taskIndex]
                    val wasCompleted = task.status == TaskStatus.COMPLETED
                    val newStatus = if (wasCompleted) TaskStatus.PENDING else TaskStatus.COMPLETED
                    val updatedTask = task.copy(
                        status = newStatus,
                        completedAt = if (newStatus == TaskStatus.COMPLETED) LocalDateTime.now() else null
                    )
                    _allTasks[taskIndex] = updatedTask
                    
                    // Only update in database if user is logged in
                    userId?.let {
                        try {
                            taskRepository?.updateTask(updatedTask, it)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            // Continue with local update even if database update fails
                        }
                    }
                }

                updateTasksInCurrentView(_allTasks)
                applyFilters()
            } catch (e: Exception) {
                e.printStackTrace()
                // Don't crash - just log the error
            }
        }
    }
    
    
    private fun getCurrentTasks(): List<CalendarTask> {
        return when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> _uiState.value.dayTaskData?.tasks ?: emptyList()
            TaskPanelViewType.WEEK -> _uiState.value.weekTaskData?.dailyData?.flatMap { it.tasks } ?: emptyList()
            TaskPanelViewType.YEAR -> _uiState.value.yearTaskData?.monthlyData?.flatMap { it.tasks } ?: emptyList()
        }
    }
    
    fun addNewTask(
        title: String,
        description: String,
        category: TaskCategory,
        priority: TaskPriority,
        dueDate: LocalDate,
        estimatedDuration: Int?
    ) {
        viewModelScope.launch {
            try {
                val userId = getCurrentUserId()
                if (userId.isNullOrBlank()) {
                    // User not logged in - add task locally only
                    val newTask = CalendarTask(
                        id = "task_${System.currentTimeMillis()}",
                        title = title.trim(),
                        description = description.trim(),
                        category = category,
                        priority = priority,
                        dueDate = dueDate,
                        status = TaskStatus.PENDING,
                        createdAt = LocalDateTime.now(),
                        tags = emptyList(),
                        completedAt = null,
                        estimatedDuration = estimatedDuration
                    )
                    _allTasks.add(newTask)
                    updateTasksInCurrentView(_allTasks)
                    refreshCurrentView()
                    loadAllSummaries()
                    return@launch
                }
                
                // Input validation
                if (title.isBlank()) {
                    // In a real app, you might want to show an error message to the user
                    return@launch
                }

                val newTask = CalendarTask(
                    id = "task_${System.currentTimeMillis()}",
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    priority = priority,
                    dueDate = dueDate,
                    status = TaskStatus.PENDING,
                    createdAt = LocalDateTime.now(),
                    tags = emptyList(),
                    completedAt = null,
                    estimatedDuration = estimatedDuration
                )
                
                taskRepository?.insertTask(newTask, userId)
                _allTasks.add(newTask)

                // Update the UI with the new task
                updateTasksInCurrentView(_allTasks)
                
                // Force refresh the current view
                refreshCurrentView()
                
                // Update the summary
                loadAllSummaries()
                
                // Log success (you can remove this in production)
                println("Task added successfully: ${newTask.title}")
                
            } catch (e: Exception) {
                // Log the error (in a real app, you might want to show an error message to the user)
                println("Error adding task: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    private fun refreshCurrentView() {
        when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> loadDayData(_uiState.value.selectedDate, _allTasks)
            TaskPanelViewType.WEEK -> loadWeekData(_uiState.value.selectedWeekStart, _allTasks)
            TaskPanelViewType.YEAR -> loadYearData(_uiState.value.selectedYear, _allTasks)
        }
    }
    
    private fun updateTasksInCurrentView(tasks: List<CalendarTask>) {
        when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> {
                val selectedDate = _uiState.value.selectedDate
                val tasksForDay = tasks.filter { it.dueDate == selectedDate }
                val summary = calculateTaskSummary(tasksForDay)
                _uiState.value = _uiState.value.copy(
                    dayTaskData = DayTaskData(date = selectedDate, tasks = tasksForDay, summary = summary),
                    filteredTasks = applyFiltersToTasks(tasksForDay),
                    currentSummary = summary
                )
            }
            TaskPanelViewType.WEEK -> {
                val weekStart = _uiState.value.selectedWeekStart
                val weekEnd = weekStart.plusDays(6)
                val tasksForWeek = tasks.filter { it.dueDate in weekStart..weekEnd }
                val dailyData = (0..6).map { i ->
                    val date = weekStart.plusDays(i.toLong())
                    val tasksForDay = tasksForWeek.filter { it.dueDate == date }
                    DayTaskData(date = date, tasks = tasksForDay, summary = calculateTaskSummary(tasksForDay))
                }
                val weekSummary = calculateTaskSummary(tasksForWeek)
                _uiState.value = _uiState.value.copy(
                    weekTaskData = WeekTaskData(weekStartDate = weekStart, weekEndDate = weekEnd, dailyData = dailyData, weekSummary = weekSummary),
                    filteredTasks = applyFiltersToTasks(tasksForWeek),
                    currentSummary = weekSummary
                )
            }
            TaskPanelViewType.YEAR -> {
                val year = _uiState.value.selectedYear
                val tasksForYear = tasks.filter { it.dueDate.year == year }
                val monthlyData = (1..12).map { month ->
                    val tasksForMonth = tasksForYear.filter { it.dueDate.monthValue == month }
                    MonthTaskData(
                        month = month,
                        year = year,
                        monthName = java.time.Month.of(month).name,
                        tasks = tasksForMonth,
                        summary = calculateTaskSummary(tasksForMonth)
                    )
                }
                val yearSummary = calculateTaskSummary(tasksForYear)
                _uiState.value = _uiState.value.copy(
                    yearTaskData = YearTaskData(year = year, monthlyData = monthlyData, yearSummary = yearSummary),
                    filteredTasks = applyFiltersToTasks(tasksForYear),
                    currentSummary = yearSummary
                )
            }
        }
    }
    
    private fun applyFiltersToTasks(tasks: List<CalendarTask>): List<CalendarTask> {
        val filter = _uiState.value.filter
        val searchQuery = _uiState.value.searchQuery.lowercase()

        return tasks.filter { task ->
            val categoryMatch = task.category in filter.categories
            val priorityMatch = task.priority in filter.priorities
            val statusMatch = task.status in filter.statuses

            val completionMatch = when (task.status) {
                TaskStatus.COMPLETED -> filter.showCompletedTasks
                TaskStatus.PENDING, TaskStatus.IN_PROGRESS, TaskStatus.OVERDUE -> filter.showPendingTasks
            }

            val searchMatch = if (searchQuery.isBlank()) {
                true
            } else {
                task.title.lowercase().contains(searchQuery) ||
                        task.description.lowercase().contains(searchQuery) ||
                        task.tags.any { it.lowercase().contains(searchQuery) }
            }

            categoryMatch && priorityMatch && statusMatch && completionMatch && searchMatch
        }
    }

    private fun applyFilters() {
        val currentTasks = getCurrentTasks()
        val filteredTasks = applyFiltersToTasks(currentTasks)
        _uiState.value = _uiState.value.copy(filteredTasks = filteredTasks)
    }
    
    private fun loadDayData(date: LocalDate, allTasks: List<CalendarTask>) {
        val dayTasks = allTasks.filter { it.dueDate == date }
        val summary = calculateTaskSummary(dayTasks)
        val analytics = calculateAnalytics(allTasks)
        
        val dayData = DayTaskData(
            date = date,
            tasks = dayTasks,
            summary = summary
        )
        
        _uiState.value = _uiState.value.copy(
            dayTaskData = dayData,
            analytics = analytics
        )
        
        applyFilters()
    }
    
    private fun loadWeekData(weekStart: LocalDate, allTasks: List<CalendarTask>) {
        val weekEnd = weekStart.plusDays(6)
        val weekTasks = allTasks.filter { 
            !it.dueDate.isBefore(weekStart) && !it.dueDate.isAfter(weekEnd)
        }
        
        val dailyData = (0..6).map { dayOffset ->
            val date = weekStart.plusDays(dayOffset.toLong())
            val dayTasks = weekTasks.filter { it.dueDate == date }
            DayTaskData(
                date = date,
                tasks = dayTasks,
                summary = calculateTaskSummary(dayTasks)
            )
        }
        
        val weekSummary = calculateTaskSummary(weekTasks)
        val analytics = calculateAnalytics(allTasks)
        
        val weekData = WeekTaskData(
            weekStartDate = weekStart,
            weekEndDate = weekEnd,
            dailyData = dailyData,
            weekSummary = weekSummary
        )
        
        _uiState.value = _uiState.value.copy(
            weekTaskData = weekData,
            analytics = analytics
        )
        
        applyFilters()
    }
    
    private fun loadYearData(year: Int, allTasks: List<CalendarTask>) {
        val yearTasks = allTasks.filter { it.dueDate.year == year }
        
        val monthlyData = (1..12).map { month ->
            val monthTasks = yearTasks.filter { it.dueDate.monthValue == month }
            MonthTaskData(
                month = month,
                year = year,
                monthName = LocalDate.of(year, month, 1).format(DateTimeFormatter.ofPattern("MMMM")),
                tasks = monthTasks,
                summary = calculateTaskSummary(monthTasks)
            )
        }
        
        val yearSummary = calculateTaskSummary(yearTasks)
        val analytics = calculateAnalytics(allTasks)
        
        val yearData = YearTaskData(
            year = year,
            monthlyData = monthlyData,
            yearSummary = yearSummary
        )
        
        _uiState.value = _uiState.value.copy(
            yearTaskData = yearData,
            analytics = analytics
        )
        
        applyFilters()
    }
    
    private fun calculateTaskSummary(tasks: List<CalendarTask>): TaskSummary {
        val totalTasks = tasks.size
        val completedTasks = tasks.count { it.status == TaskStatus.COMPLETED }
        val pendingTasks = tasks.count { it.status == TaskStatus.PENDING || it.status == TaskStatus.IN_PROGRESS }
        val overdueTasks = tasks.count { it.status == TaskStatus.OVERDUE }
        val completionRate = if (totalTasks > 0) completedTasks.toFloat() / totalTasks.toFloat() else 0f
        
        val categoryBreakdown = tasks.groupBy { it.category }.mapValues { it.value.size }
        val priorityBreakdown = tasks.groupBy { it.priority }.mapValues { it.value.size }
        
        return TaskSummary(
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            pendingTasks = pendingTasks,
            overdueTasks = overdueTasks,
            completionRate = completionRate,
            categoryBreakdown = categoryBreakdown,
            priorityBreakdown = priorityBreakdown
        )
    }
    
    private fun calculateAnalytics(tasks: List<CalendarTask>): TaskAnalytics {
        val completedTasks = tasks.filter { it.status == TaskStatus.COMPLETED }
        
        // Calculate most productive day
        val dayTaskCounts = tasks.groupBy { it.dueDate.dayOfWeek }.mapValues { it.value.size }
        val mostProductiveDay = dayTaskCounts.maxByOrNull { it.value }?.key?.name ?: "Monday"
        
        // Calculate completion trend (last 7 days)
        val today = LocalDate.now()
        val completionTrend = (0..6).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val dayTasks = tasks.filter { it.dueDate == date }
            val dayCompleted = dayTasks.count { it.status == TaskStatus.COMPLETED }
            if (dayTasks.isNotEmpty()) dayCompleted.toFloat() / dayTasks.size else 0f
        }.reversed()
        
        // Calculate category performance
        val categoryPerformance = TaskCategory.values().associateWith { category ->
            val categoryTasks = tasks.filter { it.category == category }
            val categoryCompleted = categoryTasks.count { it.status == TaskStatus.COMPLETED }
            if (categoryTasks.isNotEmpty()) categoryCompleted.toFloat() / categoryTasks.size else 0f
        }
        
        return TaskAnalytics(
            mostProductiveDay = mostProductiveDay,
            mostProductiveTime = "10:00 AM - 12:00 PM",
            averageTasksPerDay = if (tasks.isNotEmpty()) tasks.size.toFloat() / 30f else 0f,
            completionTrend = completionTrend,
            categoryPerformance = categoryPerformance,
            streakDays = calculateStreak(completedTasks),
            totalFocusTime = completedTasks.sumOf { it.estimatedDuration ?: 0 }
        )
    }
    
    private fun loadAllSummaries() {
        val today = _uiState.value.selectedDate
        val weekStart = _uiState.value.selectedWeekStart
        val year = _uiState.value.selectedYear

        val dayTasks = _allTasks.filter { it.dueDate == today }
        val daySummary = calculateTaskSummary(dayTasks)

        val weekEnd = weekStart.plusDays(6)
        val weekTasks = _allTasks.filter { it.dueDate in weekStart..weekEnd }
        val weekSummary = calculateTaskSummary(weekTasks)

        val yearTasks = _allTasks.filter { it.dueDate.year == year }
        val yearSummary = calculateTaskSummary(yearTasks)

        _uiState.value = _uiState.value.copy(
            dayTaskData = _uiState.value.dayTaskData?.copy(summary = daySummary) ?: DayTaskData(today, dayTasks, daySummary),
            weekTaskData = _uiState.value.weekTaskData?.copy(weekSummary = weekSummary) ?: WeekTaskData(weekStart, weekEnd, emptyList(), weekSummary),
            yearTaskData = _uiState.value.yearTaskData?.copy(yearSummary = yearSummary) ?: YearTaskData(year, emptyList(), yearSummary)
        )
    }

    private fun calculateStreak(completedTasks: List<CalendarTask>): Int {
        val today = LocalDate.now()
        var streak = 0
        var currentDate = today
        
        while (completedTasks.any { it.dueDate == currentDate && it.status == TaskStatus.COMPLETED }) {
            streak++
            currentDate = currentDate.minusDays(1)
        }
        
        return streak
    }

    // No default tasks - tasks will be added by the user
    
}

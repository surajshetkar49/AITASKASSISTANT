package com.example.tasksocial.features.task_panel.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.tasksocial.features.calendar.data.*
import com.example.tasksocial.features.task_panel.data.TaskPanelViewType
import com.example.tasksocial.features.task_panel.data.TaskPanelFilter
import com.example.tasksocial.features.task_panel.data.DayTaskData
import com.example.tasksocial.features.task_panel.data.WeekTaskData
import com.example.tasksocial.features.task_panel.data.MonthTaskData
import com.example.tasksocial.features.task_panel.data.YearTaskData
import com.example.tasksocial.features.task_panel.data.TaskSummary
import com.example.tasksocial.features.task_panel.data.TaskAnalytics
import com.example.tasksocial.features.task_panel.data.TaskPanelStats
import com.example.tasksocial.data.Task
import com.example.tasksocial.features.task_panel.data.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collect
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class TaskPanelViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TaskPanelUiState())
    val uiState: StateFlow<TaskPanelUiState> = _uiState.asStateFlow()

    private val _allTasks = mutableListOf<CalendarTask>()
    
    init {
        viewModelScope.launch {
            taskRepository.getAllTasks().collect { tasks ->
                _allTasks.clear()
                _allTasks.addAll(tasks.map { it.toCalendarTask() })
                loadAllSummaries()
                loadInitialData()
            }
        }
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Use the in-memory list as the source of truth
            val userTasks = _allTasks
            
            // Load data based on current view
            when (_uiState.value.currentViewType) {
                TaskPanelViewType.DAY -> loadDayData(_uiState.value.selectedDate, userTasks)
                TaskPanelViewType.WEEK -> loadWeekData(_uiState.value.selectedWeekStart, userTasks)
                TaskPanelViewType.YEAR -> loadYearData(_uiState.value.selectedYear, userTasks)
                else -> {}
            }
            
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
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

    fun navigateToPrevious() {
        when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> setSelectedDate(_uiState.value.selectedDate.minusDays(1))
            TaskPanelViewType.WEEK -> setSelectedWeek(_uiState.value.selectedWeekStart.minusWeeks(1))
            TaskPanelViewType.YEAR -> setSelectedYear(_uiState.value.selectedYear - 1)
            else -> {}
        }
    }

    fun navigateToNext() {
        when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> setSelectedDate(_uiState.value.selectedDate.plusDays(1))
            TaskPanelViewType.WEEK -> setSelectedWeek(_uiState.value.selectedWeekStart.plusWeeks(1))
            TaskPanelViewType.YEAR -> setSelectedYear(_uiState.value.selectedYear + 1)
            else -> {}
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
            val calendarTask = _allTasks.find { it.id == taskId }
            calendarTask?.let {
                val newStatus = if (it.status == TaskStatus.COMPLETED) TaskStatus.PENDING else TaskStatus.COMPLETED
                val updatedCalendarTask = it.copy(
                    status = newStatus,
                    completedAt = if (newStatus == TaskStatus.COMPLETED) LocalDateTime.now() else null
                )
                taskRepository.update(updatedCalendarTask.toTask())
            }
        }
    }
    
    private fun getCurrentTasks(): List<CalendarTask> {
        return when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> _uiState.value.dayTaskData?.tasks ?: emptyList()
            TaskPanelViewType.WEEK -> _uiState.value.weekTaskData?.dailyData?.flatMap { it.tasks } ?: emptyList()
            TaskPanelViewType.YEAR -> _uiState.value.yearTaskData?.monthlyData?.flatMap { it.tasks } ?: emptyList()
            else -> emptyList()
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
            if (title.isBlank()) {
                return@launch
            }

            val newCalendarTask = CalendarTask(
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
            
            taskRepository.insert(newCalendarTask.toTask(isNewTask = true))
        }
    }
    
    private fun refreshCurrentView() {
        when (_uiState.value.currentViewType) {
            TaskPanelViewType.DAY -> loadDayData(_uiState.value.selectedDate, _allTasks)
            TaskPanelViewType.WEEK -> loadWeekData(_uiState.value.selectedWeekStart, _allTasks)
            TaskPanelViewType.YEAR -> loadYearData(_uiState.value.selectedYear, _allTasks)
            else -> {}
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
            else -> {}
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

    private fun Task.toCalendarTask(): CalendarTask {
        return CalendarTask(
            id = this.firestoreId ?: this.id.toString(),
            title = this.title,
            description = this.description,
            category = TaskCategory.PERSONAL, // Default value, as it's not in the Task entity
            priority = TaskPriority.values().find { it.level == this.priority } ?: TaskPriority.MEDIUM,
            status = if (this.status == 1) TaskStatus.COMPLETED else TaskStatus.PENDING,
            dueDate = LocalDate.ofEpochDay(this.dueDate),
            createdAt = LocalDateTime.ofEpochSecond(this.updatedAt, 0, ZoneOffset.UTC)
        )
    }

    private fun CalendarTask.toTask(isNewTask: Boolean = false): Task {
        return Task(
            id = if (isNewTask) 0 else this.id.toIntOrNull() ?: 0,
            title = this.title,
            description = this.description,
            priority = this.priority.level,
            dueDate = this.dueDate.toEpochDay(),
            status = if (this.status == TaskStatus.COMPLETED) 1 else 0,
            updatedAt = System.currentTimeMillis(),
            isSynced = false,
            firestoreId = if (isNewTask) null else this.id
        )
    }
}

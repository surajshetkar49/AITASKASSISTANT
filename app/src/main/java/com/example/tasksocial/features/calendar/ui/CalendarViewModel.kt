package com.example.tasksocial.features.calendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import com.example.tasksocial.features.calendar.data.*
import com.example.tasksocial.features.task_panel.data.TaskRepository
import com.example.tasksocial.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneOffset
import java.util.*
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()
    
    init {
        loadInitialData()
        loadTasksFromDatabase()
    }
    
    fun onEvent(event: CalendarUiEvent) {
        when (event) {
            is CalendarUiEvent.LoadCalendarData -> loadCalendarData()
            is CalendarUiEvent.RefreshData -> refreshData()
            
            // View Navigation
            is CalendarUiEvent.ChangeViewType -> changeViewType(event.viewType)
            is CalendarUiEvent.SelectDate -> selectDate(event.date)
            is CalendarUiEvent.NavigateToMonth -> navigateToMonth(event.month)
            is CalendarUiEvent.NavigateToWeek -> navigateToWeek(event.weekStart)
            is CalendarUiEvent.NavigateToToday -> navigateToToday()
            is CalendarUiEvent.NavigateToPrevious -> navigateToPrevious()
            is CalendarUiEvent.NavigateToNext -> navigateToNext()
            
            // Task Management
            is CalendarUiEvent.CreateTask -> createTask(event.task)
            is CalendarUiEvent.UpdateTask -> updateTask(event.task)
            is CalendarUiEvent.DeleteTask -> deleteTask(event.taskId)
            is CalendarUiEvent.CompleteTask -> completeTask(event.taskId)
            is CalendarUiEvent.MarkTaskInProgress -> markTaskInProgress(event.taskId)
            is CalendarUiEvent.RescheduleTask -> rescheduleTask(event.taskId, event.newDate, event.newTime)
            
            // Event Management
            is CalendarUiEvent.CreateEvent -> createEvent(event.event)
            is CalendarUiEvent.UpdateEvent -> updateEvent(event.event)
            is CalendarUiEvent.DeleteEvent -> deleteEvent(event.eventId)
            
            // AI Features
            is CalendarUiEvent.GenerateDailyAgenda -> generateDailyAgenda()
            is CalendarUiEvent.GenerateWeeklyInsights -> generateWeeklyInsights()
            is CalendarUiEvent.AcceptAISuggestion -> acceptAISuggestion(event.suggestion)
            is CalendarUiEvent.DismissAISuggestion -> dismissAISuggestion(event.suggestionId)
            
            // UI Actions
            is CalendarUiEvent.ShowTaskCreationDialog -> showTaskCreationDialog()
            is CalendarUiEvent.HideTaskCreationDialog -> hideTaskCreationDialog()
            is CalendarUiEvent.ShowEventCreationDialog -> showEventCreationDialog()
            is CalendarUiEvent.HideEventCreationDialog -> hideEventCreationDialog()
            is CalendarUiEvent.ShowTaskDetails -> showTaskDetails(event.task)
            is CalendarUiEvent.HideTaskDetailsDialog -> hideTaskDetailsDialog()
            is CalendarUiEvent.ShowDateDetailsDialog -> showDateDetailsDialog(event.date)
            is CalendarUiEvent.HideDateDetailsDialog -> hideDateDetailsDialog()
            is CalendarUiEvent.ShowFiltersDialog -> showFiltersDialog()
            is CalendarUiEvent.HideFiltersDialog -> hideFiltersDialog()
            is CalendarUiEvent.ShowInsightsDialog -> showInsightsDialog()
            is CalendarUiEvent.HideInsightsDialog -> hideInsightsDialog()
            is CalendarUiEvent.ShowAIAgendaDialog -> showAIAgendaDialog()
            is CalendarUiEvent.HideAIAgendaDialog -> hideAIAgendaDialog()
            is CalendarUiEvent.ToggleProductivityHeatmap -> toggleProductivityHeatmap()
            
            // Filters
            is CalendarUiEvent.UpdateFilter -> updateFilter(event.filter)
            is CalendarUiEvent.ClearFilters -> clearFilters()
            
            // Notifications
            is CalendarUiEvent.UpdateNotificationSettings -> updateNotificationSettings(event.settings)
            is CalendarUiEvent.ScheduleReminder -> scheduleReminder(event.taskId, event.reminderTime)
            is CalendarUiEvent.SnoozeReminder -> snoozeReminder(event.taskId, event.snoozeMinutes)
            
            // Error Handling
            is CalendarUiEvent.ShowError -> showError(event.message)
            is CalendarUiEvent.ClearError -> clearError()
        }
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Initialize with empty data - real user data will be loaded from database
            val emptyTasks = emptyList<CalendarTask>()
            val emptyEvents = emptyList<CalendarEvent>()
            val emptyProductivityData = emptyMap<LocalDate, DayProductivity>()
            val defaultBadges = getDefaultBadges()
            
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                tasks = emptyTasks,
                events = emptyEvents,
                productivityData = emptyProductivityData,
                badges = defaultBadges,
                currentStreak = 0,
                weeklyCompletionRate = 0f,
                monthlyCompletionRate = 0f
            )
            
            updateTasksForSelectedDate()
            generateDailyAgenda()
        }
    }
    
    private fun loadTasksFromDatabase() {
        viewModelScope.launch {
            taskRepository.getAllTasks().collect { tasks ->
                val calendarTasks = tasks.map { it.toCalendarTask() }
                _uiState.value = _uiState.value.copy(
                    tasks = calendarTasks
                )
                updateTasksForSelectedDate()
                generateDailyAgenda()
            }
        }
    }
    
    // Convert Task entity to CalendarTask
    private fun Task.toCalendarTask(): CalendarTask {
        return CalendarTask(
            id = this.firestoreId ?: this.id.toString(),
            title = this.title,
            description = this.description,
            category = TaskCategory.PERSONAL, // Default category since Task doesn't have one
            priority = when (this.priority) {
                1 -> TaskPriority.LOW
                2 -> TaskPriority.MEDIUM
                3 -> TaskPriority.HIGH
                else -> TaskPriority.MEDIUM
            },
            status = if (this.status == 1) TaskStatus.COMPLETED else TaskStatus.PENDING,
            dueDate = LocalDate.ofEpochDay(this.dueDate),
            createdAt = LocalDateTime.ofEpochSecond(this.updatedAt, 0, ZoneOffset.UTC)
        )
    }
    
    // Convert CalendarTask to Task entity
    private fun CalendarTask.toTask(): Task {
        return Task(
            id = 0, // Will be auto-generated
            title = this.title,
            description = this.description,
            priority = this.priority.level,
            dueDate = this.dueDate.toEpochDay(),
            status = if (this.status == TaskStatus.COMPLETED) 1 else 0,
            updatedAt = System.currentTimeMillis(),
            isSynced = false,
            firestoreId = this.id
        )
    }
    
    private fun loadCalendarData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            // Load fresh data from database
            loadTasksFromDatabase()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
    
    private fun refreshData() {
        loadCalendarData()
    }
    
    // View Navigation Methods
    private fun changeViewType(viewType: CalendarViewType) {
        _uiState.value = _uiState.value.copy(currentViewType = viewType)
    }
    
    private fun selectDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        updateTasksForSelectedDate()
    }
    
    private fun navigateToMonth(month: YearMonth) {
        _uiState.value = _uiState.value.copy(currentMonth = month)
    }
    
    private fun navigateToWeek(weekStart: LocalDate) {
        _uiState.value = _uiState.value.copy(currentWeekStart = weekStart)
    }
    
    private fun navigateToToday() {
        val today = LocalDate.now()
        _uiState.value = _uiState.value.copy(
            selectedDate = today,
            currentMonth = YearMonth.from(today),
            currentWeekStart = today.minusDays(today.dayOfWeek.value - 1L)
        )
        updateTasksForSelectedDate()
    }
    
    private fun navigateToPrevious() {
        when (_uiState.value.currentViewType) {
            CalendarViewType.MONTHLY -> {
                val prevMonth = _uiState.value.currentMonth.minusMonths(1)
                _uiState.value = _uiState.value.copy(currentMonth = prevMonth)
            }
            CalendarViewType.WEEKLY -> {
                val prevWeek = _uiState.value.currentWeekStart.minusWeeks(1)
                _uiState.value = _uiState.value.copy(currentWeekStart = prevWeek)
            }
            CalendarViewType.DAILY -> {
                val prevDay = _uiState.value.selectedDate.minusDays(1)
                selectDate(prevDay)
            }
        }
    }
    
    private fun navigateToNext() {
        when (_uiState.value.currentViewType) {
            CalendarViewType.MONTHLY -> {
                val nextMonth = _uiState.value.currentMonth.plusMonths(1)
                _uiState.value = _uiState.value.copy(currentMonth = nextMonth)
            }
            CalendarViewType.WEEKLY -> {
                val nextWeek = _uiState.value.currentWeekStart.plusWeeks(1)
                _uiState.value = _uiState.value.copy(currentWeekStart = nextWeek)
            }
            CalendarViewType.DAILY -> {
                val nextDay = _uiState.value.selectedDate.plusDays(1)
                selectDate(nextDay)
            }
        }
    }
    
    // Task Management Methods
    
    private fun createTask(task: CalendarTask) {
        viewModelScope.launch {
            // Convert CalendarTask to Task entity and save to database
            val taskEntity = task.toTask()
            taskRepository.insert(taskEntity)
            
            // Update UI state
            val updatedTasks = _uiState.value.tasks + task
            _uiState.value = _uiState.value.copy(
                tasks = updatedTasks,
                showTaskCreationDialog = false
            )
            updateTasksForSelectedDate()
        }
    }
    
    private fun updateTask(task: CalendarTask) {
        viewModelScope.launch {
            // Convert CalendarTask to Task entity and update in database
            val taskEntity = task.toTask()
            taskRepository.update(taskEntity)
            
            // Update UI state
            val updatedTasks = _uiState.value.tasks.map { if (it.id == task.id) task else it }
            _uiState.value = _uiState.value.copy(tasks = updatedTasks)
            updateTasksForSelectedDate()
        }
    }
    
    private fun deleteTask(taskId: String) {
        viewModelScope.launch {
            // Find the task in current UI state to get the entity
            val taskToDelete = _uiState.value.tasks.find { it.id == taskId }
            taskToDelete?.let {
                // Convert to Task entity and delete from database
                val taskEntity = it.toTask()
                taskRepository.delete(taskEntity)
            }
            
            // Update UI state
            val updatedTasks = _uiState.value.tasks.filter { it.id != taskId }
            _uiState.value = _uiState.value.copy(tasks = updatedTasks)
            updateTasksForSelectedDate()
        }
    }
    
    private fun completeTask(taskId: String) {
        viewModelScope.launch {
            val updatedTasks = _uiState.value.tasks.map { task ->
                if (task.id == taskId) {
                    task.copy(
                        status = TaskStatus.COMPLETED,
                        completedAt = LocalDateTime.now()
                    )
                } else task
            }
            
            // Update the task in database
            val taskToUpdate = updatedTasks.find { it.id == taskId }
            taskToUpdate?.let {
                val taskEntity = Task(
                    id = it.id.toIntOrNull() ?: 0,
                    title = it.title,
                    description = it.description,
                    priority = it.priority.level,
                    dueDate = it.dueDate.toEpochDay(),
                    status = 1,
                    updatedAt = System.currentTimeMillis(),
                    isSynced = false,
                    firestoreId = it.id
                )
                taskRepository.update(taskEntity)
            }
            
            // Update UI state
            _uiState.value = _uiState.value.copy(tasks = updatedTasks)
            updateTasksForSelectedDate()
            checkForNewBadges()
        }
    }
    
    private fun markTaskInProgress(taskId: String) {
        val updatedTasks = _uiState.value.tasks.map { task ->
            if (task.id == taskId) task.copy(status = TaskStatus.IN_PROGRESS) else task
        }
        _uiState.value = _uiState.value.copy(tasks = updatedTasks)
        updateTasksForSelectedDate()
    }
    
    private fun rescheduleTask(taskId: String, newDate: LocalDate, newTime: LocalTime?) {
        val updatedTasks = _uiState.value.tasks.map { task ->
            if (task.id == taskId) {
                task.copy(dueDate = newDate, dueTime = newTime)
            } else task
        }
        _uiState.value = _uiState.value.copy(tasks = updatedTasks)
        updateTasksForSelectedDate()
    }
    
    // Event Management Methods
    private fun createEvent(event: CalendarEvent) {
        val updatedEvents = _uiState.value.events + event
        _uiState.value = _uiState.value.copy(
            events = updatedEvents,
            showEventCreationDialog = false
        )
        updateTasksForSelectedDate()
    }
    
    private fun updateEvent(event: CalendarEvent) {
        val updatedEvents = _uiState.value.events.map { if (it.id == event.id) event else it }
        _uiState.value = _uiState.value.copy(events = updatedEvents)
        updateTasksForSelectedDate()
    }
    
    private fun deleteEvent(eventId: String) {
        val updatedEvents = _uiState.value.events.filter { it.id != eventId }
        _uiState.value = _uiState.value.copy(events = updatedEvents)
        updateTasksForSelectedDate()
    }
    
    // AI Features
    private fun generateDailyAgenda() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGeneratingAgenda = true)
            
            val selectedDate = _uiState.value.selectedDate
            val tasksForDay = _uiState.value.tasks.filter { it.dueDate == selectedDate }
            val eventsForDay = _uiState.value.events.filter { 
                it.startDateTime.toLocalDate() == selectedDate 
            }
            
            val totalTime = tasksForDay.sumOf { it.estimatedDuration ?: 0 }
            val freeSlots = calculateFreeTimeSlots(tasksForDay, eventsForDay)
            val suggestions = generateAISuggestions()
            val motivationalMessage = generateMotivationalMessage(tasksForDay.size)
            
            val agenda = DailyAgenda(
                date = selectedDate,
                tasks = tasksForDay,
                events = eventsForDay,
                suggestions = suggestions,
                totalEstimatedTime = totalTime,
                freeTimeSlots = freeSlots,
                motivationalMessage = motivationalMessage
            )
            
            _uiState.value = _uiState.value.copy(
                dailyAgenda = agenda,
                isGeneratingAgenda = false
            )
        }
    }
    
    private fun generateWeeklyInsights() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGeneratingInsights = true)
            
            // Return empty insights - real insights will be generated based on user data
            _uiState.value = _uiState.value.copy(
                insights = emptyList(),
                isGeneratingInsights = false,
                lastInsightUpdate = LocalDate.now()
            )
        }
    }
    
    private fun generateAISuggestions(): List<AISuggestion> {
        // Return empty suggestions - real AI suggestions will be generated based on user data
        return emptyList()
    }
    
    private fun acceptAISuggestion(suggestion: AISuggestion) {
        when (suggestion.type) {
            AISuggestionType.SCHEDULE_TASK -> {
                // Implement task scheduling logic
            }
            AISuggestionType.RESCHEDULE_CONFLICT -> {
                // Implement conflict resolution
            }
            AISuggestionType.BREAK_REMINDER -> {
                // Schedule break reminder
            }
            AISuggestionType.PRODUCTIVITY_TIP -> {
                // Apply productivity tip
            }
        }
        dismissAISuggestion(suggestion.id)
    }
    
    private fun dismissAISuggestion(suggestionId: String) {
        val updatedSuggestions = _uiState.value.aiSuggestions.filter { it.id != suggestionId }
        _uiState.value = _uiState.value.copy(aiSuggestions = updatedSuggestions)
    }
    
    // UI State Management
    private fun showTaskCreationDialog() {
        _uiState.value = _uiState.value.copy(showTaskCreationDialog = true)
    }
    
    private fun hideTaskCreationDialog() {
        _uiState.value = _uiState.value.copy(showTaskCreationDialog = false)
    }
    
    private fun showEventCreationDialog() {
        _uiState.value = _uiState.value.copy(showEventCreationDialog = true)
    }
    
    private fun hideEventCreationDialog() {
        _uiState.value = _uiState.value.copy(showEventCreationDialog = false)
    }
    
    private fun showTaskDetails(task: CalendarTask) {
        _uiState.value = _uiState.value.copy(
            selectedTask = task,
            showTaskDetailsDialog = true
        )
    }
    
    private fun hideTaskDetailsDialog() {
        _uiState.value = _uiState.value.copy(
            selectedTask = null,
            showTaskDetailsDialog = false
        )
    }
    
    private fun showFiltersDialog() {
        _uiState.value = _uiState.value.copy(showFiltersDialog = true)
    }
    
    private fun hideFiltersDialog() {
        _uiState.value = _uiState.value.copy(showFiltersDialog = false)
    }
    
    private fun showInsightsDialog() {
        _uiState.value = _uiState.value.copy(showInsightsDialog = true)
    }
    
    private fun hideInsightsDialog() {
        _uiState.value = _uiState.value.copy(showInsightsDialog = false)
    }
    
    private fun showAIAgendaDialog() {
        _uiState.value = _uiState.value.copy(showAIAgendaDialog = true)
        generateDailyAgenda()
    }
    
    private fun hideAIAgendaDialog() {
        _uiState.value = _uiState.value.copy(showAIAgendaDialog = false)
    }
    
    private fun showDateDetailsDialog(date: LocalDate) {
        _uiState.value = _uiState.value.copy(
            selectedDate = date,
            showDateDetailsDialog = true
        )
        updateTasksForSelectedDate()
    }
    
    private fun hideDateDetailsDialog() {
        _uiState.value = _uiState.value.copy(showDateDetailsDialog = false)
    }
    
    private fun toggleProductivityHeatmap() {
        _uiState.value = _uiState.value.copy(
            showProductivityHeatmap = !_uiState.value.showProductivityHeatmap
        )
    }
    
    // Filter Management
    private fun updateFilter(filter: CalendarFilter) {
        _uiState.value = _uiState.value.copy(activeFilter = filter)
        updateTasksForSelectedDate()
    }
    
    private fun clearFilters() {
        _uiState.value = _uiState.value.copy(activeFilter = CalendarFilter())
        updateTasksForSelectedDate()
    }
    
    // Notification Management
    private fun updateNotificationSettings(settings: NotificationSettings) {
        _uiState.value = _uiState.value.copy(notificationSettings = settings)
    }
    
    private fun scheduleReminder(taskId: String, reminderTime: LocalDateTime) {
        // In a real app, this would schedule a system notification
        val updatedTasks = _uiState.value.tasks.map { task ->
            if (task.id == taskId) task.copy(reminderTime = reminderTime) else task
        }
        _uiState.value = _uiState.value.copy(tasks = updatedTasks)
    }
    
    private fun snoozeReminder(taskId: String, snoozeMinutes: Int) {
        val task = _uiState.value.tasks.find { it.id == taskId }
        task?.let {
            val newReminderTime = LocalDateTime.now().plusMinutes(snoozeMinutes.toLong())
            scheduleReminder(taskId, newReminderTime)
        }
    }
    
    // Error Handling
    private fun showError(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message)
    }
    
    private fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    // Helper Methods
    private fun updateTasksForSelectedDate() {
        val selectedDate = _uiState.value.selectedDate
        val filter = _uiState.value.activeFilter
        
        val tasksForDate = _uiState.value.tasks.filter { task ->
            task.dueDate == selectedDate &&
            filter.categories.contains(task.category) &&
            filter.priorities.contains(task.priority) &&
            filter.statuses.contains(task.status)
        }
        
        val eventsForDate = _uiState.value.events.filter { event ->
            event.startDateTime.toLocalDate() == selectedDate
        }
        
        _uiState.value = _uiState.value.copy(
            tasksForSelectedDate = tasksForDate,
            eventsForSelectedDate = eventsForDate
        )
    }
    
    private fun calculateCurrentStreak(productivityData: Map<LocalDate, DayProductivity>): Int {
        var streak = 0
        var currentDate = LocalDate.now()
        
        while (productivityData[currentDate]?.let { it.tasksCompleted > 0 } == true) {
            streak++
            currentDate = currentDate.minusDays(1)
        }
        
        return streak
    }
    
    private fun calculateWeeklyCompletionRate(tasks: List<CalendarTask>): Float {
        val weekStart = LocalDate.now().minusDays(LocalDate.now().dayOfWeek.value - 1L)
        val weekEnd = weekStart.plusDays(6)
        
        val weekTasks = tasks.filter { it.dueDate in weekStart..weekEnd }
        val completedTasks = weekTasks.count { it.status == TaskStatus.COMPLETED }
        
        return if (weekTasks.isNotEmpty()) completedTasks.toFloat() / weekTasks.size else 0f
    }
    
    private fun calculateMonthlyCompletionRate(tasks: List<CalendarTask>): Float {
        val monthStart = LocalDate.now().withDayOfMonth(1)
        val monthEnd = monthStart.plusMonths(1).minusDays(1)
        
        val monthTasks = tasks.filter { it.dueDate in monthStart..monthEnd }
        val completedTasks = monthTasks.count { it.status == TaskStatus.COMPLETED }
        
        return if (monthTasks.isNotEmpty()) completedTasks.toFloat() / monthTasks.size else 0f
    }
    
    private fun calculateFreeTimeSlots(
        tasks: List<CalendarTask>,
        events: List<CalendarEvent>
    ): List<Pair<LocalTime, LocalTime>> {
        // Simplified free time calculation
        val busySlots = mutableListOf<Pair<LocalTime, LocalTime>>()
        
        tasks.forEach { task ->
            task.dueTime?.let { time ->
                val endTime = time.plusMinutes((task.estimatedDuration ?: 0).toLong())
                busySlots.add(time to endTime)
            }
        }
        
        events.forEach { event ->
            busySlots.add(event.startDateTime.toLocalTime() to event.endDateTime.toLocalTime())
        }
        
        // Return sample free slots (in a real app, this would calculate actual free time)
        return listOf(
            LocalTime.of(9, 0) to LocalTime.of(10, 30),
            LocalTime.of(14, 0) to LocalTime.of(16, 0)
        )
    }
    
    private fun generateMotivationalMessage(taskCount: Int): String {
        return when {
            taskCount == 0 -> "Perfect day for planning ahead! 🌟"
            taskCount <= 3 -> "You've got this! Just $taskCount tasks to conquer today 💪"
            taskCount <= 6 -> "Busy day ahead! Break it down and tackle one at a time 🎯"
            else -> "Wow, $taskCount tasks! Remember to take breaks and stay focused 🚀"
        }
    }
    
    private fun checkForNewBadges() {
        // Check for achievement unlocks based on completed tasks
        val completedToday = _uiState.value.tasks.count { 
            it.status == TaskStatus.COMPLETED && 
            it.completedAt?.toLocalDate() == LocalDate.now() 
        }
        
        if (completedToday >= 5) {
            // Unlock "Productive Day" badge
            val updatedBadges = _uiState.value.badges.map { badge ->
                if (badge.id == "productive_day" && !badge.isUnlocked) {
                    badge.copy(isUnlocked = true, unlockedAt = LocalDateTime.now())
                } else badge
            }
            _uiState.value = _uiState.value.copy(badges = updatedBadges)
        }
    }
    
    
    private fun getDefaultBadges(): List<ProductivityBadge> {
        return listOf(
            ProductivityBadge(
                id = "first_task",
                title = "First Steps",
                description = "Complete your first task",
                icon = Icons.Default.Star,
                color = Color(0xFFFFD700),
                isUnlocked = false,
                requirement = "Complete 1 task"
            ),
            ProductivityBadge(
                id = "productive_day",
                title = "Productive Day",
                description = "Complete 5 tasks in one day",
                icon = Icons.Default.EmojiEvents,
                color = Color(0xFF4CAF50),
                isUnlocked = false,
                requirement = "Complete 5 tasks in one day"
            ),
            ProductivityBadge(
                id = "week_streak",
                title = "Week Warrior",
                description = "Complete tasks for 7 days straight",
                icon = Icons.Default.LocalFireDepartment,
                color = Color(0xFFFF5722),
                isUnlocked = false,
                requirement = "7-day completion streak"
            )
        )
    }
}

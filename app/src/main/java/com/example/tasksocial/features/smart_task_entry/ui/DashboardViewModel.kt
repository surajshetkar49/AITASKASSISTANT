package com.example.tasksocial.features.smart_task_entry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasksocial.features.task_panel.data.TaskRepository
import com.example.tasksocial.features.calendar.data.*
import com.example.tasksocial.data.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import android.util.Log

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        observeTaskData()
    }
    
    private fun observeTaskData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                Log.d("DashboardViewModel", "Starting to observe task data")
                
                // Test repository connection first
                Log.d("DashboardViewModel", "Testing repository connection...")
                val taskRepository = this@DashboardViewModel.taskRepository
                Log.d("DashboardViewModel", "Repository instance: $taskRepository")
                
                taskRepository.getAllTasks()
                    .map { tasks -> 
                        Log.d("DashboardViewModel", "Received ${tasks.size} tasks from database")
                        if (tasks.isEmpty()) {
                            Log.w("DashboardViewModel", "No tasks found in database!")
                        }
                        tasks.forEach { task ->
                            Log.d("DashboardViewModel", "Raw task: id=${task.id}, title=${task.title}, dueDate=${task.dueDate}, status=${task.status}")
                        }
                        tasks.map { task ->
                            try {
                                task.toCalendarTask()
                            } catch (e: Exception) {
                                Log.e("DashboardViewModel", "Error converting task ${task.id}: ${e.message}")
                                null
                            }
                        }.filterNotNull()
                    }
                    .collect { allTasks ->
                        Log.d("DashboardViewModel", "Total tasks received: ${allTasks.size}")
                        
                        // Debug: Print all task dates
                        allTasks.forEach { task ->
                            Log.d("DashboardViewModel", "Task: ${task.title}, Due: ${task.dueDate}, Status: ${task.status}")
                        }
                        
                        // Filter today's tasks
                        val today = LocalDate.now()
                        Log.d("DashboardViewModel", "Today's date: $today")
                        val todayTasks = allTasks.filter { it.dueDate == today }
                        
                        // Filter weekly tasks (current week)
                        val weekStart = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                        val weekEnd = weekStart.plusDays(6)
                        Log.d("DashboardViewModel", "Week range: $weekStart to $weekEnd")
                        val weeklyTasks = allTasks.filter { it.dueDate in weekStart..weekEnd }
                        
                        Log.d("DashboardViewModel", "Today's tasks: ${todayTasks.size}, Weekly tasks: ${weeklyTasks.size}")
                        Log.d("DashboardViewModel", "Today's completed: ${todayTasks.count { it.status == TaskStatus.COMPLETED }}")
                        Log.d("DashboardViewModel", "Weekly completed: ${weeklyTasks.count { it.status == TaskStatus.COMPLETED }}")
                        
                        _uiState.value = _uiState.value.copy(
                            todayTasks = todayTasks,
                            weeklyTasks = weeklyTasks,
                            isLoading = false,
                            error = null
                        )
                    }
            } catch (e: Exception) {
                Log.e("DashboardViewModel", "Failed to load tasks: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load tasks: ${e.message}"
                )
            }
        }
    }
    
    fun refreshData() {
        // Data is automatically updated via Flow, but this can be used for manual refresh
        observeTaskData()
    }
    
    // Debug function to create test tasks
    fun createTestTasks() {
        viewModelScope.launch {
            try {
                Log.d("DashboardViewModel", "=== CREATING TEST TASKS ===")
                val today = LocalDate.now()
                val todayEpoch = today.toEpochDay()
                Log.d("DashboardViewModel", "Today's date: $today, epoch: $todayEpoch")
                
                // Create a test task for today
                val testTask = Task(
                    id = 0,
                    title = "Test Task for Today",
                    description = "This is a test task created for debugging",
                    priority = 2,
                    dueDate = todayEpoch,
                    status = 0, // Pending
                    updatedAt = System.currentTimeMillis(),
                    estimatedDuration = 30,
                    isSynced = false,
                    firestoreId = null
                )
                
                Log.d("DashboardViewModel", "Inserting test task: $testTask")
                taskRepository.insert(testTask)
                Log.d("DashboardViewModel", "Successfully inserted test task for today")
                
                // Create a completed task for today
                val completedTask = Task(
                    id = 0,
                    title = "Completed Test Task",
                    description = "This is a completed test task",
                    priority = 1,
                    dueDate = todayEpoch,
                    status = 1, // Completed
                    updatedAt = System.currentTimeMillis(),
                    estimatedDuration = 30,
                    isSynced = false,
                    firestoreId = null
                )
                
                Log.d("DashboardViewModel", "Inserting completed task: $completedTask")
                taskRepository.insert(completedTask)
                Log.d("DashboardViewModel", "Successfully inserted completed test task for today")
                
                // Wait a moment and check if tasks are there
                kotlinx.coroutines.delay(1000)
                val currentTasks = taskRepository.getAllTasks().first()
                Log.d("DashboardViewModel", "Total tasks in database after insertion: ${currentTasks.size}")
                currentTasks.forEach { task ->
                    Log.d("DashboardViewModel", "Task in DB: id=${task.id}, title=${task.title}, dueDate=${task.dueDate}, status=${task.status}")
                }
                
            } catch (e: Exception) {
                Log.e("DashboardViewModel", "Error creating test tasks: ${e.message}", e)
            }
        }
    }
}

data class DashboardUiState(
    val todayTasks: List<CalendarTask> = emptyList(),
    val weeklyTasks: List<CalendarTask> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

// Extension function to convert Task to CalendarTask
private fun Task.toCalendarTask(): CalendarTask {
    Log.d("DashboardViewModel", "Converting Task: id=${this.id}, title=${this.title}, dueDate=${this.dueDate}, status=${this.status}")
    
    val dueDate = LocalDate.ofEpochDay(this.dueDate)
    val status = if (this.status == 1) TaskStatus.COMPLETED else TaskStatus.PENDING
    
    Log.d("DashboardViewModel", "Converted dueDate: $dueDate, status: $status")
    
    return CalendarTask(
        id = this.firestoreId ?: this.id.toString(),
        title = this.title,
        description = this.description,
        category = when (this.priority) {
            1 -> TaskCategory.PERSONAL
            2 -> TaskCategory.WORK
            else -> TaskCategory.STUDY
        },
        priority = when (this.priority) {
            1 -> TaskPriority.LOW
            2 -> TaskPriority.MEDIUM
            else -> TaskPriority.HIGH
        },
        dueDate = dueDate,
        dueTime = null,
        status = status,
        createdAt = LocalDate.ofEpochDay(this.updatedAt / (24 * 60 * 60 * 1000)).atStartOfDay(),
        completedAt = if (this.status == 1) LocalDateTime.now() else null
    )
}

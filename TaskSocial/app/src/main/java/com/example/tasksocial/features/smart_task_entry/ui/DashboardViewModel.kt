package com.example.tasksocial.features.smart_task_entry.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasksocial.core.data.local.repository.LocalTaskRepository
import com.example.tasksocial.core.data.local.database.DatabaseProvider
import com.example.tasksocial.features.calendar.data.CalendarTask
import com.google.firebase.auth.FirebaseAuth
import com.example.tasksocial.core.auth.AuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardUiState(
    val todaysTasks: List<CalendarTask> = emptyList(),
    val weeklyTasks: List<CalendarTask> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val taskRepository: LocalTaskRepository? by lazy {
        try {
            DatabaseProvider.initialize(application)
            DatabaseProvider.getTaskRepository()
        } catch (e: Exception) {
            android.util.Log.e("DashboardViewModel", "Failed to initialize database", e)
            null
        }
    }

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadTaskData()
    }

    private fun getCurrentUserId(): String? {
        return try {
            val firebaseUser = FirebaseAuth.getInstance().currentUser
            if (firebaseUser != null && firebaseUser.uid.isNotBlank()) {
                return firebaseUser.uid
            }
            val user = AuthManager.getCurrentUser()
            user?.id?.ifBlank { null }
        } catch (e: Exception) {
            null
        }
    }

    private fun loadTaskData() {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            if (userId == null) {
                _uiState.value = DashboardUiState(isLoading = false)
                return@launch
            }

            taskRepository?.getTasks(userId)?.collect { allTasks ->
                val today = LocalDate.now()
                val weekStart = today.with(java.time.DayOfWeek.MONDAY)
                val weekEnd = weekStart.plusDays(6)

                val todaysTasks = allTasks.filter { it.dueDate == today }
                val weeklyTasks = allTasks.filter { it.dueDate in weekStart..weekEnd }

                _uiState.value = DashboardUiState(
                    todaysTasks = todaysTasks,
                    weeklyTasks = weeklyTasks,
                    isLoading = false
                )
            }
        }
    }
}

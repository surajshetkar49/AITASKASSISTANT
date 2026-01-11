package com.example.aitaskassistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasksocial.data.Task
import com.example.aitaskassistant.repository.SyncRepository
import com.example.aitaskassistant.repository.TaskRepository
import com.example.tasksocial.core.data.repository.stats.StatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val syncRepository: SyncRepository,
    private val statsRepository: StatsRepository
) : ViewModel() {

    /**
     * A StateFlow that holds the current list of tasks.
     * The UI can collect this flow to automatically receive updates when the data changes.
     */
        val tasks: StateFlow<List<Task>> = taskRepository.getAllTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    /**
     * Adds a new task.
     * The operation is delegated to the TaskRepository and executed in a background coroutine.
     *
     * @param task The new task to add.
     */
        fun addTask(task: Task) {
        viewModelScope.launch {
            taskRepository.addTask(task)
            statsRepository.updateStatsOnTaskAdded()
            // After adding, trigger a sync to upload the new task immediately.
            triggerSync()
        }
    }

    /**
     * Updates an existing task.
     *
     * @param task The task with updated information.
     */
        fun updateTask(task: Task) {
        viewModelScope.launch {
            // Prevent infinite loop by checking if the task has actually changed.
            val currentTask = tasks.value.find { it.id == task.id }
            if (currentTask == task) {
                return@launch // No changes to update
            }

            // Check if the task is being marked as completed
            if (currentTask?.status != 2 && task.status == 2) {
                statsRepository.updateStatsOnTaskCompleted()
            }

            taskRepository.updateTask(task)
            // Trigger sync to upload the changes.
            triggerSync()
        }
    }

    /**
     * Deletes a task.
     * Note: This currently only deletes the task locally. The SyncRepository needs to be
     * enhanced to handle propagation of deletions to Firestore.
     *
     * @param task The task to delete.
     */
        fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
            statsRepository.updateStatsOnTaskDeleted()
            // A sync is needed here to inform Firestore about the deletion.
            // This requires a more advanced sync strategy (e.g., using a 'deleted' flag).
            triggerSync()
        }
    }

    /**
     * Manually triggers a one-time synchronization process.
     * This is useful for a "refresh" button in the UI.
     */
    fun triggerSync() {
        viewModelScope.launch {
            syncRepository.sync()
        }
    }

    /**
     * Schedules a periodic background synchronization task using WorkManager.
     * The task is set to run roughly every 12 hours and requires a network connection.
     */
}

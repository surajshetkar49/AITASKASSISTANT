package com.example.tasksocial.core.data.local.repository

import com.example.tasksocial.core.data.local.database.AppDatabase
import com.example.tasksocial.core.data.local.database.entities.TaskEntity
import com.example.tasksocial.features.calendar.data.CalendarTask
import com.example.tasksocial.features.calendar.data.TaskCategory
import com.example.tasksocial.features.calendar.data.TaskPriority
import com.example.tasksocial.features.calendar.data.TaskStatus
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class LocalTaskRepository(private val database: AppDatabase) {
    
    private val taskDao = database.taskDao()
    private val gson = Gson()
    
    fun getTasks(userId: String): Flow<List<CalendarTask>> {
        return taskDao.getTasksByUserId(userId).map { entities ->
            entities.mapNotNull { it.toCalendarTask() }
        }
    }
    
    suspend fun getTasksSync(userId: String): List<CalendarTask> {
        return taskDao.getTasksByUserIdSync(userId).mapNotNull { it.toCalendarTask() }
    }
    
    suspend fun getTasksByDate(userId: String, date: LocalDate): List<CalendarTask> {
        return taskDao.getTasksByDate(userId, date.toString()).mapNotNull { it.toCalendarTask() }
    }
    
    suspend fun getTasksByStatus(userId: String, status: TaskStatus): List<CalendarTask> {
        return taskDao.getTasksByStatus(userId, status.name).mapNotNull { it.toCalendarTask() }
    }
    
    suspend fun getTaskById(taskId: String): CalendarTask? {
        return taskDao.getTaskById(taskId)?.toCalendarTask()
    }
    
    suspend fun insertTask(task: CalendarTask, userId: String) {
        taskDao.insertTask(task.toEntity(userId))
    }
    
    suspend fun updateTask(task: CalendarTask, userId: String) {
        taskDao.updateTask(task.toEntity(userId))
    }
    
    suspend fun updateTaskStatus(taskId: String, status: TaskStatus) {
        val completedAt = if (status == TaskStatus.COMPLETED) {
            LocalDateTime.now().toString()
        } else {
            null
        }
        taskDao.updateTaskStatus(
            taskId = taskId,
            status = status.name,
            completedAt = completedAt,
            isCompleted = status == TaskStatus.COMPLETED
        )
    }
    
    suspend fun deleteTask(taskId: String) {
        taskDao.deleteTaskById(taskId)
    }
    
    private fun TaskEntity.toCalendarTask(): CalendarTask? {
        return try {
            CalendarTask(
                id = this.id,
                title = this.title,
                description = this.description,
                category = TaskCategory.valueOf(this.category),
                priority = TaskPriority.valueOf(this.priority),
                status = TaskStatus.valueOf(this.status),
                dueDate = LocalDate.parse(this.dueDate),
                dueTime = this.dueTime?.let { LocalTime.parse(it) },
                reminderTime = null, // Not stored
                estimatedDuration = this.estimatedDuration,
                isAllDay = this.isAllDay,
                createdAt = LocalDateTime.parse(this.createdAt),
                completedAt = this.completedAt?.let { LocalDateTime.parse(it) },
                tags = if (this.tags.isNotEmpty()) {
                    try {
                        gson.fromJson(this.tags, Array<String>::class.java).toList()
                    } catch (e: Exception) {
                        emptyList()
                    }
                } else {
                    emptyList()
                }
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun CalendarTask.toEntity(userId: String): TaskEntity {
        return TaskEntity(
            id = this.id,
            userId = userId,
            title = this.title,
            description = this.description,
            dueDate = this.dueDate.toString(),
            dueTime = this.dueTime?.toString(),
            category = this.category.name,
            priority = this.priority.name,
            status = this.status.name,
            isCompleted = this.status == TaskStatus.COMPLETED,
            estimatedDuration = this.estimatedDuration,
            isAllDay = this.isAllDay,
            createdAt = this.createdAt.toString(),
            completedAt = this.completedAt?.toString(),
            updatedAt = LocalDateTime.now().toString(),
            tags = if (this.tags.isNotEmpty()) {
                gson.toJson(this.tags)
            } else {
                ""
            }
        )
    }
}

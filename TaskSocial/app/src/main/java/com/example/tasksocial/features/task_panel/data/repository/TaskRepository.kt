package com.example.tasksocial.features.task_panel.data.repository

import com.example.tasksocial.core.data.local.FirebaseClient
import com.example.tasksocial.features.calendar.data.CalendarTask
import com.example.tasksocial.features.calendar.data.TaskCategory
import com.example.tasksocial.features.calendar.data.TaskPriority
import com.example.tasksocial.features.calendar.data.TaskStatus
import com.example.tasksocial.features.task_panel.data.FirestoreCalendarTask
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class TaskRepository {

    private val db = FirebaseClient.firestore

    suspend fun getTasks(userId: String): List<CalendarTask> {
        return try {
            if (userId.isBlank()) {
                return emptyList()
            }
            val snapshot = db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreCalendarTask>()?.toCalendarTask()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getTasksByDate(userId: String, date: LocalDate): List<CalendarTask> {
        return try {
            if (userId.isBlank()) {
                return emptyList()
            }
            val dateStr = date.toString()
            val snapshot = db.collection("tasks")
                .whereEqualTo("userId", userId)
                .whereEqualTo("dueDate", dateStr)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreCalendarTask>()?.toCalendarTask()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getTasksByStatus(userId: String, status: TaskStatus): List<CalendarTask> {
        return try {
            if (userId.isBlank()) {
                return emptyList()
            }
            val snapshot = db.collection("tasks")
                .whereEqualTo("userId", userId)
                .whereEqualTo("status", status.name)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreCalendarTask>()?.toCalendarTask()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun addTask(task: CalendarTask, userId: String) {
        try {
            if (userId.isBlank()) {
                throw IllegalArgumentException("userId cannot be blank")
            }
            db.collection("tasks").document(task.id).set(task.toFirestoreCalendarTask(userId)).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun updateTask(task: CalendarTask, userId: String) {
        try {
            if (userId.isBlank()) {
                throw IllegalArgumentException("userId cannot be blank")
            }
            db.collection("tasks").document(task.id).set(task.toFirestoreCalendarTask(userId)).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun deleteTask(taskId: String) {
        try {
            if (taskId.isBlank()) {
                return
            }
            db.collection("tasks").document(taskId).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
            // Don't throw - deletion failures shouldn't crash the app
        }
    }

    private fun FirestoreCalendarTask.toCalendarTask(): CalendarTask? {
        return try {
            // Validate required fields
            if (this.id.isBlank() || this.dueDate.isBlank() || this.createdAt.isBlank()) {
                return null
            }
            
            CalendarTask(
                id = this.id,
                title = this.title,
                description = this.description,
                category = try {
                    TaskCategory.valueOf(this.category.ifBlank { TaskCategory.OTHER.name })
                } catch (e: Exception) {
                    TaskCategory.OTHER
                },
                priority = try {
                    TaskPriority.valueOf(this.priority.ifBlank { TaskPriority.MEDIUM.name })
                } catch (e: Exception) {
                    TaskPriority.MEDIUM
                },
                status = try {
                    TaskStatus.valueOf(this.status.ifBlank { TaskStatus.PENDING.name })
                } catch (e: Exception) {
                    TaskStatus.PENDING
                },
                dueDate = LocalDate.parse(this.dueDate),
                dueTime = this.dueTime?.takeIf { it.isNotBlank() }?.let { 
                    try {
                        LocalTime.parse(it)
                    } catch (e: Exception) {
                        null
                    }
                },
                reminderTime = this.reminderTime?.takeIf { it.isNotBlank() }?.let { 
                    try {
                        LocalDateTime.parse(it)
                    } catch (e: Exception) {
                        null
                    }
                },
                estimatedDuration = this.estimatedDuration,
                isAllDay = this.isAllDay,
                createdAt = LocalDateTime.parse(this.createdAt),
                completedAt = this.completedAt?.takeIf { it.isNotBlank() }?.let { 
                    try {
                        LocalDateTime.parse(it)
                    } catch (e: Exception) {
                        null
                    }
                },
                tags = this.tags ?: emptyList()
            )
        } catch (e: Exception) {
            // Log the error and return null if parsing fails
            e.printStackTrace()
            null
        }
    }

    private fun CalendarTask.toFirestoreCalendarTask(userId: String): FirestoreCalendarTask {
        return FirestoreCalendarTask(
            id = this.id,
            userId = userId,
            title = this.title,
            description = this.description,
            category = this.category.name,
            priority = this.priority.name,
            status = this.status.name,
            dueDate = this.dueDate.toString(),
            dueTime = this.dueTime?.toString(),
            reminderTime = this.reminderTime?.toString(),
            estimatedDuration = this.estimatedDuration,
            isAllDay = this.isAllDay,
            createdAt = this.createdAt.toString(),
            completedAt = this.completedAt?.toString(),
            updatedAt = LocalDateTime.now().toString(),
            tags = this.tags
        )
    }
}

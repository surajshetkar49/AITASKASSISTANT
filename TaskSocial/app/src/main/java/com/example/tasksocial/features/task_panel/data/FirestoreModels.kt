package com.example.tasksocial.features.task_panel.data

import com.example.tasksocial.features.calendar.data.TaskCategory
import com.example.tasksocial.features.calendar.data.TaskPriority
import com.example.tasksocial.features.calendar.data.TaskStatus
import java.time.LocalDate
import java.time.LocalDateTime

data class FirestoreCalendarTask(
    val id: String = "",
    val userId: String = "", // User ID to link task to user
    val title: String = "",
    val description: String = "",
    val category: String = TaskCategory.OTHER.name,
    val priority: String = TaskPriority.MEDIUM.name,
    val status: String = TaskStatus.PENDING.name,
    val dueDate: String = LocalDate.now().toString(),
    val dueTime: String? = null,
    val reminderTime: String? = null,
    val estimatedDuration: Int? = null,
    val isAllDay: Boolean = false,
    val createdAt: String = LocalDateTime.now().toString(),
    val completedAt: String? = null,
    val updatedAt: String = LocalDateTime.now().toString(),
    val tags: List<String> = emptyList()
)

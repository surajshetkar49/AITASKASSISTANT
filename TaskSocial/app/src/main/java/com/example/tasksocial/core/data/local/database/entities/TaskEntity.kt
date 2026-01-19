package com.example.tasksocial.core.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val description: String = "",
    val dueDate: String, // ISO date string
    val dueTime: String? = null, // ISO time string
    val category: String = "OTHER",
    val priority: String = "MEDIUM",
    val status: String = "PENDING",
    val isCompleted: Boolean = false,
    val estimatedDuration: Int? = null,
    val isAllDay: Boolean = false,
    val createdAt: String, // ISO datetime string
    val completedAt: String? = null,
    val updatedAt: String? = null,
    val tags: String = "" // JSON array as string
)

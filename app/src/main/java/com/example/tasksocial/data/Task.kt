package com.example.tasksocial.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val priority: Int,
    val dueDate: Long,
    val status: Int,
    var updatedAt: Long,
    val estimatedDuration: Int? = 30,
    var isSynced: Boolean,
    var firestoreId: String? = null
)

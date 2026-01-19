package com.example.tasksocial.core.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pomodoro_sessions")
data class PomodoroEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val mode: String, // FOCUS, SHORT_BREAK, LONG_BREAK
    val duration: Int, // in minutes
    val completed: Boolean = true,
    val date: String, // ISO date string
    val completedAt: String // ISO datetime string
)

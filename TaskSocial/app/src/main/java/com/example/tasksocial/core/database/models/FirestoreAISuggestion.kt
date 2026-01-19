package com.example.tasksocial.core.database.models

import com.example.tasksocial.features.calendar.data.AISuggestion
import com.example.tasksocial.features.calendar.data.AISuggestionType
import com.example.tasksocial.features.calendar.data.TaskPriority
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Firestore model for AI Suggestions
 * Collection: "ai_suggestions"
 * Document ID: suggestionId
 */
data class FirestoreAISuggestion(
    val id: String = "",
    val userId: String = "",
    val type: String = AISuggestionType.SCHEDULE_TASK.name,
    val title: String = "",
    val description: String = "",
    val suggestedTime: String? = null,
    val taskId: String? = null,
    val priority: String = TaskPriority.MEDIUM.name,
    val isRead: Boolean = false,
    val isAccepted: Boolean = false,
    val createdAt: String = "",
    val updatedAt: String = ""
)

private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

// Extension functions for conversion
fun FirestoreAISuggestion.toAISuggestion(): AISuggestion? {
    return try {
        AISuggestion(
            id = this.id,
            type = AISuggestionType.valueOf(this.type),
            title = this.title,
            description = this.description,
            suggestedTime = this.suggestedTime?.let { LocalDateTime.parse(it, dateTimeFormatter) },
            taskId = this.taskId,
            priority = TaskPriority.valueOf(this.priority),
            createdAt = LocalDateTime.parse(this.createdAt, dateTimeFormatter)
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun AISuggestion.toFirestoreAISuggestion(userId: String): FirestoreAISuggestion {
    val now = LocalDateTime.now()
    return FirestoreAISuggestion(
        id = this.id,
        userId = userId,
        type = this.type.name,
        title = this.title,
        description = this.description,
        suggestedTime = this.suggestedTime?.format(dateTimeFormatter),
        taskId = this.taskId,
        priority = this.priority.name,
        isRead = false,
        isAccepted = false,
        createdAt = this.createdAt.format(dateTimeFormatter),
        updatedAt = now.format(dateTimeFormatter)
    )
}

package com.example.tasksocial.core.database.models

import com.example.tasksocial.features.calendar.data.CalendarEvent
import com.example.tasksocial.features.calendar.data.TaskCategory
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Firestore model for Calendar Event
 * Collection: "calendar_events"
 * Document ID: eventId
 */
data class FirestoreCalendarEvent(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val startDateTime: String = "",
    val endDateTime: String = "",
    val category: String = TaskCategory.OTHER.name,
    val isAllDay: Boolean = false,
    val location: String = "",
    val attendees: List<String> = emptyList(),
    val reminderMinutes: Int = 15,
    val createdAt: String = "",
    val updatedAt: String = ""
)

private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

// Extension functions for conversion
fun FirestoreCalendarEvent.toCalendarEvent(): CalendarEvent? {
    return try {
        CalendarEvent(
            id = this.id,
            title = this.title,
            description = this.description,
            startDateTime = LocalDateTime.parse(this.startDateTime, dateTimeFormatter),
            endDateTime = LocalDateTime.parse(this.endDateTime, dateTimeFormatter),
            category = TaskCategory.valueOf(this.category),
            isAllDay = this.isAllDay,
            location = this.location,
            attendees = this.attendees,
            reminderMinutes = this.reminderMinutes
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun CalendarEvent.toFirestoreCalendarEvent(userId: String): FirestoreCalendarEvent {
    return FirestoreCalendarEvent(
        id = this.id,
        userId = userId,
        title = this.title,
        description = this.description,
        startDateTime = this.startDateTime.format(dateTimeFormatter),
        endDateTime = this.endDateTime.format(dateTimeFormatter),
        category = this.category.name,
        isAllDay = this.isAllDay,
        location = this.location,
        attendees = this.attendees,
        reminderMinutes = this.reminderMinutes,
        createdAt = LocalDateTime.now().format(dateTimeFormatter),
        updatedAt = LocalDateTime.now().format(dateTimeFormatter)
    )
}

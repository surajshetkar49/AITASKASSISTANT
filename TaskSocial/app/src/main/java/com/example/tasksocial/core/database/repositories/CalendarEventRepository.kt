package com.example.tasksocial.core.database.repositories

import com.example.tasksocial.core.data.local.FirebaseClient
import com.example.tasksocial.features.calendar.data.CalendarEvent
import com.example.tasksocial.core.database.models.FirestoreCalendarEvent
import com.example.tasksocial.core.database.models.toCalendarEvent
import com.example.tasksocial.core.database.models.toFirestoreCalendarEvent
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Repository for managing calendar events in Firestore
 * Collection: "calendar_events"
 */
class CalendarEventRepository {

    private val db = FirebaseClient.firestore
    private val collectionName = "calendar_events"

    /**
     * Get all events for a user
     */
    suspend fun getEvents(userId: String): List<CalendarEvent> {
        return try {
            val snapshot = db.collection(collectionName)
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreCalendarEvent>()?.toCalendarEvent()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get events for a specific date range
     */
    suspend fun getEventsByDateRange(
        userId: String,
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): List<CalendarEvent> {
        return try {
            val snapshot = db.collection(collectionName)
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("startDateTime", startDate.toString())
                .whereLessThanOrEqualTo("endDateTime", endDate.toString())
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreCalendarEvent>()?.toCalendarEvent()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get events for a specific date
     */
    suspend fun getEventsByDate(userId: String, date: LocalDate): List<CalendarEvent> {
        val startOfDay = date.atStartOfDay()
        val endOfDay = date.atTime(23, 59, 59)
        return getEventsByDateRange(userId, startOfDay, endOfDay)
    }

    /**
     * Get event by ID
     */
    suspend fun getEventById(eventId: String): CalendarEvent? {
        return try {
            val document = db.collection(collectionName).document(eventId).get().await()
            document.toObject<FirestoreCalendarEvent>()?.toCalendarEvent()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Add a new event
     */
    suspend fun addEvent(event: CalendarEvent, userId: String): Result<Unit> {
        return try {
            val firestoreEvent = event.toFirestoreCalendarEvent(userId)
            db.collection(collectionName)
                .document(event.id)
                .set(firestoreEvent)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Update an existing event
     */
    suspend fun updateEvent(event: CalendarEvent, userId: String): Result<Unit> {
        return try {
            val firestoreEvent = event.toFirestoreCalendarEvent(userId)
            db.collection(collectionName)
                .document(event.id)
                .set(firestoreEvent)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete an event
     */
    suspend fun deleteEvent(eventId: String): Result<Unit> {
        return try {
            db.collection(collectionName).document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

package com.example.tasksocial.core.database.models

import com.example.tasksocial.features.calendar.data.DayProductivity
import com.example.tasksocial.features.calendar.data.InsightType
import com.example.tasksocial.features.calendar.data.ProductivityInsight
import com.example.tasksocial.features.calendar.data.TrendDirection
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Firestore models for Productivity features
 * Collections: "daily_productivity", "productivity_insights"
 */

// Daily Productivity
data class FirestoreDayProductivity(
    val id: String = "",
    val userId: String = "",
    val date: String = "",
    val tasksCompleted: Int = 0,
    val tasksTotal: Int = 0,
    val focusTimeMinutes: Int = 0,
    val productivityScore: Float = 0f,
    val streak: Int = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

// Productivity Insight
data class FirestoreProductivityInsight(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = InsightType.COMPLETION_RATE.name,
    val value: String = "",
    val trend: String = TrendDirection.STABLE.name,
    val generatedAt: String = "",
    val createdAt: String = ""
)

private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

// Extension functions for DayProductivity
fun FirestoreDayProductivity.toDayProductivity(): DayProductivity? {
    return try {
        DayProductivity(
            date = LocalDate.parse(this.date, dateFormatter),
            tasksCompleted = this.tasksCompleted,
            tasksTotal = this.tasksTotal,
            focusTimeMinutes = this.focusTimeMinutes,
            productivityScore = this.productivityScore,
            streak = this.streak
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun DayProductivity.toFirestoreDayProductivity(userId: String): FirestoreDayProductivity {
    val now = LocalDateTime.now()
    return FirestoreDayProductivity(
        id = "${userId}_${this.date}", // Unique ID combining userId and date
        userId = userId,
        date = this.date.format(dateFormatter),
        tasksCompleted = this.tasksCompleted,
        tasksTotal = this.tasksTotal,
        focusTimeMinutes = this.focusTimeMinutes,
        productivityScore = this.productivityScore,
        streak = this.streak,
        createdAt = now.format(dateTimeFormatter),
        updatedAt = now.format(dateTimeFormatter)
    )
}

// Extension functions for ProductivityInsight
fun FirestoreProductivityInsight.toProductivityInsight(): ProductivityInsight? {
    return try {
        ProductivityInsight(
            id = this.id,
            title = this.title,
            description = this.description,
            type = InsightType.valueOf(this.type),
            value = this.value,
            trend = TrendDirection.valueOf(this.trend),
            generatedAt = LocalDateTime.parse(this.generatedAt, dateTimeFormatter)
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun ProductivityInsight.toFirestoreProductivityInsight(userId: String): FirestoreProductivityInsight {
    val now = LocalDateTime.now()
    return FirestoreProductivityInsight(
        id = this.id,
        userId = userId,
        title = this.title,
        description = this.description,
        type = this.type.name,
        value = this.value,
        trend = this.trend.name,
        generatedAt = this.generatedAt.format(dateTimeFormatter),
        createdAt = now.format(dateTimeFormatter)
    )
}

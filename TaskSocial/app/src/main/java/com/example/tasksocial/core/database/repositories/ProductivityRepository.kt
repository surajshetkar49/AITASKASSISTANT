package com.example.tasksocial.core.database.repositories

import com.example.tasksocial.core.data.local.FirebaseClient
import com.example.tasksocial.features.calendar.data.DayProductivity
import com.example.tasksocial.features.calendar.data.InsightType
import com.example.tasksocial.features.calendar.data.ProductivityInsight
import com.example.tasksocial.core.database.models.FirestoreDayProductivity
import com.example.tasksocial.core.database.models.FirestoreProductivityInsight
import com.example.tasksocial.core.database.models.toDayProductivity
import com.example.tasksocial.core.database.models.toFirestoreDayProductivity
import com.example.tasksocial.core.database.models.toFirestoreProductivityInsight
import com.example.tasksocial.core.database.models.toProductivityInsight
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Repository for managing productivity data in Firestore
 * Collections: "daily_productivity", "productivity_insights"
 */
class ProductivityRepository {

    private val db = FirebaseClient.firestore
    private val dailyProductivityCollection = "daily_productivity"
    private val insightsCollection = "productivity_insights"
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // ============ Daily Productivity ============

    /**
     * Get daily productivity data for a specific date
     */
    suspend fun getDailyProductivity(userId: String, date: LocalDate): DayProductivity? {
        val dateStr = date.format(dateFormatter)
        val docId = "${userId}_${dateStr}"
        return try {
            val document = db.collection(dailyProductivityCollection).document(docId).get().await()
            document.toObject<FirestoreDayProductivity>()?.toDayProductivity()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get daily productivity data for a date range
     */
    suspend fun getDailyProductivityRange(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<DayProductivity> {
        return try {
            val startDateStr = startDate.format(dateFormatter)
            val endDateStr = endDate.format(dateFormatter)
            val snapshot = db.collection(dailyProductivityCollection)
                .whereEqualTo("userId", userId)
                .whereGreaterThanOrEqualTo("date", startDateStr)
                .whereLessThanOrEqualTo("date", endDateStr)
                .orderBy("date", com.google.firebase.firestore.Query.Direction.ASCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreDayProductivity>()?.toDayProductivity()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Save or update daily productivity data
     */
    suspend fun saveDailyProductivity(productivity: DayProductivity, userId: String): Result<Unit> {
        return try {
            val firestoreProductivity = productivity.toFirestoreDayProductivity(userId)
            db.collection(dailyProductivityCollection)
                .document(firestoreProductivity.id)
                .set(firestoreProductivity)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Update productivity score for a date
     */
    suspend fun updateProductivityScore(
        userId: String,
        date: LocalDate,
        score: Float
    ): Result<Unit> {
        return try {
            val dateStr = date.format(dateFormatter)
            val docId = "${userId}_${dateStr}"
            db.collection(dailyProductivityCollection)
                .document(docId)
                .update(
                    mapOf(
                        "productivityScore" to score,
                        "updatedAt" to java.time.LocalDateTime.now().toString()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ============ Productivity Insights ============

    /**
     * Get all insights for a user
     */
    suspend fun getInsights(userId: String): List<ProductivityInsight> {
        return try {
            val snapshot = db.collection(insightsCollection)
                .whereEqualTo("userId", userId)
                .orderBy("generatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreProductivityInsight>()?.toProductivityInsight()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get insights by type
     */
    suspend fun getInsightsByType(userId: String, type: InsightType): List<ProductivityInsight> {
        return try {
            val snapshot = db.collection(insightsCollection)
                .whereEqualTo("userId", userId)
                .whereEqualTo("type", type.name)
                .orderBy("generatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreProductivityInsight>()?.toProductivityInsight()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get latest insights (limit number)
     */
    suspend fun getLatestInsights(userId: String, limit: Int = 10): List<ProductivityInsight> {
        return try {
            val snapshot = db.collection(insightsCollection)
                .whereEqualTo("userId", userId)
                .orderBy("generatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreProductivityInsight>()?.toProductivityInsight()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get insight by ID
     */
    suspend fun getInsightById(insightId: String): ProductivityInsight? {
        return try {
            val document = db.collection(insightsCollection).document(insightId).get().await()
            document.toObject<FirestoreProductivityInsight>()?.toProductivityInsight()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Add a new insight
     */
    suspend fun addInsight(insight: ProductivityInsight, userId: String): Result<Unit> {
        return try {
            val firestoreInsight = insight.toFirestoreProductivityInsight(userId)
            db.collection(insightsCollection)
                .document(insight.id)
                .set(firestoreInsight)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete an insight
     */
    suspend fun deleteInsight(insightId: String): Result<Unit> {
        return try {
            db.collection(insightsCollection).document(insightId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete old insights (older than specified date)
     */
    suspend fun deleteOldInsights(userId: String, beforeDate: java.time.LocalDateTime): Result<Int> {
        return try {
            val beforeDateStr = beforeDate.toString()
            val snapshot = db.collection(insightsCollection)
                .whereEqualTo("userId", userId)
                .whereLessThan("generatedAt", beforeDateStr)
                .get()
                .await()
            
            val batch = db.batch()
            snapshot.documents.forEach { document ->
                batch.delete(document.reference)
            }
            batch.commit().await()
            
            Result.success(snapshot.size())
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

package com.example.tasksocial.core.database.repositories

import com.example.tasksocial.core.data.local.FirebaseClient
import com.example.tasksocial.features.calendar.data.AISuggestion
import com.example.tasksocial.features.calendar.data.AISuggestionType
import com.example.tasksocial.core.database.models.FirestoreAISuggestion
import com.example.tasksocial.core.database.models.toAISuggestion
import com.example.tasksocial.core.database.models.toFirestoreAISuggestion
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await

/**
 * Repository for managing AI suggestions in Firestore
 * Collection: "ai_suggestions"
 */
class AISuggestionRepository {

    private val db = FirebaseClient.firestore
    private val collectionName = "ai_suggestions"

    /**
     * Get all suggestions for a user
     */
    suspend fun getSuggestions(userId: String, includeRead: Boolean = true): List<AISuggestion> {
        return try {
            var query = db.collection(collectionName)
                .whereEqualTo("userId", userId)
            
            if (!includeRead) {
                query = query.whereEqualTo("isRead", false)
            }
            
            val snapshot = query
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreAISuggestion>()?.toAISuggestion()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get unread suggestions for a user
     */
    suspend fun getUnreadSuggestions(userId: String): List<AISuggestion> {
        return getSuggestions(userId, includeRead = false)
    }

    /**
     * Get suggestions by type
     */
    suspend fun getSuggestionsByType(userId: String, type: AISuggestionType): List<AISuggestion> {
        return try {
            val snapshot = db.collection(collectionName)
                .whereEqualTo("userId", userId)
                .whereEqualTo("type", type.name)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject<FirestoreAISuggestion>()?.toAISuggestion()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get suggestion by ID
     */
    suspend fun getSuggestionById(suggestionId: String): AISuggestion? {
        return try {
            val document = db.collection(collectionName).document(suggestionId).get().await()
            document.toObject<FirestoreAISuggestion>()?.toAISuggestion()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Add a new suggestion
     */
    suspend fun addSuggestion(suggestion: AISuggestion, userId: String): Result<Unit> {
        return try {
            val firestoreSuggestion = suggestion.toFirestoreAISuggestion(userId)
            db.collection(collectionName)
                .document(suggestion.id)
                .set(firestoreSuggestion)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Mark suggestion as read
     */
    suspend fun markAsRead(suggestionId: String): Result<Unit> {
        return try {
            db.collection(collectionName)
                .document(suggestionId)
                .update(
                    mapOf(
                        "isRead" to true,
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

    /**
     * Mark suggestion as accepted
     */
    suspend fun markAsAccepted(suggestionId: String): Result<Unit> {
        return try {
            db.collection(collectionName)
                .document(suggestionId)
                .update(
                    mapOf(
                        "isAccepted" to true,
                        "isRead" to true,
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

    /**
     * Delete a suggestion
     */
    suspend fun deleteSuggestion(suggestionId: String): Result<Unit> {
        return try {
            db.collection(collectionName).document(suggestionId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete all read suggestions for a user
     */
    suspend fun deleteAllReadSuggestions(userId: String): Result<Int> {
        return try {
            val snapshot = db.collection(collectionName)
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", true)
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

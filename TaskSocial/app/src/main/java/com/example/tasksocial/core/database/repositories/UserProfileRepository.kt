package com.example.tasksocial.core.database.repositories

import com.example.tasksocial.core.data.local.FirebaseClient
import com.example.tasksocial.core.data.model.UserProfile
import com.example.tasksocial.core.database.models.FirestoreUserProfile
import com.example.tasksocial.core.database.models.toFirestoreUserProfile
import com.example.tasksocial.core.database.models.toUserProfile
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await

/**
 * Repository for managing user profiles in Firestore
 * Collection: "user_profiles"
 */
class UserProfileRepository {

    private val db = FirebaseClient.firestore
    private val collectionName = "user_profiles"

    /**
     * Get user profile by userId
     */
    suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            val document = db.collection(collectionName).document(userId).get().await()
            document.toObject<FirestoreUserProfile>()?.toUserProfile()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Create or update user profile
     */
    suspend fun saveUserProfile(userProfile: UserProfile): Result<Unit> {
        return try {
            val firestoreProfile = userProfile.toFirestoreUserProfile()
            db.collection(collectionName)
                .document(firestoreProfile.userId)
                .set(firestoreProfile)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Update productivity stats
     */
    suspend fun updateProductivityStats(userId: String, stats: com.example.tasksocial.core.data.model.ProductivityStats): Result<Unit> {
        return try {
            val statsMap = mapOf(
                "productivityStats" to mapOf(
                    "tasksCompleted" to stats.tasksCompleted,
                    "studyHoursTracked" to stats.studyHoursTracked,
                    "currentStreak" to stats.currentStreak,
                    "longestStreak" to stats.longestStreak,
                    "productivityScore" to stats.productivityScore,
                    "weeklyTasksCompleted" to stats.weeklyTasksCompleted,
                    "weeklyTasksTotal" to stats.weeklyTasksTotal,
                    "pomodoroSessionsCompleted" to stats.pomodoroSessionsCompleted,
                    "averageFocusTime" to stats.averageFocusTime
                ),
                "updatedAt" to java.time.LocalDateTime.now().toString()
            )
            db.collection(collectionName)
                .document(userId)
                .update(statsMap)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Update user preferences
     */
    suspend fun updatePreferences(userId: String, preferences: com.example.tasksocial.core.data.model.UserPreferences): Result<Unit> {
        return try {
            val prefsMap = mapOf(
                "preferences" to mapOf(
                    "isDarkMode" to preferences.isDarkMode,
                    "notificationsEnabled" to preferences.notificationsEnabled,
                    "taskReminders" to preferences.taskReminders,
                    "studyReminders" to preferences.studyReminders,
                    "pomodoroReminders" to preferences.pomodoroReminders,
                    "weeklyReports" to preferences.weeklyReports
                ),
                "updatedAt" to java.time.LocalDateTime.now().toString()
            )
            db.collection(collectionName)
                .document(userId)
                .update(prefsMap)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Add or update achievement
     */
    suspend fun updateAchievement(userId: String, achievement: com.example.tasksocial.core.data.model.Achievement): Result<Unit> {
        return try {
            val profile = getUserProfile(userId)
            if (profile != null) {
                val updatedAchievements = profile.achievements.toMutableList()
                val existingIndex = updatedAchievements.indexOfFirst { it.id == achievement.id }
                if (existingIndex >= 0) {
                    updatedAchievements[existingIndex] = achievement
                } else {
                    updatedAchievements.add(achievement)
                }
                val updatedProfile = profile.copy(achievements = updatedAchievements)
                saveUserProfile(updatedProfile)
            } else {
                Result.failure(Exception("User profile not found"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Delete user profile
     */
    suspend fun deleteUserProfile(userId: String): Result<Unit> {
        return try {
            db.collection(collectionName).document(userId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

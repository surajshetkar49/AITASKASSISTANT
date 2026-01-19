package com.example.tasksocial.core.database.models

import com.example.tasksocial.core.data.model.AcademicDetails
import com.example.tasksocial.core.data.model.Achievement
import com.example.tasksocial.core.data.model.ProductivityStats
import com.example.tasksocial.core.data.model.User
import com.example.tasksocial.core.data.model.UserPreferences

/**
 * Firestore model for User Profile
 * Collection: "user_profiles"
 * Document ID: userId
 */
data class FirestoreUserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profilePictureUrl: String? = null,
    val bio: String = "",
    val academicDetails: FirestoreAcademicDetails? = null,
    val productivityStats: FirestoreProductivityStats = FirestoreProductivityStats(),
    val achievements: List<FirestoreAchievement> = emptyList(),
    val preferences: FirestoreUserPreferences = FirestoreUserPreferences(),
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class FirestoreAcademicDetails(
    val college: String = "",
    val branch: String = "",
    val semester: String = "",
    val rollNumber: String = "",
    val graduationYear: String = ""
)

data class FirestoreProductivityStats(
    val tasksCompleted: Int = 0,
    val studyHoursTracked: Double = 0.0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val productivityScore: Int = 0,
    val weeklyTasksCompleted: Int = 0,
    val weeklyTasksTotal: Int = 0,
    val pomodoroSessionsCompleted: Int = 0,
    val averageFocusTime: Double = 0.0
)

data class FirestoreAchievement(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconName: String = "",
    val unlockedAt: String? = null,
    val isUnlocked: Boolean = false,
    val category: String = "" // AchievementCategory enum name
)

data class FirestoreUserPreferences(
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val taskReminders: Boolean = true,
    val studyReminders: Boolean = true,
    val pomodoroReminders: Boolean = true,
    val weeklyReports: Boolean = true
)

// Extension functions for conversion
fun FirestoreUserProfile.toUserProfile(): com.example.tasksocial.core.data.model.UserProfile {
    return com.example.tasksocial.core.data.model.UserProfile(
        user = User(
            id = this.userId,
            name = this.name,
            email = this.email,
            phone = this.phone,
            createdAt = this.createdAt
        ),
        profilePictureUrl = this.profilePictureUrl,
        bio = this.bio,
        academicDetails = this.academicDetails?.toAcademicDetails(),
        productivityStats = this.productivityStats.toProductivityStats(),
        achievements = this.achievements.map { it.toAchievement() },
        preferences = this.preferences.toUserPreferences()
    )
}

fun FirestoreAcademicDetails.toAcademicDetails(): AcademicDetails {
    return AcademicDetails(
        college = this.college,
        branch = this.branch,
        semester = this.semester,
        rollNumber = this.rollNumber,
        graduationYear = this.graduationYear
    )
}

fun FirestoreProductivityStats.toProductivityStats(): ProductivityStats {
    return ProductivityStats(
        tasksCompleted = this.tasksCompleted,
        studyHoursTracked = this.studyHoursTracked,
        currentStreak = this.currentStreak,
        longestStreak = this.longestStreak,
        productivityScore = this.productivityScore,
        weeklyTasksCompleted = this.weeklyTasksCompleted,
        weeklyTasksTotal = this.weeklyTasksTotal,
        pomodoroSessionsCompleted = this.pomodoroSessionsCompleted,
        averageFocusTime = this.averageFocusTime
    )
}

fun FirestoreAchievement.toAchievement(): Achievement {
    return Achievement(
        id = this.id,
        title = this.title,
        description = this.description,
        iconName = this.iconName,
        unlockedAt = this.unlockedAt,
        isUnlocked = this.isUnlocked,
        category = try {
            com.example.tasksocial.core.data.model.AchievementCategory.valueOf(this.category)
        } catch (e: Exception) {
            com.example.tasksocial.core.data.model.AchievementCategory.GENERAL
        }
    )
}

fun FirestoreUserPreferences.toUserPreferences(): UserPreferences {
    return UserPreferences(
        isDarkMode = this.isDarkMode,
        notificationsEnabled = this.notificationsEnabled,
        taskReminders = this.taskReminders,
        studyReminders = this.studyReminders,
        pomodoroReminders = this.pomodoroReminders,
        weeklyReports = this.weeklyReports
    )
}

fun com.example.tasksocial.core.data.model.UserProfile.toFirestoreUserProfile(): FirestoreUserProfile {
    return FirestoreUserProfile(
        userId = this.user.id ?: "",
        name = this.user.name,
        email = this.user.email,
        phone = this.user.phone,
        profilePictureUrl = this.profilePictureUrl,
        bio = this.bio,
        academicDetails = this.academicDetails?.toFirestoreAcademicDetails(),
        productivityStats = this.productivityStats.toFirestoreProductivityStats(),
        achievements = this.achievements.map { it.toFirestoreAchievement() },
        preferences = this.preferences.toFirestoreUserPreferences(),
        createdAt = this.user.createdAt ?: "",
        updatedAt = java.time.LocalDateTime.now().toString()
    )
}

fun AcademicDetails.toFirestoreAcademicDetails(): FirestoreAcademicDetails {
    return FirestoreAcademicDetails(
        college = this.college,
        branch = this.branch,
        semester = this.semester,
        rollNumber = this.rollNumber,
        graduationYear = this.graduationYear
    )
}

fun ProductivityStats.toFirestoreProductivityStats(): FirestoreProductivityStats {
    return FirestoreProductivityStats(
        tasksCompleted = this.tasksCompleted,
        studyHoursTracked = this.studyHoursTracked,
        currentStreak = this.currentStreak,
        longestStreak = this.longestStreak,
        productivityScore = this.productivityScore,
        weeklyTasksCompleted = this.weeklyTasksCompleted,
        weeklyTasksTotal = this.weeklyTasksTotal,
        pomodoroSessionsCompleted = this.pomodoroSessionsCompleted,
        averageFocusTime = this.averageFocusTime
    )
}

fun Achievement.toFirestoreAchievement(): FirestoreAchievement {
    return FirestoreAchievement(
        id = this.id,
        title = this.title,
        description = this.description,
        iconName = this.iconName,
        unlockedAt = this.unlockedAt,
        isUnlocked = this.isUnlocked,
        category = this.category.name
    )
}

fun UserPreferences.toFirestoreUserPreferences(): FirestoreUserPreferences {
    return FirestoreUserPreferences(
        isDarkMode = this.isDarkMode,
        notificationsEnabled = this.notificationsEnabled,
        taskReminders = this.taskReminders,
        studyReminders = this.studyReminders,
        pomodoroReminders = this.pomodoroReminders,
        weeklyReports = this.weeklyReports
    )
}

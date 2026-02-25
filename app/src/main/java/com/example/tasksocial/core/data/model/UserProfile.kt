package com.example.tasksocial.core.data.model

data class UserProfile(
    val user: User,
    val profilePictureUrl: String? = null,
    val bio: String = "",
    val academicDetails: AcademicDetails? = null,
    val productivityStats: ProductivityStats = ProductivityStats(),
    val achievements: List<Achievement> = emptyList(),
    val preferences: UserPreferences = UserPreferences()
)

data class AcademicDetails(
    val college: String = "",
    val branch: String = "",
    val semester: String = "",
    val rollNumber: String = "",
    val graduationYear: String = ""
)

data class ProductivityStats(
    val tasksCompleted: Int = 0,
    val tasksTotal: Int = 0,
    val studyHoursTracked: Double = 0.0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val productivityScore: Int = 0,
    val weeklyTasksCompleted: Int = 0,
    val weeklyTasksTotal: Int = 0,
    val pomodoroSessionsCompleted: Int = 0,
    val averageFocusTime: Double = 0.0
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val unlockedAt: String? = null,
    val isUnlocked: Boolean = false,
    val category: AchievementCategory = AchievementCategory.GENERAL
)

enum class AchievementCategory {
    TASKS, STUDY, STREAK, POMODORO, GENERAL
}

data class UserPreferences(
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val taskReminders: Boolean = true,
    val studyReminders: Boolean = true,
    val pomodoroReminders: Boolean = true,
    val weeklyReports: Boolean = true
)

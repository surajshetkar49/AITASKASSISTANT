package com.example.tasksocial.features.smart_task_entry.ui

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.tasksocial.core.data.model.*
import com.example.tasksocial.core.auth.AuthManager
import com.example.tasksocial.core.data.repository.stats.StatsRepository
import com.example.tasksocial.core.theme.ThemeManager
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val statsRepository: StatsRepository
) : ViewModel() {
    
    var userProfile by mutableStateOf<UserProfile?>(null)
        private set
    
    var isEditing by mutableStateOf(false)
        private set
    
    var editableBio by mutableStateOf("")
        private set
    
    var editableAcademicDetails by mutableStateOf(AcademicDetails())
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    init {
        loadUserProfile()
        observeStats()
    }

    private fun observeStats() {
        viewModelScope.launch {
            statsRepository.getProductivityStatsStream().collect { stats ->
                userProfile = userProfile?.copy(
                    productivityStats = stats,
                    achievements = checkAchievements(stats)
                )
            }
        }
    }
    
    private fun loadUserProfile() {
        try {
            isLoading = true
            android.util.Log.d("ProfileViewModel", "Loading user profile...")
            
            if (!AuthManager.isLoggedIn()) {
                android.util.Log.d("ProfileViewModel", "User not logged in, creating guest profile")
                createGuestProfile()
                return
            }
            
            val currentUser = AuthManager.getCurrentUser()
            android.util.Log.d("ProfileViewModel", "Retrieved user: ${currentUser?.name}")
            
            if (currentUser != null) {
                val (bio, academicDetails) = AuthManager.getProfileDetails()
                userProfile = UserProfile(
                    user = currentUser,
                    profilePictureUrl = null,
                    bio = bio,
                    academicDetails = academicDetails,
                    preferences = UserPreferences(
                        isDarkMode = ThemeManager.isDarkMode,
                        notificationsEnabled = true,
                        taskReminders = true,
                        studyReminders = true,
                        pomodoroReminders = true,
                        weeklyReports = true
                    )
                )

                editableBio = userProfile?.bio ?: ""
                editableAcademicDetails = userProfile?.academicDetails ?: AcademicDetails()
                android.util.Log.d("ProfileViewModel", "Profile created successfully for user: ${currentUser.name}")
            } else {
                android.util.Log.d("ProfileViewModel", "Current user is null, creating guest profile")
                createGuestProfile()
            }
        } catch (e: Exception) {
            android.util.Log.e("ProfileViewModel", "Error loading user profile", e)
            createFallbackProfile()
        } finally {
            isLoading = false
        }
    }
    
    private fun createGuestProfile() {
        android.util.Log.d("ProfileViewModel", "Creating guest profile")
        val guestUser = User(
            id = "guest",
            name = "Guest User",
            email = "",
            phone = ""
        )
        
        userProfile = UserProfile(
            user = guestUser,
            profilePictureUrl = null,
            bio = "Welcome to TaskSocial! Please log in to customize your profile.",
            academicDetails = AcademicDetails(),
            productivityStats = ProductivityStats(),
            achievements = emptyList(),
            preferences = UserPreferences(
                isDarkMode = ThemeManager.isDarkMode,
                notificationsEnabled = true,
                taskReminders = true,
                studyReminders = true,
                pomodoroReminders = true,
                weeklyReports = true
            )
        )
        
        editableBio = userProfile?.bio ?: ""
        editableAcademicDetails = userProfile?.academicDetails ?: AcademicDetails()
    }
    
    private fun createFallbackProfile() {
        android.util.Log.d("ProfileViewModel", "Creating fallback profile")
        val fallbackUser = User(
            id = "fallback",
            name = "User",
            email = "",
            phone = ""
        )
        
        userProfile = UserProfile(
            user = fallbackUser,
            profilePictureUrl = null,
            bio = "Profile temporarily unavailable",
            academicDetails = AcademicDetails(),
            productivityStats = ProductivityStats(),
            achievements = emptyList(),
            preferences = UserPreferences(
                isDarkMode = false,
                notificationsEnabled = true,
                taskReminders = true,
                studyReminders = true,
                pomodoroReminders = true,
                weeklyReports = true
            )
        )
        
        editableBio = ""
        editableAcademicDetails = AcademicDetails()
    }
    
    fun toggleEditMode() {
        isEditing = !isEditing
        if (isEditing) {
            editableBio = userProfile?.bio ?: ""
            editableAcademicDetails = userProfile?.academicDetails ?: AcademicDetails()
        }
    }
    
    fun updateBio(newBio: String) {
        editableBio = newBio
    }
    
    fun updateAcademicDetails(details: AcademicDetails) {
        editableAcademicDetails = details
    }
    
        fun saveProfile() {
        isLoading = true
        userProfile = userProfile?.copy(
            bio = editableBio,
            academicDetails = editableAcademicDetails
        )
        AuthManager.saveProfileDetails(editableBio, editableAcademicDetails)
        isEditing = false
        isLoading = false
    }
    
    fun cancelEdit() {
        editableBio = userProfile?.bio ?: ""
        editableAcademicDetails = userProfile?.academicDetails ?: AcademicDetails()
        isEditing = false
    }
    
    fun toggleTheme() {
        ThemeManager.toggleTheme()
        userProfile?.let { profile ->
            userProfile = profile.copy(
                preferences = profile.preferences.copy(
                    isDarkMode = ThemeManager.isDarkMode
                )
            )
        }
    }
    
    private fun checkAchievements(stats: ProductivityStats): List<com.example.tasksocial.core.data.model.Achievement> {
        val achievements = mutableListOf<com.example.tasksocial.core.data.model.Achievement>()

        // Task-based achievements
        if (stats.tasksCompleted >= 1) {
            achievements.add(com.example.tasksocial.core.data.model.Achievement("task_1", "First Task Completed", "You completed your first task!", "", isUnlocked = true))
        }
        if (stats.tasksCompleted >= 10) {
            achievements.add(com.example.tasksocial.core.data.model.Achievement("task_10", "Task Master", "You completed 10 tasks!", "", isUnlocked = true))
        }

        // Study-based achievements
        if (stats.studyHoursTracked >= 1) {
            achievements.add(com.example.tasksocial.core.data.model.Achievement("study_1", "First Hour Studied", "You studied for one hour!", "", isUnlocked = true))
        }

        // Streak-based achievements
        if (stats.currentStreak >= 3) {
            achievements.add(com.example.tasksocial.core.data.model.Achievement("streak_3", "On a Roll", "3-day streak!", "", isUnlocked = true))
        }

        return achievements
    }

    fun updateNotificationPreference(type: String, enabled: Boolean) {
        val currentPrefs = userProfile?.preferences ?: return
        val updatedPrefs = when (type) {
            "notifications" -> currentPrefs.copy(notificationsEnabled = enabled)
            "taskReminders" -> currentPrefs.copy(taskReminders = enabled)
            "studyReminders" -> currentPrefs.copy(studyReminders = enabled)
            "pomodoroReminders" -> currentPrefs.copy(pomodoroReminders = enabled)
            "weeklyReports" -> currentPrefs.copy(weeklyReports = enabled)
            else -> currentPrefs
        }
        
        userProfile = userProfile?.copy(preferences = updatedPrefs)
    }
    
}

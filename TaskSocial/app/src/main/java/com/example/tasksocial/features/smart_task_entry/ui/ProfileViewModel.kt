package com.example.tasksocial.features.smart_task_entry.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.tasksocial.core.data.model.*
import com.example.tasksocial.core.auth.AuthManager
import com.example.tasksocial.core.theme.ThemeManager
import com.example.tasksocial.core.data.local.database.DatabaseProvider
import com.example.tasksocial.core.data.local.repository.LocalUserRepository
import com.example.tasksocial.core.data.local.repository.LocalTaskRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.firstOrNull

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    
    private val userRepository: LocalUserRepository? by lazy {
        try {
            DatabaseProvider.initialize(getApplication())
            DatabaseProvider.getUserRepository()
        } catch (e: Exception) {
            android.util.Log.e("ProfileViewModel", "Failed to initialize user repository", e)
            null
        }
    }

    private val taskRepository: LocalTaskRepository? by lazy {
        try {
            DatabaseProvider.initialize(getApplication())
            DatabaseProvider.getTaskRepository()
        } catch (e: Exception) {
            android.util.Log.e("ProfileViewModel", "Failed to initialize task repository", e)
            null
        }
    }
    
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
    
    var saveError by mutableStateOf<String?>(null)
        private set
    
    init {
        loadUserProfile()
    }
    
    private fun loadUserProfile() {
        viewModelScope.launch {
            try {
                isLoading = true
                saveError = null
                android.util.Log.d("ProfileViewModel", "Loading user profile...")
                
                // Ensure AuthManager is initialized
                if (!AuthManager.isLoggedIn()) {
                    android.util.Log.d("ProfileViewModel", "User not logged in, creating guest profile")
                    createGuestProfile()
                    return@launch
                }
                
                val currentUser = AuthManager.getCurrentUser()
                android.util.Log.d("ProfileViewModel", "Retrieved user: ${currentUser?.name}")
                
                if (currentUser?.id != null) {
                    // Load bio from Room database
                    val savedBio = userRepository?.getBio(currentUser.id!!) ?: ""
                    
                    // Ensure user exists in database
                    val savedUser = userRepository?.getUserSync(currentUser.id!!)
                    if (savedUser == null) {
                        // Save user to database
                        userRepository?.saveUser(currentUser)
                    }
                    
                    // Create profile with loaded bio
                    val tasks = taskRepository?.getTasksSync(currentUser.id!!) ?: emptyList()
                    val stats = calculateProductivityStats(tasks)

                    val loadedProfile = UserProfile(
                        user = currentUser,
                        profilePictureUrl = null,
                        bio = savedBio, // Load from Room database
                        academicDetails = AcademicDetails(),
                        productivityStats = stats,
                        achievements = emptyList(), // Achievements can be calculated based on stats
                        preferences = UserPreferences(
                            isDarkMode = ThemeManager.isDarkMode,
                            notificationsEnabled = true,
                            taskReminders = true,
                            studyReminders = true,
                            pomodoroReminders = true,
                            weeklyReports = true
                        )
                    )
                    userProfile = loadedProfile
                    editableBio = savedBio
                    editableAcademicDetails = AcademicDetails()
                    android.util.Log.d("ProfileViewModel", "Profile loaded from Room database, bio: $savedBio")
                } else {
                    android.util.Log.d("ProfileViewModel", "Current user is null, creating guest profile")
                    createGuestProfile()
                }
            } catch (e: Exception) {
                // Handle any exceptions gracefully
                android.util.Log.e("ProfileViewModel", "Error loading user profile", e)
                createFallbackProfile()
            } finally {
                isLoading = false
            }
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
        viewModelScope.launch {
            try {
                isLoading = true
                saveError = null
                
                val currentUser = AuthManager.getCurrentUser()
                if (currentUser?.id == null) {
                    saveError = "User not logged in"
                    isLoading = false
                    return@launch
                }
                
                // Save bio to Room database
                userRepository?.updateBio(currentUser.id!!, editableBio)
                
                // Update local state
                val updatedProfile = userProfile?.copy(
                    bio = editableBio,
                    academicDetails = editableAcademicDetails
                )
                userProfile = updatedProfile
                isEditing = false
                
                android.util.Log.d("ProfileViewModel", "Bio saved successfully to Room database: $editableBio")
            } catch (e: Exception) {
                saveError = "Error saving profile: ${e.message}"
                android.util.Log.e("ProfileViewModel", "Error saving profile", e)
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    
    fun cancelEdit() {
        // Reload original bio from database
        viewModelScope.launch {
            try {
                val currentUser = AuthManager.getCurrentUser()
                if (currentUser?.id != null) {
                    val originalBio = userRepository?.getBio(currentUser.id!!) ?: (userProfile?.bio ?: "")
                    editableBio = originalBio
                } else {
                    editableBio = userProfile?.bio ?: ""
                }
                editableAcademicDetails = userProfile?.academicDetails ?: AcademicDetails()
                isEditing = false
                android.util.Log.d("ProfileViewModel", "Edit cancelled, bio reverted to: $editableBio")
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "Error cancelling edit", e)
                editableBio = userProfile?.bio ?: ""
                editableAcademicDetails = userProfile?.academicDetails ?: AcademicDetails()
                isEditing = false
            }
        }
    }
    
    fun toggleTheme() {
        ThemeManager.toggleTheme()
        userProfile?.let { profile ->
            val updatedProfile = profile.copy(
                preferences = profile.preferences.copy(
                    isDarkMode = ThemeManager.isDarkMode
                )
            )
            userProfile = updatedProfile
        }
    }
    
    private fun calculateProductivityStats(tasks: List<com.example.tasksocial.features.calendar.data.CalendarTask>): ProductivityStats {
        val completedTasks = tasks.count { it.status == com.example.tasksocial.features.calendar.data.TaskStatus.COMPLETED }
        val totalTasks = tasks.size
        val productivityScore = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks * 100).toInt() else 0
        val studyHours = tasks.filter { it.category == com.example.tasksocial.features.calendar.data.TaskCategory.STUDY }.sumOf { it.estimatedDuration ?: 0 } / 60f

        // Simplified streak calculation
        val completedDates = tasks.filter { it.status == com.example.tasksocial.features.calendar.data.TaskStatus.COMPLETED }.map { it.dueDate }.toSet()
        var streak = 0
        var currentDate = java.time.LocalDate.now()
        while (completedDates.contains(currentDate)) {
            streak++
            currentDate = currentDate.minusDays(1)
        }

        return ProductivityStats(
            tasksCompleted = completedTasks,
            studyHoursTracked = studyHours.toDouble(),
            currentStreak = streak,
            productivityScore = productivityScore,
            weeklyTasksCompleted = tasks.count { it.dueDate.isAfter(java.time.LocalDate.now().minusWeeks(1)) && it.status == com.example.tasksocial.features.calendar.data.TaskStatus.COMPLETED },
            weeklyTasksTotal = tasks.count { it.dueDate.isAfter(java.time.LocalDate.now().minusWeeks(1)) }
        )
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
        
        val updatedProfile = userProfile?.copy(preferences = updatedPrefs)
        userProfile = updatedProfile
    }
    
}

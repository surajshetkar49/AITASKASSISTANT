package com.example.tasksocial.features.smart_task_entry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import android.util.Log

class PomodoroViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()
    
    private var timerJob: Job? = null
    private var lastActiveDate: LocalDate? = null
    
    init {
        loadInitialData()
    }
    
    private fun loadInitialData() {
        val today = LocalDate.now()
        val shouldResetDaily = lastActiveDate?.let { it.isBefore(today) } ?: true
        
        Log.d("POMODORO_DEBUG", "Loading initial data. Today: $today, Last active: $lastActiveDate, Should reset: $shouldResetDaily")
        
        // Load saved data or initialize with defaults
        _uiState.value = _uiState.value.copy(
            achievements = getDefaultAchievements(),
            sessionHistory = emptyList(),
            completedToday = if (shouldResetDaily) 0 else _uiState.value.completedToday,
            totalFocusTime = if (shouldResetDaily) 0L else _uiState.value.totalFocusTime,
            currentCycle = if (shouldResetDaily) 1 else _uiState.value.currentCycle,
            currentStreak = if (shouldResetDaily) 0 else _uiState.value.currentStreak
        )
        
        if (shouldResetDaily) {
            lastActiveDate = today
            Log.d("POMODORO_DEBUG", "Daily progress reset for new day")
        }
    }
    
    private fun checkAndResetDailyProgress() {
        val today = LocalDate.now()
        val shouldResetDaily = lastActiveDate?.let { it.isBefore(today) } ?: true
        
        if (shouldResetDaily) {
            Log.d("POMODORO_DEBUG", "Resetting daily progress for new day: $today")
            _uiState.value = _uiState.value.copy(
                completedToday = 0,
                totalFocusTime = 0L,
                currentCycle = 1,
                currentStreak = 0
            )
            lastActiveDate = today
        }
    }
    
    fun toggleTimer() {
        if (_uiState.value.isRunning) {
            pauseTimer()
        } else {
            checkAndResetDailyProgress()
            startTimer()
        }
    }
    
    fun setMode(mode: PomodoroMode) {
        timerJob?.cancel()
        val duration = when (mode) {
            PomodoroMode.FOCUS -> _uiState.value.settings.focusDuration * 60L * 1000L
            PomodoroMode.SHORT_BREAK -> _uiState.value.settings.shortBreakDuration * 60L * 1000L
            PomodoroMode.LONG_BREAK -> _uiState.value.settings.longBreakDuration * 60L * 1000L
        }
        
        _uiState.value = _uiState.value.copy(
            currentMode = mode,
            isRunning = false,
            timeRemaining = duration,
            totalTime = duration
        )
    }
    
    fun toggleTheme() {
        _uiState.value = _uiState.value.copy(
            isDarkMode = !_uiState.value.isDarkMode
        )
    }
    
    fun toggleSettings() {
        _uiState.value = _uiState.value.copy(
            showSettings = !_uiState.value.showSettings
        )
    }
    
    fun toggleHistory() {
        _uiState.value = _uiState.value.copy(
            showHistory = !_uiState.value.showHistory
        )
    }
    
    fun toggleCustomTimer() {
        _uiState.value = _uiState.value.copy(
            showCustomTimer = !_uiState.value.showCustomTimer
        )
    }
    
    fun togglePresetSelector() {
        _uiState.value = _uiState.value.copy(
            showPresetSelector = !_uiState.value.showPresetSelector
        )
    }
    
    fun startEditingDuration(mode: PomodoroMode) {
        _uiState.value = _uiState.value.copy(
            isEditingDuration = true,
            editingMode = mode
        )
    }
    
    fun stopEditingDuration() {
        _uiState.value = _uiState.value.copy(
            isEditingDuration = false,
            editingMode = null
        )
    }
    
    fun updateDuration(mode: PomodoroMode, duration: Int) {
        val currentSettings = _uiState.value.settings
        val updatedSettings = when (mode) {
            PomodoroMode.FOCUS -> currentSettings.copy(focusDuration = duration)
            PomodoroMode.SHORT_BREAK -> currentSettings.copy(shortBreakDuration = duration)
            PomodoroMode.LONG_BREAK -> currentSettings.copy(longBreakDuration = duration)
        }
        
        _uiState.value = _uiState.value.copy(settings = updatedSettings)
        
        // Update timer if currently in the edited mode
        if (_uiState.value.currentMode == mode && !_uiState.value.isRunning) {
            resetTimer()
        }
    }
    
    fun selectPreset(preset: TimerPreset) {
        val updatedSettings = _uiState.value.settings.copy(
            focusDuration = preset.focusDuration,
            shortBreakDuration = preset.shortBreakDuration,
            longBreakDuration = preset.longBreakDuration,
            currentPreset = preset.name
        )
        
        _uiState.value = _uiState.value.copy(
            settings = updatedSettings,
            showPresetSelector = false
        )
        
        // Reset timer with new durations if not running
        if (!_uiState.value.isRunning) {
            resetTimer()
        }
    }
    
    fun savePreset(name: String, focusDuration: Int, shortBreakDuration: Int, longBreakDuration: Int) {
        val newPreset = TimerPreset(name, focusDuration, shortBreakDuration, longBreakDuration)
        val currentSettings = _uiState.value.settings
        val updatedPresets = currentSettings.savedPresets + newPreset
        
        val updatedSettings = currentSettings.copy(
            savedPresets = updatedPresets,
            currentPreset = name,
            focusDuration = focusDuration,
            shortBreakDuration = shortBreakDuration,
            longBreakDuration = longBreakDuration
        )
        
        _uiState.value = _uiState.value.copy(settings = updatedSettings)
        
        // Reset timer with new durations if not running
        if (!_uiState.value.isRunning) {
            resetTimer()
        }
    }
    
    fun deletePreset(presetName: String) {
        val currentSettings = _uiState.value.settings
        val updatedPresets = currentSettings.savedPresets.filter { it.name != presetName }
        
        val updatedSettings = if (currentSettings.currentPreset == presetName) {
            // Switch to default if deleting current preset
            val defaultPreset = updatedPresets.firstOrNull() ?: TimerPreset("Default", 25, 5, 15)
            currentSettings.copy(
                savedPresets = updatedPresets,
                currentPreset = defaultPreset.name,
                focusDuration = defaultPreset.focusDuration,
                shortBreakDuration = defaultPreset.shortBreakDuration,
                longBreakDuration = defaultPreset.longBreakDuration
            )
        } else {
            currentSettings.copy(savedPresets = updatedPresets)
        }
        
        _uiState.value = _uiState.value.copy(settings = updatedSettings)
    }
    
    fun updateSettings(settings: PomodoroSettings) {
        _uiState.value = _uiState.value.copy(settings = settings)
    }
    
    fun startTimer() {
        if (_uiState.value.isRunning) return
        
        // Check if we need to reset for new day
        checkAndResetDailyProgress()
        
        _uiState.value = _uiState.value.copy(isRunning = true)
        
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRunning && _uiState.value.timeRemaining > 0) {
                delay(1000)
                val currentState = _uiState.value
                val newTimeRemaining = currentState.timeRemaining - 1000L
                
                _uiState.value = currentState.copy(
                    timeRemaining = newTimeRemaining
                )
                
                if (newTimeRemaining <= 0) {
                    onTimerComplete()
                }
            }
        }
    }
    
    fun pauseTimer() {
        _uiState.value = _uiState.value.copy(isRunning = false)
        timerJob?.cancel()
    }
    
    fun resetTimer() {
        timerJob?.cancel()
        val currentState = _uiState.value
        val duration = when (currentState.currentMode) {
            PomodoroMode.FOCUS -> currentState.settings.focusDuration * 60L * 1000L
            PomodoroMode.SHORT_BREAK -> currentState.settings.shortBreakDuration * 60L * 1000L
            PomodoroMode.LONG_BREAK -> currentState.settings.longBreakDuration * 60L * 1000L
        }
        
        _uiState.value = currentState.copy(
            isRunning = false,
            timeRemaining = duration,
            totalTime = duration
        )
    }
    
    private fun onTimerComplete() {
        Log.d("POMODORO_DEBUG", "=== SESSION COMPLETED ===")
        val currentState = _uiState.value
        Log.d("POMODORO_DEBUG", "Current mode: ${currentState.currentMode}")
        Log.d("POMODORO_DEBUG", "Before update - Completed: ${currentState.completedToday}, FocusTime: ${currentState.totalFocusTime}, Cycle: ${currentState.currentCycle}")
        
        // Add completed session to history
        val newSession = PomodoroSession(
            id = System.currentTimeMillis().toString(),
            mode = currentState.currentMode,
            duration = currentState.totalTime,
            completedAt = LocalDateTime.now()
        )
        
        val updatedHistory = listOf(newSession) + currentState.sessionHistory
        
        // Update statistics
        val newCompletedToday = if (currentState.currentMode == PomodoroMode.FOCUS) {
            currentState.completedToday + 1
        } else {
            currentState.completedToday
        }
        
        val newTotalFocusTime = if (currentState.currentMode == PomodoroMode.FOCUS) {
            currentState.totalFocusTime + currentState.totalTime
        } else {
            currentState.totalFocusTime
        }
        
        val newCurrentCycle = if (currentState.currentMode == PomodoroMode.FOCUS) {
            (currentState.currentCycle % currentState.totalCycles) + 1
        } else {
            currentState.currentCycle
        }
        
        Log.d("POMODORO_DEBUG", "After update - Completed: $newCompletedToday, FocusTime: $newTotalFocusTime, Cycle: $newCurrentCycle")
        
        _uiState.value = currentState.copy(
            isRunning = false,
            sessionHistory = updatedHistory,
            completedToday = newCompletedToday,
            totalFocusTime = newTotalFocusTime,
            currentCycle = newCurrentCycle,
            achievements = updateAchievements(newCompletedToday, newTotalFocusTime / (1000 * 60))
        )
        
        Log.d("POMODORO_DEBUG", "State updated successfully!")
        Log.d("POMODORO_DEBUG", "Final state - Completed: ${_uiState.value.completedToday}, FocusTime: ${_uiState.value.totalFocusTime}, Cycle: ${_uiState.value.currentCycle}")
        
        // Auto-advance to next mode if enabled
        if (currentState.settings.autoStartNext) {
            val nextMode = getNextMode(currentState.currentMode, newCurrentCycle)
            setMode(nextMode)
        }
        
        // Play notification sound if enabled
        if (currentState.settings.soundEnabled) {
            playNotificationSound()
        }
        
        // Show notification if enabled
        if (currentState.settings.notificationsEnabled) {
            showNotification(currentState.currentMode)
        }
    }
    
    private fun getNextMode(currentMode: PomodoroMode, currentCycle: Int): PomodoroMode {
        return when (currentMode) {
            PomodoroMode.FOCUS -> {
                if (currentCycle % 4 == 0) PomodoroMode.LONG_BREAK else PomodoroMode.SHORT_BREAK
            }
            PomodoroMode.SHORT_BREAK, PomodoroMode.LONG_BREAK -> PomodoroMode.FOCUS
        }
    }
    
    private fun updateAchievements(cyclesCompleted: Int, totalFocusTime: Long): List<Achievement> {
        val achievements = _uiState.value.achievements.toMutableList()
        
        // Check for new achievements
        achievements.forEachIndexed { index, achievement ->
            if (!achievement.isUnlocked) {
                val shouldUnlock = when (achievement.id) {
                    "first_cycle" -> cyclesCompleted >= 1
                    "five_cycles" -> cyclesCompleted >= 5
                    "ten_cycles" -> cyclesCompleted >= 10
                    "hour_focus" -> totalFocusTime >= 60
                    "two_hour_focus" -> totalFocusTime >= 120
                    "early_bird" -> isEarlyBird()
                    "night_owl" -> isNightOwl()
                    else -> false
                }
                
                if (shouldUnlock) {
                    achievements[index] = achievement.copy(isUnlocked = true)
                }
            }
        }
        
        return achievements
    }
    
    private fun isEarlyBird(): Boolean {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour in 5..8
    }
    
    private fun isNightOwl(): Boolean {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour in 22..23 || hour in 0..2
    }
    
    private fun playNotificationSound() {
        // TODO: Implement sound notification
    }
    
    private fun showNotification(completedMode: PomodoroMode) {
        // TODO: Implement push notification
    }
    
    private fun getDefaultAchievements(): List<Achievement> {
        return listOf(
            Achievement(
                id = "first_cycle",
                title = "First Steps",
                description = "Complete your first Pomodoro cycle",
                icon = Icons.Default.PlayArrow,
                isUnlocked = false
            ),
            Achievement(
                id = "five_cycles",
                title = "Getting Started",
                description = "Complete 5 Pomodoro cycles in a day",
                icon = Icons.Default.Star,
                isUnlocked = false
            ),
            Achievement(
                id = "ten_cycles",
                title = "Productivity Master",
                description = "Complete 10 Pomodoro cycles in a day",
                icon = Icons.Default.EmojiEvents,
                isUnlocked = false
            ),
            Achievement(
                id = "hour_focus",
                title = "Focused Hour",
                description = "Focus for 1 hour in a day",
                icon = Icons.Default.AccessTime,
                isUnlocked = false
            ),
            Achievement(
                id = "two_hour_focus",
                title = "Deep Work",
                description = "Focus for 2 hours in a day",
                icon = Icons.Default.Psychology,
                isUnlocked = false
            ),
            Achievement(
                id = "early_bird",
                title = "Early Bird",
                description = "Start a session before 9 AM",
                icon = Icons.Default.WbSunny,
                isUnlocked = false
            ),
            Achievement(
                id = "night_owl",
                title = "Night Owl",
                description = "Complete a session after 10 PM",
                icon = Icons.Default.NightsStay,
                isUnlocked = false
            )
        )
    }
    
    
    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

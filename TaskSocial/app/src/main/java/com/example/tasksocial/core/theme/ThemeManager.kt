package com.example.tasksocial.core.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object ThemeManager {
    private lateinit var sharedPreferences: SharedPreferences
    private const val PREFS_NAME = "theme_preferences"
    private const val KEY_IS_DARK_MODE = "is_dark_mode"
    
    var isDarkMode by mutableStateOf(true) // Default to dark mode
        private set
    
    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Load saved theme preference, default to dark mode
        isDarkMode = sharedPreferences.getBoolean(KEY_IS_DARK_MODE, true)
    }
    
    fun toggleTheme() {
        isDarkMode = !isDarkMode
        saveThemePreference()
    }
    
    private fun saveThemePreference() {
        if (::sharedPreferences.isInitialized) {
            sharedPreferences.edit()
                .putBoolean(KEY_IS_DARK_MODE, isDarkMode)
                .apply()
        }
    }
}

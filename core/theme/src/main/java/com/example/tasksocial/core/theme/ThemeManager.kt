package com.example.tasksocial.core.theme

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeManager {
    private var isInitialized = false
    private lateinit var appContext: Context
    
    private var _isDarkMode by mutableStateOf(false)
    val isDarkMode: Boolean get() = _isDarkMode
    
    fun initialize(context: Context) {
        if (isInitialized) {
            Log.w("ThemeManager", "ThemeManager already initialized")
            return
        }
        
        appContext = context.applicationContext
        isInitialized = true
        Log.d("ThemeManager", "ThemeManager initialized successfully")
    }
    
    fun toggleTheme() {
        _isDarkMode = !_isDarkMode
        Log.d("ThemeManager", "Theme toggled to: ${if (_isDarkMode) "Dark" else "Light"}")
    }
    
    fun setDarkMode(enabled: Boolean) {
        _isDarkMode = enabled
        Log.d("ThemeManager", "Theme set to: ${if (_isDarkMode) "Dark" else "Light"}")
    }
    
    fun isInitialized(): Boolean = isInitialized
}

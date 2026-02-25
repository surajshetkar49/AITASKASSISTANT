package com.example.tasksocial.core.config

import android.content.Context
import android.util.Log

object ConfigManager {
    private var isInitialized = false
    private lateinit var appContext: Context
    
    fun initialize(context: Context) {
        if (isInitialized) {
            Log.w("ConfigManager", "ConfigManager already initialized")
            return
        }
        
        appContext = context.applicationContext
        isInitialized = true
        Log.d("ConfigManager", "ConfigManager initialized successfully")
    }
    
    fun getContext(): Context {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        return appContext
    }
    
    fun getAppName(): String {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        return "TaskSocial"
    }
    
    fun getBackendUrl(): String {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        return currentEnvironment.baseUrl
    }
    
    private var currentEnvironment: Environment = Environment.PRODUCTION
    
    fun getCurrentEnvironment(): Environment {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        return currentEnvironment
    }
    
    fun setEnvironment(environment: Environment) {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        currentEnvironment = environment
        Log.d("ConfigManager", "Environment set to: ${environment.displayName}")
    }
    
    private var customFirebaseConfig: Map<String, String>? = null
    
    fun getFirebaseConfig(): Map<String, String> {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        return customFirebaseConfig ?: mapOf(
            "projectId" to FirebaseConfig.FIREBASE_PROJECT_ID,
            "projectNumber" to FirebaseConfig.FIREBASE_PROJECT_NUMBER,
            "apiKey" to FirebaseConfig.FIREBASE_API_KEY,
            "appId" to FirebaseConfig.FIREBASE_APP_ID
        )
    }
    
    fun setCustomFirebaseConfig(config: Map<String, String>) {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        customFirebaseConfig = config
        Log.d("ConfigManager", "Custom Firebase config set")
    }
    
    fun clearCustomFirebaseConfig() {
        if (!isInitialized) {
            throw IllegalStateException("ConfigManager not initialized. Call initialize() first.")
        }
        customFirebaseConfig = null
        Log.d("ConfigManager", "Custom Firebase config cleared")
    }
    
    fun isInitialized(): Boolean = isInitialized
}

package com.example.tasksocial.core.config

import android.content.Context
import android.util.Log

object FirebaseConfig {
    const val FIREBASE_PROJECT_ID = "aitaskassistant-5154f"
    const val FIREBASE_PROJECT_NUMBER = "798445776533"
    const val FIREBASE_API_KEY = "AIzaSyC136lNkvVyJPsYjNjo8svP0Sv-0Pol9Ck"
    const val FIREBASE_APP_ID = "1:798445776533:android:438c5419370ab05625f59c"
    
    private var isInitialized = false
    
    fun initialize(context: Context) {
        if (isInitialized) {
            Log.w("FirebaseConfig", "FirebaseConfig already initialized")
            return
        }
        
        isInitialized = true
        Log.d("FirebaseConfig", "FirebaseConfig initialized successfully")
    }
    
    fun isInitialized(): Boolean = isInitialized
}

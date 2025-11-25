package com.example.tasksocial.core.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.tasksocial.core.data.model.User

object AuthManager {
    
    private const val PREFS_NAME = "TaskSocialAuth"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_IS_GUEST_MODE = "is_guest_mode"
    
    private lateinit var prefs: SharedPreferences
    
    fun initialize(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        Log.d("AuthManager", "Initialized with prefs: $PREFS_NAME")
    }
    
    fun saveUserLogin(user: User, isGuestMode: Boolean = false) {
        if (!::prefs.isInitialized) {
            Log.e("AuthManager", "Cannot save user login - AuthManager not initialized!")
            return
        }
        
        Log.d("AuthManager", "Saving user login: ${user.name}, email: ${user.email}, guest: $isGuestMode")
        val success = prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.name)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_PHONE, user.phone)
            .putBoolean(KEY_IS_GUEST_MODE, isGuestMode)
            .commit() // Use commit() for immediate persistence
        
        Log.d("AuthManager", "User login saved successfully: $success")
        
        // Verify the data was saved correctly
        val verifyLogin = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        val verifyUserId = prefs.getString(KEY_USER_ID, "")
        Log.d("AuthManager", "Verification - Login: $verifyLogin, UserID: $verifyUserId")
    }
    
    fun saveGuestLogin() {
        if (!::prefs.isInitialized) {
            Log.e("AuthManager", "Cannot save guest login - AuthManager not initialized!")
            return
        }
        
        Log.d("AuthManager", "Saving guest login")
        val success = prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putBoolean(KEY_IS_GUEST_MODE, true)
            .putString(KEY_USER_ID, "guest_user")
            .putString(KEY_USER_NAME, "Guest User")
            .putString(KEY_USER_EMAIL, "")
            .putString(KEY_USER_PHONE, "")
            .commit() // Use commit() for immediate persistence
        Log.d("AuthManager", "Guest login saved successfully: $success")
        
        // Verify the data was saved correctly
        val verifyLogin = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        val verifyGuest = prefs.getBoolean(KEY_IS_GUEST_MODE, false)
        Log.d("AuthManager", "Verification - Login: $verifyLogin, Guest: $verifyGuest")
    }
    
    fun isLoggedIn(): Boolean {
        if (!::prefs.isInitialized) {
            Log.e("AuthManager", "AuthManager not initialized!")
            return false
        }
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        Log.d("AuthManager", "Checking login status: $isLoggedIn")
        return isLoggedIn
    }
    
    fun isGuestMode(): Boolean {
        if (!::prefs.isInitialized) {
            Log.e("AuthManager", "AuthManager not initialized!")
            return false
        }
        return prefs.getBoolean(KEY_IS_GUEST_MODE, false)
    }
    
    fun getCurrentUser(): User? {
        if (!isLoggedIn()) {
            Log.d("AuthManager", "Not logged in, returning null user")
            return null
        }
        
        val userId = prefs.getString(KEY_USER_ID, "") ?: ""
        val userName = prefs.getString(KEY_USER_NAME, "") ?: ""
        val userEmail = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        val userPhone = prefs.getString(KEY_USER_PHONE, "") ?: ""
        
        Log.d("AuthManager", "Retrieved user: id=$userId, name=$userName, email=$userEmail")
        
        if (userId.isEmpty()) {
            Log.d("AuthManager", "User ID is empty, returning null")
            return null
        }
        
        return User(
            id = userId,
            name = userName,
            email = userEmail,
            phone = userPhone
        )
    }
    
    fun logout() {
        Log.d("AuthManager", "Logging out user")
        val success = prefs.edit()
            .clear()
            .commit()
        Log.d("AuthManager", "Logout completed: $success")
    }
    
    fun clearUserData() {
        logout()
    }
    
    // Debug function to check all stored values
    fun debugAuthState() {
        if (!::prefs.isInitialized) {
            Log.e("AuthManager", "DEBUG: AuthManager not initialized!")
            return
        }
        
        val allPrefs = prefs.all
        Log.d("AuthManager", "DEBUG: All stored preferences:")
        for ((key, value) in allPrefs) {
            Log.d("AuthManager", "DEBUG: $key = $value")
        }
        
        Log.d("AuthManager", "DEBUG: Login status: ${isLoggedIn()}")
        Log.d("AuthManager", "DEBUG: Guest mode: ${isGuestMode()}")
        Log.d("AuthManager", "DEBUG: Current user: ${getCurrentUser()?.name}")
    }
}

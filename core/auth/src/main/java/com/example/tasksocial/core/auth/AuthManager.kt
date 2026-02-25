package com.example.tasksocial.core.auth

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

object AuthManager {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private var isInitialized = false
    
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser
    
    fun initialize(context: Context) {
        if (isInitialized) {
            Log.w("AuthManager", "AuthManager already initialized")
            return
        }
        
        isInitialized = true
        Log.d("AuthManager", "AuthManager initialized successfully")
    }
    
    fun debugAuthState() {
        Log.d("AuthManager", "Current user: ${currentUser?.email ?: "No user signed in"}")
    }
    
    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createUserWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun signOut() {
        firebaseAuth.signOut()
    }
    
    fun isUserSignedIn(): Boolean {
        return currentUser != null
    }
    
    fun isLoggedIn(): Boolean {
        return isUserSignedIn()
    }
    
    fun saveGuestLogin() {
        // Save guest login state - could be stored in SharedPreferences or local storage
        Log.d("AuthManager", "Guest login saved")
    }
    
    fun getCurrentUser(): Any? {
        // Return FirebaseUser - let the app layer handle User conversion
        return currentUser
    }
    
    fun isInitialized(): Boolean = isInitialized
}

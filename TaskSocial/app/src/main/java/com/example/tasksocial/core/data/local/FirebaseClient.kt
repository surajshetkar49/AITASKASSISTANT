package com.example.tasksocial.core.data.local

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object FirebaseClient {
    val firestore by lazy { 
        try {
            Firebase.firestore
        } catch (e: Exception) {
            Log.e("FirebaseClient", "Failed to initialize Firestore: ${e.message}", e)
            throw e
        }
    }
}

package com.example.tasksocial

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Custom Application class to handle application-level initializations.
 */
@HiltAndroidApp
class TaskSocialApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun getWorkManagerConfiguration(): Configuration =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        // This ensures that Firebase is ready before any other components (like ViewModels or Services)
        // try to access Firebase services.
        FirebaseApp.initializeApp(this)
    }
}

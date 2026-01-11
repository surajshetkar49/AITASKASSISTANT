package com.example.tasksocial.core.data.repository.stats

import android.content.SharedPreferences
import com.example.tasksocial.core.auth.AuthManager
import com.example.tasksocial.core.data.model.ProductivityStats
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

private const val KEY_PRODUCTIVITY_STATS = "productivity_stats"

@Singleton
class StatsRepository @Inject constructor(private val prefs: SharedPreferences) {

    private val gson = Gson()

    fun getProductivityStats(): ProductivityStats {
        val userId = AuthManager.getCurrentUser()?.id ?: return ProductivityStats()
        val json = prefs.getString("${userId}_$KEY_PRODUCTIVITY_STATS", null)
        return if (json != null) {
            gson.fromJson(json, ProductivityStats::class.java)
        } else {
            ProductivityStats()
        }
    }

    fun saveProductivityStats(stats: ProductivityStats) {
        val userId = AuthManager.getCurrentUser()?.id ?: return
        val json = gson.toJson(stats)
        prefs.edit().putString("${userId}_$KEY_PRODUCTIVITY_STATS", json).apply()
    }

    fun updateStatsOnTaskAdded() {
        val stats = getProductivityStats()
        val updatedStats = stats.copy(weeklyTasksTotal = stats.weeklyTasksTotal + 1)
        saveProductivityStats(updatedStats)
    }

    fun updateStatsOnTaskCompleted() {
        val stats = getProductivityStats()
        val updatedStats = stats.copy(
            tasksCompleted = stats.tasksCompleted + 1,
            weeklyTasksCompleted = stats.weeklyTasksCompleted + 1
        )
        saveProductivityStats(updatedStats)
    }

    fun updateStatsOnTaskDeleted() {
        val stats = getProductivityStats()
        val updatedStats = stats.copy(weeklyTasksTotal = stats.weeklyTasksTotal - 1)
        saveProductivityStats(updatedStats)
    }
}

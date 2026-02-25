package com.example.tasksocial.core.data.repository.stats

import com.example.tasksocial.core.data.model.ProductivityStats
import com.example.tasksocial.features.task_panel.data.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log

@Singleton
class StatsRepository @Inject constructor(private val taskRepository: TaskRepository) {

    fun getProductivityStatsStream(): Flow<ProductivityStats> {
        return taskRepository.getAllTasks().map { tasks ->
            Log.d("StatsRepository", "=== DEBUG STATS CALCULATION ===")
            Log.d("StatsRepository", "Total tasks in database: ${tasks.size}")
            
            // Use the same base list for all calculations
            val baseTasks = tasks.filter { task ->
                // Only filter out any tasks that should be excluded
                // Currently we include all tasks since there's no isDeleted field
                true
            }
            
            Log.d("StatsRepository", "Base tasks after filtering: ${baseTasks.size}")
            
            val total = baseTasks.size
            val completed = baseTasks.count { it.status == 1 }
            
            Log.d("StatsRepository", "Total tasks: $total")
            Log.d("StatsRepository", "Completed tasks: $completed")
            
            val completedTasks = baseTasks.filter { it.status == 1 }
            val studyHours = completedTasks.sumOf { it.estimatedDuration ?: 0 } / 60.0

            val (currentStreak, longestStreak) = calculateStreaks(completedTasks)

            val today = LocalDate.now()
            val weekFields = WeekFields.of(Locale.getDefault())
            val currentWeekNumber = today.get(weekFields.weekOfWeekBasedYear())

            val weeklyTasks = baseTasks.filter { task ->
                val taskDate = LocalDate.ofEpochDay(task.dueDate)
                taskDate.year == today.year && taskDate.get(weekFields.weekOfWeekBasedYear()) == currentWeekNumber
            }
            val weeklyTasksCompleted = weeklyTasks.count { it.status == 1 }

            Log.d("StatsRepository", "Weekly tasks: ${weeklyTasks.size}, Weekly completed: $weeklyTasksCompleted")

            val productivityScore = if (total > 0) {
                (completed.toDouble() / total * 100).toInt()
            } else {
                0
            }

            Log.d("StatsRepository", "Productivity score: $productivityScore%")

            ProductivityStats(
                tasksCompleted = completed,
                tasksTotal = total,
                studyHoursTracked = studyHours,
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                productivityScore = productivityScore,
                weeklyTasksCompleted = weeklyTasksCompleted,
                weeklyTasksTotal = weeklyTasks.size
            )
        }
    }

    private fun calculateStreaks(completedTasks: List<com.example.tasksocial.data.Task>): Pair<Int, Int> {
        if (completedTasks.isEmpty()) {
            return Pair(0, 0)
        }

        val completedDates = completedTasks
            .map { LocalDate.ofEpochDay(it.dueDate) }
            .distinct()
            .sorted()

        if (completedDates.isEmpty()) {
            return Pair(0, 0)
        }

        var longestStreak = 0
        var currentStreak = 0

        for (i in completedDates.indices) {
            if (i == 0 || completedDates[i].isEqual(completedDates[i - 1].plusDays(1))) {
                currentStreak++
            } else {
                if (currentStreak > longestStreak) {
                    longestStreak = currentStreak
                }
                currentStreak = 1
            }
        }

        if (currentStreak > longestStreak) {
            longestStreak = currentStreak
        }

        // Check if the current streak includes today or yesterday
        val today = LocalDate.now()
        val lastCompletionDate = completedDates.last()
        val isStreakActive = lastCompletionDate.isEqual(today) || lastCompletionDate.isEqual(today.minusDays(1))

        val activeStreak = if (isStreakActive) currentStreak else 0

        return Pair(activeStreak, longestStreak)
    }
}


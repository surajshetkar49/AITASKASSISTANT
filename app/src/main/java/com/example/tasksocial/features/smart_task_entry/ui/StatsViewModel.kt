package com.example.tasksocial.features.smart_task_entry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasksocial.core.data.repository.stats.StatsRepository
import com.example.tasksocial.core.data.model.ProductivityStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val statsRepository: StatsRepository
) : ViewModel() {
    
    private val _statsState = MutableStateFlow(StatsUiState())
    val statsState: StateFlow<StatsUiState> = _statsState.asStateFlow()
    
    init {
        observeStats()
    }
    
    private fun observeStats() {
        viewModelScope.launch {
            try {
                Log.d("StatsViewModel", "Starting to observe stats")
                
                statsRepository.getProductivityStatsStream()
                    .map { stats ->
                        Log.d("StatsViewModel", "Stats updated: score=${stats.productivityScore}%, overall completed=${stats.tasksCompleted}/${stats.tasksTotal}, weekly total=${stats.weeklyTasksTotal}")
                        
                        StatsUiState(
                            productivityScore = stats.productivityScore,
                            tasksCompleted = "${stats.tasksCompleted}/${stats.tasksTotal}",
                            mostProductiveTime = getMostProductiveTime(stats),
                            isLoading = false
                        )
                    }
                    .collect { newState ->
                        _statsState.value = newState
                        Log.d("StatsViewModel", "UI state updated: ${_statsState.value}")
                    }
            } catch (e: Exception) {
                Log.e("StatsViewModel", "Error observing stats", e)
                _statsState.value = _statsState.value.copy(
                    isLoading = false,
                    error = "Failed to load stats: ${e.message}"
                )
            }
        }
    }
    
    private fun getMostProductiveTime(stats: ProductivityStats): String {
        return if (stats.tasksCompleted > 0) {
            "Morning (9AM - 12PM)"
        } else {
            "Not enough data yet"
        }
    }
}

data class StatsUiState(
    val productivityScore: Int = 0,
    val tasksCompleted: String = "0/0",
    val mostProductiveTime: String = "Not enough data yet",
    val isLoading: Boolean = true,
    val error: String? = null
)

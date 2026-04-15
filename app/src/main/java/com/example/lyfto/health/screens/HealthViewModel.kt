// File: app/src/main/java/com/example/lyfto/screens/health/HealthViewModel.kt

package com.example.lyfto.health.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyfto.diet.models.HealthLog
import com.example.lyfto.diet.models.HealthScore
import com.example.lyfto.diet.models.WeeklyHealthSummary
import com.example.lyfto.health.repository.HealthRepository
import com.example.lyfto.supabase.SupabaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HealthUiState(
    val isLoading: Boolean = false,
    val todayLog: HealthLog? = null,
    val healthScore: HealthScore = HealthScore(),
    val weeklySummary: WeeklyHealthSummary = WeeklyHealthSummary(),
    val last7DaysLogs: List<HealthLog> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class HealthViewModel : ViewModel() {

    private val repository = HealthRepository()

    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState

    init {
        loadData()
    }

    fun loadData() {
        val userId = SupabaseAuth.getCurrentUserId() ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val todayLog = repository.getTodayLog(userId).getOrNull()
            val score = todayLog?.let { repository.calculateHealthScore(it) } ?: HealthScore()
            val weekly = repository.getWeeklySummary(userId)
            val last7 = repository.getLast7DaysLogs(userId).getOrDefault(emptyList())

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                todayLog = todayLog,
                healthScore = score,
                weeklySummary = weekly,
                last7DaysLogs = last7
            )
        }
    }

    fun saveHealthLog(
        weightKg: Double?,
        sleepHours: Double?,
        waterMl: Int?,
        steps: Int?,
        heartRate: Int?,
        mood: String?,
        energyLevel: Int?,
        notes: String
    ) {
        val userId = SupabaseAuth.getCurrentUserId() ?: return
        viewModelScope.launch {
            val log = HealthLog(
                userId = userId,
                weightKg = weightKg,
                sleepHours = sleepHours,
                waterMl = waterMl,
                steps = steps,
                heartRate = heartRate,
                mood = mood,
                energyLevel = energyLevel,
                notes = notes.ifEmpty { null },
                loggedDate = LocalDate.now().toString()
            )
            val result = repository.saveHealthLog(log)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(successMessage = "Health log saved!")
                loadData()
            }
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(errorMessage = e.message)
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
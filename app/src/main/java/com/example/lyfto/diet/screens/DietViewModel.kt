// File: app/src/main/java/com/example/lyfto/screens/diet/DietViewModel.kt

package com.example.lyfto.diet.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyfto.diet.models.FoodLog
import com.example.lyfto.diet.models.NutritionInfo
import com.example.lyfto.diet.repository.DietRepository
import com.example.lyfto.supabase.SupabaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class DietUiState(
    val isLoading: Boolean = false,
    val foodLogs: List<FoodLog> = emptyList(),
    val searchResult: NutritionInfo? = null,
    val totalCalories: Double = 0.0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val totalSugar: Double = 0.0,
    val totalPotassium: Double = 0.0,
    val totalMagnesium: Double = 0.0,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class NutrientTotals(
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val sugar: Double,
    val potassium: Double,
    val magnesium: Double
)

class DietViewModel : ViewModel() {

    private val repository = DietRepository()
    private val _uiState = MutableStateFlow(DietUiState())
    val uiState: StateFlow<DietUiState> = _uiState

    init {
        loadTodayLogs()
    }

    fun loadTodayLogs() {
        val userId = SupabaseAuth.getCurrentUserId() ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = repository.getTodayFoodLogs(userId)
            result.onSuccess { logs ->
                val totals = calculateTotals(logs)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    foodLogs = logs,
                    totalCalories = totals.calories,
                    totalProtein = totals.protein,
                    totalCarbs = totals.carbs,
                    totalFat = totals.fat,
                    totalSugar = totals.sugar,
                    totalPotassium = totals.potassium,
                    totalMagnesium = totals.magnesium
                )
            }
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    fun searchFood(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, searchResult = null, errorMessage = null)
            val result = repository.searchFoodNutrition(query)
            result.onSuccess { nutrition ->
                _uiState.value = _uiState.value.copy(isLoading = false, searchResult = nutrition)
            }
            result.onFailure {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Could not find nutrition for '$query'. Try another name."
                )
            }
        }
    }

    // FIX: successMessage is set AFTER insert completes.
    // AddFoodScreen watches it via LaunchedEffect and navigates back only then.
    // loadTodayLogs() is also called immediately so DietScreen has fresh data.
    fun saveFoodLog(nutrition: NutritionInfo, quantityGrams: Double, quantityText: String) {
        val userId = SupabaseAuth.getCurrentUserId() ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val scaled = repository.scaleNutrition(nutrition, quantityGrams)
            val result = repository.saveFoodLog(userId, scaled, quantityText)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    searchResult = null,
                    successMessage = "${nutrition.foodName} added!"
                )
                loadTodayLogs()
            }
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    fun deleteFoodLog(logId: String) {
        viewModelScope.launch {
            repository.deleteFoodLog(logId)
            loadTodayLogs()
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun clearSearchResult() {
        _uiState.value = _uiState.value.copy(searchResult = null)
    }

    private fun calculateTotals(logs: List<FoodLog>): NutrientTotals {
        return NutrientTotals(
            calories  = logs.sumOf { it.calories },
            protein   = logs.sumOf { it.protein },
            carbs     = logs.sumOf { it.carbs },
            fat       = logs.sumOf { it.fat },
            sugar     = logs.sumOf { it.sugar },
            potassium = logs.sumOf { it.potassium },
            magnesium = logs.sumOf { it.magnesium }
        )
    }
}
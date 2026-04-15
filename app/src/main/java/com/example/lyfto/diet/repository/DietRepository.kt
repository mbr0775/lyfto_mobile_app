package com.example.lyfto.diet.repository

import com.example.lyfto.diet.models.FoodLog
import com.example.lyfto.diet.models.NutrientIds
import com.example.lyfto.diet.models.NutritionInfo
import com.example.lyfto.diet.network.NutritionCache
import com.example.lyfto.diet.network.RetrofitClient
import com.example.lyfto.diet.supabase.SupabaseDiet
import java.time.LocalDate

class DietRepository {

    // ── Search Food Nutrition (USDA first, then Open Food Facts) ───────────────
    suspend fun searchFoodNutrition(query: String): Result<NutritionInfo> {
        // Check cache first — avoids extra API call
        NutritionCache.get(query)?.let { return Result.success(it) }

        return try {
            // Try USDA first (primary, free, unlimited)
            val usdaResult = searchFromUSDA(query)
            if (usdaResult != null) {
                NutritionCache.put(query, usdaResult)
                return Result.success(usdaResult)
            }

            // Fallback to Open Food Facts (backup, free, no key)
            val offResult = searchFromOpenFoodFacts(query)
            if (offResult != null) {
                NutritionCache.put(query, offResult)
                return Result.success(offResult)
            }

            Result.failure(Exception("Food not found. Please try a different name."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── USDA Search ────────────────────────────────────────────────────────────
    private suspend fun searchFromUSDA(query: String): NutritionInfo? {
        return try {
            val response = RetrofitClient.usdaApi.searchFood(query)
            val food = response.foods.firstOrNull() ?: return null
            val nutrients = food.foodNutrients

            fun getNutrient(id: Int) = nutrients.find { it.nutrientId == id }?.value ?: 0.0

            NutritionInfo(
                foodName = food.description,
                quantity = 100.0,
                unit = "g",
                calories = getNutrient(NutrientIds.CALORIES),
                protein = getNutrient(NutrientIds.PROTEIN),
                carbs = getNutrient(NutrientIds.CARBS),
                fat = getNutrient(NutrientIds.FAT),
                fiber = getNutrient(NutrientIds.FIBER),
                sugar = getNutrient(NutrientIds.SUGAR),
                potassium = getNutrient(NutrientIds.POTASSIUM),
                magnesium = getNutrient(NutrientIds.MAGNESIUM),
                calcium = getNutrient(NutrientIds.CALCIUM),
                iron = getNutrient(NutrientIds.IRON),
                vitaminC = getNutrient(NutrientIds.VITAMIN_C),
                vitaminB6 = getNutrient(NutrientIds.VITAMIN_B6)
            )
        } catch (e: Exception) { null }
    }

    // ── Open Food Facts Search ─────────────────────────────────────────────────
    private suspend fun searchFromOpenFoodFacts(query: String): NutritionInfo? {
        return try {
            val response = RetrofitClient.openFoodFactsApi.searchFood(query)
            val product = response.product ?: return null
            val n = product.nutriments

            NutritionInfo(
                foodName = product.productName,
                quantity = 100.0,
                unit = "g",
                calories = n.calories,
                protein = n.protein,
                carbs = n.carbs,
                fat = n.fat,
                fiber = n.fiber,
                sugar = n.sugar,
                potassium = n.potassium * 1000,  // convert kg to mg
                magnesium = n.magnesium * 1000,
                calcium = n.calcium * 1000,
                iron = n.iron * 1000,
                vitaminC = n.vitaminC * 1000
            )
        } catch (e: Exception) { null }
    }

    // ── Scale Nutrition by Quantity ────────────────────────────────────────────
    // e.g. if USDA returns per 100g, scale to actual quantity entered by user
    fun scaleNutrition(base: NutritionInfo, actualQuantityG: Double): NutritionInfo {
        val factor = actualQuantityG / 100.0
        return base.copy(
            quantity = actualQuantityG,
            calories = base.calories * factor,
            protein = base.protein * factor,
            carbs = base.carbs * factor,
            fat = base.fat * factor,
            fiber = base.fiber * factor,
            sugar = base.sugar * factor,
            potassium = base.potassium * factor,
            magnesium = base.magnesium * factor,
            calcium = base.calcium * factor,
            iron = base.iron * factor,
            vitaminC = base.vitaminC * factor,
            vitaminB6 = base.vitaminB6 * factor
        )
    }

    // ── Save Food Log to Supabase ──────────────────────────────────────────────
    suspend fun saveFoodLog(
        userId: String,
        nutrition: NutritionInfo,
        quantity: String,
        date: String = LocalDate.now().toString()
    ): Result<Unit> {
        val log = FoodLog(
            userId = userId,
            foodName = nutrition.foodName,
            quantity = quantity,
            unit = nutrition.unit,
            calories = nutrition.calories,
            protein = nutrition.protein,
            carbs = nutrition.carbs,
            fat = nutrition.fat,
            fiber = nutrition.fiber,
            sugar = nutrition.sugar,
            potassium = nutrition.potassium,
            magnesium = nutrition.magnesium,
            calcium = nutrition.calcium,
            iron = nutrition.iron,
            vitaminC = nutrition.vitaminC,
            vitaminB6 = nutrition.vitaminB6,
            loggedDate = date
        )
        return SupabaseDiet.insertFoodLog(log)
    }

    // ── Get Today's Food Logs ──────────────────────────────────────────────────
    suspend fun getTodayFoodLogs(userId: String): Result<List<FoodLog>> {
        val today = LocalDate.now().toString()
        return SupabaseDiet.getFoodLogsByDate(userId, today)
    }

    // ── Delete Food Log ────────────────────────────────────────────────────────
    suspend fun deleteFoodLog(logId: String): Result<Unit> {
        return SupabaseDiet.deleteFoodLog(logId)
    }
}
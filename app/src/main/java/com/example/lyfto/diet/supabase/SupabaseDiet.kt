package com.example.lyfto.diet.supabase

import com.example.lyfto.diet.models.FoodLog
import com.example.lyfto.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

object SupabaseDiet {

    private const val TABLE = "food_logs"

    // ── Insert Food Log ────────────────────────────────────────────────────────
    suspend fun insertFoodLog(foodLog: FoodLog): Result<Unit> {
        return try {
            SupabaseClient.client.from(TABLE).insert(foodLog)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get Food Logs by Date ──────────────────────────────────────────────────
    suspend fun getFoodLogsByDate(userId: String, date: String): Result<List<FoodLog>> {
        return try {
            val result = SupabaseClient.client.from(TABLE)
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("logged_date", date)
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<FoodLog>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get Food Logs by Date Range ────────────────────────────────────────────
    suspend fun getFoodLogsByDateRange(
        userId: String,
        startDate: String,
        endDate: String
    ): Result<List<FoodLog>> {
        return try {
            val result = SupabaseClient.client.from(TABLE)
                .select {
                    filter {
                        eq("user_id", userId)
                        gte("logged_date", startDate)
                        lte("logged_date", endDate)
                    }
                    order("logged_date", Order.DESCENDING)
                }
                .decodeList<FoodLog>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Delete Food Log ────────────────────────────────────────────────────────
    suspend fun deleteFoodLog(logId: String): Result<Unit> {
        return try {
            SupabaseClient.client.from(TABLE)
                .delete {
                    filter { eq("id", logId) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get Today's Total Calories ─────────────────────────────────────────────
    suspend fun getTodayTotalCalories(userId: String, date: String): Result<Double> {
        return try {
            val logs = getFoodLogsByDate(userId, date).getOrDefault(emptyList())
            val total = logs.sumOf { it.calories }
            Result.success(total)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
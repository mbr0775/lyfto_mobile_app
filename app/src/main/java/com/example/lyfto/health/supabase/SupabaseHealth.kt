package com.example.lyfto.health.supabase

import com.example.lyfto.diet.models.HealthLog
import com.example.lyfto.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

object SupabaseHealth {

    private const val TABLE = "health_logs"

    // ── Insert Health Log ──────────────────────────────────────────────────────
    suspend fun insertHealthLog(log: HealthLog): Result<Unit> {
        return try {
            SupabaseClient.client.postgrest[TABLE].insert(log)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get Health Log by Date ─────────────────────────────────────────────────
    suspend fun getHealthLogByDate(userId: String, date: String): Result<HealthLog?> {
        return try {
            val result = SupabaseClient.client.postgrest[TABLE]
                .select(Columns.Companion.ALL) {
                    filter {
                        eq("user_id", userId)
                        eq("logged_date", date)
                    }
                }
                .decodeList<HealthLog>()
            Result.success(result.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get Health Logs by Date Range ──────────────────────────────────────────
    suspend fun getHealthLogsByDateRange(
        userId: String,
        startDate: String,
        endDate: String
    ): Result<List<HealthLog>> {
        return try {
            val result = SupabaseClient.client.postgrest[TABLE]
                .select(Columns.Companion.ALL) {
                    filter {
                        eq("user_id", userId)
                        gte("logged_date", startDate)
                        lte("logged_date", endDate)
                    }
                    order("logged_date", Order.ASCENDING)
                }
                .decodeList<HealthLog>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Update Health Log ──────────────────────────────────────────────────────
    suspend fun updateHealthLog(log: HealthLog): Result<Unit> {
        return try {
            SupabaseClient.client.postgrest[TABLE]
                .update(log) {
                    filter { eq("id", log.id) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Upsert (Insert or Update) Health Log ───────────────────────────────────
    suspend fun upsertHealthLog(log: HealthLog): Result<Unit> {
        return try {
            SupabaseClient.client.postgrest[TABLE].upsert(log)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Get Last 7 Days ────────────────────────────────────────────────────────
    suspend fun getLast7DaysLogs(userId: String, startDate: String): Result<List<HealthLog>> {
        return try {
            val result = SupabaseClient.client.postgrest[TABLE]
                .select(Columns.Companion.ALL) {
                    filter {
                        eq("user_id", userId)
                        gte("logged_date", startDate)
                    }
                    order("logged_date", Order.ASCENDING)
                    limit(7)
                }
                .decodeList<HealthLog>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
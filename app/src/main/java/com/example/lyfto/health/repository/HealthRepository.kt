package com.example.lyfto.health.repository

import com.example.lyfto.diet.models.HealthGoals
import com.example.lyfto.diet.models.HealthLog
import com.example.lyfto.diet.models.HealthScore
import com.example.lyfto.diet.models.WeeklyHealthSummary
import com.example.lyfto.health.supabase.SupabaseHealth
import java.time.LocalDate

class HealthRepository {

    // ── Save Health Log ────────────────────────────────────────────────────────
    suspend fun saveHealthLog(log: HealthLog): Result<Unit> {
        return SupabaseHealth.upsertHealthLog(log)
    }

    // ── Get Today's Log ────────────────────────────────────────────────────────
    suspend fun getTodayLog(userId: String): Result<HealthLog?> {
        val today = LocalDate.now().toString()
        return SupabaseHealth.getHealthLogByDate(userId, today)
    }

    // ── Get Last 7 Days ────────────────────────────────────────────────────────
    suspend fun getLast7DaysLogs(userId: String): Result<List<HealthLog>> {
        val startDate = LocalDate.now().minusDays(6).toString()
        return SupabaseHealth.getLast7DaysLogs(userId, startDate)
    }

    // ── Calculate Daily Health Score ───────────────────────────────────────────
    fun calculateHealthScore(log: HealthLog): HealthScore {
        // Sleep score (0-25 points)
        val sleepScore = log.sleepHours?.let {
            when {
                it >= HealthGoals.DAILY_SLEEP_HOURS -> 25
                it >= 6.0 -> 18
                it >= 4.0 -> 10
                else -> 5
            }
        } ?: 0

        // Hydration score (0-25 points)
        val hydrationScore = log.waterMl?.let {
            when {
                it >= HealthGoals.DAILY_WATER_ML -> 25
                it >= 2000 -> 18
                it >= 1500 -> 12
                it >= 1000 -> 8
                else -> 3
            }
        } ?: 0

        // Activity score (0-25 points)
        val activityScore = log.steps?.let {
            when {
                it >= HealthGoals.DAILY_STEPS -> 25
                it >= 7500 -> 18
                it >= 5000 -> 12
                it >= 2500 -> 7
                else -> 3
            }
        } ?: 0

        // Mood score (0-25 points)
        val moodScore = log.mood?.let {
            when (it) {
                "great" -> 25
                "good" -> 20
                "okay" -> 15
                "bad" -> 8
                "terrible" -> 3
                else -> 10
            }
        } ?: 0

        val total = sleepScore + hydrationScore + activityScore + moodScore

        return HealthScore(
            date = log.loggedDate,
            score = total,
            sleepScore = sleepScore,
            hydrationScore = hydrationScore,
            activityScore = activityScore,
            dietScore = 0 // calculated from DietRepository
        )
    }

    // ── Get Weekly Summary ─────────────────────────────────────────────────────
    suspend fun getWeeklySummary(userId: String): WeeklyHealthSummary {
        val logs = getLast7DaysLogs(userId).getOrDefault(emptyList())
        if (logs.isEmpty()) return WeeklyHealthSummary()

        val avgSleep = logs.mapNotNull { it.sleepHours }.average()
        val avgWater = logs.mapNotNull { it.waterMl }.average().toInt()
        val avgWeight = logs.mapNotNull { it.weightKg }.average()
        val avgScore = logs.map { calculateHealthScore(it).score }.average().toInt()

        return WeeklyHealthSummary(
            weekStart = logs.first().loggedDate,
            weekEnd = logs.last().loggedDate,
            avgSleepHours = if (avgSleep.isNaN()) 0.0 else avgSleep,
            avgWaterMl = if (avgWater == 0) 0 else avgWater,
            avgWeight = if (avgWeight.isNaN()) 0.0 else avgWeight,
            avgHealthScore = avgScore
        )
    }
}
// File: app/src/main/java/com/example/lyfto/addiction/repository/AddictionRepository.kt

package com.example.lyfto.addiction.repository

import com.example.lyfto.addiction.models.AddictionLog
import com.example.lyfto.addiction.models.RecoveryProfile
import com.example.lyfto.addiction.models.StreakDisplay
import com.example.lyfto.addiction.supabase.SupabaseAddiction
import java.time.Instant
import java.time.LocalDate

class AddictionRepository {

    // ── Log operations ──────────────────────────────────────────────────────
    suspend fun insertLog(log: AddictionLog): Result<Unit> =
        SupabaseAddiction.insertAddictionLog(log)

    suspend fun getTodayLog(): Result<AddictionLog?> {
        val today = LocalDate.now().toString()
        return SupabaseAddiction.getLogForDate(today)
    }

    suspend fun getAllLogs(): Result<List<AddictionLog>> =
        SupabaseAddiction.getAddictionLogs()

    // ── Profile operations ──────────────────────────────────────────────────
    suspend fun getProfile(): Result<RecoveryProfile?> =
        SupabaseAddiction.getRecoveryProfile()

    suspend fun upsertProfile(profile: RecoveryProfile): Result<Unit> =
        SupabaseAddiction.upsertRecoveryProfile(profile)

    // ── Increment total relapses ────────────────────────────────────────────
    suspend fun incrementTotalRelapses(): Result<Unit> {
        val profile = getProfile().getOrNull()
            ?: return Result.failure(Exception("Profile not found"))
        val updated = profile.copy(
            totalRelapses = profile.totalRelapses + 1,
            lastRelapseAt = Instant.now().toString(),
            currentStreak = 0L
        )
        return upsertProfile(updated)
    }

    // ── Calculate streak display ────────────────────────────────────────────
    fun calculateStreakDisplay(lastRelapseAt: String?): StreakDisplay {
        val elapsedSeconds = if (lastRelapseAt != null) {
            try {
                val relapseInstant = Instant.parse(lastRelapseAt)
                (Instant.now().epochSecond - relapseInstant.epochSecond).coerceAtLeast(0L)
            } catch (e: Exception) { 0L }
        } else { 0L }

        val days    = elapsedSeconds / 86400
        val hours   = (elapsedSeconds % 86400) / 3600
        val minutes = (elapsedSeconds % 3600) / 60
        val seconds = elapsedSeconds % 60
        return StreakDisplay(days, hours, minutes, seconds, elapsedSeconds)
    }

    // ── Top trigger insight ─────────────────────────────────────────────────
    suspend fun getInsightMessage(): String {
        val relapses = SupabaseAddiction.getRelapseEntries().getOrDefault(emptyList())
        if (relapses.isEmpty()) return "Keep going! You're doing great."

        val topTrigger = relapses
            .flatMap { it.reason.split(",").map { t -> t.trim() } }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: return "Keep going! You're doing great."

        return when {
            topTrigger.contains("stress", ignoreCase = true)     -> "You relapse most when stressed. Try 5 min deep breathing when stressed."
            topTrigger.contains("boredom", ignoreCase = true)    -> "Boredom is your main trigger. Keep a list of activities ready."
            topTrigger.contains("night", ignoreCase = true)      -> "Your highest risk time is at night. Sleep earlier or add a night routine."
            topTrigger.contains("loneli", ignoreCase = true)     -> "Loneliness triggers you most. Reach out to someone when you feel alone."
            topTrigger.contains("anxiety", ignoreCase = true)    -> "Anxiety is your main trigger. Try meditation or journaling."
            topTrigger.contains("social", ignoreCase = true)     -> "Social pressure is your trigger. Practice saying no in low-stakes situations."
            topTrigger.contains("tired", ignoreCase = true)      -> "You relapse most when tired. Prioritize sleep and rest."
            topTrigger.contains("alcohol", ignoreCase = true)    -> "Alcohol weakens your resolve. Consider avoiding it during your recovery."
            else -> "Stay strong! Recognizing your triggers is the first step to control."
        }
    }
}
// File: app/src/main/java/com/example/lyfto/models/HealthLogModel.kt

package com.example.lyfto.diet.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthLog(
    @SerialName("id")
    val id: String = "",

    @SerialName("user_id")
    val userId: String = "",

    @SerialName("weight_kg")
    val weightKg: Double? = null,

    @SerialName("sleep_hours")
    val sleepHours: Double? = null,

    @SerialName("water_ml")
    val waterMl: Int? = null,

    @SerialName("steps")
    val steps: Int? = null,

    @SerialName("heart_rate")
    val heartRate: Int? = null,

    @SerialName("mood")
    val mood: String? = null,              // "great", "good", "okay", "bad", "terrible"

    @SerialName("energy_level")
    val energyLevel: Int? = null,          // 1 to 5

    @SerialName("notes")
    val notes: String? = null,

    @SerialName("logged_date")
    val loggedDate: String = "",

    @SerialName("created_at")
    val createdAt: String = ""
)

// Daily Health Score (calculated)
data class HealthScore(
    val date: String = "",
    val score: Int = 0,                    // 0 to 100
    val sleepScore: Int = 0,
    val hydrationScore: Int = 0,
    val dietScore: Int = 0,
    val addictionScore: Int = 0,
    val activityScore: Int = 0
)

// Weekly Health Summary
data class WeeklyHealthSummary(
    val weekStart: String = "",
    val weekEnd: String = "",
    val avgSleepHours: Double = 0.0,
    val avgWaterMl: Int = 0,
    val avgWeight: Double = 0.0,
    val avgHealthScore: Int = 0,
    val totalCleanDays: Int = 0
)

// Mood Types
object MoodTypes {
    const val GREAT = "great"
    const val GOOD = "good"
    const val OKAY = "okay"
    const val BAD = "bad"
    const val TERRIBLE = "terrible"

    val all = listOf(GREAT, GOOD, OKAY, BAD, TERRIBLE)

    fun toEmoji(mood: String): String = when (mood) {
        GREAT -> "😄"
        GOOD -> "🙂"
        OKAY -> "😐"
        BAD -> "😕"
        TERRIBLE -> "😢"
        else -> "😐"
    }
}

// Water goals
object HealthGoals {
    const val DAILY_WATER_ML = 2500
    const val DAILY_SLEEP_HOURS = 8.0
    const val DAILY_STEPS = 10000
    const val MIN_HEART_RATE = 60
    const val MAX_HEART_RATE = 100
}
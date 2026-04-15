// File: app/src/main/java/com/example/lyfto/addiction/models/AddictionModels.kt

package com.example.lyfto.addiction.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ── Addiction Log (daily clean/relapse entry) ─────────────────────────────────
@Serializable
data class AddictionLog(
    val id: String = "",
    @SerialName("user_id")    val userId: String = "",
    @SerialName("log_date")   val logDate: String = "",          // "yyyy-MM-dd"
    @SerialName("is_clean")   val isClean: Boolean = true,
    @SerialName("urge_level") val urgeLevel: Int = 0,            // 0–10
    val triggers: String = "",
    @SerialName("emotional_state") val emotionalState: String = "",
    @SerialName("control_methods") val controlMethods: String = "",
    val notes: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

// ── Relapse Entry (full relapse reflection) ───────────────────────────────────
@Serializable
data class RelapseEntry(
    val id: String = "",
    @SerialName("user_id")           val userId: String = "",
    @SerialName("relapse_time")      val relapseTime: String = "", // ISO-8601 timestamp
    val reason: String = "",
    @SerialName("what_happened")     val whatHappened: String = "",
    @SerialName("emotional_state")   val emotionalState: String = "",
    @SerialName("urge_intensity")    val urgeIntensity: Int = 5,   // 0–10
    @SerialName("prevention_notes")  val preventionNotes: String = "",
    @SerialName("created_at")        val createdAt: String = ""
)

// ── Recovery Profile (persisted long-term stats) ──────────────────────────────
@Serializable
data class RecoveryProfile(
    val id: String = "",
    @SerialName("user_id")          val userId: String = "",
    @SerialName("current_streak")   val currentStreak: Long = 0L,   // seconds since last relapse
    @SerialName("longest_streak")   val longestStreak: Long = 0L,   // seconds
    @SerialName("total_clean_days") val totalCleanDays: Int = 0,
    @SerialName("total_relapses")   val totalRelapses: Int = 0,
    @SerialName("last_relapse_at")  val lastRelapseAt: String? = null, // ISO-8601
    @SerialName("updated_at")       val updatedAt: String = ""
)

// ── Journal Entry ─────────────────────────────────────────────────────────────
@Serializable
data class JournalEntry(
    val id: String = "",
    @SerialName("user_id")         val userId: String = "",
    @SerialName("entry_date")      val entryDate: String = "",   // "yyyy-MM-dd"
    @SerialName("what_i_did")      val whatIDid: String = "",
    @SerialName("urges_felt")      val urgesFelt: String = "",
    @SerialName("triggers")        val triggers: String = "",
    @SerialName("how_responded")   val howResponded: String = "",
    @SerialName("created_at")      val createdAt: String = ""
)

// ── UI model for streak display ───────────────────────────────────────────────
data class StreakDisplay(
    val days: Long    = 0L,
    val hours: Long   = 0L,
    val minutes: Long = 0L,
    val seconds: Long = 0L,
    val totalSeconds: Long = 0L
)

// ── Insight generated from pattern detection ──────────────────────────────────
data class RecoveryInsight(
    val emoji:   String,
    val title:   String,
    val message: String,
    val type:    InsightType = InsightType.INFO
)

enum class InsightType { WARNING, INFO, POSITIVE }

// ── Emotion options ───────────────────────────────────────────────────────────
val emotionOptions = listOf(
    "😌 Calm", "😟 Anxious", "😔 Sad", "😠 Angry",
    "😴 Bored", "😰 Stressed", "😊 Happy", "😕 Confused",
    "😤 Frustrated", "😢 Lonely"
)

// ── Trigger options ───────────────────────────────────────────────────────────
val triggerOptions = listOf(
    "Stress", "Boredom", "Loneliness", "Social Pressure",
    "Late Night", "Idle Time", "Emotional Pain", "Habit/Routine",
    "Curiosity", "Other"
)

// ── Control method options ────────────────────────────────────────────────────
val controlMethodOptions = listOf(
    "Deep Breathing", "Exercise", "Journaling", "Called a Friend",
    "Distraction", "Meditation", "Cold Shower", "Walked Away",
    "Watched a Video", "Prayed/Spiritual Practice"
)

// ── Coping strategies for post-relapse support ───────────────────────────────
val copingStrategies = listOf(
    Triple("🧘", "Box Breathing", "Inhale 4s → Hold 4s → Exhale 4s → Hold 4s. Repeat 4 times."),
    Triple("🏃", "Move Your Body", "Take a 10-minute walk. Physical movement breaks the mental loop."),
    Triple("📓", "Journal It Out", "Write 3 things you felt before the relapse. Awareness is the first step."),
    Triple("🚿", "Cold Shower", "A 2-minute cold shower resets your nervous system instantly."),
    Triple("📞", "Reach Out", "Text or call someone you trust. Connection heals isolation."),
    Triple("🎯", "Set a Micro-Goal", "Commit to just the next 24 hours. One day at a time."),
    Triple("🌿", "Ground Yourself", "Name 5 things you see, 4 you hear, 3 you can touch."),
    Triple("📚", "Read Your 'Why'", "Revisit the reason you started. Keep it somewhere visible.")
)

// ── Motivational messages ─────────────────────────────────────────────────────
val motivationalMessages = listOf(
    "Every master was once a beginner. You're still in the fight.",
    "Relapse is not failure — it's data. Learn from it.",
    "The only way out is through. Keep going.",
    "You've overcome this before. You can do it again.",
    "Progress, not perfection. One moment at a time.",
    "Your past does not define your future.",
    "The fact that you're here, reflecting, means you're stronger than you think.",
    "Small steps still move you forward."
)
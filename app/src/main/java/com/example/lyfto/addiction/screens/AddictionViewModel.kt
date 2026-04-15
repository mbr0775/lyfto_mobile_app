// File: app/src/main/java/com/example/lyfto/addiction/screens/AddictionViewModel.kt

package com.example.lyfto.addiction.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyfto.addiction.models.*
import com.example.lyfto.addiction.supabase.SupabaseAddiction
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.random.Random

// ── UI State ──────────────────────────────────────────────────────────────────
data class AddictionUiState(
    val isLoading           : Boolean               = false,
    val profile             : RecoveryProfile?      = null,
    val streakDisplay       : StreakDisplay          = StreakDisplay(),
    val recentLogs          : List<AddictionLog>    = emptyList(),
    val relapseEntries      : List<RelapseEntry>    = emptyList(),
    val journalEntries      : List<JournalEntry>    = emptyList(),
    val insights            : List<RecoveryInsight> = emptyList(),
    val motivationalMessage : String                = "",
    val errorMessage        : String?               = null,
    val saveSuccess         : Boolean               = false
)

class AddictionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddictionUiState())
    val uiState: StateFlow<AddictionUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null

    init {
        loadAllData()
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DATA LOADING
    // ══════════════════════════════════════════════════════════════════════════

    fun loadAllData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val profile  = SupabaseAddiction.getRecoveryProfile().getOrNull()
                val logs     = SupabaseAddiction.getAddictionLogs().getOrElse { emptyList() }
                val relapses = SupabaseAddiction.getRelapseEntries().getOrElse { emptyList() }
                val journals = SupabaseAddiction.getJournalEntries().getOrElse { emptyList() }

                _uiState.value = _uiState.value.copy(
                    isLoading           = false,
                    profile             = profile,
                    recentLogs          = logs.take(30),
                    relapseEntries      = relapses,
                    journalEntries      = journals,
                    insights            = generateInsights(logs, relapses),
                    motivationalMessage = motivationalMessages[Random.nextInt(motivationalMessages.size)],
                    errorMessage        = null
                )

                startStreakTicker(profile?.lastRelapseAt)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading    = false,
                    errorMessage = e.message
                )
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // REAL-TIME STREAK TICKER
    // ══════════════════════════════════════════════════════════════════════════

    private fun startStreakTicker(lastRelapseAt: String?) {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                val elapsed = computeElapsedSeconds(lastRelapseAt)
                _uiState.value = _uiState.value.copy(
                    streakDisplay = secondsToStreakDisplay(elapsed)
                )
                delay(1000L)
            }
        }
    }

    /**
     * Compute seconds elapsed since [lastRelapseAt].
     *
     * WHY TWO STEPS:
     * Old entries were stored with toInstant(ZoneOffset.UTC) applied to a
     * LocalDateTime typed in local time (Doha = UTC+3).  That made the stored
     * "Z" timestamp 3 hours ahead of actual UTC → Instant subtraction returns
     * negative → coerced to 0 → timer showed nothing.
     *
     * Step 1: Instant comparison — correct for new entries (stored with ZoneId.systemDefault).
     *         If the result is negative the entry was stored with the old bug; fall through.
     * Step 2: Strip tz suffix, compare two LocalDateTime values — both end up in
     *         local-time space so the delta is correct regardless of the storage bug.
     *         This mirrors HomeScreen.parseTimestamp() which always worked.
     */
    private fun computeElapsedSeconds(lastRelapseAt: String?): Long {
        if (lastRelapseAt.isNullOrBlank()) return 0L

        // Step 1 — Instant arithmetic (correct for properly stored UTC timestamps)
        try {
            val stored  = Instant.parse(lastRelapseAt)
            val elapsed = Instant.now().epochSecond - stored.epochSecond
            if (elapsed >= 0L) {
                return elapsed
            }
            // elapsed < 0 means the stored value is in the future relative to UTC.
            // This is the "local-time-as-UTC" bug from old entries. Fall through.
        } catch (ignored: Exception) {
            // Not a parseable Instant — fall through to LocalDateTime.
        }

        // Step 2 — LocalDateTime comparison (backward-compat for old entries)
        return try {
            val clean = lastRelapseAt
                .replace(Regex("[+\\-]\\d{2}:\\d{2}"), "")
                .replace("Z", "")
                .replace("z", "")
                .trim()
                .take(19)
            val parsed = LocalDateTime.parse(clean)
            ChronoUnit.SECONDS.between(parsed, LocalDateTime.now()).coerceAtLeast(0L)
        } catch (ignored: Exception) {
            0L
        }
    }

    private fun secondsToStreakDisplay(totalSeconds: Long): StreakDisplay {
        val days    = totalSeconds / 86400
        val hours   = (totalSeconds % 86400) / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return StreakDisplay(days, hours, minutes, seconds, totalSeconds)
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SAVE DAILY LOG
    // ══════════════════════════════════════════════════════════════════════════

    fun saveDailyLog(
        isClean        : Boolean,
        urgeLevel      : Int,
        triggers       : String,
        emotionalState : String,
        controlMethods : String,
        notes          : String,
        onSuccess      : () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val log = AddictionLog(
                logDate        = today,
                isClean        = isClean,
                urgeLevel      = urgeLevel,
                triggers       = triggers,
                emotionalState = emotionalState,
                controlMethods = controlMethods,
                notes          = notes
            )

            val result = SupabaseAddiction.insertAddictionLog(log)
            if (result.isSuccess) {
                if (isClean) {
                    updateProfileCleanDay()
                }
                loadAllData()
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading    = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    private suspend fun updateProfileCleanDay() {
        val current = _uiState.value.profile ?: RecoveryProfile()
        val updated = current.copy(
            totalCleanDays = current.totalCleanDays + 1,
            updatedAt      = Instant.now().toString()
        )
        SupabaseAddiction.upsertRecoveryProfile(updated)
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SAVE RELAPSE
    // ══════════════════════════════════════════════════════════════════════════

    fun saveRelapseEntry(
        relapseTime     : String,
        reason          : String,
        whatHappened    : String,
        emotionalState  : String,
        urgeIntensity   : Int,
        preventionNotes : String,
        onSuccess       : () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val entry = RelapseEntry(
                relapseTime     = relapseTime,
                reason          = reason,
                whatHappened    = whatHappened,
                emotionalState  = emotionalState,
                urgeIntensity   = urgeIntensity,
                preventionNotes = preventionNotes
            )

            val result = SupabaseAddiction.insertRelapseEntry(entry)

            if (result.isSuccess) {
                val current    = _uiState.value.profile ?: RecoveryProfile()
                val streakNow  = _uiState.value.streakDisplay.totalSeconds
                val newLongest = maxOf(current.longestStreak, streakNow)

                val updated = current.copy(
                    currentStreak = 0L,
                    longestStreak = newLongest,
                    totalRelapses = current.totalRelapses + 1,
                    lastRelapseAt = relapseTime,
                    updatedAt     = Instant.now().toString()
                )
                SupabaseAddiction.upsertRecoveryProfile(updated)

                _uiState.value = _uiState.value.copy(profile = updated)
                startStreakTicker(relapseTime)

                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                SupabaseAddiction.insertAddictionLog(
                    AddictionLog(
                        logDate  = today,
                        isClean  = false,
                        triggers = reason
                    )
                )

                loadAllData()
                onSuccess()

            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading    = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SAVE JOURNAL
    // ══════════════════════════════════════════════════════════════════════════

    fun saveJournalEntry(
        whatIDid     : String,
        urgesFelt    : String,
        triggers     : String,
        howResponded : String,
        onSuccess    : () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val entry = JournalEntry(
                entryDate    = today,
                whatIDid     = whatIDid,
                urgesFelt    = urgesFelt,
                triggers     = triggers,
                howResponded = howResponded
            )

            val result = SupabaseAddiction.insertJournalEntry(entry)
            if (result.isSuccess) {
                loadAllData()
                onSuccess()
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading    = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PATTERN INSIGHT GENERATION
    // ══════════════════════════════════════════════════════════════════════════

    private fun generateInsights(
        logs     : List<AddictionLog>,
        relapses : List<RelapseEntry>
    ): List<RecoveryInsight> {

        val insights = mutableListOf<RecoveryInsight>()

        if (relapses.isEmpty() && logs.isEmpty()) {
            insights.add(
                RecoveryInsight(
                    emoji   = "🌱",
                    title   = "Welcome!",
                    message = "Start logging daily to receive personalized insights.",
                    type    = InsightType.INFO
                )
            )
            return insights
        }

        // ── Trigger frequency ─────────────────────────────────────────────────
        val triggerFreq = relapses
            .flatMap { it.reason.split(",") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        val topTrigger = triggerFreq.maxByOrNull { it.value }
        if (topTrigger != null && topTrigger.value >= 2) {
            insights.add(
                RecoveryInsight(
                    emoji   = "⚠️",
                    title   = "Top Trigger",
                    message = "${topTrigger.key} is your most common trigger (${topTrigger.value}x). Plan ahead for it.",
                    type    = InsightType.WARNING
                )
            )
        }

        // ── High urge analysis ────────────────────────────────────────────────
        val highUrgeCount = relapses.count { it.urgeIntensity >= 7 }
        if (highUrgeCount >= 2) {
            insights.add(
                RecoveryInsight(
                    emoji   = "🔥",
                    title   = "Urge Pattern",
                    message = "Urge level above 7 often leads to relapse. Practice coping techniques before urges peak.",
                    type    = InsightType.WARNING
                )
            )
        }

        // ── Evening pattern ───────────────────────────────────────────────────
        val eveningRelapses = relapses.count { entry ->
            val hour = getHourFromTimestamp(entry.relapseTime)
            hour in 20..23
        }
        if (eveningRelapses >= 2) {
            insights.add(
                RecoveryInsight(
                    emoji   = "🌙",
                    title   = "Evening Risk",
                    message = "Most of your relapses happen in the evening. Create a strong night routine.",
                    type    = InsightType.WARNING
                )
            )
        }

        // ── Emotional pattern ─────────────────────────────────────────────────
        val emotionFreq = relapses
            .flatMap { it.emotionalState.split(",") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()

        val topEmotion = emotionFreq.maxByOrNull { it.value }
        if (topEmotion != null && topEmotion.value >= 2) {
            insights.add(
                RecoveryInsight(
                    emoji   = "💭",
                    title   = "Emotional Pattern",
                    message = "You tend to relapse when feeling ${topEmotion.key}. Emotional regulation is key.",
                    type    = InsightType.INFO
                )
            )
        }

        // ── Clean day encouragement ───────────────────────────────────────────
        val totalCleanDays = logs.count { it.isClean }
        if (totalCleanDays >= 7) {
            insights.add(
                RecoveryInsight(
                    emoji   = "🏆",
                    title   = "Great Progress!",
                    message = "You've logged $totalCleanDays clean days. Your consistency is building real strength.",
                    type    = InsightType.POSITIVE
                )
            )
        }

        // ── Recent positive trend ─────────────────────────────────────────────
        val recentCleanCount = logs.take(14).count { it.isClean }
        if (recentCleanCount >= 10) {
            insights.add(
                RecoveryInsight(
                    emoji   = "📈",
                    title   = "Positive Trend",
                    message = "You've been clean $recentCleanCount/14 recent days. You're trending upward!",
                    type    = InsightType.POSITIVE
                )
            )
        }

        // ── Early recovery note ───────────────────────────────────────────────
        if (relapses.size in 1..4) {
            insights.add(
                RecoveryInsight(
                    emoji   = "💪",
                    title   = "Early Recovery",
                    message = "Every person in recovery has setbacks. What matters is you keep showing up.",
                    type    = InsightType.INFO
                )
            )
        }

        return insights.take(5)
    }

    /**
     * Extract the local hour (0–23) from a timestamp string.
     * Tries Instant first; falls back to bare LocalDateTime.
     */
    private fun getHourFromTimestamp(raw: String): Int {
        return try {
            java.time.ZonedDateTime
                .ofInstant(Instant.parse(raw), ZoneId.systemDefault())
                .hour
        } catch (ignored: Exception) {
            try {
                val clean = raw
                    .replace(Regex("[+\\-]\\d{2}:\\d{2}"), "")
                    .replace("Z", "")
                    .trim()
                    .take(19)
                LocalDateTime.parse(clean).hour
            } catch (ignored2: Exception) {
                -1
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    fun getRelapseEntryById(id: String): RelapseEntry? =
        _uiState.value.relapseEntries.find { it.id == id }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
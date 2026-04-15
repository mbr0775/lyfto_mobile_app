// File: app/src/main/java/com/example/lyfto/addiction/screens/StreakScreen.kt

package com.example.lyfto.addiction.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyfto.addiction.models.AddictionLog
import com.example.lyfto.ui.theme.ThemeManager

@Composable
fun StreakScreen(
    onNavigateBack : () -> Unit,
    viewModel      : AddictionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.profile
    val streak  = uiState.streakDisplay

    Scaffold(
        topBar         = { AddictionTopBar(title = "Streak Details", onBack = onNavigateBack) },
        containerColor = AddictionColors.Bg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ── Live streak hero ──────────────────────────────────────────────
            StreakCounterCard(streak = streak)

            Spacer(modifier = Modifier.height(16.dp))

            // ── Milestone indicator ───────────────────────────────────────────
            val days = streak.days
            val milestone = when {
                days >= 365 -> Triple("🥅", "One Year!",  "Extraordinary commitment.")
                days >= 90  -> Triple("💎", "90 Days!",   "You've built a habit.")
                days >= 30  -> Triple("🥇", "30 Days!",   "A full month strong.")
                days >= 14  -> Triple("🥈", "2 Weeks!",   "Real progress.")
                days >= 7   -> Triple("🥉", "One Week!",  "Your streak is growing.")
                days >= 3   -> Triple("⭐", "3 Days!",    "Keep the momentum.")
                days >= 1   -> Triple("✨", "Day ${days}!", "Every day matters.")
                else        -> Triple("🌱", "Start now",  "Your journey begins here.")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (ThemeManager.isDarkMode)
                            Brush.linearGradient(colors = listOf(Color(0xFF1E1040), Color(0xFF2D1B69)))
                        else
                            Brush.linearGradient(colors = listOf(Color(0xFFEEF6FF), Color(0xFFDBEFFE)))
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(milestone.first, fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text       = milestone.second,
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color      = AddictionColors.TextPrimary
                    )
                    Text(
                        text     = milestone.third,
                        fontSize = 13.sp,
                        color    = AddictionColors.TextSecond
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── All-time stats ────────────────────────────────────────────────
            AddictionCard {
                SectionHeader(title = "All-Time Stats")
                Spacer(modifier = Modifier.height(16.dp))
                StatRow(
                    label = "🏆 Longest Streak",
                    value = "${(profile?.longestStreak ?: 0L) / 86400L} days"
                )
                Divider(color = AddictionColors.DividerColor, thickness = 0.5.dp)
                StatRow(
                    label = "✅ Total Clean Days",
                    value = "${profile?.totalCleanDays ?: 0}"
                )
                Divider(color = AddictionColors.DividerColor, thickness = 0.5.dp)
                StatRow(
                    label = "📊 Total Relapses",
                    value = "${profile?.totalRelapses ?: 0}"
                )
                Divider(color = AddictionColors.DividerColor, thickness = 0.5.dp)
                StatRow(
                    label = "📅 Last Relapse",
                    value = profile?.lastRelapseAt?.take(10) ?: "No relapses recorded"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Recovery calendar (last 30 days) ──────────────────────────────
            if (uiState.recentLogs.isNotEmpty()) {
                AddictionCard {
                    SectionHeader(title = "Last 30 Days")
                    Spacer(modifier = Modifier.height(14.dp))
                    CalendarGrid(logs = uiState.recentLogs.take(30))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── All daily logs list ───────────────────────────────────────────
            if (uiState.recentLogs.isNotEmpty()) {
                AddictionCard {
                    SectionHeader(title = "Log History")
                    Spacer(modifier = Modifier.height(12.dp))
                    uiState.recentLogs.forEach { log ->
                        LogListRow(log = log)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = AddictionColors.TextSecond)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AddictionColors.TextPrimary)
    }
}

@Composable
private fun CalendarGrid(logs: List<AddictionLog>) {
    val logMap = logs.associateBy { it.logDate }
    val today  = java.time.LocalDate.now()
    val days   = (0 until 30).map { today.minusDays(it.toLong()) }.reversed()
    val rows   = days.chunked(7)

    rows.forEach { week ->
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            week.forEach { date ->
                val log   = logMap[date.toString()]
                val color = when {
                    log == null  -> AddictionColors.Surface2
                    log.isClean  -> AddictionColors.AccentGreen.copy(0.5f)
                    else         -> AddictionColors.AccentRose.copy(0.5f)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text      = "${date.dayOfMonth}",
                        fontSize  = 9.sp,
                        color     = if (ThemeManager.isDarkMode) Color.White.copy(0.8f) else Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                }
            }
            repeat(7 - week.size) {
                Box(modifier = Modifier.weight(1f))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendItem(color = AddictionColors.AccentGreen.copy(0.5f), label = "Clean")
        LegendItem(color = AddictionColors.AccentRose.copy(0.5f),  label = "Relapse")
        LegendItem(color = AddictionColors.Surface2,               label = "Not logged")
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 10.sp, color = AddictionColors.TextSecond)
    }
}

@Composable
private fun LogListRow(log: AddictionLog) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AddictionColors.Surface2)
            .padding(12.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (log.isClean) "✅" else "⚠️", fontSize = 16.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    log.logDate,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = AddictionColors.TextPrimary
                )
                if (log.emotionalState.isNotBlank()) {
                    Text(log.emotionalState, fontSize = 11.sp, color = AddictionColors.TextSecond)
                }
            }
        }
        if (log.urgeLevel > 0) {
            Text(
                text       = "Urge ${log.urgeLevel}",
                fontSize   = 11.sp,
                fontWeight = FontWeight.Bold,
                color      = when {
                    log.urgeLevel <= 3 -> AddictionColors.AccentGreen
                    log.urgeLevel <= 6 -> AddictionColors.AccentAmber
                    else               -> AddictionColors.AccentRose
                }
            )
        }
    }
}
// File: app/src/main/java/com/example/lyfto/addiction/screens/AnalyticsScreen.kt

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnalyticsScreen(
    onNavigateBack : () -> Unit,
    viewModel      : AddictionViewModel
) {
    val uiState  by viewModel.uiState.collectAsState()
    val relapses = uiState.relapseEntries
    val logs     = uiState.recentLogs

    Scaffold(
        topBar         = { AddictionTopBar(title = "Analytics", onBack = onNavigateBack) },
        containerColor = AddictionColors.Bg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ── Overview Numbers ──────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCard("Total Logs",  "${logs.size}",     "📋", Modifier.weight(1f))
                MiniStatCard("Relapses",    "${relapses.size}", "⚠️", Modifier.weight(1f))
                MiniStatCard(
                    "Clean Rate",
                    if (logs.isEmpty()) "–"
                    else "${logs.count { it.isClean } * 100 / logs.size}%",
                    "📈", Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Insights ──────────────────────────────────────────────────────
            if (uiState.insights.isNotEmpty()) {
                AddictionCard {
                    SectionHeader(title = "💡 Behavioral Insights")
                    Spacer(modifier = Modifier.height(14.dp))
                    uiState.insights.forEachIndexed { i, insight ->
                        InsightCard(insight = insight)
                        if (i < uiState.insights.lastIndex) Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Trigger Frequency ─────────────────────────────────────────────
            if (relapses.isNotEmpty()) {
                val triggerFreq = relapses
                    .flatMap { it.reason.split(",") }
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(6)

                if (triggerFreq.isNotEmpty()) {
                    AddictionCard {
                        SectionHeader(title = "⚡ Top Triggers")
                        Spacer(modifier = Modifier.height(14.dp))
                        val maxVal = triggerFreq.maxOf { it.value }.toFloat()
                        triggerFreq.forEach { (trigger, count) ->
                            TriggerBarRow(
                                label    = trigger,
                                count    = count,
                                fraction = count / maxVal
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // ── Emotion Frequency ─────────────────────────────────────────────
            if (relapses.isNotEmpty()) {
                val emotionFreq = relapses
                    .map { it.emotionalState.trim() }
                    .filter { it.isNotBlank() }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .take(5)

                if (emotionFreq.isNotEmpty()) {
                    AddictionCard {
                        SectionHeader(title = "💭 Emotional Patterns")
                        Spacer(modifier = Modifier.height(14.dp))
                        emotionFreq.forEach { (emotion, count) ->
                            Row(
                                modifier              = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Text(emotion, fontSize = 13.sp, color = AddictionColors.TextPrimary)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(AddictionColors.AccentPrimary.copy(0.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text       = "${count}x",
                                        fontSize   = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = AddictionColors.AccentPrimary
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // ── Urge Analysis ─────────────────────────────────────────────────
            if (relapses.isNotEmpty()) {
                val avgUrge  = relapses.map { it.urgeIntensity }.average()
                val highUrge = relapses.count { it.urgeIntensity >= 7 }
                AddictionCard {
                    SectionHeader(title = "🔥 Urge Analysis")
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UrgeStatBox("Avg Urge",         String.format("%.1f", avgUrge), Modifier.weight(1f))
                        UrgeStatBox("High Urge\nRelapses", "$highUrge",                Modifier.weight(1f))
                        UrgeStatBox("Max Urge",         "${relapses.maxOf { it.urgeIntensity }}", Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Time-of-Day ───────────────────────────────────────────────────
            if (relapses.isNotEmpty()) {
                val hourCounts = relapses.mapNotNull {
                    try {
                        val clean = it.relapseTime
                            .replace(Regex("[+\\-]\\d{2}:\\d{2}$"), "")
                            .replace("Z", "")
                            .take(19)
                        java.time.LocalDateTime.parse(clean).hour
                    } catch (e: Exception) { null }
                }.groupingBy {
                    when (it) {
                        in 5..11  -> "Morning (5–11)"
                        in 12..17 -> "Afternoon (12–17)"
                        in 18..21 -> "Evening (18–21)"
                        else      -> "Night (22–4)"
                    }
                }.eachCount()

                if (hourCounts.isNotEmpty()) {
                    AddictionCard {
                        SectionHeader(title = "🕐 Time-of-Day Risk")
                        Spacer(modifier = Modifier.height(14.dp))
                        val maxVal = hourCounts.values.maxOf { it }.toFloat()
                        hourCounts.entries.sortedByDescending { it.value }.forEach { (period, count) ->
                            TriggerBarRow(
                                label    = period,
                                count    = count,
                                fraction = count / maxVal,
                                color    = AddictionColors.AccentPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            if (relapses.isEmpty() && logs.isEmpty()) {
                Box(
                    modifier         = Modifier.fillMaxWidth().padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📊", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Start logging to see\nyour behavioral patterns",
                            fontSize  = 14.sp,
                            color     = AddictionColors.TextSecond,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AddictionColors.Surface1)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AddictionColors.TextPrimary)
        Text(label, fontSize = 10.sp, color = AddictionColors.TextSecond, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun TriggerBarRow(
    label    : String,
    count    : Int,
    fraction : Float,
    color    : Color = AddictionColors.AccentPrimary
) {
    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, color = AddictionColors.TextSecond)
            Text("${count}x", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(AddictionColors.Surface2)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun UrgeStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AddictionColors.Surface2)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AddictionColors.AccentRose)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = AddictionColors.TextSecond, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
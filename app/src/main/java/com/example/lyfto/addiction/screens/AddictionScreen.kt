// File: app/src/main/java/com/example/lyfto/addiction/screens/AddictionScreen.kt

package com.example.lyfto.addiction.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
fun AddictionScreen(
    onNavigateToAddLog          : () -> Unit,
    onNavigateToRelapse         : () -> Unit,
    onNavigateToStreak          : () -> Unit,
    onNavigateToAnalytics       : () -> Unit,
    onNavigateToRelapseHistory  : () -> Unit,
    onNavigateToJournal         : () -> Unit,
    viewModel                   : AddictionViewModel
) {
    // ── FIX: reload every time this screen becomes active ─────────────────────
    // The ViewModel's init{} fires once. If the user navigated here from the
    // home screen (which may hold a *different* ViewModel instance), or if the
    // screen was backgrounded, stale / empty state would be displayed.
    // LaunchedEffect(Unit) triggers on first composition — which happens every
    // time the screen enters the back stack and becomes the active destination.
    LaunchedEffect(Unit) {
        viewModel.loadAllData()
    }

    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.profile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AddictionColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // ── Header ────────────────────────────────────────────────────────────
        Text(
            text       = "🛡️ Recovery Hub",
            fontSize   = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = AddictionColors.TextPrimary
        )
        Text(
            text     = "Track. Reflect. Grow.",
            fontSize = 14.sp,
            color    = AddictionColors.TextSecond
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Dark Mode Toggle ──────────────────────────────────────────────────
        DarkModeToggleButton()

        Spacer(modifier = Modifier.height(16.dp))

        // ── Motivational Quote ────────────────────────────────────────────────
        if (uiState.motivationalMessage.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AddictionColors.AccentPrimary.copy(0.10f))
                    .padding(16.dp)
            ) {
                Text(
                    text       = "💬 ${uiState.motivationalMessage}",
                    fontSize   = 13.sp,
                    color      = AddictionColors.TextSecond,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Loading indicator or real-time streak ─────────────────────────────
        if (uiState.isLoading && profile == null) {
            // Show a subtle shimmer/progress only on true first load
            Box(
                modifier         = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color    = AddictionColors.AccentPrimary,
                    modifier = Modifier.size(36.dp)
                )
            }
        } else {
            // ── Real-Time Streak ──────────────────────────────────────────────
            StreakCounterCard(streak = uiState.streakDisplay)

            Spacer(modifier = Modifier.height(16.dp))

            // ── Stats Row ─────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label    = "Clean Days",
                    value    = "${profile?.totalCleanDays ?: 0}",
                    emoji    = "✅",
                    gradient = AddictionColors.GreenGradient,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label    = "Relapses",
                    value    = "${profile?.totalRelapses ?: 0}",
                    emoji    = "📊",
                    gradient = AddictionColors.CyanGradient,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val longestDays = (profile?.longestStreak ?: 0L) / 86400L
                StatCard(
                    label    = "Best Streak",
                    value    = "${longestDays}d",
                    emoji    = "🏆",
                    gradient = AddictionColors.PrimaryGradient,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label    = "Journal Entries",
                    value    = "${uiState.journalEntries.size}",
                    emoji    = "📓",
                    gradient = AddictionColors.AmberGradient,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Quick Actions ─────────────────────────────────────────────────
            AddictionCard {
                SectionHeader(title = "Quick Actions")
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        emoji    = "✅",
                        label    = "Log Today",
                        color    = AddictionColors.AccentGreen,
                        onClick  = onNavigateToAddLog,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        emoji    = "📓",
                        label    = "Journal",
                        color    = AddictionColors.AccentPrimary,
                        onClick  = onNavigateToJournal,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        emoji    = "📈",
                        label    = "Analytics",
                        color    = AddictionColors.AccentPrimary,
                        onClick  = onNavigateToAnalytics,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        emoji    = "📋",
                        label    = "History",
                        color    = AddictionColors.AccentAmber,
                        onClick  = onNavigateToRelapseHistory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── I Relapsed Button ─────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(AddictionColors.RoseGradient)
                    .clickable { onNavigateToRelapse() },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("⚡", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text       = "I Relapsed",
                            fontSize   = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = Color.White
                        )
                        Text(
                            text     = "Tap to start your recovery reflection",
                            fontSize = 11.sp,
                            color    = Color.White.copy(0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Insights ──────────────────────────────────────────────────────
            if (uiState.insights.isNotEmpty()) {
                AddictionCard {
                    SectionHeader(title = "💡 Personal Insights")
                    Spacer(modifier = Modifier.height(14.dp))
                    uiState.insights.forEachIndexed { index, insight ->
                        InsightCard(insight = insight)
                        if (index < uiState.insights.lastIndex) Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Recent Logs ───────────────────────────────────────────────────
            if (uiState.recentLogs.isNotEmpty()) {
                AddictionCard {
                    SectionHeader(
                        title    = "Recent Days",
                        action   = "View All",
                        onAction = onNavigateToStreak
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    uiState.recentLogs.take(7).forEach { log ->
                        RecentLogRow(log = log)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        // ── Error banner ──────────────────────────────────────────────────────
        uiState.errorMessage?.let { msg ->
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AddictionColors.AccentRose.copy(0.12f))
                    .padding(14.dp)
            ) {
                Text(
                    text     = "⚠️ $msg",
                    fontSize = 13.sp,
                    color    = AddictionColors.AccentRose
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ── Quick Action Button ───────────────────────────────────────────────────────
@Composable
private fun QuickActionButton(
    emoji    : String,
    label    : String,
    color    : Color,
    onClick  : () -> Unit,
    modifier : Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(0.12f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text       = label,
                fontSize   = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color      = color
            )
        }
    }
}

// ── Recent Log Row ────────────────────────────────────────────────────────────
@Composable
private fun RecentLogRow(log: com.example.lyfto.addiction.models.AddictionLog) {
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
                    text       = log.logDate,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = AddictionColors.TextPrimary
                )
                if (log.triggers.isNotBlank()) {
                    Text(
                        text     = log.triggers,
                        fontSize = 11.sp,
                        color    = AddictionColors.TextSecond
                    )
                }
            }
        }
        if (log.urgeLevel > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        when {
                            log.urgeLevel <= 3 -> AddictionColors.AccentGreen
                            log.urgeLevel <= 6 -> AddictionColors.AccentAmber
                            else               -> AddictionColors.AccentRose
                        }.copy(0.15f)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text       = "Urge: ${log.urgeLevel}",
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
}
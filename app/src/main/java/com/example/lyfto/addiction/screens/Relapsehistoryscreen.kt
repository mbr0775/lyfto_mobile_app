// File: app/src/main/java/com/example/lyfto/addiction/screens/Relapsehistoryscreen.kt

package com.example.lyfto.addiction.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyfto.addiction.models.RelapseEntry

@Composable
fun RelapseHistoryScreen(
    onNavigateBack     : () -> Unit,
    onNavigateToDetail : (String) -> Unit,
    viewModel          : AddictionViewModel
) {
    val uiState  by viewModel.uiState.collectAsState()
    val relapses = uiState.relapseEntries

    Scaffold(
        topBar         = { AddictionTopBar(title = "Relapse History", onBack = onNavigateBack) },
        containerColor = AddictionColors.Bg
    ) { padding ->
        if (relapses.isEmpty()) {
            Box(
                modifier         = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏆", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text       = "No relapses recorded",
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color      = AddictionColors.TextPrimary,
                        textAlign  = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text      = "Keep going — your streak is building!",
                        fontSize  = 14.sp,
                        color     = AddictionColors.TextSecond,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier            = Modifier.fillMaxSize().padding(padding),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(AddictionColors.AccentRose.copy(0.1f))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📊", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text       = "${relapses.size} Relapses Logged",
                                    fontSize   = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = AddictionColors.TextPrimary
                                )
                                Text(
                                    text     = "Each one is a learning opportunity.",
                                    fontSize = 12.sp,
                                    color    = AddictionColors.TextSecond
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                items(relapses) { entry ->
                    RelapseHistoryCard(
                        entry   = entry,
                        onClick = { onNavigateToDetail(entry.id) }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun RelapseHistoryCard(entry: RelapseEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AddictionColors.Surface1)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            entry.urgeIntensity >= 8 -> AddictionColors.AccentRose.copy(0.2f)
                            entry.urgeIntensity >= 5 -> AddictionColors.AccentAmber.copy(0.2f)
                            else                     -> AddictionColors.AccentGreen.copy(0.2f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "${entry.urgeIntensity}",
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = when {
                        entry.urgeIntensity >= 8 -> AddictionColors.AccentRose
                        entry.urgeIntensity >= 5 -> AddictionColors.AccentAmber
                        else                     -> AddictionColors.AccentGreen
                    }
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text       = entry.relapseTime.take(10),
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AddictionColors.TextPrimary
                )
                if (entry.reason.isNotBlank()) {
                    Text(
                        text     = entry.reason.take(40) + if (entry.reason.length > 40) "…" else "",
                        fontSize = 12.sp,
                        color    = AddictionColors.TextSecond
                    )
                }
                if (entry.emotionalState.isNotBlank()) {
                    Text(
                        text     = entry.emotionalState,
                        fontSize = 11.sp,
                        color    = AddictionColors.AccentPrimary
                    )
                }
            }
        }
        Icon(
            imageVector        = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint               = AddictionColors.TextMuted
        )
    }
}

@Composable
fun RelapseDetailScreen(
    logId          : String,
    onNavigateBack : () -> Unit,
    viewModel      : AddictionViewModel
) {
    val entry = viewModel.getRelapseEntryById(logId)

    Scaffold(
        topBar         = { AddictionTopBar(title = "Relapse Detail", onBack = onNavigateBack) },
        containerColor = AddictionColors.Bg
    ) { padding ->
        if (entry == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Entry not found", color = AddictionColors.TextSecond)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // ── Hero timestamp ────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(AddictionColors.RoseGradient)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📅", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text       = entry.relapseTime.take(16).replace("T", " at "),
                            fontSize   = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = Color.White
                        )
                        Text(
                            text     = "Urge Intensity: ${entry.urgeIntensity}/10",
                            fontSize = 13.sp,
                            color    = Color.White.copy(0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DetailSection(title = "⚡ Reason / Trigger",         content = entry.reason)
                Spacer(modifier = Modifier.height(10.dp))
                DetailSection(title = "📖 What Happened Before",     content = entry.whatHappened)
                Spacer(modifier = Modifier.height(10.dp))
                DetailSection(title = "💭 Emotional State",          content = entry.emotionalState)
                Spacer(modifier = Modifier.height(10.dp))
                DetailSection(title = "🛡 What Could Have Helped",   content = entry.preventionNotes)

                Spacer(modifier = Modifier.height(20.dp))

                AddictionCard {
                    Text(
                        text       = "💡 Reflection",
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color      = AddictionColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text       = "Reading past relapses builds self-awareness. Each entry is a step toward understanding your patterns and preventing future setbacks.",
                        fontSize   = 13.sp,
                        color      = AddictionColors.TextSecond,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, content: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AddictionColors.Surface1)
            .padding(16.dp)
    ) {
        Text(
            text       = title,
            fontSize   = 13.sp,
            fontWeight = FontWeight.Bold,
            color      = AddictionColors.AccentPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text       = content.ifBlank { "–" },
            fontSize   = 14.sp,
            color      = if (content.isBlank()) AddictionColors.TextMuted else AddictionColors.TextPrimary,
            lineHeight = 21.sp
        )
    }
}
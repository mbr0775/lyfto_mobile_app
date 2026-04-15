// File: app/src/main/java/com/example/lyfto/screens/health/HealthScreen.kt
// ✅ Updated to match HomeScreen design (light default + dark toggle). Contents unchanged.

package com.example.lyfto.health.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lyfto.diet.models.MoodTypes
import com.example.lyfto.ui.theme.ThemeManager

// ── Design Tokens (exactly same as HomeScreen + Login/Signup) ───────────────
private val BgLight         = Color(0xFFF4F6FB)
private val BgDark          = Color(0xFF0F172A)
private val SurfaceLight    = Color(0xFFFFFFFF)
private val SurfaceDark     = Color(0xFF1E2937)
private val AccentPurple    = Color(0xFF3A9AFF)
private val TextPrimaryLight = Color(0xFF1A1A2E)
private val TextPrimaryDark  = Color(0xFFF1F5F9)
private val TextSecondLight  = Color(0xFF6B7280)
private val TextSecondDark   = Color(0xFF94A3B8)
private val OutlineLight     = Color(0xFFE5E7EB)
private val OutlineDark      = Color(0xFF334155)

@Composable
fun HealthScreen(
    onNavigateToAddLog: () -> Unit,
    viewModel: HealthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDark = ThemeManager.isDarkMode

    val bg = if (isDark) BgDark else BgLight
    val surface = if (isDark) SurfaceDark else SurfaceLight
    val textPrimary = if (isDark) TextPrimaryDark else TextPrimaryLight
    val textSecond = if (isDark) TextSecondDark else TextSecondLight
    val accent = AccentPurple
    val outline = if (isDark) OutlineDark else OutlineLight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {

            // ── Header with Location + Theme Toggle (same style as HomeScreen) ─
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Doha, Qatar", fontSize = 13.sp, color = textSecond)
                            }
                            Text("Health Monitor", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        }

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("H", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Dark / Light Mode Toggle (identical to HomeScreen)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    null,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        if (isDark) "Dark Mode" else "Light Mode",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textPrimary
                                    )
                                    Text("Tap to switch theme", fontSize = 12.sp, color = textSecond)
                                }
                            }
                            Switch(
                                checked = isDark,
                                onCheckedChange = { ThemeManager.isDarkMode = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = accent,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = outline
                                )
                            )
                        }
                    }
                }
            }

            // ── Everything below is your original content (only colors updated) ─
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surface)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(
                                    Brush.radialGradient(listOf(accent, Color(0xFF4F46E5))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${uiState.healthScore.score}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(text = "/100", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                        Spacer(modifier = Modifier.width(20.dp))
                        Column {
                            Text("Health Score", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Text(
                                text = when {
                                    uiState.healthScore.score >= 80 -> "Excellent! Keep it up!"
                                    uiState.healthScore.score >= 60 -> "Good, room to improve"
                                    uiState.healthScore.score >= 40 -> "Fair — log more data"
                                    else -> "Log your day to get a score"
                                },
                                fontSize = 13.sp,
                                color = textSecond
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { uiState.healthScore.score / 100f },
                                modifier = Modifier.width(160.dp).height(6.dp),
                                color = accent,
                                trackColor = outline
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Today", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary, modifier = Modifier.padding(horizontal = 24.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HealthStatCard(modifier = Modifier.weight(1f), emoji = "💧", value = uiState.todayLog?.waterMl?.let { "${it}ml" } ?: "--", label = "Water", color = Color(0xFF4DC3F0), isDark = isDark)
                    HealthStatCard(modifier = Modifier.weight(1f), emoji = "😴", value = uiState.todayLog?.sleepHours?.let { "${it}h" } ?: "--", label = "Sleep", color = Color(0xFF7C3AED), isDark = isDark)
                    HealthStatCard(modifier = Modifier.weight(1f), emoji = "⚖️", value = uiState.todayLog?.weightKg?.let { "${it}kg" } ?: "--", label = "Weight", color = Color(0xFF00C9A7), isDark = isDark)
                    HealthStatCard(modifier = Modifier.weight(1f), emoji = uiState.todayLog?.mood?.let { MoodTypes.toEmoji(it) } ?: "😐", value = uiState.todayLog?.mood?.replaceFirstChar { it.uppercase() } ?: "--", label = "Mood", color = Color(0xFFFFB347), isDark = isDark)
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Weekly Summary", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary, modifier = Modifier.padding(horizontal = 24.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        WeeklySummaryRow(label = "Avg Sleep", value = "${"%.1f".format(uiState.weeklySummary.avgSleepHours)} hours", color = Color(0xFF7C3AED), isDark = isDark)
                        WeeklySummaryRow(label = "Avg Water", value = "${uiState.weeklySummary.avgWaterMl} ml", color = Color(0xFF4DC3F0), isDark = isDark)
                        WeeklySummaryRow(label = "Avg Weight", value = if (uiState.weeklySummary.avgWeight > 0) "${"%.1f".format(uiState.weeklySummary.avgWeight)} kg" else "--", color = Color(0xFF00C9A7), isDark = isDark)
                        WeeklySummaryRow(label = "Health Score", value = "${uiState.weeklySummary.avgHealthScore} / 100", color = Color(0xFFFF6B35), isDark = isDark)
                    }
                }
            }

            if (uiState.last7DaysLogs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Last 7 Days", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary, modifier = Modifier.padding(horizontal = 24.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            uiState.last7DaysLogs.forEach { log ->
                                val score = (log.sleepHours ?: 0.0) / 8.0
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(28.dp)
                                            .height((60 * score).coerceAtLeast(8.0).dp)
                                            .background(accent.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(log.loggedDate.takeLast(2), fontSize = 10.sp, color = textSecond)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthStatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    value: String,
    label: String,
    color: Color,
    isDark: Boolean
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E2937) else Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = label, fontSize = 10.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF6B7280))
        }
    }
}

@Composable
private fun WeeklySummaryRow(label: String, value: String, color: Color, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.sp, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF6B7280))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
    Divider(color = if (isDark) Color(0xFF334155) else Color(0xFFE5E7EB), thickness = 0.5.dp)
}
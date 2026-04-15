package com.example.lyfto.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lyfto.addiction.screens.AddictionViewModel
import com.example.lyfto.diet.screens.DietViewModel
import com.example.lyfto.health.screens.HealthViewModel
import com.example.lyfto.ui.theme.ThemeManager

// ── Design Tokens ─────────────────────────────────────────────────────────────
private val BgLight          = Color(0xFFF4F6FB)
private val BgDark           = Color(0xFF0F172A)
private val SurfaceLight     = Color(0xFFFFFFFF)
private val SurfaceDark      = Color(0xFF1E2937)
private val AccentPurple     = Color(0xFF3A9AFF)
private val TextPrimaryLight = Color(0xFF1A1A2E)
private val TextPrimaryDark  = Color(0xFFF1F5F9)
private val TextSecondLight  = Color(0xFF6B7280)
private val TextSecondDark   = Color(0xFF94A3B8)
private val OutlineLight     = Color(0xFFE5E7EB)
private val OutlineDark      = Color(0xFF334155)

@Composable
fun HomeScreen(
    onNavigateToDiet: () -> Unit = {},
    onNavigateToAddiction: () -> Unit = {},
    onNavigateToHealth: () -> Unit = {}
) {
    val isDark = ThemeManager.isDarkMode

    val bg      = if (isDark) BgDark      else BgLight
    val surface = if (isDark) SurfaceDark else SurfaceLight
    val primary = AccentPurple
    val onBg    = if (isDark) TextPrimaryDark  else TextPrimaryLight
    val subtle  = if (isDark) TextSecondDark   else TextSecondLight
    val outline = if (isDark) OutlineDark      else OutlineLight

    // ── ViewModels ────────────────────────────────────────────────────────────
    val dietViewModel: DietViewModel           = viewModel()
    val healthViewModel: HealthViewModel       = viewModel()
    val addictionViewModel: AddictionViewModel = viewModel()

    val dietUiState      by dietViewModel.uiState.collectAsState()
    val healthUiState    by healthViewModel.uiState.collectAsState()
    val addictionUiState by addictionViewModel.uiState.collectAsState()

    // ── Reload addiction data every time Home becomes active ──────────────────
    LaunchedEffect(Unit) {
        addictionViewModel.loadAllData()
    }

    // ── Real stat values ──────────────────────────────────────────────────────
    val realCalories = dietUiState.totalCalories.toInt()
    val realSteps    = healthUiState.todayLog?.steps ?: 0
    val realBPM      = healthUiState.todayLog?.heartRate ?: 0

    // ── Use the ViewModel's already-corrected streak display ──────────────────
    // The AddictionViewModel runs computeElapsedSeconds() every second which
    // has the two-step fix for both new (proper UTC) and old (local-as-UTC)
    // timestamps. Reading streakDisplay here guarantees Home and the Tracker
    // always show the exact same value.
    val streak       = addictionUiState.streakDisplay
    val elapsedDays  = streak.days
    val elapsedHours = streak.hours
    val elapsedMins  = streak.minutes
    val elapsedSecs  = streak.seconds

    // Ring fills every 90 days
    val ringProgress = ((elapsedDays % 90) / 90f).coerceIn(0f, 1f)

    // Whether any relapse has ever been recorded (controls empty-state text)
    val hasRelapseRecorded = addictionUiState.profile?.lastRelapseAt != null

    // Best streak in days (longestStreak stored as seconds in RecoveryProfile)
    val longestStreakDays = (addictionUiState.profile?.longestStreak ?: 0L) / 86400L

    // ─────────────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // ── Header ────────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Doha, Qatar", fontSize = 13.sp, color = subtle)
                    }
                    Text("Good Morning 👋", fontSize = 14.sp, color = subtle)
                    Text("Let's Get Moving!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = onBg)
                }
                Box(
                    modifier         = Modifier.size(48.dp).background(primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("U", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Dark / Light Mode Toggle ───────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(16.dp),
                colors   = CardDefaults.cardColors(containerColor = surface)
            ) {
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            null,
                            tint     = primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                if (isDark) "Dark Mode" else "Light Mode",
                                fontSize   = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = onBg
                            )
                            Text("Tap to switch theme", fontSize = 12.sp, color = subtle)
                        }
                    }
                    Switch(
                        checked         = isDark,
                        onCheckedChange = { ThemeManager.isDarkMode = it },
                        colors          = SwitchDefaults.colors(
                            checkedThumbColor   = Color.White,
                            checkedTrackColor   = primary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = outline
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Today's Stats ─────────────────────────────────────────────────
            Text("Today's Stats", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = onBg)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Default.Star,
                    value    = "$realCalories",
                    label    = "Calories",
                    iconTint = Color(0xFFFF6B35)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Default.Star,
                    value    = "$realSteps",
                    label    = "Steps",
                    iconTint = Color(0xFF00C9A7)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon     = Icons.Default.Favorite,
                    value    = "$realBPM",
                    label    = "BPM",
                    iconTint = Color(0xFFFF4757)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Addiction Streak Timer ─────────────────────────────────────────
            Text("Addiction Streak 🔥", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = onBg)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(24.dp),
                colors    = CardDefaults.cardColors(containerColor = surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier         = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {

                        // ── Ring canvas ───────────────────────────────────────
                        Canvas(Modifier.size(220.dp)) {
                            val stroke  = 16.dp.toPx()
                            val inset   = stroke / 2f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            val topLeft = Offset(inset, inset)

                            // Background track
                            drawArc(
                                color      = if (isDark) Color(0xFF334155) else Color(0xFFE5E7EB),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter  = false,
                                topLeft    = topLeft,
                                size       = arcSize,
                                style      = Stroke(stroke, cap = StrokeCap.Round)
                            )

                            // Progress arc
                            drawArc(
                                brush      = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFF3A3A),
                                        Color(0xFFCC44FF),
                                        Color(0xFF8833FF),
                                        Color(0xFFFF3A3A)
                                    ),
                                    center = Offset(size.width / 2, size.height / 2)
                                ),
                                startAngle = -90f,
                                sweepAngle = (ringProgress * 360f).coerceAtLeast(6f),
                                useCenter  = false,
                                topLeft    = topLeft,
                                size       = arcSize,
                                style      = Stroke(stroke, cap = StrokeCap.Round)
                            )
                        }

                        // ── Center content ────────────────────────────────────
                        Column(
                            modifier            = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!hasRelapseRecorded) {
                                // No relapse recorded yet — prompt user to start
                                Text(
                                    "START YOUR JOURNEY",
                                    fontSize      = 11.sp,
                                    fontWeight    = FontWeight.Medium,
                                    color         = Color(0xFF5522AA),
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "0",
                                    fontSize   = 48.sp,
                                    fontWeight = FontWeight.Black,
                                    color      = if (isDark) Color.White else Color(0xFF111111)
                                )
                                Text(
                                    "DAYS CLEAN",
                                    fontSize      = 13.sp,
                                    color         = Color(0xFF5522AA),
                                    letterSpacing = 2.sp
                                )
                            } else {
                                // Live streak — sourced from ViewModel ticker
                                Text(
                                    "BEST STREAK: ${longestStreakDays}d",
                                    fontSize      = 9.sp,
                                    color         = Color(0xFF8E8E93),
                                    letterSpacing = 1.5.sp,
                                    fontWeight    = FontWeight.Medium
                                )
                                Spacer(Modifier.height(4.dp))

                                // Days
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        "$elapsedDays",
                                        fontSize   = 48.sp,
                                        fontWeight = FontWeight.Black,
                                        color      = if (isDark) Color.White else Color(0xFF111111),
                                        lineHeight = 48.sp
                                    )
                                    Text(
                                        "Days",
                                        fontSize = 14.sp,
                                        color    = if (isDark) Color(0xFF94A3B8) else Color(0xFF555555),
                                        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                                    )
                                }

                                // Hours + Minutes
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        elapsedHours.toString().padStart(2, '0'),
                                        fontSize   = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = if (isDark) Color(0xFFCBD5E1) else Color(0xFF222222)
                                    )
                                    Text(
                                        "H",
                                        fontSize = 11.sp,
                                        color    = Color(0xFF888888),
                                        modifier = Modifier.padding(bottom = 2.dp, start = 2.dp, end = 6.dp)
                                    )
                                    Text(
                                        elapsedMins.toString().padStart(2, '0'),
                                        fontSize   = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = if (isDark) Color(0xFFCBD5E1) else Color(0xFF222222)
                                    )
                                    Text(
                                        "M",
                                        fontSize = 11.sp,
                                        color    = Color(0xFF888888),
                                        modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                                    )
                                }

                                // Seconds
                                Text(
                                    "${elapsedSecs.toString().padStart(2, '0')}s",
                                    fontSize   = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = Color(0xFF5522AA)
                                )
                                Text(
                                    "OF SOBRIETY",
                                    fontSize      = 9.sp,
                                    color         = Color(0xFF5522AA),
                                    letterSpacing = 2.sp,
                                    fontWeight    = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Quick action buttons ───────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick  = onNavigateToAddiction,
                    modifier = Modifier.weight(1f),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) {
                    Text("Open Tracker", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick  = {
                        addictionViewModel.saveDailyLog(
                            isClean        = true,
                            urgeLevel      = 0,
                            triggers       = "",
                            emotionalState = "",
                            controlMethods = "",
                            notes          = "Logged clean from home screen",
                            onSuccess      = {}
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape    = RoundedCornerShape(12.dp)
                ) {
                    Text("I Stayed Clean Today ✅", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Modules ───────────────────────────────────────────────────────
            Text("Your Modules", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = onBg)
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(
                    emoji       = "🥗",
                    title       = "Diet Tracker",
                    subtitle    = "Log food • Auto nutrition",
                    accentColor = Color(0xFF00C9A7),
                    onClick     = onNavigateToDiet
                )
                ModuleCard(
                    emoji       = "🚫",
                    title       = "Addiction Tracker",
                    subtitle    = "Streaks • Triggers • Journal",
                    accentColor = primary,
                    onClick     = onNavigateToAddiction
                )
                ModuleCard(
                    emoji       = "❤️",
                    title       = "Health Monitor",
                    subtitle    = "Sleep • Water • Mood",
                    accentColor = Color(0xFFFF6B35),
                    onClick     = onNavigateToHealth
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Weekly Progress ───────────────────────────────────────────────
            Text("Weekly Progress", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = onBg)
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(20.dp),
                colors   = CardDefaults.cardColors(containerColor = surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("Clean Days", fontSize = 14.sp, color = subtle)
                        Text("4 / 7", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = primary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress   = { 4f / 7f },
                        modifier   = Modifier.fillMaxWidth().height(8.dp),
                        color      = primary,
                        trackColor = outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    val days = listOf("M", "T", "W", "T", "F", "S", "S")
                    val done = listOf(true, true, true, true, false, false, false)
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        days.forEachIndexed { i, day ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier         = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (done[i]) primary else outline,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(if (done[i]) "✓" else "", fontSize = 14.sp, color = Color.White)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(day, fontSize = 12.sp, color = subtle)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── StatCard ──────────────────────────────────────────────────────────────────
@Composable
private fun StatCard(
    modifier : Modifier,
    icon     : ImageVector,
    value    : String,
    label    : String,
    iconTint : Color
) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(
            containerColor = if (ThemeManager.isDarkMode) Color(0xFF1E2937) else Color(0xFFFFFFFF)
        )
    ) {
        Column(
            modifier            = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier         = Modifier
                    .size(40.dp)
                    .background(iconTint.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, label, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                fontSize   = 16.sp,
                fontWeight = FontWeight.Bold,
                color      = if (ThemeManager.isDarkMode) Color(0xFFF1F5F9) else Color(0xFF1A1A2E)
            )
            Text(
                label,
                fontSize = 11.sp,
                color    = if (ThemeManager.isDarkMode) Color(0xFF94A3B8) else Color(0xFF6B7280)
            )
        }
    }
}

// ── ModuleCard ────────────────────────────────────────────────────────────────
@Composable
private fun ModuleCard(
    emoji       : String,
    title       : String,
    subtitle    : String,
    accentColor : Color,
    onClick     : () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(
            containerColor = if (ThemeManager.isDarkMode) Color(0xFF1E2937) else Color(0xFFFFFFFF)
        ),
        onClick  = onClick
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(52.dp)
                    .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color      = if (ThemeManager.isDarkMode) Color(0xFFF1F5F9) else Color(0xFF1A1A2E)
                )
                Text(
                    subtitle,
                    fontSize = 13.sp,
                    color    = if (ThemeManager.isDarkMode) Color(0xFF94A3B8) else Color(0xFF6B7280)
                )
            }
            Button(
                onClick        = onClick,
                shape          = RoundedCornerShape(10.dp),
                colors         = ButtonDefaults.buttonColors(containerColor = accentColor),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier       = Modifier.height(36.dp)
            ) {
                Text("Open", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
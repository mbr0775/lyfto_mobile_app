// File: app/src/main/java/com/example/lyfto/screens/health/AddHealthLogScreen.kt
// ✅ Updated to match HomeScreen + Login/Signup design (light by default + dark toggle)

package com.example.lyfto.health.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
fun AddHealthLogScreen(
    onNavigateBack: () -> Unit,
    viewModel: HealthViewModel = viewModel()
) {
    val isDark = ThemeManager.isDarkMode
    val bg = if (isDark) BgDark else BgLight
    val surface = if (isDark) SurfaceDark else SurfaceLight
    val textPrimary = if (isDark) TextPrimaryDark else TextPrimaryLight
    val textSecond = if (isDark) TextSecondDark else TextSecondLight
    val accent = AccentPurple

    var weight by remember { mutableStateOf("") }
    var sleep by remember { mutableStateOf("") }
    var water by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("") }
    var energyLevel by remember { mutableStateOf(3) }
    var notes by remember { mutableStateOf("") }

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

            // ── Header with Back + Theme Toggle ───────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Log Health", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                }

                // Dark/Light Toggle (same as HomeScreen)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                            null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = isDark,
                            onCheckedChange = { ThemeManager.isDarkMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accent,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = if (isDark) OutlineDark else OutlineLight
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── All your original fields (content unchanged, only colors updated) ─
            HealthInputField(
                label = "⚖️  Weight (kg)",
                value = weight,
                onValueChange = { weight = it },
                placeholder = "e.g. 70.5",
                keyboardType = KeyboardType.Decimal,
                isDark = isDark
            )

            HealthInputField(
                label = "😴  Sleep (hours)",
                value = sleep,
                onValueChange = { sleep = it },
                placeholder = "e.g. 7.5",
                keyboardType = KeyboardType.Decimal,
                isDark = isDark
            )

            HealthInputField(
                label = "💧  Water intake (ml)",
                value = water,
                onValueChange = { water = it },
                placeholder = "e.g. 2500",
                keyboardType = KeyboardType.Number,
                isDark = isDark
            )

            HealthInputField(
                label = "👟  Steps",
                value = steps,
                onValueChange = { steps = it },
                placeholder = "e.g. 8000",
                keyboardType = KeyboardType.Number,
                isDark = isDark
            )

            HealthInputField(
                label = "❤️  Heart Rate (BPM)",
                value = heartRate,
                onValueChange = { heartRate = it },
                placeholder = "e.g. 72",
                keyboardType = KeyboardType.Number,
                isDark = isDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("How are you feeling?", fontSize = 14.sp, color = textSecond)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MoodTypes.all.forEach { mood ->
                    val isSelected = selectedMood == mood
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) accent.copy(alpha = 0.15f) else surface,
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) accent else if (isDark) OutlineDark else OutlineLight,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedMood = mood }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = MoodTypes.toEmoji(mood), fontSize = 20.sp)
                        Text(
                            text = mood.replaceFirstChar { it.uppercase() },
                            fontSize = 9.sp,
                            color = if (isSelected) accent else textSecond
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Energy level", fontSize = 14.sp, color = textSecond)
                Text("$energyLevel / 5", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB347))
            }
            Slider(
                value = energyLevel.toFloat(),
                onValueChange = { energyLevel = it.toInt() },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFFFB347),
                    activeTrackColor = Color(0xFFFFB347),
                    inactiveTrackColor = if (isDark) OutlineDark else OutlineLight
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Notes (optional)", fontSize = 14.sp, color = textSecond)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                placeholder = { Text("Any notes about today...", color = textSecond, fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = if (isDark) OutlineDark else OutlineLight,
                    focusedTextColor = textPrimary,
                    unfocusedTextColor = textPrimary,
                    focusedContainerColor = surface,
                    unfocusedContainerColor = surface,
                    cursorColor = accent
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.saveHealthLog(
                        weightKg = weight.toDoubleOrNull(),
                        sleepHours = sleep.toDoubleOrNull(),
                        waterMl = water.toIntOrNull(),
                        steps = steps.toIntOrNull(),
                        heartRate = heartRate.toIntOrNull(),
                        mood = selectedMood.ifEmpty { null },
                        energyLevel = energyLevel,
                        notes = notes
                    )
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Save Health Log", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HealthInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    isDark: Boolean
) {
    val textSecond = if (isDark) Color(0xFF94A3B8) else Color(0xFF6B7280)
    val surface = if (isDark) Color(0xFF1E2937) else Color.White
    val outline = if (isDark) Color(0xFF334155) else Color(0xFFE5E7EB)
    val accent = Color(0xFF3A9AFF)

    Text(text = label, fontSize = 14.sp, color = textSecond)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = textSecond) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = outline,
            focusedTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF1A1A2E),
            unfocusedTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF1A1A2E),
            focusedContainerColor = surface,
            unfocusedContainerColor = surface,
            cursorColor = accent
        ),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(14.dp))
}
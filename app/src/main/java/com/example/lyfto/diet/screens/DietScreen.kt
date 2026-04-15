// File: app/src/main/java/com/example/lyfto/screens/diet/DietScreen.kt

package com.example.lyfto.diet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lyfto.diet.models.FoodLog
import kotlinx.coroutines.delay

@Composable
fun DietScreen(
    onNavigateToAddFood: () -> Unit,
    viewModel: DietViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // ── Reload when this screen becomes active (e.g. after returning from AddFood) ──
    // This is the key fix for the "not updating" bug. Every time DietScreen
    // re-enters composition (back-stack return), we reload from Supabase.
    val refreshTrigger by rememberUpdatedState(Unit)
    LaunchedEffect(refreshTrigger) {
        viewModel.loadTodayLogs()
    }

    val bg      = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val primary = MaterialTheme.colorScheme.primary
    val onBg    = MaterialTheme.colorScheme.onBackground
    val subtle  = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier.fillMaxSize().background(bg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {

            // ── Top Bar ────────────────────────────────────────────────────────
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg)
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Location",
                                    tint = primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Doha, Qatar", fontSize = 13.sp, color = subtle)
                            }
                            Text(
                                text = "Diet Tracker",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = onBg
                            )
                        }
                        FloatingActionButton(
                            onClick = onNavigateToAddFood,
                            containerColor = primary,
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Food",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // ── Calorie Summary Card ───────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = primary)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = "Today's Calories", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                        Text(
                            text = "${uiState.totalCalories.toInt()} kcal",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MacroChip("Protein", "${uiState.totalProtein.toInt()}g")
                            MacroChip("Carbs",   "${uiState.totalCarbs.toInt()}g")
                            MacroChip("Fat",     "${uiState.totalFat.toInt()}g")
                            MacroChip("Sugar",   "${uiState.totalSugar.toInt()}g")
                        }
                    }
                }
            }

            // ── Micronutrients ─────────────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(text = "Micronutrients", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = onBg)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MicroNutrientItem("Potassium", "${uiState.totalPotassium.toInt()} mg", Color(0xFF00C9A7))
                            MicroNutrientItem("Magnesium", "${uiState.totalMagnesium.toInt()} mg", Color(0xFFFF6B35))
                        }
                    }
                }
            }

            // ── Today's Food header ────────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Today's Food",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBg,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // ── Food list ─────────────────────────────────────────────────────
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator(color = primary) }
                }
            } else if (uiState.foodLogs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No food logged yet.\nTap + to add your first meal.",
                            color = subtle,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(uiState.foodLogs, key = { it.id }) { log ->
                    FoodLogItem(log = log, onDelete = { viewModel.deleteFoodLog(log.id) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // ── High-sugar insight ─────────────────────────────────────────────
            if (uiState.totalSugar > 30) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFB347).copy(alpha = 0.12f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "⚠️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "High sugar intake today — craving risk is higher. Try drinking water instead.",
                                color = Color(0xFFFFB347),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // ── Error / Success Snackbar ───────────────────────────────────────────
        uiState.errorMessage?.let { msg ->
            Snackbar(
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.error
            ) { Text(msg, color = Color.White) }
            LaunchedEffect(msg) {
                delay(3000)
                viewModel.clearMessages()
            }
        }
    }
}

@Composable
private fun MacroChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
private fun MicroNutrientItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = value.split(" ")[0], fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value.split(" ").getOrElse(1) { "" },
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FoodLogItem(log: FoodLog, onDelete: () -> Unit) {
    val surface = MaterialTheme.colorScheme.surface
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(primary.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) { Text(text = "🍽️", fontSize = 20.sp) }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = log.foodName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = onSurface)
                Text(text = "${log.quantity} • ${log.calories.toInt()} kcal", fontSize = 12.sp, color = subtle)
                Text(
                    text = "K: ${log.potassium.toInt()}mg • Mg: ${log.magnesium.toInt()}mg",
                    fontSize = 11.sp,
                    color = Color(0xFF00C9A7)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
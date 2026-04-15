// File: app/src/main/java/com/example/lyfto/screens/diet/AddFoodScreen.kt

package com.example.lyfto.diet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lyfto.diet.models.NutritionInfo

@Composable
fun AddFoodScreen(
    onNavigateBack: () -> Unit,
    viewModel: DietViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("100") }
    var quantityGrams by remember { mutableStateOf(100.0) }

    // ── Auto-navigate back after successful save ────────────────────────────────
    // This fixes the "not refreshing" bug: we wait for successMessage to appear
    // (set by saveFoodLog) and THEN go back, so DietScreen's loadTodayLogs()
    // runs after the insert is complete.
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            onNavigateBack()
        }
    }

    val bg = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val primary = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outline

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

            // ── Header ─────────────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = onBg
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Food",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBg
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Search Input ───────────────────────────────────────────────────
            Text(text = "What did you eat?", fontSize = 14.sp, color = subtle)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. banana, 2 eggs, 100g rice", color = subtle) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = primary)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primary,
                    unfocusedBorderColor = outline,
                    focusedTextColor = onBg,
                    unfocusedTextColor = onBg,
                    cursorColor = primary
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { if (searchQuery.isNotBlank()) viewModel.searchFood(searchQuery) }
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ── Quantity Input ─────────────────────────────────────────────────
            Text(text = "Quantity (grams)", fontSize = 14.sp, color = subtle)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = quantityText,
                onValueChange = {
                    quantityText = it
                    quantityGrams = it.toDoubleOrNull() ?: 100.0
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("100", color = subtle) },
                suffix = { Text("g", color = subtle) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primary,
                    unfocusedBorderColor = outline,
                    focusedTextColor = onBg,
                    unfocusedTextColor = onBg,
                    cursorColor = primary
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Search Button ──────────────────────────────────────────────────
            Button(
                onClick = { if (searchQuery.isNotBlank()) viewModel.searchFood(searchQuery) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary),
                enabled = searchQuery.isNotBlank() && !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text("Search Nutrition", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Nutrition Result ───────────────────────────────────────────────
            uiState.searchResult?.let { nutrition ->
                NutritionResultCard(
                    nutrition = nutrition,
                    quantityGrams = quantityGrams,
                    isLoading = uiState.isLoading,
                    onSave = {
                        // saveFoodLog sets successMessage when done →
                        // LaunchedEffect above catches it and navigates back
                        viewModel.saveFoodLog(nutrition, quantityGrams, "$quantityText g")
                    }
                )
            }

            // ── Error ──────────────────────────────────────────────────────────
            uiState.errorMessage?.let { msg ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp
                    )
                }
            }

            // ── Quick Suggestions ──────────────────────────────────────────────
            if (uiState.searchResult == null && !uiState.isLoading) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Quick suggestions", fontSize = 14.sp, color = subtle)
                Spacer(modifier = Modifier.height(12.dp))
                val suggestions = listOf("Banana", "Rice", "Chicken breast", "Egg", "Apple", "Oats")
                suggestions.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { suggestion ->
                            SuggestionChip(
                                onClick = {
                                    searchQuery = suggestion
                                    viewModel.searchFood(suggestion)
                                },
                                label = { Text(suggestion, fontSize = 12.sp, color = primary) },
                                modifier = Modifier.weight(1f),
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = primary.copy(alpha = 0.1f)
                                ),
                                border = SuggestionChipDefaults.suggestionChipBorder(
                                    enabled = true,
                                    borderColor = primary.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun NutritionResultCard(
    nutrition: NutritionInfo,
    quantityGrams: Double,
    isLoading: Boolean,
    onSave: () -> Unit
) {
    val factor = quantityGrams / 100.0
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val subtle = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outline

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = nutrition.foodName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = onSurface)
            Text(text = "Per ${quantityGrams.toInt()}g", fontSize = 13.sp, color = subtle)

            Spacer(modifier = Modifier.height(16.dp))

            // Main macros
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NutrientBox("Calories", "${(nutrition.calories * factor).toInt()}", "kcal", Color(0xFFFF6B35))
                NutrientBox("Protein",  "${"%.1f".format(nutrition.protein * factor)}", "g", primary)
                NutrientBox("Carbs",    "${"%.1f".format(nutrition.carbs * factor)}", "g", Color(0xFF00C9A7))
                NutrientBox("Fat",      "${"%.1f".format(nutrition.fat * factor)}", "g", Color(0xFFFF4757))
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = outline)

            // Micronutrients
            Text(text = "Micronutrients", fontSize = 13.sp, color = subtle)
            Spacer(modifier = Modifier.height(8.dp))

            val micros = listOf(
                Triple("Potassium", "${(nutrition.potassium * factor).toInt()} mg", Color(0xFF00C9A7)),
                Triple("Magnesium", "${(nutrition.magnesium * factor).toInt()} mg", Color(0xFFFF6B35)),
                Triple("Calcium",   "${(nutrition.calcium * factor).toInt()} mg",   primary),
                Triple("Iron",      "${"%.1f".format(nutrition.iron * factor)} mg",  Color(0xFFFF4757)),
                Triple("Vitamin C", "${(nutrition.vitaminC * factor).toInt()} mg",  Color(0xFFFFB347)),
                Triple("Fiber",     "${"%.1f".format(nutrition.fiber * factor)} g",  Color(0xFF4DC3F0))
            )

            micros.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { (label, value, color) ->
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(color, shape = RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = label, fontSize = 12.sp, color = subtle)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = onSurface)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                } else {
                    Text("Add to Today's Log", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun NutrientBox(label: String, value: String, unit: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
                Text(text = unit, fontSize = 10.sp, color = color.copy(alpha = 0.7f))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
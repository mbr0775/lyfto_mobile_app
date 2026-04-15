// File: app/src/main/java/com/example/lyfto/addiction/screens/AddLogScreen.kt

package com.example.lyfto.addiction.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.lyfto.addiction.models.*

@Composable
fun AddLogScreen(
    onNavigateBack : () -> Unit,
    viewModel      : AddictionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var isClean          by remember { mutableStateOf(true) }
    var urgeLevel        by remember { mutableIntStateOf(3) }
    var selectedTriggers by remember { mutableStateOf(setOf<String>()) }
    var selectedEmotion  by remember { mutableStateOf("") }
    var selectedControls by remember { mutableStateOf(setOf<String>()) }
    var notes            by remember { mutableStateOf("") }

    Scaffold(
        topBar         = { AddictionTopBar(title = "Daily Check-In", onBack = onNavigateBack) },
        containerColor = AddictionColors.Bg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ── Clean / Relapsed Toggle ───────────────────────────────────────
            AddictionCard {
                Text(
                    "How did today go?",
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AddictionColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusToggle(
                        emoji    = "✅",
                        label    = "I stayed clean",
                        selected = isClean,
                        color    = AddictionColors.AccentGreen,
                        onClick  = { isClean = true },
                        modifier = Modifier.weight(1f)
                    )
                    StatusToggle(
                        emoji    = "⚠️",
                        label    = "I struggled",
                        selected = !isClean,
                        color    = AddictionColors.AccentRose,
                        onClick  = { isClean = false },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Urge Level ────────────────────────────────────────────────────
            AddictionCard {
                UrgeSlider(value = urgeLevel, onValueChange = { urgeLevel = it })
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Emotion ───────────────────────────────────────────────────────
            AddictionCard {
                Text(
                    "Emotional State",
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AddictionColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                ChipSelector(
                    options  = emotionOptions,
                    selected = if (selectedEmotion.isNotEmpty()) setOf(selectedEmotion) else emptySet(),
                    onToggle = { selectedEmotion = if (selectedEmotion == it) "" else it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Triggers ──────────────────────────────────────────────────────
            AddictionCard {
                Text(
                    "Triggers Experienced",
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AddictionColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                ChipSelector(
                    options  = triggerOptions,
                    selected = selectedTriggers,
                    onToggle = {
                        selectedTriggers =
                            if (it in selectedTriggers) selectedTriggers - it
                            else selectedTriggers + it
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Control Methods ───────────────────────────────────────────────
            AddictionCard {
                Text(
                    "What helped you?",
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AddictionColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                ChipSelector(
                    options  = controlMethodOptions,
                    selected = selectedControls,
                    onToggle = {
                        selectedControls =
                            if (it in selectedControls) selectedControls - it
                            else selectedControls + it
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Notes ─────────────────────────────────────────────────────────
            AddictionCard {
                DarkTextField(
                    value         = notes,
                    onValueChange = { notes = it },
                    label         = "Notes (optional)",
                    placeholder   = "How are you feeling? What was today like?",
                    minLines      = 3,
                    maxLines      = 6
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Save ──────────────────────────────────────────────────────────
            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AddictionColors.AccentPrimary)
                }
            } else {
                AddictionPrimaryButton(
                    text    = "Save Today's Log",
                    onClick = {
                        viewModel.saveDailyLog(
                            isClean        = isClean,
                            urgeLevel      = urgeLevel,
                            triggers       = selectedTriggers.joinToString(", "),
                            emotionalState = selectedEmotion,
                            controlMethods = selectedControls.joinToString(", "),
                            notes          = notes,
                            onSuccess      = onNavigateBack
                        )
                    }
                )
            }

            uiState.errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = AddictionColors.AccentRose, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatusToggle(
    emoji    : String,
    label    : String,
    selected : Boolean,
    color    : Color,
    onClick  : () -> Unit,
    modifier : Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) color.copy(0.18f) else AddictionColors.Surface2)
            .then(
                if (selected) Modifier.border(1.dp, color, RoundedCornerShape(14.dp))
                else Modifier
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text       = label,
                fontSize   = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color      = if (selected) color else AddictionColors.TextSecond
            )
        }
    }
}
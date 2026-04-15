// File: app/src/main/java/com/example/lyfto/addiction/screens/Relapsescreen.kt

package com.example.lyfto.addiction.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyfto.addiction.models.*
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.random.Random

@Composable
fun RelapseScreen(
    onNavigateBack : () -> Unit,
    viewModel      : AddictionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var step            by remember { mutableIntStateOf(0) }
    var relapseDateTime by remember { mutableStateOf(LocalDateTime.now()) }
    var dateText        by remember {
        mutableStateOf(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
    }
    var dateError       by remember { mutableStateOf("") }
    var selectedReasons by remember { mutableStateOf(setOf<String>()) }
    var customReason    by remember { mutableStateOf("") }
    var whatHappened    by remember { mutableStateOf("") }
    var selectedEmotion by remember { mutableStateOf("") }
    var urgeIntensity   by remember { mutableIntStateOf(7) }
    var preventionNotes by remember { mutableStateOf("") }

    val shownStrategies = remember { copingStrategies.shuffled().take(3) }
    val supportMessage  = remember { motivationalMessages[Random.nextInt(motivationalMessages.size)] }

    Scaffold(
        topBar = {
            AddictionTopBar(
                title  = when (step) {
                    0    -> "When did it happen?"
                    1    -> "Let's reflect together"
                    else -> "You're still in the fight"
                },
                onBack = if (step > 0) ({ step -= 1 }) else onNavigateBack
            )
        },
        containerColor = AddictionColors.Bg
    ) { padding ->
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it } + fadeOut())
            },
            label = "relapseStep"
        ) { currentStep ->
            when (currentStep) {

                // ── STEP 0: Timestamp ─────────────────────────────────────────
                0 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(AddictionColors.AccentRose.copy(0.1f))
                            .padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier            = Modifier.fillMaxWidth()
                        ) {
                            Text("💙", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text       = "It's okay. You're not alone.",
                                fontSize   = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color      = AddictionColors.TextPrimary,
                                textAlign  = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text       = "Recording what happened transforms a setback into a step forward.",
                                fontSize   = 13.sp,
                                color      = AddictionColors.TextSecond,
                                textAlign  = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    AddictionCard {
                        Text(
                            "Enter the date & time of the relapse",
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = AddictionColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Format: DD/MM/YYYY HH:MM  (your local time)",
                            fontSize = 12.sp,
                            color    = AddictionColors.TextSecond
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        DarkTextField(
                            value         = dateText,
                            onValueChange = { dateText = it; dateError = "" },
                            label         = "Date & Time",
                            placeholder   = "e.g. 28/05/2025 22:30"
                        )
                        if (dateError.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(dateError, color = AddictionColors.AccentRose, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    AddictionPrimaryButton(
                        text     = "Continue →",
                        gradient = AddictionColors.RoseGradient,
                        onClick  = {
                            try {
                                val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                                relapseDateTime = LocalDateTime.parse(dateText.trim(), fmt)
                                step = 1
                            } catch (_: Exception) {
                                dateError = "Invalid format. Use DD/MM/YYYY HH:MM"
                            }
                        }
                    )
                }

                // ── STEP 1: Reflection Form ───────────────────────────────────
                1 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    AddictionCard {
                        Text(
                            "What caused the relapse?",
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = AddictionColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ChipSelector(
                            options  = triggerOptions,
                            selected = selectedReasons,
                            onToggle = {
                                selectedReasons =
                                    if (it in selectedReasons) selectedReasons - it
                                    else selectedReasons + it
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        DarkTextField(
                            value         = customReason,
                            onValueChange = { customReason = it },
                            label         = "Or describe in your words",
                            placeholder   = "What specifically led to this moment?"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AddictionCard {
                        DarkTextField(
                            value         = whatHappened,
                            onValueChange = { whatHappened = it },
                            label         = "What happened before?",
                            placeholder   = "Describe the situation, environment, or events leading up to it...",
                            minLines      = 3
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AddictionCard {
                        Text(
                            "How were you feeling?",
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

                    AddictionCard {
                        UrgeSlider(value = urgeIntensity, onValueChange = { urgeIntensity = it })
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AddictionCard {
                        DarkTextField(
                            value         = preventionNotes,
                            onValueChange = { preventionNotes = it },
                            label         = "What could have helped prevent this?",
                            placeholder   = "Think back — what would have made a difference?",
                            minLines      = 3
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (uiState.isLoading) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AddictionColors.AccentPrimary)
                        }
                    } else {
                        AddictionPrimaryButton(
                            text    = "Submit & Get Support",
                            onClick = {
                                // ── FIX: convert the user's LOCAL datetime to a real UTC
                                // instant using the device timezone.
                                //
                                // OLD (buggy):
                                //   relapseDateTime.toInstant(ZoneOffset.UTC)
                                //   → treated "12:57 Doha local" as "12:57 UTC"
                                //   → stored timestamp was 3 hours AHEAD of actual now
                                //   → timer showed 0 because now (UTC) < stored timestamp
                                //
                                // FIXED:
                                //   relapseDateTime.atZone(ZoneId.systemDefault()).toInstant()
                                //   → correctly converts "12:57 Doha (UTC+3)" → "09:57 UTC"
                                //   → stored timestamp is in the past → timer counts up ✅
                                val relapseIso = relapseDateTime
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant()
                                    .toString()

                                val allReasons = (selectedReasons + customReason.trim())
                                    .filter { it.isNotBlank() }
                                    .joinToString(", ")

                                viewModel.saveRelapseEntry(
                                    relapseTime     = relapseIso,
                                    reason          = allReasons,
                                    whatHappened    = whatHappened,
                                    emotionalState  = selectedEmotion,
                                    urgeIntensity   = urgeIntensity,
                                    preventionNotes = preventionNotes,
                                    onSuccess       = { step = 2 }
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

                // ── STEP 2: Coping Support ────────────────────────────────────
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(AddictionColors.PrimaryGradient)
                            .padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier            = Modifier.fillMaxWidth()
                        ) {
                            Text("🌟", fontSize = 44.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text       = "Streak reset. Recovery starts NOW.",
                                fontSize   = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color      = Color.White,
                                textAlign  = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text       = supportMessage,
                                fontSize   = 13.sp,
                                color      = Color.White.copy(0.85f),
                                textAlign  = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text       = "🛠 Try these right now",
                        fontSize   = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color      = AddictionColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    shownStrategies.forEach { (emoji, title, desc) ->
                        CopingStrategyCard(emoji = emoji, title = title, description = desc)
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    AddictionCard {
                        Text(
                            text       = "📊 Your new streak has started",
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = AddictionColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text       = "The timer is running. Every second matters. Keep going.",
                            fontSize   = 13.sp,
                            color      = AddictionColors.TextSecond,
                            lineHeight = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    AddictionPrimaryButton(
                        text    = "Back to Recovery Hub",
                        onClick = onNavigateBack
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun CopingStrategyCard(emoji: String, title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AddictionColors.Surface1)
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AddictionColors.AccentPrimary.copy(0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text       = title,
                fontSize   = 14.sp,
                fontWeight = FontWeight.Bold,
                color      = AddictionColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text       = description,
                fontSize   = 12.sp,
                color      = AddictionColors.TextSecond,
                lineHeight = 18.sp
            )
        }
    }
}
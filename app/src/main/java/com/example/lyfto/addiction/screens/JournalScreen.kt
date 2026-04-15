// File: app/src/main/java/com/example/lyfto/addiction/screens/JournalScreen.kt

package com.example.lyfto.addiction.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.lyfto.addiction.models.JournalEntry
import com.example.lyfto.addiction.models.triggerOptions

@Composable
fun JournalScreen(
    onNavigateBack : () -> Unit,
    viewModel      : AddictionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var showForm         by remember { mutableStateOf(false) }
    var whatIDid         by remember { mutableStateOf("") }
    var urgesFelt        by remember { mutableStateOf("") }
    var selectedTriggers by remember { mutableStateOf(setOf<String>()) }
    var howResponded     by remember { mutableStateOf("") }

    Scaffold(
        topBar         = { AddictionTopBar(title = "Recovery Journal", onBack = onNavigateBack) },
        containerColor = AddictionColors.Bg,
        floatingActionButton = {
            if (!showForm) {
                FloatingActionButton(
                    onClick        = { showForm = true },
                    containerColor = AddictionColors.AccentPrimary,
                    contentColor   = Color.White
                ) {
                    Text("✏️", fontSize = 20.sp)
                }
            }
        }
    ) { padding ->
        if (showForm) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text       = "Today's Journal",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AddictionColors.TextPrimary
                )
                Text(
                    text     = "Take a few minutes to reflect on your day.",
                    fontSize = 13.sp,
                    color    = AddictionColors.TextSecond
                )

                Spacer(modifier = Modifier.height(20.dp))

                AddictionCard {
                    DarkTextField(
                        value         = whatIDid,
                        onValueChange = { whatIDid = it },
                        label         = "What did I do today?",
                        placeholder   = "Describe your activities, how you spent your time...",
                        minLines      = 3
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                AddictionCard {
                    DarkTextField(
                        value         = urgesFelt,
                        onValueChange = { urgesFelt = it },
                        label         = "Urges I experienced",
                        placeholder   = "Describe any urges you felt today, how strong they were...",
                        minLines      = 2
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                AddictionCard {
                    Text(
                        text       = "Triggers I noticed",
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

                Spacer(modifier = Modifier.height(14.dp))

                AddictionCard {
                    DarkTextField(
                        value         = howResponded,
                        onValueChange = { howResponded = it },
                        label         = "How I responded",
                        placeholder   = "What did you do when you felt the urge? What helped?",
                        minLines      = 3
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick  = { showForm = false },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = ButtonDefaults.outlinedButtonColors(
                            contentColor = AddictionColors.TextSecond
                        )
                    ) {
                        Text("Cancel")
                    }

                    if (uiState.isLoading) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AddictionColors.AccentPrimary)
                        }
                    } else {
                        AddictionPrimaryButton(
                            text     = "Save Entry",
                            modifier = Modifier.weight(1f),
                            onClick  = {
                                viewModel.saveJournalEntry(
                                    whatIDid     = whatIDid,
                                    urgesFelt    = urgesFelt,
                                    triggers     = selectedTriggers.joinToString(", "),
                                    howResponded = howResponded,
                                    onSuccess    = {
                                        showForm         = false
                                        whatIDid         = ""
                                        urgesFelt        = ""
                                        selectedTriggers = emptySet()
                                        howResponded     = ""
                                    }
                                )
                            }
                        )
                    }
                }

                uiState.errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = AddictionColors.AccentRose, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            LazyColumn(
                modifier            = Modifier.fillMaxSize().padding(padding),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.journalEntries.isEmpty()) {
                    item {
                        Box(
                            modifier         = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier            = Modifier.padding(40.dp)
                            ) {
                                Text("📓", fontSize = 56.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text       = "Your journal is empty",
                                    fontSize   = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = AddictionColors.TextPrimary,
                                    textAlign  = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text       = "Tap ✏️ to write your first entry. Journaling builds self-awareness.",
                                    fontSize   = 13.sp,
                                    color      = AddictionColors.TextSecond,
                                    textAlign  = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text       = "${uiState.journalEntries.size} Entries",
                            fontSize   = 13.sp,
                            color      = AddictionColors.TextSecond,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    items(uiState.journalEntries) { entry ->
                        JournalCard(entry = entry)
                    }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun JournalCard(entry: JournalEntry) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AddictionColors.Surface1)
            .padding(16.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text       = entry.entryDate,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Bold,
                color      = AddictionColors.AccentPrimary
            )
            if (entry.triggers.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(AddictionColors.AccentAmber.copy(0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text     = "🎯 ${entry.triggers.split(",").first().trim()}",
                        fontSize = 10.sp,
                        color    = AddictionColors.AccentAmber
                    )
                }
            }
        }

        if (entry.whatIDid.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text       = "📌 " + entry.whatIDid.take(100) + if (entry.whatIDid.length > 100) "…" else "",
                fontSize   = 13.sp,
                color      = AddictionColors.TextPrimary,
                lineHeight = 19.sp
            )
        }

        if (entry.urgesFelt.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text       = "🔥 " + entry.urgesFelt.take(80) + if (entry.urgesFelt.length > 80) "…" else "",
                fontSize   = 12.sp,
                color      = AddictionColors.TextSecond,
                lineHeight = 18.sp
            )
        }

        if (entry.howResponded.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text       = "💪 " + entry.howResponded.take(80) + if (entry.howResponded.length > 80) "…" else "",
                fontSize   = 12.sp,
                color      = AddictionColors.AccentGreen.copy(0.9f),
                lineHeight = 18.sp
            )
        }
    }
}
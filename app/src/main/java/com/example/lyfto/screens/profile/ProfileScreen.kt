// File: app/src/main/java/com/example/lyfto/screens/profile/ProfileScreen.kt

package com.example.lyfto.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// ── Design Tokens ──────────────────────────────────────────────────────────────
private val BgLight      = Color(0xFFF4F6FB)
private val CardWhite    = Color(0xFFFFFFFF)
private val AccentPurple = Color(0xFF3A9AFF)
private val AccentIndigo = Color(0xFF1A7FE8)
private val TextPrimary  = Color(0xFF1A1A2E)
private val TextSecond   = Color(0xFF6B7280)
private val DividerColor = Color(0xFFF3F4F6)
private val LogoutRed    = Color(0xFFEF4444)

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState         by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BgLight)) {

        // ── Top gradient header with avatar ────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.36f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AccentPurple, AccentIndigo)
                    )
                )
        ) {
            Column(
                modifier            = Modifier
                    .fillMaxSize()
                    .padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Location chip — mirrors image's "United Kingdom" location chip
                Row(
                    modifier          = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector        = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint               = Color.White,
                        modifier           = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Doha, Qatar", fontSize = 12.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Avatar circle
                Box(
                    modifier = Modifier
                        .shadow(12.dp, CircleShape, spotColor = Color.Black.copy(0.25f))
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(CardWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text       = uiState.userEmail.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                        fontSize   = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color      = AccentPurple
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text       = if (uiState.userFullName.isNotBlank()) uiState.userFullName else "Lyfto User",
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = Color.White
                )

                Text(
                    text     = uiState.userEmail,
                    fontSize = 13.sp,
                    color    = Color.White.copy(alpha = 0.75f)
                )
            }
        }

        // ── White scrollable content card ──────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .fillMaxHeight(0.68f)
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(CardWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {

                // ── App Info card ──────────────────────────────────────────────
                ProfileSectionCard(title = "About Lyfto") {
                    ProfileRow("Version",  "1.0.0")
                    ProfileRow("Diet API", "USDA FoodData (Free)")
                    ProfileRow("Backup",   "Open Food Facts")
                    ProfileRow("Database", "Supabase")
                    ProfileRow("Privacy",  "All data encrypted")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Active modules card ────────────────────────────────────────
                ProfileSectionCard(title = "Active Modules") {
                    ModuleRow(emoji = "🥗", name = "Diet Tracker",      description = "Auto nutrition from USDA API")
                    ModuleRow(emoji = "🚫", name = "Addiction Tracker", description = "Streaks, triggers, journal")
                    ModuleRow(emoji = "❤️", name = "Health Monitor",    description = "Sleep, water, weight, mood")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── Logout button ──────────────────────────────────────────────
                Button(
                    onClick   = { showLogoutDialog = true },
                    modifier  = Modifier.fillMaxWidth().height(52.dp),
                    shape     = RoundedCornerShape(14.dp),
                    colors    = ButtonDefaults.buttonColors(containerColor = LogoutRed),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // ── Logout confirm dialog ──────────────────────────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor   = CardWhite,
            shape            = RoundedCornerShape(24.dp),
            title = {
                Text("Logout", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Text("Are you sure you want to logout?", color = TextSecond, fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.logout(onLogout) },
                    colors  = ButtonDefaults.buttonColors(containerColor = LogoutRed),
                    shape   = RoundedCornerShape(10.dp)
                ) {
                    Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextSecond)
                }
            }
        )
    }
}

// ── Section card wrapper ───────────────────────────────────────────────────────
@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(0.06f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(20.dp)
    ) {
        Text(
            text       = title,
            fontSize   = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = Color(0xFF1A1A2E)
        )
        Spacer(modifier = Modifier.height(14.dp))
        content()
    }
}

// ── Info row (label / value) ───────────────────────────────────────────────────
@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = Color(0xFF6B7280))
        // Value pill badge — mirrors image's progress/badge chips
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50.dp))
                .background(Color(0xFF3A9AFF).copy(alpha = 0.08f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text       = value,
                fontSize   = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color      = Color(0xFF3A9AFF)
            )
        }
    }
    Divider(color = Color(0xFFF3F4F6), thickness = 0.5.dp)
}

// ── Module row ─────────────────────────────────────────────────────────────────
@Composable
private fun ModuleRow(emoji: String, name: String, description: String) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Emoji icon with colored background pill — mirrors image's icon boxes
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF3A9AFF).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text       = name,
                fontSize   = 14.sp,
                fontWeight = FontWeight.Bold,
                color      = Color(0xFF1A1A2E)
            )
            Text(
                text     = description,
                fontSize = 12.sp,
                color    = Color(0xFF6B7280)
            )
        }
    }
}
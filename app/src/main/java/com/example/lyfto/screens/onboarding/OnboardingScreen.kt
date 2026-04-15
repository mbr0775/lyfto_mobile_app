// File: app/src/main/java/com/example/lyfto/screens/onboarding/OnboardingScreen.kt

package com.example.lyfto.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Design Tokens ──────────────────────────────────────────────────────────────
private val BgLight      = Color(0xFFF4F6FB)
private val CardWhite    = Color(0xFFFFFFFF)
private val AccentPurple = Color(0xFF3A9AFF)
private val AccentIndigo = Color(0xFF1A7FE8)
private val TextPrimary  = Color(0xFF1A1A2E)
private val TextSecond   = Color(0xFF6B7280)

data class OnboardingPage(
    val title: String,
    val description: String,
    val emoji: String,
    val accentColor: Color    // each page gets its own header color like in the image
)

@Composable
fun OnboardingScreen(onNavigateToLogin: () -> Unit) {

    val pages = listOf(
        OnboardingPage(
            title       = "Track Your Workouts",
            description = "Log every rep, set, and session. Stay consistent and watch your progress grow day by day.",
            emoji       = "🏋️",
            accentColor = AccentPurple
        ),
        OnboardingPage(
            title       = "Monitor Your Health",
            description = "Keep an eye on your heart rate, calories burned, and daily steps all in one place.",
            emoji       = "❤️",
            accentColor = Color(0xFFE05A9C)    // pink — matches the image's colorful variety
        ),
        OnboardingPage(
            title       = "Achieve Your Goals",
            description = "Set personal fitness goals and get guided plans tailored just for you.",
            emoji       = "🎯",
            accentColor = Color(0xFFF59E0B)    // amber
        )
    )

    var currentPage by remember { mutableStateOf(0) }
    var visible     by remember { mutableStateOf(true) }

    val page = pages[currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
    ) {
        // ── Top colored header band (changes per page) ─────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.50f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(page.accentColor, page.accentColor.copy(alpha = 0.75f))
                    )
                )
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Skip row ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onNavigateToLogin) {
                    Text(
                        text       = "Skip",
                        color      = Color.White.copy(alpha = 0.85f),
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Big emoji card — white card floating on header ─────────────────
            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(400)) + slideInHorizontally(tween(400))
            ) {
                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = 20.dp,
                            shape     = RoundedCornerShape(36.dp),
                            spotColor = page.accentColor.copy(alpha = 0.4f)
                        )
                        .size(160.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(CardWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = page.emoji, fontSize = 72.sp)
                }
            }

            // ── White content card below ───────────────────────────────────────
            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .shadow(
                        elevation    = 0.dp,
                        shape        = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                    .background(CardWhite)
                    .padding(horizontal = 32.dp, vertical = 40.dp)
            ) {
                Column(
                    modifier            = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Title + description
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = page.title,
                            fontSize   = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = TextPrimary,
                            textAlign  = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text       = page.description,
                            fontSize   = 15.sp,
                            color      = TextSecond,
                            textAlign  = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        // ── Dot indicators (styled like image) ─────────────────
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            pages.forEachIndexed { index, _ ->
                                Box(
                                    modifier = Modifier
                                        .height(8.dp)
                                        .width(if (index == currentPage) 28.dp else 8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (index == currentPage) page.accentColor
                                            else page.accentColor.copy(alpha = 0.25f)
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // ── Next / Get Started button ──────────────────────────
                        Button(
                            onClick = {
                                if (currentPage < pages.size - 1) {
                                    visible = false
                                    currentPage++
                                    visible = true
                                } else {
                                    onNavigateToLogin()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape  = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = page.accentColor
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 8.dp
                            )
                        ) {
                            Text(
                                text       = if (currentPage < pages.size - 1) "Next" else "Get Started",
                                fontSize   = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color      = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
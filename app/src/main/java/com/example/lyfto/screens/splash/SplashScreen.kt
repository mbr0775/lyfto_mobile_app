// File: app/src/main/java/com/example/lyfto/screens/splash/SplashScreen.kt

package com.example.lyfto.screens.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyfto.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.delay

// ── Design Tokens (matches image style) ───────────────────────────────────────
private val BgLight      = Color(0xFFF4F6FB)
private val CardWhite    = Color(0xFFFFFFFF)
private val AccentPurple = Color(0xFF3A9AFF)
private val AccentIndigo = Color(0xFF1A7FE8)
private val NavyDark     = Color(0xFF1A1A2E)
private val TextPrimary  = Color(0xFF1A1A2E)
private val TextSecond   = Color(0xFF6B7280)

@Composable
fun SplashScreen(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }

    val alphaAnim by animateFloatAsState(
        targetValue  = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label        = "alpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2200)
        try {
            val session = SupabaseClient.client.auth.currentSessionOrNull()
            if (session != null) onNavigateToHome() else onNavigateToOnboarding()
        } catch (e: Exception) {
            onNavigateToOnboarding()
        }
    }

    // Light background with navy header band — mirrors the image's two-tone style
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
    ) {
        // Top colored header band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AccentPurple, AccentIndigo)
                    )
                )
        )

        // Centered content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alphaAnim),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Logo card — white card floating over the color band
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 24.dp,
                        shape     = RoundedCornerShape(32.dp),
                        spotColor = AccentPurple.copy(alpha = 0.35f)
                    )
                    .size(120.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(CardWhite),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "L",
                    fontSize   = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AccentPurple
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App name — bold white while still over gradient band
            Text(
                text          = "LYFTO",
                fontSize      = 44.sp,
                fontWeight    = FontWeight.ExtraBold,
                color         = Color.White,
                letterSpacing = 10.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle pill badge — same style as the image's "Beginner" badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.White.copy(alpha = 0.2f))
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text(
                    text      = "Your Fitness Journey Starts Here",
                    fontSize  = 13.sp,
                    color     = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(60.dp))

            // Three feature dots — mirrors the dot/indicator style in the image
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                listOf("Diet", "Health", "Addiction").forEachIndexed { index, label ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = AccentPurple.copy(0.15f))
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardWhite)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        val emoji = listOf("🥗", "❤️", "🚫")[index]
                        Text(text = emoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text       = label,
                            fontSize   = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
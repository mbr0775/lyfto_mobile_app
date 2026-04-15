// File: app/src/main/java/com/example/lyfto/screens/auth/ForgotPasswordScreen.kt

package com.example.lyfto.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val BgLight      = Color(0xFFF4F6FB)
private val CardWhite    = Color(0xFFFFFFFF)
private val AccentPurple = Color(0xFF3A9AFF)
private val AccentIndigo = Color(0xFF1A7FE8)
private val TextPrimary  = Color(0xFF1A1A2E)
private val TextSecond   = Color(0xFF6B7280)
private val ErrorRed     = Color(0xFFEF4444)
private val SuccessGreen = Color(0xFF10B981)

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val isEmailSent = uiState.isPasswordResetSent

    Box(modifier = Modifier.fillMaxSize().background(BgLight)) {

        // ── Top colored header ─────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(if (isEmailSent) 0.45f else 0.38f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isEmailSent) SuccessGreen else AccentPurple,
                            if (isEmailSent) Color(0xFF059669) else AccentIndigo
                        )
                    )
                )
        ) {
            // Back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                IconButton(
                    onClick = {
                        viewModel.resetState()
                        onNavigateBack()
                    }
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint               = Color.White
                    )
                }
            }

            // Header text
            Column(
                modifier            = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text       = if (isEmailSent) "✅" else "🔐",
                    fontSize   = 56.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text       = if (isEmailSent) "Check Your Email!" else "Forgot Password?",
                    fontSize   = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = Color.White
                )
            }
        }

        // ── White bottom card ──────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .fillMaxHeight(if (isEmailSent) 0.62f else 0.68f)
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(CardWhite)
                .padding(horizontal = 28.dp, vertical = 36.dp)
        ) {
            Column(
                modifier            = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (!isEmailSent) {
                    // ── Input state ────────────────────────────────────────────
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "No worries! Enter your email and we'll send you a reset link.",
                            fontSize   = 14.sp,
                            color      = TextSecond,
                            textAlign  = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        LyftoTextField(
                            value           = email,
                            onValueChange   = { email = it },
                            label           = "Email Address",
                            leadingIcon     = {
                                Icon(Icons.Default.Email, null,
                                    tint = AccentPurple, modifier = Modifier.size(20.dp))
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        uiState.errorMessage?.let {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text      = it,
                                color     = ErrorRed,
                                fontSize  = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier  = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LyftoButton(
                            text      = "Send Reset Link",
                            isLoading = uiState.isLoading,
                            enabled   = !uiState.isLoading && email.isNotBlank(),
                            onClick   = {
                                viewModel.clearError()
                                viewModel.sendPasswordReset(email)
                            }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(horizontalArrangement = Arrangement.Center) {
                            Text("Remember your password? ", color = TextSecond, fontSize = 14.sp)
                            Text(
                                text       = "Login",
                                color      = AccentPurple,
                                fontSize   = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier   = Modifier.clickable {
                                    viewModel.resetState()
                                    onNavigateBack()
                                }
                            )
                        }
                    }

                } else {
                    // ── Success state ──────────────────────────────────────────
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "We've sent a password reset link to:",
                            fontSize   = 14.sp,
                            color      = TextSecond,
                            textAlign  = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Email pill badge — mirrors image's "Beginner" badge style
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(AccentPurple.copy(alpha = 0.1f))
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text       = email,
                                color      = AccentPurple,
                                fontSize   = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text      = "Check your inbox and follow the link to reset your password.",
                            fontSize  = 13.sp,
                            color     = TextSecond,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }

                    LyftoButton(
                        text    = "Back to Login",
                        color   = SuccessGreen,
                        onClick = {
                            viewModel.resetState()
                            onNavigateBack()
                        }
                    )
                }
            }
        }
    }
}
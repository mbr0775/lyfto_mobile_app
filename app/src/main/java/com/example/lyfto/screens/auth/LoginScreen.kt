// File: app/src/main/java/com/example/lyfto/screens/auth/LoginScreen.kt

package com.example.lyfto.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
private val InputBorder  = Color(0xFFE5E7EB)
private val ErrorRed     = Color(0xFFEF4444)

@Composable
fun LoginScreen(
    onNavigateToSignup: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetState()
            onLoginSuccess()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgLight)) {

        // ── Top gradient header band ───────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AccentPurple, AccentIndigo)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Logo badge
                Box(
                    modifier = Modifier
                        .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(0.2f))
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text       = "L",
                        fontSize   = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color      = AccentPurple
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text       = "Welcome Back 👋",
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text      = "Login to continue your fitness journey",
                    fontSize  = 13.sp,
                    color     = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // ── White bottom sheet card ────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .fillMaxHeight(0.65f)
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(CardWhite)
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Column(
                modifier            = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ── Email field ────────────────────────────────────────────────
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

                Spacer(modifier = Modifier.height(14.dp))

                // ── Password field ─────────────────────────────────────────────
                LyftoTextField(
                    value         = password,
                    onValueChange = { password = it },
                    label         = "Password",
                    leadingIcon   = {
                        Icon(Icons.Default.Lock, null,
                            tint = AccentPurple, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon  = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                null, tint = TextSecond, modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Forgot password ────────────────────────────────────────────
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text       = "Forgot Password?",
                        color      = AccentPurple,
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.clickable { onNavigateToForgotPassword() }
                    )
                }

                // ── Error message ──────────────────────────────────────────────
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

                Spacer(modifier = Modifier.height(24.dp))

                // ── Login button ───────────────────────────────────────────────
                LyftoButton(
                    text      = "Login",
                    isLoading = uiState.isLoading,
                    enabled   = !uiState.isLoading && email.isNotBlank() && password.isNotBlank(),
                    color     = AccentPurple,
                    onClick   = {
                        viewModel.clearError()
                        viewModel.signIn(email, password)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ── Sign up redirect ───────────────────────────────────────────
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Don't have an account? ", color = TextSecond, fontSize = 14.sp)
                    Text(
                        text       = "Sign Up",
                        color      = AccentPurple,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier   = Modifier.clickable { onNavigateToSignup() }
                    )
                }
            }
        }
    }
}

// ── Shared design components (used across all auth screens) ───────────────────

@Composable
fun LyftoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false
) {
    OutlinedTextField(
        value                = value,
        onValueChange        = onValueChange,
        label                = { Text(label, fontSize = 13.sp, color = Color(0xFF6B7280)) },
        leadingIcon          = leadingIcon,
        trailingIcon         = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions      = keyboardOptions,
        isError              = isError,
        modifier             = Modifier.fillMaxWidth(),
        shape                = RoundedCornerShape(14.dp),
        colors               = OutlinedTextFieldDefaults.colors(
            focusedBorderColor    = Color(0xFF3A9AFF),
            unfocusedBorderColor  = Color(0xFFE5E7EB),
            focusedTextColor      = Color(0xFF1A1A2E),
            unfocusedTextColor    = Color(0xFF1A1A2E),
            cursorColor           = Color(0xFF3A9AFF),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color(0xFFF9FAFB),
            errorBorderColor      = Color(0xFFEF4444)
        ),
        singleLine = true
    )
}

@Composable
fun LyftoButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    enabled: Boolean   = true,
    color: Color       = Color(0xFF3A9AFF)
) {
    Button(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth().height(54.dp),
        shape     = RoundedCornerShape(14.dp),
        enabled   = enabled,
        colors    = ButtonDefaults.buttonColors(
            containerColor         = color,
            disabledContainerColor = color.copy(alpha = 0.5f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color       = Color.White,
                modifier    = Modifier.size(22.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text       = text,
                fontSize   = 16.sp,
                fontWeight = FontWeight.Bold,
                color      = Color.White
            )
        }
    }
}
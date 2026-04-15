// File: app/src/main/java/com/example/lyfto/screens/auth/SignupScreen.kt

package com.example.lyfto.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

// ── Design Tokens (same as Login) ──────────────────────────────────────────────
private val BgLight      = Color(0xFFF4F6FB)
private val CardWhite    = Color(0xFFFFFFFF)
private val AccentPurple = Color(0xFF3A9AFF)
private val AccentIndigo = Color(0xFF1A7FE8)
private val TextPrimary  = Color(0xFF1A1A2E)
private val TextSecond   = Color(0xFF6B7280)
private val ErrorRed     = Color(0xFFEF4444)

@Composable
fun SignupScreen(
    onNavigateToLogin: () -> Unit,
    onSignupSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    var fullName              by remember { mutableStateOf("") }
    var email                 by remember { mutableStateOf("") }
    var password              by remember { mutableStateOf("") }
    var confirmPassword       by remember { mutableStateOf("") }
    var passwordVisible       by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var passwordMismatchError by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetState()
            onSignupSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .imePadding()
    ) {
        // Top gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.30f)
                .background(Brush.verticalGradient(listOf(AccentIndigo, AccentPurple))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Create Account 💪", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Start your fitness journey today", fontSize = 13.sp, color = Color.White.copy(0.8f))
            }
        }

        // Scrollable white card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(CardWhite)
                .padding(horizontal = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LyftoTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Full Name",
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = AccentPurple, modifier = Modifier.size(20.dp)) }
                )

                Spacer(Modifier.height(14.dp))

                LyftoTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    leadingIcon = { Icon(Icons.Default.Email, null, tint = AccentPurple, modifier = Modifier.size(20.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(Modifier.height(14.dp))

                LyftoTextField(
                    value = password,
                    onValueChange = { password = it; passwordMismatchError = false },
                    label = "Password",
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = AccentPurple, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = TextSecond, modifier = Modifier.size(20.dp))
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(Modifier.height(14.dp))

                LyftoTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; passwordMismatchError = false },
                    label = "Confirm Password",
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = AccentPurple, modifier = Modifier.size(20.dp)) },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = TextSecond, modifier = Modifier.size(20.dp))
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = passwordMismatchError
                )

                if (passwordMismatchError) {
                    Spacer(Modifier.height(4.dp))
                    Text("Passwords do not match", color = ErrorRed, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                }

                uiState.errorMessage?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = ErrorRed, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }

                Spacer(Modifier.height(24.dp))

                LyftoButton(
                    text = "Create Account",
                    isLoading = uiState.isLoading,
                    enabled = !uiState.isLoading && fullName.isNotBlank() && email.isNotBlank() &&
                            password.isNotBlank() && confirmPassword.isNotBlank(),
                    onClick = {
                        if (password != confirmPassword) {
                            passwordMismatchError = true
                            return@LyftoButton
                        }
                        viewModel.clearError()
                        viewModel.signUp(fullName, email, password)
                    }
                )

                Spacer(Modifier.height(20.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Already have an account? ", color = TextSecond, fontSize = 14.sp)
                    Text(
                        "Login",
                        color = AccentPurple,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToLogin() }
                    )
                }
            }
        }
    }
}
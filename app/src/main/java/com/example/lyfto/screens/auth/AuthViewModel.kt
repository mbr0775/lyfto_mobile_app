// File: app/src/main/java/com/example/lyfto/screens/auth/AuthViewModel.kt

package com.example.lyfto.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyfto.models.UserProfile
import com.example.lyfto.supabase.SupabaseAuth
import com.example.lyfto.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val isPasswordResetSent: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    // ── Sign Up ────────────────────────────────────────────────────────────────
    fun signUp(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                // Step 1: Create the auth account
                val result = SupabaseAuth.signUp(email, password)

                if (result.isFailure) {
                    _uiState.value = AuthUiState(
                        errorMessage = result.exceptionOrNull()?.message ?: "Sign up failed"
                    )
                    return@launch
                }

                // Step 2: Save full name + email to the profiles table
                val userId = SupabaseAuth.getCurrentUserId()
                if (userId != null) {
                    try {
                        SupabaseClient.client.postgrest["profiles"].insert(
                            UserProfile(
                                id = userId,
                                fullName = fullName,
                                email = email
                            )
                        )
                    } catch (e: Exception) {
                        // Profile insert failed but auth succeeded.
                        // Don't block the user — they can still log in.
                        // Optionally log this error to your analytics.
                    }
                }

                _uiState.value = AuthUiState(isSuccess = true)

            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = e.message ?: "Sign up failed")
            }
        }
    }

    // ── Sign In ────────────────────────────────────────────────────────────────
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val result = SupabaseAuth.signIn(email, password)
                if (result.isSuccess) {
                    _uiState.value = AuthUiState(isSuccess = true)
                } else {
                    _uiState.value = AuthUiState(
                        errorMessage = result.exceptionOrNull()?.message ?: "Sign in failed"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = e.message ?: "Sign in failed")
            }
        }
    }

    // ── Send Password Reset ────────────────────────────────────────────────────
    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                SupabaseClient.client.auth.resetPasswordForEmail(email)
                _uiState.value = AuthUiState(isPasswordResetSent = true)
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    errorMessage = e.message ?: "Failed to send reset email"
                )
            }
        }
    }

    // ── Sign Out ───────────────────────────────────────────────────────────────
    fun signOut() {
        viewModelScope.launch {
            try {
                SupabaseAuth.signOut()
                _uiState.value = AuthUiState()
            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = e.message ?: "Sign out failed")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}
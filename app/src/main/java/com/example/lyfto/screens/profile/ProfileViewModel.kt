// File: app/src/main/java/com/example/lyfto/screens/profile/ProfileViewModel.kt

package com.example.lyfto.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lyfto.models.UserProfile
import com.example.lyfto.supabase.SupabaseAuth
import com.example.lyfto.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val userEmail: String = "",
    val userFullName: String = "",    // ← NEW: now fetched from profiles table
    val avatarUrl: String? = null,    // ← NEW: ready for future avatar support
    val errorMessage: String? = null
)

class ProfileViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    init {
        loadProfile()
    }

    // ── Load Profile from Supabase profiles table ──────────────────────────────
    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val userId = SupabaseAuth.getCurrentUserId()

            if (userId == null) {
                // Not logged in — fall back to auth session email only
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    userEmail = SupabaseAuth.getCurrentUserEmail() ?: ""
                )
                return@launch
            }

            try {
                // Fetch the full profile row from the profiles table
                val profile = SupabaseClient.client
                    .postgrest["profiles"]
                    .select {
                        filter {
                            eq("id", userId)
                        }
                    }
                    .decodeSingle<UserProfile>()

                _uiState.value = ProfileUiState(
                    isLoading = false,
                    userEmail = profile.email,
                    userFullName = profile.fullName,
                    avatarUrl = profile.avatarUrl
                )

            } catch (e: Exception) {
                // Profile row may not exist yet (e.g. insert failed at signup)
                // Fall back gracefully to the auth session email
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    userEmail = SupabaseAuth.getCurrentUserEmail() ?: "",
                    userFullName = "",
                    errorMessage = "Could not load full profile"
                )
            }
        }
    }

    // ── Logout ─────────────────────────────────────────────────────────────────
    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            SupabaseAuth.signOut()
            onLogout()
        }
    }
}
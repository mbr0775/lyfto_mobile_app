// File: app/src/main/java/com/example/lyfto/supabase/SupabaseAuth.kt

package com.example.lyfto.supabase

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

object SupabaseAuth {

    // ── Get Current Logged-In User ID ──────────────────────────────────────────
    fun getCurrentUserId(): String? {
        return try {
            SupabaseClient.client.auth.currentSessionOrNull()?.user?.id
        } catch (e: Exception) {
            null
        }
    }

    // ── Get Current Logged-In User Email ──────────────────────────────────────
    fun getCurrentUserEmail(): String? {
        return try {
            SupabaseClient.client.auth.currentSessionOrNull()?.user?.email
        } catch (e: Exception) {
            null
        }
    }

    // ── Sign Up ────────────────────────────────────────────────────────────────
    suspend fun signUp(email: String, password: String): Result<Unit> {
        return try {
            SupabaseClient.client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Sign In ────────────────────────────────────────────────────────────────
    suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            SupabaseClient.client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Sign Out ───────────────────────────────────────────────────────────────
    suspend fun signOut(): Result<Unit> {
        return try {
            SupabaseClient.client.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Is Logged In ───────────────────────────────────────────────────────────
    fun isLoggedIn(): Boolean {
        return getCurrentUserId() != null
    }
}
// File: app/src/main/java/com/example/lyfto/addiction/supabase/SupabaseAddiction.kt

package com.example.lyfto.addiction.supabase

import com.example.lyfto.addiction.models.AddictionLog
import com.example.lyfto.addiction.models.JournalEntry
import com.example.lyfto.addiction.models.RecoveryProfile
import com.example.lyfto.addiction.models.RelapseEntry
import com.example.lyfto.supabase.SupabaseAuth
import com.example.lyfto.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object SupabaseAddiction {

    // ═══════════════════════════════════════════════════════════════════════════
    // ADDICTION LOGS
    // ═══════════════════════════════════════════════════════════════════════════

    suspend fun insertAddictionLog(log: AddictionLog): Result<Unit> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            SupabaseClient.client.postgrest["addiction_logs"].insert(
                log.copy(userId = userId)
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAddictionLogs(): Result<List<AddictionLog>> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            val result = SupabaseClient.client.postgrest["addiction_logs"]
                .select {
                    filter { eq("user_id", userId) }
                    order("log_date", Order.DESCENDING)
                }
                .decodeList<AddictionLog>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLogForDate(date: String): Result<AddictionLog?> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            val result = SupabaseClient.client.postgrest["addiction_logs"]
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("log_date", date)
                    }
                }
                .decodeList<AddictionLog>()
            Result.success(result.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // RELAPSE ENTRIES
    // ═══════════════════════════════════════════════════════════════════════════

    suspend fun insertRelapseEntry(entry: RelapseEntry): Result<Unit> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            SupabaseClient.client.postgrest["relapse_entries"].insert(
                entry.copy(userId = userId)
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRelapseEntries(): Result<List<RelapseEntry>> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            val result = SupabaseClient.client.postgrest["relapse_entries"]
                .select {
                    filter { eq("user_id", userId) }
                    order("relapse_time", Order.DESCENDING)
                }
                .decodeList<RelapseEntry>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRelapseEntryById(id: String): Result<RelapseEntry?> {
        return try {
            val result = SupabaseClient.client.postgrest["relapse_entries"]
                .select {
                    filter { eq("id", id) }
                }
                .decodeList<RelapseEntry>()
            Result.success(result.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // RECOVERY PROFILE
    // ═══════════════════════════════════════════════════════════════════════════

    suspend fun getRecoveryProfile(): Result<RecoveryProfile?> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            val result = SupabaseClient.client.postgrest["recovery_profiles"]
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<RecoveryProfile>()
            Result.success(result.firstOrNull())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertRecoveryProfile(profile: RecoveryProfile): Result<Unit> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            SupabaseClient.client.postgrest["recovery_profiles"].upsert(
                profile.copy(userId = userId)
            ) {
                onConflict = "user_id"
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // JOURNAL ENTRIES
    // ═══════════════════════════════════════════════════════════════════════════

    suspend fun insertJournalEntry(entry: JournalEntry): Result<Unit> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            SupabaseClient.client.postgrest["addiction_journal"].insert(
                entry.copy(userId = userId)
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJournalEntries(): Result<List<JournalEntry>> {
        return try {
            val userId = SupabaseAuth.getCurrentUserId() ?: return Result.failure(Exception("Not logged in"))
            val result = SupabaseClient.client.postgrest["addiction_journal"]
                .select {
                    filter { eq("user_id", userId) }
                    order("entry_date", Order.DESCENDING)
                }
                .decodeList<JournalEntry>()
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
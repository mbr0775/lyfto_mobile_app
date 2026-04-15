// File: app/src/main/java/com/example/lyfto/supabase/SupabaseClient.kt

package com.example.lyfto.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://nqnpsbhitogtjwwxthlq.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5xbnBzYmhpdG9ndGp3d3h0aGxxIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQ2ODYwMjcsImV4cCI6MjA5MDI2MjAyN30.adB9OLHHFvli_oo32gC53wtbNW0sHjc7hS8FYGixY9E"
    ) {
        install(Postgrest)
        install(Auth)
    }
}
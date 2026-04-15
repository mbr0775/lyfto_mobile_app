// File: app/src/main/java/com/example/lyfto/network/NutritionCache.kt

package com.example.lyfto.diet.network

import com.example.lyfto.diet.models.NutritionInfo

object NutritionCache {

    // Simple in-memory cache — saves API calls when user searches same food again
    private val cache = mutableMapOf<String, NutritionInfo>()

    // ── Get from Cache ─────────────────────────────────────────────────────────
    fun get(foodName: String): NutritionInfo? {
        return cache[foodName.lowercase().trim()]
    }

    // ── Save to Cache ──────────────────────────────────────────────────────────
    fun put(foodName: String, nutrition: NutritionInfo) {
        cache[foodName.lowercase().trim()] = nutrition
    }

    // ── Check if Cached ────────────────────────────────────────────────────────
    fun has(foodName: String): Boolean {
        return cache.containsKey(foodName.lowercase().trim())
    }

    // ── Clear Cache ────────────────────────────────────────────────────────────
    fun clear() {
        cache.clear()
    }

    // ── Cache Size ─────────────────────────────────────────────────────────────
    fun size(): Int = cache.size
}
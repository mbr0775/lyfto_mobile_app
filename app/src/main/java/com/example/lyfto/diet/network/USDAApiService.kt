// File: app/src/main/java/com/example/lyfto/network/USDAApiService.kt

package com.example.lyfto.diet.network

import com.example.lyfto.diet.models.USDASearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface USDAApiService {

    // ── Search Food ────────────────────────────────────────────────────────────
    // FREE & UNLIMITED — get API key at https://fdc.nal.usda.gov/api-guide.html
    @GET("foods/search")
    suspend fun searchFood(
        @Query("query") query: String,
        @Query("api_key") apiKey: String = USDAConfig.API_KEY,
        @Query("pageSize") pageSize: Int = 5,
        @Query("dataType") dataType: String = "Foundation,SR Legacy"
    ): USDASearchResponse
}

object USDAConfig {
    const val BASE_URL = "https://api.nal.usda.gov/fdc/v1/"
    // Get your FREE key at: https://fdc.nal.usda.gov/api-guide.html
    // Registration takes 1 minute — completely free, unlimited calls
    const val API_KEY = "DEMO_KEY"  // Replace with your free API key
}
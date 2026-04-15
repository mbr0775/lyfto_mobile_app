// File: app/src/main/java/com/example/lyfto/network/OpenFoodFactsService.kt

package com.example.lyfto.diet.network

import com.example.lyfto.diet.models.OpenFoodFactsResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsService {

    // ── Search Food by Name ────────────────────────────────────────────────────
    // 100% FREE — No API key needed, unlimited calls
    @GET("cgi/search.pl")
    suspend fun searchFood(
        @Query("search_terms") query: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 5,
        @Query("fields") fields: String = "product_name,nutriments"
    ): OpenFoodFactsResponse

    // ── Get Food by Barcode ────────────────────────────────────────────────────
    @GET("api/v2/product/{barcode}")
    suspend fun getFoodByBarcode(
        @Path("barcode") barcode: String
    ): OpenFoodFactsResponse
}

object OpenFoodFactsConfig {
    const val BASE_URL = "https://world.openfoodfacts.org/"
    // No API key needed — completely free and open source
}
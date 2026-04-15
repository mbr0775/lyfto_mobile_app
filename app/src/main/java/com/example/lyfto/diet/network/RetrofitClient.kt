// File: app/src/main/java/com/example/lyfto/network/RetrofitClient.kt

package com.example.lyfto.diet.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // ── OkHttp Client (shared) ─────────────────────────────────────────────────
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
        )
        .build()

    // ── USDA Retrofit Instance (Primary — FREE, Unlimited) ────────────────────
    private val usdaRetrofit = Retrofit.Builder()
        .baseUrl(USDAConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usdaApi: USDAApiService = usdaRetrofit.create(USDAApiService::class.java)

    // ── Open Food Facts Retrofit Instance (Backup — FREE, No Key) ─────────────
    private val openFoodFactsRetrofit = Retrofit.Builder()
        .baseUrl(OpenFoodFactsConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val openFoodFactsApi: OpenFoodFactsService =
        openFoodFactsRetrofit.create(OpenFoodFactsService::class.java)
}
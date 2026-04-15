// File: app/src/main/java/com/example/lyfto/models/FoodLogModel.kt

package com.example.lyfto.diet.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FoodLog(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("food_name") val foodName: String = "",
    val quantity: String = "",
    val unit: String = "g",
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val potassium: Double = 0.0,
    val magnesium: Double = 0.0,
    val calcium: Double = 0.0,
    val iron: Double = 0.0,
    @SerialName("vitamin_c") val vitaminC: Double = 0.0,
    @SerialName("vitamin_b6") val vitaminB6: Double = 0.0,
    @SerialName("logged_date") val loggedDate: String = "",
    @SerialName("created_at") val createdAt: String = ""
)
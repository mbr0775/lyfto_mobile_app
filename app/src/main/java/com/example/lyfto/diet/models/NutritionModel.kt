// File: app/src/main/java/com/example/lyfto/models/NutritionModel.kt

package com.example.lyfto.diet.models

import com.google.gson.annotations.SerializedName

// ── NutritionInfo (domain model, passed around in-app) ────────────────────────
data class NutritionInfo(
    val foodName: String,
    val quantity: Double,
    val unit: String,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val potassium: Double = 0.0,
    val magnesium: Double = 0.0,
    val calcium: Double = 0.0,
    val iron: Double = 0.0,
    val vitaminC: Double = 0.0,
    val vitaminB6: Double = 0.0
)

// ── USDA API Response Models ───────────────────────────────────────────────────
data class USDASearchResponse(
    val foods: List<USDAFood> = emptyList()
)

data class USDAFood(
    val description: String,
    val foodNutrients: List<USDANutrient> = emptyList()
)

data class USDANutrient(
    val nutrientId: Int,
    val value: Double = 0.0
)

// USDA nutrient IDs for common nutrients
object NutrientIds {
    const val CALORIES = 1008
    const val PROTEIN = 1003
    const val CARBS = 1005
    const val FAT = 1004
    const val FIBER = 1079
    const val SUGAR = 2000
    const val POTASSIUM = 1092
    const val MAGNESIUM = 1090
    const val CALCIUM = 1087
    const val IRON = 1089
    const val VITAMIN_C = 1162
    const val VITAMIN_B6 = 1175
}

// ── Open Food Facts API Response Models ───────────────────────────────────────
data class OpenFoodFactsResponse(
    val product: OFFProduct? = null,
    val products: List<OFFProduct> = emptyList()
)

data class OFFProduct(
    @SerializedName("product_name") val productName: String = "",
    val nutriments: OFFNutriments = OFFNutriments()
)

data class OFFNutriments(
    @SerializedName("energy-kcal_100g") val calories: Double = 0.0,
    @SerializedName("proteins_100g") val protein: Double = 0.0,
    @SerializedName("carbohydrates_100g") val carbs: Double = 0.0,
    @SerializedName("fat_100g") val fat: Double = 0.0,
    @SerializedName("fiber_100g") val fiber: Double = 0.0,
    @SerializedName("sugars_100g") val sugar: Double = 0.0,
    @SerializedName("potassium_100g") val potassium: Double = 0.0,
    @SerializedName("magnesium_100g") val magnesium: Double = 0.0,
    @SerializedName("calcium_100g") val calcium: Double = 0.0,
    @SerializedName("iron_100g") val iron: Double = 0.0,
    @SerializedName("vitamin-c_100g") val vitaminC: Double = 0.0
)
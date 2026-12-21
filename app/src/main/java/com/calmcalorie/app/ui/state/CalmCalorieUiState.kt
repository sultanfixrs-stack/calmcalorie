package com.calmcalorie.app.ui.state

import com.calmcalorie.app.model.CookingMethod
import com.calmcalorie.app.model.FoodLogEntry
import com.calmcalorie.app.model.Goal
import com.calmcalorie.app.model.NutritionCatalog
import com.calmcalorie.app.model.NutritionCalculator
import com.calmcalorie.app.model.PortionUnit
import com.calmcalorie.app.model.Sex

data class PortionReviewItem(
    val uid: String,
    val foodId: String,
    val name: String,
    val grams: Int = 150,
    val unit: PortionUnit = PortionUnit.GRAM,
    val cooking: CookingMethod = CookingMethod.COOKED_PLAIN,
    val verified: Boolean = true
)

data class PortionUiState(
    val photoUri: String? = null,
    val fileName: String? = null,
    val captureSource: String? = null,
    val items: List<PortionReviewItem> = listOf(
        PortionReviewItem("r1", "nasi-putih", "Steamed White Rice", 150, PortionUnit.GRAM, CookingMethod.COOKED_PLAIN, true),
        PortionReviewItem("r2", "gado-gado", "Gado-Gado (Peanut Sauce)", 220, PortionUnit.GRAM, CookingMethod.COCONUT_MILK, false)
    )
)

data class CalmCalorieUiState(
    val isPro: Boolean = false,
    val aiQuotaUsed: Int = 1,
    val aiQuotaFreeMax: Int = 1,
    val aiQuotaProMax: Int = 20,
    val sex: Sex = Sex.FEMALE,
    val age: Int = 29,
    val heightCm: Int = 162,
    val weightKg: Double = 66.0,
    val activityMultiplier: Double = 1.375,
    val goal: Goal = Goal.LOSS,
    val selectedDietId: String = "balanced-local",
    val healthConnectEnabled: Boolean = true,
    val cameraPermissionGranted: Boolean = true,
    val widgetEnabled: Boolean = false,
    val portionUiState: PortionUiState = PortionUiState(),
    val logs: List<FoodLogEntry> = defaultLogs()
) {
    val activeAiQuotaMax: Int get() = if (isPro) aiQuotaProMax else aiQuotaFreeMax

    val targets = NutritionCalculator.computeTargets(
        sex = sex,
        age = age,
        heightCm = heightCm,
        weightKg = weightKg,
        activityMultiplier = activityMultiplier,
        goal = goal
    )

    val totalKcal: Double get() = logs.sumOf { it.kcal }
    val totalProteinG: Double get() = logs.sumOf { it.proteinG }
    val totalCarbsG: Double get() = logs.sumOf { it.carbsG }
    val totalFatG: Double get() = logs.sumOf { it.fatG }
    val totalFiberG: Double get() = logs.sumOf { it.fiberG }
    val totalSodiumMg: Double get() = logs.sumOf { it.sodiumMg }
    val totalSaturatedFatG: Double get() = logs.sumOf { it.saturatedFatG }
    val totalCholesterolMg: Double get() = logs.sumOf { it.cholesterolMg }
    val totalPotassiumMg: Double get() = logs.sumOf { it.potassiumMg }
    val totalIronMg: Double get() = logs.sumOf { it.ironMg }
    val totalCalciumMg: Double get() = logs.sumOf { it.calciumMg }

    companion object {
        private fun defaultLogs(): List<FoodLogEntry> {
            val byId = NutritionCatalog.foods.associateBy { it.id }
            return listOfNotNull(
                byId["telur-rebus"]?.let { NutritionCalculator.calcEntry(it, 120, CookingMethod.COOKED_PLAIN).copy(id = "1", slot = "Breakfast") },
                byId["nasi-putih"]?.let { NutritionCalculator.calcEntry(it, 150, CookingMethod.COOKED_PLAIN).copy(id = "2", slot = "Lunch") },
                byId["ayam-bakar"]?.let { NutritionCalculator.calcEntry(it, 110, CookingMethod.COOKED_PLAIN).copy(id = "3", slot = "Lunch") },
                byId["sayur-sop"]?.let { NutritionCalculator.calcEntry(it, 160, CookingMethod.COOKED_PLAIN).copy(id = "4", slot = "Lunch") }
            )
        }
    }
}
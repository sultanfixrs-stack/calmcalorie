package com.calmcalorie.app.model

enum class Sex { FEMALE, MALE }
enum class Goal { LOSS, MAINTAIN, GAIN }

enum class PortionUnit(val label: String, val gramsPerUnit: Double) {
    GRAM("Gram (1g)", 1.0),
    CENTONG("Centong (~100g)", 100.0),
    SENDOK("Sendok (~15g)", 15.0),
    POTONG("Potong (~65g)", 65.0)
}

enum class CookingMethod(
    val label: String,
    val shortLabel: String,
    val kcalMultiplier: Double,
    val fatAddPer150g: Double
) {
    RAW("Raw", "Raw", 0.92, 0.0),
    COOKED_PLAIN("Cooked Plain", "Plain", 1.0, 0.0),
    SAUTEED_OIL("Sauteed Oil (+1 tbsp)", "Oil +1 tbsp", 1.0, 12.0),
    COCONUT_MILK("Coconut Milk (+100 ml)", "Coconut", 1.0, 18.0)
}

data class FoodItem(
    val id: String,
    val name: String,
    val kcalPer100g: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val sodiumMg: Double,
    val saturatedFatG: Double,
    val cholesterolMg: Double,
    val potassiumMg: Double,
    val ironMg: Double,
    val calciumMg: Double,
    val verified: Boolean,
    val barcode: String? = null
)

data class FoodLogEntry(
    val id: String,
    val slot: String,
    val name: String,
    val grams: Int,
    val kcal: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val sodiumMg: Double,
    val saturatedFatG: Double,
    val cholesterolMg: Double,
    val potassiumMg: Double,
    val ironMg: Double,
    val calciumMg: Double,
    val verified: Boolean
)

data class NutritionTargets(
    val bmr: Int,
    val tdee: Int,
    val targetKcal: Int,
    val proteinGoalG: Int,
    val carbsGoalG: Int,
    val fatGoalG: Int,
    val fiberGoalG: Int = 28,
    val warning: String? = null
)

data class DietPlan(
    val id: String,
    val name: String,
    val deficitLabel: String,
    val fitPercent: Int,
    val description: String,
    val localSwap: String
)

object NutritionCatalog {
    val foods: List<FoodItem> = listOf(
        FoodItem("nasi-putih", "Steamed White Rice", 175.0, 3.0, 39.0, 0.3, 0.4, 2.0, 0.1, 0.0, 45.0, 0.3, 10.0, true, "8991001"),
        FoodItem("ayam-bakar", "Grilled Sweet Soy Chicken", 245.0, 27.0, 6.5, 12.0, 0.2, 410.0, 3.4, 92.0, 260.0, 1.2, 18.0, true, "8991002"),
        FoodItem("tempe-kukus", "Steamed Tempe", 190.0, 19.5, 11.0, 8.2, 5.5, 95.0, 2.1, 0.0, 410.0, 2.7, 111.0, true, "8991003"),
        FoodItem("sayur-sop", "Vegetable Soup", 95.0, 3.2, 15.0, 2.4, 3.4, 520.0, 0.6, 0.0, 340.0, 1.1, 42.0, true, "8991004"),
        FoodItem("telur-rebus", "Boiled Egg", 155.0, 13.0, 1.1, 11.0, 0.0, 124.0, 3.3, 373.0, 138.0, 1.8, 56.0, true, "8991005"),
        FoodItem("gado-gado", "Gado-Gado (Peanut Sauce)", 320.0, 13.5, 24.0, 19.0, 6.2, 640.0, 3.8, 35.0, 490.0, 2.9, 95.0, false, "8991006"),
        FoodItem("sate-ayam", "Chicken Satay (Skewers)", 225.0, 25.0, 5.0, 11.5, 0.0, 380.0, 3.1, 88.0, 270.0, 1.4, 16.0, false, "8991007"),
        FoodItem("bumbu-kacang", "Peanut Satay Sauce", 360.0, 11.0, 19.0, 27.0, 3.2, 510.0, 4.6, 0.0, 330.0, 1.8, 44.0, false, "8991008")
    )

    fun foodIdsForFileName(fileName: String?): List<String> {
        val clean = fileName.orEmpty().lowercase()
        return when {
            "sate" in clean || "satay" in clean -> listOf("sate-ayam", "bumbu-kacang")
            "gado" in clean -> listOf("gado-gado")
            "nasi" in clean || "rice" in clean -> listOf("nasi-putih", "ayam-bakar")
            "tempe" in clean -> listOf("tempe-kukus", "sayur-sop")
            "telur" in clean || "egg" in clean -> listOf("telur-rebus")
            else -> listOf("nasi-putih", "gado-gado")
        }
    }

    val dietPlans: List<DietPlan> = listOf(
        DietPlan("balanced-local", "Balanced Local Cuisine", "Safe -350 kcal/day deficit", 94, "Keeps measured rice portions, local protein, and high-fiber vegetables.", "Swap fried fritters (280 kcal) -> Steamed tempe (140 kcal)"),
        DietPlan("high-protein", "High Protein Recovery", "Safe -250 kcal/day deficit", 89, "Targets 1.6-2.0 g/kg body weight to preserve lean mass during weight loss.", "Swap meatball soup (360 kcal) -> Grilled chicken + tofu (250 kcal)"),
        DietPlan("plant-forward", "Plant-Forward Nusantara", "Safe -400 kcal/day deficit", 86, "Focuses on tempe, tofu, mung beans, and iron-rich vegetables with vitamin C.", "Swap thick coconut curry -> Light vegetable broth + steamed tempe"),
        DietPlan("structured-if", "Structured Window (14:10)", "10-hour eating window", 81, "Helps curb late-night snacking without extreme calorie restriction.", "Shift main carbs to lunch")
    )
}

object NutritionCalculator {
    fun computeTargets(
        sex: Sex,
        age: Int,
        heightCm: Int,
        weightKg: Double,
        activityMultiplier: Double,
        goal: Goal
    ): NutritionTargets {
        val baseBmr = when (sex) {
            Sex.MALE -> 10.0 * weightKg + 6.25 * heightCm - 5.0 * age + 5.0
            Sex.FEMALE -> 10.0 * weightKg + 6.25 * heightCm - 5.0 * age - 161.0
        }
        val tdee = (baseBmr * activityMultiplier).toInt().coerceAtLeast(1200)
        var delta = when (goal) {
            Goal.LOSS -> -350
            Goal.MAINTAIN -> 0
            Goal.GAIN -> 250
        }
        var warning: String? = null
        if (goal == Goal.LOSS) {
            val minSafe = if (sex == Sex.MALE) 1500 else 1200
            if (tdee + delta < minSafe) {
                delta = -(tdee - minSafe)
                warning = "Deficit capped to stay above safe minimum ($minSafe kcal/day)."
            }
        }
        val targetKcal = (tdee + delta).coerceAtLeast(1200)
        return NutritionTargets(
            bmr = baseBmr.toInt(),
            tdee = tdee,
            targetKcal = targetKcal,
            proteinGoalG = (weightKg * 1.6).toInt().coerceAtLeast(50),
            carbsGoalG = ((targetKcal * 0.45) / 4.0).toInt(),
            fatGoalG = ((targetKcal * 0.28) / 9.0).toInt(),
            warning = warning
        )
    }

    fun calcEntry(food: FoodItem, grams: Int, cooking: CookingMethod): FoodLogEntry {
        val ratio = grams / 100.0
        val fatAdded = cooking.fatAddPer150g * (grams / 150.0)
        val kcal = food.kcalPer100g * ratio * cooking.kcalMultiplier + fatAdded * 9.0
        return FoodLogEntry(
            id = "${food.id}-${System.currentTimeMillis()}",
            slot = "AI Review",
            name = "${food.name} (${cooking.shortLabel})",
            grams = grams,
            kcal = kcal,
            proteinG = food.proteinG * ratio,
            carbsG = food.carbsG * ratio,
            fatG = food.fatG * ratio + fatAdded,
            fiberG = food.fiberG * ratio,
            sodiumMg = food.sodiumMg * ratio,
            saturatedFatG = food.saturatedFatG * ratio + fatAdded * 0.18,
            cholesterolMg = food.cholesterolMg * ratio,
            potassiumMg = food.potassiumMg * ratio,
            ironMg = food.ironMg * ratio,
            calciumMg = food.calciumMg * ratio,
            verified = food.verified
        )
    }
}
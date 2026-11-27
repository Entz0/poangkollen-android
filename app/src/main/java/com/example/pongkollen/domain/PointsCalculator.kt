package com.example.pongkollen.domain

import kotlin.math.roundToInt

data class NutrientProfilePer100g(
    val kcal: Double,
    val saturatedFatGrams: Double,
    val sugarGrams: Double,
    val proteinGrams: Double,
    val fiberGrams: Double
)

data class BudgetSummary(
    val dailyTarget: Int,
    val dailyUsed: Int,
    val dailyRemaining: Int,
    val weeklyFlexRemaining: Int
)

object PointsCalculator {

    /**
     * Unrounded nutrient-weighted points per 100 g.
     * Penalizes calories, saturated fat, and sugar; rewards protein and fiber.
     */
    fun rawPointsPer100g(nutrients: NutrientProfilePer100g): Double {
        val raw = (nutrients.kcal / 35.0) +
                (nutrients.saturatedFatGrams * 0.30) +
                (nutrients.sugarGrams * 0.12) -
                (nutrients.proteinGrams * 0.10) -
                (nutrients.fiberGrams * 0.12)
        return raw.coerceAtLeast(0.0)
    }

    /**
     * Rounded food points for a specific portion weight in grams.
     */
    fun calculatePortionPoints(
        nutrients: NutrientProfilePer100g,
        grams: Double
    ): Int {
        if (grams <= 0.0) return 0
        val scaled = rawPointsPer100g(nutrients) * (grams / 100.0)
        return scaled.roundToInt().coerceAtLeast(0)
    }

    /**
     * Converts burned calories (kcal) into activity bonus points.
     * Roughly 65 kcal ≈ 1 km brisk walk = +1 p.
     */
    fun calculateActivityBonusPoints(burnedKcal: Int): Int {
        if (burnedKcal <= 0) return 0
        return (burnedKcal / 65.0).roundToInt().coerceAtLeast(1)
    }

    /**
     * Calculates today's remaining points and the running weekly flex bank ("Veckobonus").
     *
     * @param dailyTarget Configured daily target (e.g., 26 p/dag).
     * @param baseWeeklyFlex Starting weekly flex bank (e.g., 35 p/vecka).
     * @param todayFoodPoints Total food points logged today.
     * @param previousDaysFoodPoints List of total food points for each completed earlier day this week.
     * @param totalWeeklyActivityBonus Sum of all activity bonus points earned this week.
     */
    fun calculateBudgetSummary(
        dailyTarget: Int,
        baseWeeklyFlex: Int,
        todayFoodPoints: Int,
        previousDaysFoodPoints: List<Int>,
        totalWeeklyActivityBonus: Int
    ): BudgetSummary {
        // Unused points from earlier days roll over into Veckobonus; overages deduct from it.
        val priorDaysDelta = previousDaysFoodPoints.sumOf { used -> dailyTarget - used }

        // If today goes over the daily target, the excess immediately deducts from Veckobonus.
        val todayOverage = (todayFoodPoints - dailyTarget).coerceAtLeast(0)

        val dailyRemaining = (dailyTarget - todayFoodPoints).coerceAtLeast(0)
        val weeklyFlexRemaining = baseWeeklyFlex + priorDaysDelta + totalWeeklyActivityBonus - todayOverage

        return BudgetSummary(
            dailyTarget = dailyTarget,
            dailyUsed = todayFoodPoints,
            dailyRemaining = dailyRemaining,
            weeklyFlexRemaining = weeklyFlexRemaining
        )
    }
}

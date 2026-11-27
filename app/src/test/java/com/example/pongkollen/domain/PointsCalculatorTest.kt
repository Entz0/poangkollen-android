package com.example.pongkollen.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PointsCalculatorTest {

    @Test
    fun highProteinAndFiberScoresLowerThanHighSugarAndSaturatedFat() {
        val leanHighProtein = NutrientProfilePer100g(
            kcal = 200.0,
            saturatedFatGrams = 1.0,
            sugarGrams = 1.0,
            proteinGrams = 25.0,
            fiberGrams = 6.0
        )
        val sugaryHighSatFat = NutrientProfilePer100g(
            kcal = 200.0,
            saturatedFatGrams = 10.0,
            sugarGrams = 20.0,
            proteinGrams = 2.0,
            fiberGrams = 0.0
        )

        val leanPoints = PointsCalculator.calculatePortionPoints(leanHighProtein, 100.0)
        val sugaryPoints = PointsCalculator.calculatePortionPoints(sugaryHighSatFat, 100.0)

        assertTrue(
            "Lean high-protein/fiber food should cost fewer points than sugary/saturated-fat food",
            leanPoints < sugaryPoints
        )
    }

    @Test
    fun rawPointsAndPortionPointsNeverDropBelowZero() {
        val zeroCalorieItem = NutrientProfilePer100g(
            kcal = 0.0,
            saturatedFatGrams = 0.0,
            sugarGrams = 0.0,
            proteinGrams = 10.0,
            fiberGrams = 10.0
        )

        assertEquals(0.0, PointsCalculator.rawPointsPer100g(zeroCalorieItem), 0.0001)
        assertEquals(0, PointsCalculator.calculatePortionPoints(zeroCalorieItem, 150.0))
        assertEquals(0, PointsCalculator.calculatePortionPoints(zeroCalorieItem, 0.0))
        assertEquals(0, PointsCalculator.calculatePortionPoints(zeroCalorieItem, -50.0))
    }

    @Test
    fun portionPointsScaleFromUnrounded100gValue() {
        val oats = NutrientProfilePer100g(
            kcal = 370.0,
            saturatedFatGrams = 1.2,
            sugarGrams = 1.0,
            proteinGrams = 13.0,
            fiberGrams = 10.0
        )
        // Raw per 100g: (370/35) + (1.2*0.30) + (1.0*0.12) - (13*0.10) - (10*0.12)
        // = 10.5714 + 0.36 + 0.12 - 1.30 - 1.20 = 8.5514
        assertEquals(4, PointsCalculator.calculatePortionPoints(oats, 50.0))
        assertEquals(9, PointsCalculator.calculatePortionPoints(oats, 100.0))
        assertEquals(17, PointsCalculator.calculatePortionPoints(oats, 200.0))
    }

    @Test
    fun activityBonusPointsConvertBurnedCaloriesCorrectly() {
        assertEquals(0, PointsCalculator.calculateActivityBonusPoints(0))
        assertEquals(0, PointsCalculator.calculateActivityBonusPoints(-100))
        assertEquals(1, PointsCalculator.calculateActivityBonusPoints(30))
        assertEquals(1, PointsCalculator.calculateActivityBonusPoints(65))
        assertEquals(4, PointsCalculator.calculateActivityBonusPoints(260))
    }

    @Test
    fun budgetSummaryRollsOverUnusedDailyPointsAndAddsActivityBonus() {
        val summary = PointsCalculator.calculateBudgetSummary(
            dailyTarget = 26,
            baseWeeklyFlex = 35,
            todayFoodPoints = 20,
            previousDaysFoodPoints = listOf(22, 24), // +4 and +2 unused = +6 rollover
            totalWeeklyActivityBonus = 5
        )

        assertEquals(26, summary.dailyTarget)
        assertEquals(20, summary.dailyUsed)
        assertEquals(6, summary.dailyRemaining)
        assertEquals(46, summary.weeklyFlexRemaining) // 35 + 6 + 5
    }

    @Test
    fun budgetSummaryDeductsDailyOverageFromWeeklyFlexAndFloorsDailyRemainingAtZero() {
        val summary = PointsCalculator.calculateBudgetSummary(
            dailyTarget = 26,
            baseWeeklyFlex = 35,
            todayFoodPoints = 32, // 6 over daily target
            previousDaysFoodPoints = listOf(30), // -4 overage from earlier day
            totalWeeklyActivityBonus = 3
        )

        assertEquals(0, summary.dailyRemaining)
        assertEquals(28, summary.weeklyFlexRemaining) // 35 - 4 + 3 - 6
    }
}

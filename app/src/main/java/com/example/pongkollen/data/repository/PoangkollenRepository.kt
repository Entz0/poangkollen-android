package com.example.pongkollen.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.pongkollen.data.local.dao.ActivityLogDao
import com.example.pongkollen.data.local.dao.CachedProductDao
import com.example.pongkollen.data.local.dao.FoodLogDao
import com.example.pongkollen.data.local.dao.UserBudgetDao
import com.example.pongkollen.data.local.entity.ActivityLogEntryEntity
import com.example.pongkollen.data.local.entity.CachedProductEntity
import com.example.pongkollen.data.local.entity.FoodLogEntryEntity
import com.example.pongkollen.data.local.entity.UserBudgetEntity
import com.example.pongkollen.data.remote.OpenFoodFactsApi
import com.example.pongkollen.domain.PointsCalculator
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.UUID

sealed interface ProductLookupResult {
    data class Found(
        val product: CachedProductEntity,
        val fromCache: Boolean
    ) : ProductLookupResult

    data class NotFound(val barcode: String) : ProductLookupResult
    data class NetworkError(val barcode: String) : ProductLookupResult
}

class PoangkollenRepository(
    private val cachedProductDao: CachedProductDao,
    private val foodLogDao: FoodLogDao,
    private val activityLogDao: ActivityLogDao,
    private val userBudgetDao: UserBudgetDao,
    private val api: OpenFoodFactsApi
) {

    suspend fun lookupProductByBarcode(rawBarcode: String): ProductLookupResult {
        val barcode = rawBarcode.trim()
        if (barcode.isEmpty()) return ProductLookupResult.NotFound(barcode)

        // 1. Check local Room cache first for instant offline store checks
        val cached = cachedProductDao.getByBarcode(barcode)
        if (cached != null) {
            return ProductLookupResult.Found(product = cached, fromCache = true)
        }

        // 2. Fallback to Open Food Facts API
        return try {
            val response = api.getProduct(barcode)
            val dto = response.product
            if (response.status != 1 || dto == null) {
                ProductLookupResult.NotFound(barcode)
            } else {
                val resolvedName = dto.productNameSv?.trim()?.takeIf { it.isNotEmpty() }
                    ?: dto.productName?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Okänd produkt"

                val nutriments = dto.nutriments
                val kcal = nutriments?.energyKcal100g
                    ?: nutriments?.energyKj100g?.div(4.184)
                    ?: 0.0

                val mappedProduct = CachedProductEntity(
                    barcode = barcode,
                    nameSv = resolvedName,
                    brand = dto.brands?.trim()?.takeIf { it.isNotEmpty() },
                    kcalPer100g = kcal.coerceAtLeast(0.0),
                    saturatedFatPer100g = (nutriments?.saturatedFat100g ?: 0.0).coerceAtLeast(0.0),
                    sugarPer100g = (nutriments?.sugars100g ?: 0.0).coerceAtLeast(0.0),
                    proteinPer100g = (nutriments?.proteins100g ?: 0.0).coerceAtLeast(0.0),
                    fiberPer100g = (nutriments?.fiber100g ?: 0.0).coerceAtLeast(0.0),
                    isManual = false
                )
                ProductLookupResult.Found(product = mappedProduct, fromCache = false)
            }
        } catch (_: Exception) {
            ProductLookupResult.NetworkError(barcode)
        }
    }

    /**
     * Logs a food portion to the diary and caches the product in Room
     * so future barcode scans work offline in the store.
     */
    suspend fun logFood(
        product: CachedProductEntity,
        grams: Double,
        date: LocalDate = LocalDate.now()
    ) {
        val safeGrams = grams.coerceAtLeast(0.0)
        val nutrients = product.toNutrientProfile()
        val points = PointsCalculator.calculatePortionPoints(nutrients, safeGrams)
        val factor = safeGrams / 100.0

        cachedProductDao.upsert(
            product.copy(lastUpdatedMillis = System.currentTimeMillis())
        )

        foodLogDao.insert(
            FoodLogEntryEntity(
                dateIso = date.toString(),
                barcode = product.barcode,
                productNameSv = product.nameSv,
                grams = safeGrams,
                points = points,
                kcal = product.kcalPer100g * factor,
                saturatedFatGrams = product.saturatedFatPer100g * factor,
                sugarGrams = product.sugarPer100g * factor,
                proteinGrams = product.proteinPer100g * factor,
                fiberGrams = product.fiberPer100g * factor
            )
        )
    }

    /**
     * Creates a manual Swedish food item, caches it (using the scanned barcode
     * if available or a generated manual key), and logs the chosen portion.
     */
    suspend fun createManualProductAndLog(
        nameSv: String,
        barcode: String?,
        kcalPer100g: Double,
        saturatedFatPer100g: Double,
        sugarPer100g: Double,
        proteinPer100g: Double,
        fiberPer100g: Double,
        grams: Double,
        date: LocalDate = LocalDate.now()
    ) {
        val key = barcode?.trim()?.takeIf { it.isNotEmpty() }
            ?: "manual_${UUID.randomUUID()}"

        val product = CachedProductEntity(
            barcode = key,
            nameSv = nameSv.trim(),
            kcalPer100g = kcalPer100g.coerceAtLeast(0.0),
            saturatedFatPer100g = saturatedFatPer100g.coerceAtLeast(0.0),
            sugarPer100g = sugarPer100g.coerceAtLeast(0.0),
            proteinPer100g = proteinPer100g.coerceAtLeast(0.0),
            fiberPer100g = fiberPer100g.coerceAtLeast(0.0),
            isManual = true
        )
        logFood(product = product, grams = grams, date = date)
    }

    suspend fun deleteFoodEntry(id: Long) {
        foodLogDao.deleteById(id)
    }

    fun observeFoodEntriesForDate(date: LocalDate = LocalDate.now()): Flow<List<FoodLogEntryEntity>> {
        return foodLogDao.observeEntriesForDate(date.toString())
    }

    fun observeCurrentWeekFoodEntries(today: LocalDate = LocalDate.now()): Flow<List<FoodLogEntryEntity>> {
        val (monday, sunday) = weekBounds(today)
        return foodLogDao.observeEntriesBetween(monday.toString(), sunday.toString())
    }

    suspend fun logActivity(
        titleSv: String,
        bonusPoints: Int,
        burnedKcal: Int? = null,
        date: LocalDate = LocalDate.now()
    ) {
        activityLogDao.insert(
            ActivityLogEntryEntity(
                dateIso = date.toString(),
                titleSv = titleSv.trim(),
                burnedKcal = burnedKcal,
                bonusPoints = bonusPoints.coerceAtLeast(0)
            )
        )
    }

    suspend fun deleteActivityEntry(id: Long) {
        activityLogDao.deleteById(id)
    }

    fun observeActivityEntriesForDate(date: LocalDate = LocalDate.now()): Flow<List<ActivityLogEntryEntity>> {
        return activityLogDao.observeEntriesForDate(date.toString())
    }

    fun observeCurrentWeekActivityBonus(today: LocalDate = LocalDate.now()): Flow<Int> {
        val (monday, sunday) = weekBounds(today)
        return activityLogDao.observeTotalBonusPointsBetween(monday.toString(), sunday.toString())
    }

    fun observeBudget(): Flow<UserBudgetEntity> {
        return userBudgetDao.observeBudget().map { it ?: UserBudgetEntity() }
    }

    suspend fun ensureDefaultBudget() {
        if (userBudgetDao.getBudgetOnce() == null) {
            userBudgetDao.upsert(UserBudgetEntity())
        }
    }

    suspend fun updateBudget(dailyTarget: Int, weeklyFlexBank: Int) {
        userBudgetDao.upsert(
            UserBudgetEntity(
                id = 1,
                dailyTarget = dailyTarget.coerceAtLeast(1),
                weeklyFlexBank = weeklyFlexBank.coerceAtLeast(0)
            )
        )
    }

    fun observeCachedProducts(): Flow<List<CachedProductEntity>> = cachedProductDao.observeAll()

    companion object {
        fun weekBounds(date: LocalDate): Pair<LocalDate, LocalDate> {
            val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val sunday = monday.plusDays(6)
            return monday to sunday
        }
    }
}

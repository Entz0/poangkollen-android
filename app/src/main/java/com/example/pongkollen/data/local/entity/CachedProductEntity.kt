package com.example.pongkollen.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.pongkollen.domain.NutrientProfilePer100g

@Entity(tableName = "cached_products")
data class CachedProductEntity(
    @PrimaryKey
    val barcode: String,
    val nameSv: String,
    val brand: String? = null,
    val kcalPer100g: Double,
    val saturatedFatPer100g: Double,
    val sugarPer100g: Double,
    val proteinPer100g: Double,
    val fiberPer100g: Double,
    val isManual: Boolean = false,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
) {
    fun toNutrientProfile(): NutrientProfilePer100g = NutrientProfilePer100g(
        kcal = kcalPer100g,
        saturatedFatGrams = saturatedFatPer100g,
        sugarGrams = sugarPer100g,
        proteinGrams = proteinPer100g,
        fiberGrams = fiberPer100g
    )
}

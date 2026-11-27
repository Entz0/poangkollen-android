package com.example.pongkollen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_log_entries",
    indices = [Index(value = ["dateIso"])]
)
data class FoodLogEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateIso: String, // Format: "YYYY-MM-DD"
    val barcode: String? = null,
    val productNameSv: String,
    val grams: Double,
    val points: Int,
    val kcal: Double,
    val saturatedFatGrams: Double,
    val sugarGrams: Double,
    val proteinGrams: Double,
    val fiberGrams: Double,
    val loggedAtMillis: Long = System.currentTimeMillis()
)

package com.example.pongkollen.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_log_entries",
    indices = [Index(value = ["dateIso"])]
)
data class ActivityLogEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateIso: String, // Format: "YYYY-MM-DD"
    val titleSv: String,
    val burnedKcal: Int? = null,
    val bonusPoints: Int,
    val loggedAtMillis: Long = System.currentTimeMillis()
)

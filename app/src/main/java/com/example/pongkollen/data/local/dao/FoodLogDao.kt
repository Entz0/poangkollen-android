package com.example.pongkollen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.pongkollen.data.local.entity.FoodLogEntryEntity

@Dao
interface FoodLogDao {

    @Query("SELECT * FROM food_log_entries WHERE dateIso = :dateIso ORDER BY loggedAtMillis DESC")
    fun observeEntriesForDate(dateIso: String): Flow<List<FoodLogEntryEntity>>

    @Query("SELECT * FROM food_log_entries WHERE dateIso BETWEEN :startDateIso AND :endDateIso ORDER BY dateIso ASC, loggedAtMillis DESC")
    fun observeEntriesBetween(
        startDateIso: String,
        endDateIso: String
    ): Flow<List<FoodLogEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FoodLogEntryEntity): Long

    @Query("DELETE FROM food_log_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

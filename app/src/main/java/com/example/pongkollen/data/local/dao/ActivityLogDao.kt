package com.example.pongkollen.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.pongkollen.data.local.entity.ActivityLogEntryEntity

@Dao
interface ActivityLogDao {

    @Query("SELECT * FROM activity_log_entries WHERE dateIso = :dateIso ORDER BY loggedAtMillis DESC")
    fun observeEntriesForDate(dateIso: String): Flow<List<ActivityLogEntryEntity>>

    @Query("SELECT COALESCE(SUM(bonusPoints), 0) FROM activity_log_entries WHERE dateIso BETWEEN :startDateIso AND :endDateIso")
    fun observeTotalBonusPointsBetween(
        startDateIso: String,
        endDateIso: String
    ): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ActivityLogEntryEntity): Long

    @Query("DELETE FROM activity_log_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

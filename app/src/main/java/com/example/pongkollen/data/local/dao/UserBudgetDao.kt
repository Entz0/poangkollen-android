package com.example.pongkollen.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import com.example.pongkollen.data.local.entity.UserBudgetEntity

@Dao
interface UserBudgetDao {

    @Query("SELECT * FROM user_budget WHERE id = 1 LIMIT 1")
    fun observeBudget(): Flow<UserBudgetEntity?>

    @Query("SELECT * FROM user_budget WHERE id = 1 LIMIT 1")
    suspend fun getBudgetOnce(): UserBudgetEntity?

    @Upsert
    suspend fun upsert(budget: UserBudgetEntity)
}

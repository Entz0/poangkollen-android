package com.example.pongkollen.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_budget")
data class UserBudgetEntity(
    @PrimaryKey
    val id: Int = 1,
    val dailyTarget: Int = 26,
    val weeklyFlexBank: Int = 35
)

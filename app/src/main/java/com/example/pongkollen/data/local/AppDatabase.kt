package com.example.pongkollen.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pongkollen.data.local.dao.ActivityLogDao
import com.example.pongkollen.data.local.dao.CachedProductDao
import com.example.pongkollen.data.local.dao.FoodLogDao
import com.example.pongkollen.data.local.dao.UserBudgetDao
import com.example.pongkollen.data.local.entity.ActivityLogEntryEntity
import com.example.pongkollen.data.local.entity.CachedProductEntity
import com.example.pongkollen.data.local.entity.FoodLogEntryEntity
import com.example.pongkollen.data.local.entity.UserBudgetEntity

@Database(
    entities = [
        CachedProductEntity::class,
        FoodLogEntryEntity::class,
        ActivityLogEntryEntity::class,
        UserBudgetEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cachedProductDao(): CachedProductDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun userBudgetDao(): UserBudgetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "poangkollen.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

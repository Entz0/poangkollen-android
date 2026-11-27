package com.example.pongkollen

import android.app.Application
import com.example.pongkollen.data.local.AppDatabase
import com.example.pongkollen.data.remote.NetworkModule
import com.example.pongkollen.data.repository.PoangkollenRepository

class PoangkollenApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    val repository: PoangkollenRepository by lazy {
        PoangkollenRepository(
            cachedProductDao = database.cachedProductDao(),
            foodLogDao = database.foodLogDao(),
            activityLogDao = database.activityLogDao(),
            userBudgetDao = database.userBudgetDao(),
            api = NetworkModule.openFoodFactsApi
        )
    }
}

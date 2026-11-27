package com.example.pongkollen.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.pongkollen.R
import com.example.pongkollen.data.local.entity.FoodLogEntryEntity
import com.example.pongkollen.data.repository.PoangkollenRepository
import com.example.pongkollen.domain.BudgetSummary
import com.example.pongkollen.domain.PointsCalculator
import java.time.LocalDate

data class TodayUiState(
    val budgetSummary: BudgetSummary = BudgetSummary(
        dailyTarget = 26,
        dailyUsed = 0,
        dailyRemaining = 26,
        weeklyFlexRemaining = 35
    ),
    val weeklyActivityBonus: Int = 0,
    val todayFoodEntries: List<FoodLogEntryEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class PoangkollenViewModel(
    private val repository: PoangkollenRepository
) : ViewModel() {

    private val currentDate = MutableStateFlow(LocalDate.now())

    private val _snackbarEvents = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val snackbarEvents: SharedFlow<Int> = _snackbarEvents.asSharedFlow()

    val todayUiState: StateFlow<TodayUiState> = currentDate
        .flatMapLatest { today ->
            val todayIso = today.toString()
            combine(
                repository.observeBudget(),
                repository.observeFoodEntriesForDate(today),
                repository.observeCurrentWeekFoodEntries(today),
                repository.observeCurrentWeekActivityBonus(today)
            ) { budget, todayEntries, weekEntries, weeklyActivityBonus ->
                val todayFoodPoints = todayEntries.sumOf { it.points }

                // Group earlier days this week that have logged food so unused points
                // roll over into Veckobonus and overages deduct from it.
                val previousDaysFoodPoints = weekEntries
                    .filter { it.dateIso < todayIso }
                    .groupBy { it.dateIso }
                    .values
                    .map { entriesForDay -> entriesForDay.sumOf { it.points } }

                val summary = PointsCalculator.calculateBudgetSummary(
                    dailyTarget = budget.dailyTarget,
                    baseWeeklyFlex = budget.weeklyFlexBank,
                    todayFoodPoints = todayFoodPoints,
                    previousDaysFoodPoints = previousDaysFoodPoints,
                    totalWeeklyActivityBonus = weeklyActivityBonus
                )

                TodayUiState(
                    budgetSummary = summary,
                    weeklyActivityBonus = weeklyActivityBonus,
                    todayFoodEntries = todayEntries
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TodayUiState()
        )

    init {
        viewModelScope.launch {
            repository.ensureDefaultBudget()
        }
    }

    fun refreshDate() {
        val now = LocalDate.now()
        if (currentDate.value != now) {
            currentDate.value = now
        }
    }

    fun addManualFood(
        nameSv: String,
        barcode: String? = null,
        kcalPer100g: Double,
        saturatedFatPer100g: Double,
        sugarPer100g: Double,
        proteinPer100g: Double,
        fiberPer100g: Double,
        grams: Double
    ) {
        viewModelScope.launch {
            repository.createManualProductAndLog(
                nameSv = nameSv,
                barcode = barcode,
                kcalPer100g = kcalPer100g,
                saturatedFatPer100g = saturatedFatPer100g,
                sugarPer100g = sugarPer100g,
                proteinPer100g = proteinPer100g,
                fiberPer100g = fiberPer100g,
                grams = grams,
                date = currentDate.value
            )
            _snackbarEvents.tryEmit(R.string.msg_saved_to_diary)
        }
    }

    fun deleteFoodEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteFoodEntry(entryId)
        }
    }

    companion object {
        fun provideFactory(repository: PoangkollenRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PoangkollenViewModel(repository) as T
                }
            }
        }
    }
}
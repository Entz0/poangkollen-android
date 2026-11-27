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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.pongkollen.R
import com.example.pongkollen.data.local.entity.ActivityLogEntryEntity
import com.example.pongkollen.data.local.entity.CachedProductEntity
import com.example.pongkollen.data.local.entity.FoodLogEntryEntity
import com.example.pongkollen.data.repository.PoangkollenRepository
import com.example.pongkollen.data.repository.ProductLookupResult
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
    val baseWeeklyFlex: Int = 35,
    val weeklyActivityBonus: Int = 0,
    val todayFoodEntries: List<FoodLogEntryEntity> = emptyList()
)

data class TrainingUiState(
    val todayActivityEntries: List<ActivityLogEntryEntity> = emptyList(),
    val todayBonusPoints: Int = 0,
    val weeklyActivityBonus: Int = 0,
    val weeklyFlexRemaining: Int = 35
)

sealed interface ScannerUiState {
    data object Scanning : ScannerUiState
    data class Loading(val barcode: String) : ScannerUiState
    data class ProductFound(
        val product: CachedProductEntity,
        val fromCache: Boolean
    ) : ScannerUiState
    data class ProductNotFound(val barcode: String) : ScannerUiState
    data class NetworkError(val barcode: String) : ScannerUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class PoangkollenViewModel(
    private val repository: PoangkollenRepository
) : ViewModel() {

    private val currentDate = MutableStateFlow(LocalDate.now())

    private val _snackbarEvents = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val snackbarEvents: SharedFlow<Int> = _snackbarEvents.asSharedFlow()

    private val _scannerUiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Scanning)
    val scannerUiState: StateFlow<ScannerUiState> = _scannerUiState.asStateFlow()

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
                    baseWeeklyFlex = budget.weeklyFlexBank,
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

    val trainingUiState: StateFlow<TrainingUiState> = currentDate
        .flatMapLatest { today ->
            combine(
                repository.observeActivityEntriesForDate(today),
                todayUiState
            ) { todayActivities, todayState ->
                TrainingUiState(
                    todayActivityEntries = todayActivities,
                    todayBonusPoints = todayActivities.sumOf { it.bonusPoints },
                    weeklyActivityBonus = todayState.weeklyActivityBonus,
                    weeklyFlexRemaining = todayState.budgetSummary.weeklyFlexRemaining
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrainingUiState()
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

    fun onBarcodeScanned(rawBarcode: String) {
        val barcode = rawBarcode.trim()
        if (barcode.isEmpty() || _scannerUiState.value !is ScannerUiState.Scanning) return
        lookupBarcode(barcode)
    }

    fun retryBarcodeLookup(barcode: String) {
        val clean = barcode.trim()
        if (clean.isEmpty()) return
        lookupBarcode(clean)
    }

    private fun lookupBarcode(barcode: String) {
        _scannerUiState.value = ScannerUiState.Loading(barcode)
        viewModelScope.launch {
            _scannerUiState.value = when (val result = repository.lookupProductByBarcode(barcode)) {
                is ProductLookupResult.Found -> ScannerUiState.ProductFound(
                    product = result.product,
                    fromCache = result.fromCache
                )
                is ProductLookupResult.NotFound -> ScannerUiState.ProductNotFound(result.barcode)
                is ProductLookupResult.NetworkError -> ScannerUiState.NetworkError(result.barcode)
            }
        }
    }

    fun logScannedFood(product: CachedProductEntity, grams: Double) {
        viewModelScope.launch {
            repository.logFood(
                product = product,
                grams = grams,
                date = currentDate.value
            )
            _scannerUiState.value = ScannerUiState.Scanning
            _snackbarEvents.tryEmit(R.string.msg_saved_to_diary)
        }
    }

    fun dismissScannerResult() {
        _scannerUiState.value = ScannerUiState.Scanning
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
            _scannerUiState.value = ScannerUiState.Scanning
            _snackbarEvents.tryEmit(R.string.msg_saved_to_diary)
        }
    }

    fun deleteFoodEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteFoodEntry(entryId)
        }
    }

    fun logPresetActivity(
        titleSv: String,
        bonusPoints: Int
    ) {
        viewModelScope.launch {
            repository.logActivity(
                titleSv = titleSv,
                bonusPoints = bonusPoints,
                burnedKcal = null,
                date = currentDate.value
            )
            _snackbarEvents.tryEmit(R.string.msg_saved_to_diary)
        }
    }

    fun logCustomCalorieActivity(
        titleSv: String,
        burnedKcal: Int
    ) {
        val bonusPoints = PointsCalculator.calculateActivityBonusPoints(burnedKcal)
        if (bonusPoints <= 0) return

        viewModelScope.launch {
            repository.logActivity(
                titleSv = titleSv,
                bonusPoints = bonusPoints,
                burnedKcal = burnedKcal,
                date = currentDate.value
            )
            _snackbarEvents.tryEmit(R.string.msg_saved_to_diary)
        }
    }

    fun deleteActivityEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteActivityEntry(entryId)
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

    fun updateBudget(dailyTarget: Int, weeklyFlexBank: Int) {
        viewModelScope.launch {
            repository.updateBudget(
                dailyTarget = dailyTarget,
                weeklyFlexBank = weeklyFlexBank
            )
            _snackbarEvents.tryEmit(R.string.msg_budget_saved)
        }
    }
}
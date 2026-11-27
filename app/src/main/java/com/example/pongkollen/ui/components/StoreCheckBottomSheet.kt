package com.example.pongkollen.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pongkollen.R
import com.example.pongkollen.data.local.entity.CachedProductEntity
import com.example.pongkollen.domain.PointsCalculator
import com.example.pongkollen.ui.viewmodel.ScannerUiState
import kotlin.math.roundToInt

private val StoreCheckPortionPresets = listOf(50, 100, 150, 200)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreCheckBottomSheet(
    state: ScannerUiState,
    onDismiss: () -> Unit,
    onLogFood: (CachedProductEntity, Double) -> Unit,
    onOpenManualAdd: (String) -> Unit,
    onRetryLookup: (String) -> Unit
) {
    if (state is ScannerUiState.Scanning) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (state) {
                is ScannerUiState.Loading -> {
                    LoadingSheetContent(
                        barcode = state.barcode,
                        onDismiss = onDismiss
                    )
                }

                is ScannerUiState.ProductFound -> {
                    ProductFoundSheetContent(
                        product = state.product,
                        fromCache = state.fromCache,
                        onDismiss = onDismiss,
                        onLogFood = onLogFood
                    )
                }

                is ScannerUiState.ProductNotFound -> {
                    ProductErrorSheetContent(
                        barcode = state.barcode,
                        message = stringResource(R.string.scanner_product_not_found),
                        showRetry = false,
                        onRetry = {},
                        onOpenManualAdd = { onOpenManualAdd(state.barcode) },
                        onDismiss = onDismiss
                    )
                }

                is ScannerUiState.NetworkError -> {
                    ProductErrorSheetContent(
                        barcode = state.barcode,
                        message = stringResource(R.string.scanner_network_error),
                        showRetry = true,
                        onRetry = { onRetryLookup(state.barcode) },
                        onOpenManualAdd = { onOpenManualAdd(state.barcode) },
                        onDismiss = onDismiss
                    )
                }

                ScannerUiState.Scanning -> Unit
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LoadingSheetContent(
    barcode: String,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.scanner_loading_product),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.format_barcode_value, barcode),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(onClick = onDismiss) {
            Text(stringResource(R.string.action_close))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductFoundSheetContent(
    product: CachedProductEntity,
    fromCache: Boolean,
    onDismiss: () -> Unit,
    onLogFood: (CachedProductEntity, Double) -> Unit
) {
    var gramsText by remember(product.barcode) { mutableStateOf("100") }
    val parsedGrams = gramsText.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
    val portionPoints = PointsCalculator.calculatePortionPoints(
        nutrients = product.toNutrientProfile(),
        grams = parsedGrams
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.scanner_store_check),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold
        )
        if (fromCache) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = stringResource(R.string.scanner_cached_offline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = product.nameSv,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        if (!product.brand.isNullOrBlank()) {
            Text(
                text = product.brand,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.manual_food_estimated_points, portionPoints),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.scanner_store_check_badge),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Text(
        text = stringResource(R.string.label_choose_amount),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StoreCheckPortionPresets.forEach { preset ->
            FilterChip(
                selected = parsedGrams == preset.toDouble(),
                onClick = { gramsText = preset.toString() },
                label = { Text(stringResource(R.string.format_grams, preset)) }
            )
        }
    }

    OutlinedTextField(
        value = gramsText,
        onValueChange = { gramsText = it },
        label = { Text(stringResource(R.string.label_custom_weight_g)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )

    HorizontalDivider()

    Text(
        text = stringResource(R.string.manual_food_per_100g_hint),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MacroRow(
            label = stringResource(R.string.macro_calories),
            value = stringResource(R.string.format_kcal_value, product.kcalPer100g.roundToInt())
        )
        MacroRow(
            label = stringResource(R.string.macro_saturated_fat),
            value = stringResource(R.string.format_macro_grams, product.saturatedFatPer100g)
        )
        MacroRow(
            label = stringResource(R.string.macro_sugar),
            value = stringResource(R.string.format_macro_grams, product.sugarPer100g)
        )
        MacroRow(
            label = stringResource(R.string.macro_protein),
            value = stringResource(R.string.format_macro_grams, product.proteinPer100g)
        )
        MacroRow(
            label = stringResource(R.string.macro_fiber),
            value = stringResource(R.string.format_macro_grams, product.fiberPer100g)
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
        ) {
            Text(stringResource(R.string.action_close))
        }
        Button(
            onClick = { onLogFood(product, parsedGrams) },
            enabled = parsedGrams > 0.0,
            modifier = Modifier.weight(1f)
        ) {
            Text(stringResource(R.string.action_log_food))
        }
    }
}

@Composable
private fun MacroRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ProductErrorSheetContent(
    barcode: String,
    message: String,
    showRetry: Boolean,
    onRetry: () -> Unit,
    onOpenManualAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    Text(
        text = stringResource(R.string.scanner_store_check),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error
    )
    Text(
        text = stringResource(R.string.format_barcode_value, barcode),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showRetry) {
            Button(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.scanner_retry))
            }
        }
        Button(
            onClick = onOpenManualAdd,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.action_add_manually))
        }
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.action_close))
        }
    }
}
package com.example.pongkollen.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pongkollen.R
import com.example.pongkollen.domain.NutrientProfilePer100g
import com.example.pongkollen.domain.PointsCalculator

private val QuickPortionGrams = listOf(50, 100, 150, 200)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManualFoodDialog(
    initialBarcode: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        nameSv: String,
        barcode: String?,
        kcal: Double,
        saturatedFat: Double,
        sugar: Double,
        protein: Double,
        fiber: Double,
        grams: Double
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var kcalText by remember { mutableStateOf("") }
    var satFatText by remember { mutableStateOf("") }
    var sugarText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var fiberText by remember { mutableStateOf("") }
    var gramsText by remember { mutableStateOf("100") }
    var showError by remember { mutableStateOf(false) }

    val parsedKcal = kcalText.toSwedishDouble() ?: 0.0
    val parsedSatFat = satFatText.toSwedishDouble() ?: 0.0
    val parsedSugar = sugarText.toSwedishDouble() ?: 0.0
    val parsedProtein = proteinText.toSwedishDouble() ?: 0.0
    val parsedFiber = fiberText.toSwedishDouble() ?: 0.0
    val parsedGrams = gramsText.toSwedishDouble() ?: 0.0

    val previewPoints = PointsCalculator.calculatePortionPoints(
        nutrients = NutrientProfilePer100g(
            kcal = parsedKcal,
            saturatedFatGrams = parsedSatFat,
            sugarGrams = parsedSugar,
            proteinGrams = parsedProtein,
            fiberGrams = parsedFiber
        ),
        grams = parsedGrams
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.manual_food_title))
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.manual_food_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.manual_food_per_100g_hint),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = kcalText,
                    onValueChange = { kcalText = it },
                    label = { Text(stringResource(R.string.manual_food_kcal_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = satFatText,
                        onValueChange = { satFatText = it },
                        label = { Text(stringResource(R.string.manual_food_sat_fat_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sugarText,
                        onValueChange = { sugarText = it },
                        label = { Text(stringResource(R.string.manual_food_sugar_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text(stringResource(R.string.manual_food_protein_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fiberText,
                        onValueChange = { fiberText = it },
                        label = { Text(stringResource(R.string.manual_food_fiber_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(R.string.label_choose_amount),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickPortionGrams.forEach { preset ->
                        val selected = parsedGrams == preset.toDouble()
                        FilterChip(
                            selected = selected,
                            onClick = {
                                gramsText = preset.toString()
                                showError = false
                            },
                            label = {
                                Text(stringResource(R.string.format_grams, preset))
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = gramsText,
                    onValueChange = {
                        gramsText = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.label_custom_weight_g)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.manual_food_estimated_points, previewPoints),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (showError) {
                    Text(
                        text = stringResource(R.string.manual_food_validation_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty() || parsedGrams <= 0.0) {
                        showError = true
                    } else {
                        onConfirm(
                            trimmedName,
                            initialBarcode,
                            parsedKcal,
                            parsedSatFat,
                            parsedSugar,
                            parsedProtein,
                            parsedFiber,
                            parsedGrams
                        )
                    }
                }
            ) {
                Text(stringResource(R.string.action_log_food))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}

private fun String.toSwedishDouble(): Double? {
    return trim().replace(',', '.').toDoubleOrNull()
}
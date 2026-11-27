package com.example.pongkollen.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pongkollen.R

@Composable
fun BudgetSettingsDialog(
    currentDailyTarget: Int,
    currentBaseWeeklyFlex: Int,
    onDismiss: () -> Unit,
    onSave: (dailyTarget: Int, weeklyFlexBank: Int) -> Unit
) {
    var dailyText by remember(currentDailyTarget) {
        mutableStateOf(currentDailyTarget.toString())
    }
    var weeklyText by remember(currentBaseWeeklyFlex) {
        mutableStateOf(currentBaseWeeklyFlex.toString())
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.settings_budget_title))
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = dailyText,
                    onValueChange = { input ->
                        dailyText = input.filter { it.isDigit() }
                        showError = false
                    },
                    label = { Text(stringResource(R.string.settings_daily_target_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = weeklyText,
                    onValueChange = { input ->
                        weeklyText = input.filter { it.isDigit() }
                        showError = false
                    },
                    label = { Text(stringResource(R.string.settings_weekly_flex_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.settings_budget_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (showError) {
                    Text(
                        text = stringResource(R.string.settings_validation_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val daily = dailyText.toIntOrNull()
                    val weekly = weeklyText.toIntOrNull()
                    if (daily == null || daily < 1 || weekly == null || weekly < 0) {
                        showError = true
                    } else {
                        onSave(daily, weekly)
                    }
                }
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}
package com.example.pongkollen.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pongkollen.R
import com.example.pongkollen.data.local.entity.ActivityLogEntryEntity
import com.example.pongkollen.domain.PointsCalculator
import com.example.pongkollen.ui.viewmodel.TrainingUiState

private data class ActivityPreset(
    @StringRes val buttonLabelRes: Int,
    @StringRes val savedTitleRes: Int,
    val bonusPoints: Int,
    val icon: ImageVector
)

private val SwedishActivityPresets = listOf(
    ActivityPreset(
        buttonLabelRes = R.string.activity_walk_1km,
        savedTitleRes = R.string.training_preset_walk_1km_title,
        bonusPoints = 1,
        icon = Icons.AutoMirrored.Rounded.DirectionsWalk
    ),
    ActivityPreset(
        buttonLabelRes = R.string.activity_walk_3km,
        savedTitleRes = R.string.training_preset_walk_3km_title,
        bonusPoints = 3,
        icon = Icons.AutoMirrored.Rounded.DirectionsWalk
    ),
    ActivityPreset(
        buttonLabelRes = R.string.activity_gym_45min,
        savedTitleRes = R.string.training_preset_gym_45min_title,
        bonusPoints = 4,
        icon = Icons.Rounded.FitnessCenter
    ),
    ActivityPreset(
        buttonLabelRes = R.string.activity_run_5km,
        savedTitleRes = R.string.training_preset_run_5km_title,
        bonusPoints = 6,
        icon = Icons.AutoMirrored.Rounded.DirectionsRun
    )
)

@Composable
fun TrainingScreen(
    uiState: TrainingUiState,
    onLogPresetActivity: (titleSv: String, bonusPoints: Int) -> Unit,
    onLogCustomCalories: (titleSv: String, burnedKcal: Int) -> Unit,
    onDeleteActivityEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.nav_training),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            WeeklyBonusSummaryCard(uiState = uiState)
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.training_quick_presets),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SwedishActivityPresets.forEach { preset ->
                    val savedTitle = stringResource(preset.savedTitleRes)
                    FilledTonalButton(
                        onClick = { onLogPresetActivity(savedTitle, preset.bonusPoints) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = preset.icon,
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(preset.buttonLabelRes),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            CustomCaloriesCard(onLogCustomCalories = onLogCustomCalories)
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.training_logged_today),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (uiState.todayActivityEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(
                        text = stringResource(R.string.empty_training_today),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(
                items = uiState.todayActivityEntries,
                key = { it.id }
            ) { entry ->
                ActivityLogRow(
                    entry = entry,
                    onDelete = { onDeleteActivityEntry(entry.id) }
                )
            }
        }
    }
}

@Composable
private fun WeeklyBonusSummaryCard(uiState: TrainingUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.training_weekly_summary_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.format_bonus_points_value,
                        uiState.weeklyActivityBonus
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = stringResource(
                    R.string.training_weekly_flex_total,
                    uiState.weeklyFlexRemaining
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CustomCaloriesCard(
    onLogCustomCalories: (titleSv: String, burnedKcal: Int) -> Unit
) {
    var customTitle by remember { mutableStateOf("") }
    var kcalText by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val defaultTitle = stringResource(R.string.training_custom_default_title)
    val parsedKcal = kcalText.toIntOrNull() ?: 0
    val previewBonus = PointsCalculator.calculateActivityBonusPoints(parsedKcal)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = stringResource(R.string.training_custom_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedTextField(
                value = customTitle,
                onValueChange = { customTitle = it },
                label = { Text(stringResource(R.string.training_custom_title_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = kcalText,
                onValueChange = { input ->
                    kcalText = input.filter { it.isDigit() }
                    showError = false
                },
                label = { Text(stringResource(R.string.activity_custom_kcal)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            if (parsedKcal > 0) {
                Text(
                    text = stringResource(R.string.training_bonus_preview, previewBonus),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showError) {
                Text(
                    text = stringResource(R.string.training_validation_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    if (parsedKcal <= 0) {
                        showError = true
                    } else {
                        val resolvedTitle = customTitle.trim().ifEmpty { defaultTitle }
                        onLogCustomCalories(resolvedTitle, parsedKcal)
                        customTitle = ""
                        kcalText = ""
                        showError = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.training_log_activity))
            }
        }
    }
}

@Composable
private fun ActivityLogRow(
    entry: ActivityLogEntryEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.titleSv,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                if (entry.burnedKcal != null) {
                    Text(
                        text = stringResource(R.string.format_kcal_value, entry.burnedKcal),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.format_bonus_points_value, entry.bonusPoints),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_entry),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
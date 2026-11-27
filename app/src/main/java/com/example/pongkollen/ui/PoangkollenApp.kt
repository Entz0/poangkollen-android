package com.example.pongkollen.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pongkollen.R
import com.example.pongkollen.ui.screens.ScannerScreen
import com.example.pongkollen.ui.screens.TodayScreen
import com.example.pongkollen.ui.screens.TrainingScreen
import com.example.pongkollen.ui.viewmodel.PoangkollenViewModel

enum class PoangkollenDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Rounded.Today),
    SCAN("scan", R.string.nav_scan, Icons.Rounded.QrCodeScanner),
    TRAINING("training", R.string.nav_training, Icons.Rounded.FitnessCenter)
}

@Composable
fun PoangkollenApp(
    viewModel: PoangkollenViewModel
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val todayUiState by viewModel.todayUiState.collectAsState()
    val scannerUiState by viewModel.scannerUiState.collectAsState()
    val trainingUiState by viewModel.trainingUiState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { messageResId ->
            snackbarHostState.showSnackbar(context.getString(messageResId))
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                PoangkollenDestination.entries.forEach { destination ->
                    val label = stringResource(destination.labelRes)
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = label
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = PoangkollenDestination.TODAY.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(PoangkollenDestination.TODAY.route) {
                TodayScreen(
                    uiState = todayUiState,
                    onAddManualFood = viewModel::addManualFood,
                    onDeleteFoodEntry = viewModel::deleteFoodEntry,
                    onUpdateBudget = viewModel::updateBudget
                )
            }
            composable(PoangkollenDestination.SCAN.route) {
                ScannerScreen(
                    scannerUiState = scannerUiState,
                    onBarcodeScanned = viewModel::onBarcodeScanned,
                    onLogScannedFood = viewModel::logScannedFood,
                    onDismissResult = viewModel::dismissScannerResult,
                    onRetryLookup = viewModel::retryBarcodeLookup,
                    onAddManualFood = viewModel::addManualFood
                )
            }
            composable(PoangkollenDestination.TRAINING.route) {
                TrainingScreen(
                    uiState = trainingUiState,
                    onLogPresetActivity = viewModel::logPresetActivity,
                    onLogCustomCalories = viewModel::logCustomCalorieActivity,
                    onDeleteActivityEntry = viewModel::deleteActivityEntry
                )
            }
        }
    }
}
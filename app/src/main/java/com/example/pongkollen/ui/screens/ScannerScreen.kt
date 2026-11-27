package com.example.pongkollen.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.pongkollen.R
import com.example.pongkollen.data.local.entity.CachedProductEntity
import com.example.pongkollen.ui.components.ManualFoodDialog
import com.example.pongkollen.ui.components.StoreCheckBottomSheet
import com.example.pongkollen.ui.scanner.BarcodeCameraPreview
import com.example.pongkollen.ui.viewmodel.ScannerUiState

@Composable
fun ScannerScreen(
    scannerUiState: ScannerUiState,
    onBarcodeScanned: (String) -> Unit,
    onLogScannedFood: (CachedProductEntity, Double) -> Unit,
    onDismissResult: () -> Unit,
    onRetryLookup: (String) -> Unit,
    onAddManualFood: (
        nameSv: String,
        barcode: String?,
        kcal: Double,
        saturatedFat: Double,
        sugar: Double,
        protein: Double,
        fiber: Double,
        grams: Double
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var manualDialogBarcode by remember { mutableStateOf<String?>(null) }
    var showManualFoodDialog by remember { mutableStateOf(false) }
    var showBarcodeInputDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val shouldScan = hasCameraPermission &&
            scannerUiState is ScannerUiState.Scanning &&
            !showManualFoodDialog &&
            !showBarcodeInputDialog

    Box(modifier = modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            BarcodeCameraPreview(
                shouldScan = shouldScan,
                onBarcodeDetected = onBarcodeScanned,
                modifier = Modifier.fillMaxSize()
            )

            // Scanner framing overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.scanner_store_check),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.scanner_aim_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Target reticle box
                Surface(
                    modifier = Modifier
                        .width(270.dp)
                        .height(155.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                ) {}

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { showBarcodeInputDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(stringResource(R.string.scanner_enter_barcode))
                    }

                    FilledTonalButton(
                        onClick = {
                            manualDialogBarcode = null
                            showManualFoodDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(stringResource(R.string.action_add_manually))
                    }
                }
            }
        } else {
            CameraPermissionFallback(
                onRequestPermission = {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onEnterBarcode = { showBarcodeInputDialog = true }
            )
        }
    }

    if (scannerUiState !is ScannerUiState.Scanning && !showManualFoodDialog) {
        StoreCheckBottomSheet(
            state = scannerUiState,
            onDismiss = onDismissResult,
            onLogFood = onLogScannedFood,
            onOpenManualAdd = { barcode ->
                manualDialogBarcode = barcode
                showManualFoodDialog = true
            },
            onRetryLookup = onRetryLookup
        )
    }

    if (showManualFoodDialog) {
        ManualFoodDialog(
            initialBarcode = manualDialogBarcode,
            onDismiss = {
                showManualFoodDialog = false
                manualDialogBarcode = null
                onDismissResult()
            },
            onConfirm = { name, barcode, kcal, satFat, sugar, protein, fiber, grams ->
                onAddManualFood(name, barcode, kcal, satFat, sugar, protein, fiber, grams)
                showManualFoodDialog = false
                manualDialogBarcode = null
            }
        )
    }

    if (showBarcodeInputDialog) {
        ManualBarcodeLookupDialog(
            onDismiss = { showBarcodeInputDialog = false },
            onSearch = { barcode ->
                showBarcodeInputDialog = false
                onBarcodeScanned(barcode)
            }
        )
    }
}

@Composable
private fun CameraPermissionFallback(
    onRequestPermission: () -> Unit,
    onEnterBarcode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.QrCodeScanner,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.scanner_scan_barcode),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.msg_camera_permission_required),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRequestPermission) {
            Text(stringResource(R.string.action_grant_camera_permission))
        }
        TextButton(onClick = onEnterBarcode) {
            Text(stringResource(R.string.scanner_enter_barcode))
        }
    }
}

@Composable
private fun ManualBarcodeLookupDialog(
    onDismiss: () -> Unit,
    onSearch: (String) -> Unit
) {
    var barcodeText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.scanner_enter_barcode)) },
        text = {
            OutlinedTextField(
                value = barcodeText,
                onValueChange = { input ->
                    barcodeText = input.filter { it.isDigit() }
                },
                label = { Text(stringResource(R.string.scanner_barcode_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSearch(barcodeText) },
                enabled = barcodeText.length >= 6
            ) {
                Text(stringResource(R.string.action_search))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}
package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordHarvestScreen(
    viewModel: AgriTrackViewModel,
    onBack: () -> Unit
) {
    val season = viewModel.currentSeason
    var crop by remember { mutableStateOf(season.cropType.displayName) }
    var date by remember { mutableStateOf("20 April 2027") }
    var unitIsBags by remember { mutableStateOf(true) }
    var bagsCountStr by remember { mutableStateOf("20") }
    var avgWeightStr by remember { mutableStateOf("50") }
    var directKgStr by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    val bags = bagsCountStr.toIntOrNull() ?: 0
    val avgWt = avgWeightStr.toDoubleOrNull() ?: 50.0
    val calculatedKg = if (unitIsBags) bags * avgWt else (directKgStr.toDoubleOrNull() ?: 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Harvest", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = crop,
                onValueChange = { crop = it },
                label = { Text("Crop Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                enabled = !isSaving
            )

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Harvest Date") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                enabled = !isSaving
            )

            Text(text = "Measurement Unit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(
                    onClick = { unitIsBags = true },
                    modifier = Modifier.weight(1f),
                    enabled = !isSaving,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (unitIsBags) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(text = "Bags")
                }
                OutlinedButton(
                    onClick = { unitIsBags = false },
                    modifier = Modifier.weight(1f),
                    enabled = !isSaving,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (!unitIsBags) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(text = "Kilograms (kg)")
                }
            }

            if (unitIsBags) {
                OutlinedTextField(
                    value = bagsCountStr,
                    onValueChange = { bagsCountStr = it },
                    label = { Text("Number of Bags") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true,
                    enabled = !isSaving
                )

                OutlinedTextField(
                    value = avgWeightStr,
                    onValueChange = { avgWeightStr = it },
                    label = { Text("Average Weight per Bag (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true,
                    enabled = !isSaving
                )
            } else {
                OutlinedTextField(
                    value = directKgStr,
                    onValueChange = { directKgStr = it },
                    label = { Text("Total Quantity in Kilograms (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true,
                    enabled = !isSaving
                )
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Calculated Total Harvest:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(text = "${currencyFormat.format(calculatedKg)} kg", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            if (errorMessage.isNotEmpty()) {
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (calculatedKg <= 0) {
                        errorMessage = "Please enter a valid harvest quantity."
                    } else {
                        errorMessage = ""
                        isSaving = true
                        scope.launch {
                            val res = viewModel.addHarvest(
                                crop = crop,
                                date = date,
                                quantityKg = calculatedKg,
                                bagsCount = if (unitIsBags) bags else 0,
                                avgWeight = if (unitIsBags) avgWt else 0.0
                            )
                            isSaving = false
                            if (res.isSuccess) {
                                viewModel.showMessage(FeedbackMessages.HARVEST_SAVED)
                                onBack()
                            } else {
                                errorMessage = FeedbackMessages.SAVE_FAILED
                            }
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text(text = "Save Harvest", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

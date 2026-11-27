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
import com.example.myapplication.model.ExpenseCategory
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: AgriTrackViewModel,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FERTILIZER) }
    var description by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("20 Nov 2026") }
    var quantityStr by remember { mutableStateOf("2") }
    var unit by remember { mutableStateOf("Bags") }
    
    // Land preparation specific fields
    var workersCountStr by remember { mutableStateOf("4") }
    var pricePerWorkerStr by remember { mutableStateOf("25000") }
    
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    // Calculate dynamic amount based on category
    val calculatedAmount = when (selectedCategory) {
        ExpenseCategory.LAND_PREPARATION -> {
            val w = workersCountStr.toIntOrNull() ?: 0
            val p = pricePerWorkerStr.toDoubleOrNull() ?: 0.0
            w * p
        }
        else -> amountStr.toDoubleOrNull() ?: 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Farm Expense", fontWeight = FontWeight.Bold) },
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
            Text(text = "Expense Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            // Category selector grid/chips (No "Other")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpenseCategory.entries.toList().chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { cat ->
                            OutlinedButton(
                                onClick = { 
                                    selectedCategory = cat
                                    if (cat == ExpenseCategory.LAND_PREPARATION && description.isBlank()) {
                                        description = "Land clearing & ridging"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = !isSaving,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selectedCategory == cat) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(text = cat.displayName, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description / Notes") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                enabled = !isSaving
            )

            // Dynamic fields per category
            when (selectedCategory) {
                ExpenseCategory.LAND_PREPARATION -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = workersCountStr,
                            onValueChange = { workersCountStr = it },
                            label = { Text("Number of Workers") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                            enabled = !isSaving
                        )
                        OutlinedTextField(
                            value = pricePerWorkerStr,
                            onValueChange = { pricePerWorkerStr = it },
                            label = { Text("Price per Person (MWK)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                            enabled = !isSaving
                        )
                    }
                }
                ExpenseCategory.SEEDS, ExpenseCategory.FERTILIZER, ExpenseCategory.PESTICIDES -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = quantityStr,
                            onValueChange = { quantityStr = it },
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                            enabled = !isSaving
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unit (bags/kg/packets)") },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            singleLine = true,
                            enabled = !isSaving
                        )
                    }
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Total Amount in MWK") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        singleLine = true,
                        enabled = !isSaving
                    )
                }
                else -> {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Total Amount in MWK") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        singleLine = true,
                        enabled = !isSaving
                    )
                }
            }

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                singleLine = true,
                enabled = !isSaving
            )

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Expense Summary Preview:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Category: ${selectedCategory.displayName} | Total: MWK ${currencyFormat.format(calculatedAmount)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (selectedCategory == ExpenseCategory.LAND_PREPARATION) {
                        val w = workersCountStr.toIntOrNull() ?: 0
                        val p = pricePerWorkerStr.toDoubleOrNull() ?: 0.0
                        Text(text = "$w workers × MWK ${currencyFormat.format(p)} per person", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (errorMessage.isNotEmpty()) {
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (description.isBlank() || calculatedAmount <= 0) {
                        errorMessage = "Please enter a description and valid amount."
                    } else {
                        errorMessage = ""
                        isSaving = true
                        val q = quantityStr.toDoubleOrNull()
                        val workers = if (selectedCategory == ExpenseCategory.LAND_PREPARATION) workersCountStr.toIntOrNull() else null
                        val pWorker = if (selectedCategory == ExpenseCategory.LAND_PREPARATION) pricePerWorkerStr.toDoubleOrNull() else null
                        scope.launch {
                            val res = viewModel.addExpense(
                                category = selectedCategory,
                                description = description,
                                amount = calculatedAmount,
                                date = date,
                                quantity = if (selectedCategory != ExpenseCategory.LAND_PREPARATION) q else null,
                                unit = if (selectedCategory != ExpenseCategory.LAND_PREPARATION) unit else null,
                                workersCount = workers,
                                pricePerWorker = pWorker
                            )
                            isSaving = false
                            if (res.isSuccess) {
                                viewModel.showMessage(FeedbackMessages.RECORD_SAVED)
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
                    Text(text = "Save Expense", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

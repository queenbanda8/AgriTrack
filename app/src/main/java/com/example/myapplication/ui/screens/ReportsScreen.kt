package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.ExpenseCategory
import com.example.myapplication.ui.AgriTrackViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: AgriTrackViewModel,
    onBack: (() -> Unit)? = null
) {
    val season = viewModel.currentSeason
    val totalCost = viewModel.totalCostForCurrentSeason
    val totalIncome = viewModel.totalIncomeForCurrentSeason
    val profit = viewModel.profitForCurrentSeason
    val totalHarvest = viewModel.totalHarvestKg
    val totalSold = viewModel.totalSoldKg
    val remaining = viewModel.remainingKg

    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)
    val expenses = viewModel.currentSeasonExpenses

    val categoryBreakdown = ExpenseCategory.entries.associateWith { cat ->
        expenses.filter { it.category == cat }.sumOf { it.amount }
    }.filter { it.value > 0.0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Season Financial Summary", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Season Title Badge
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = season.seasonName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Farm: ${season.farmName} | Crop: ${season.cropType.displayName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Financial Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Profit & Loss Calculation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Total Income:")
                        Text(text = "MWK ${currencyFormat.format(totalIncome)}", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "minus Total Expenses:")
                        Text(text = "MWK ${currencyFormat.format(totalCost)}", fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = if (profit >= 0) "Net Profit:" else "Net Loss:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "MWK ${currencyFormat.format(abs(profit))}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (profit >= 0) MaterialTheme.colorScheme.primary else Color(0xFFC62828)
                        )
                    }
                }
            }

            // Expense Breakdown
            Text(text = "Expense Breakdown (Where money went)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (categoryBreakdown.isEmpty()) {
                        Text(text = "No expenses recorded.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        categoryBreakdown.forEach { (cat, amount) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = cat.displayName)
                                Text(text = "MWK ${currencyFormat.format(amount)}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Production Summary
            Text(text = "Production Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Total Harvest:")
                        Text(text = "${currencyFormat.format(totalHarvest)} kg", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Total Sold:")
                        Text(text = "${currencyFormat.format(totalSold)} kg", fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Quantity Remaining:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "${currencyFormat.format(remaining)} kg", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Past Season Comparison
            Text(text = "Past Season Comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Comparison across seasons:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    viewModel.seasons.forEach { s ->
                        val cost = viewModel.expenses.filter { it.seasonId == s.id }.sumOf { it.amount }
                        val inc = viewModel.sales.filter { it.seasonId == s.id }.sumOf { it.totalIncome }
                        val prof = inc - cost
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = s.seasonName, fontWeight = FontWeight.Bold)
                            Text(text = "Profit: MWK ${currencyFormat.format(prof)}", color = if (prof >= 0) MaterialTheme.colorScheme.primary else Color(0xFFC62828))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

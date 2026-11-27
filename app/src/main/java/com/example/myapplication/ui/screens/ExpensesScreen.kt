package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.SyncStatus
import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseCategory
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.components.PendingSyncMarker
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    viewModel: AgriTrackViewModel,
    onBack: () -> Unit,
    onNavigateToAddExpense: () -> Unit
) {
    val expenses = viewModel.currentSeasonExpenses
    val totalExpenses = viewModel.totalCostForCurrentSeason
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var isDeleting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val breakdown = ExpenseCategory.entries.associateWith { cat ->
        expenses.filter { it.category == cat }.sumOf { it.amount }
    }.filter { it.value > 0.0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Farm Expenses", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddExpense) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { padding ->
        if (expenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(text = "No expenses recorded yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No expenses recorded yet. Tap Add to record your first expense.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateToAddExpense, modifier = Modifier.height(48.dp)) {
                        Text(text = "Add Expense")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Total Expenses", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "MWK ${currencyFormat.format(totalExpenses)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    Text(text = "Category Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(breakdown.entries.toList()) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = entry.key.displayName, fontWeight = FontWeight.SemiBold)
                            Text(text = "MWK ${currencyFormat.format(entry.value)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Expense History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(expenses) { exp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = exp.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(text = "•", style = MaterialTheme.typography.labelSmall)
                                    Text(text = exp.category.displayName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    if (exp.syncStatus != SyncStatus.SYNCED) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        PendingSyncMarker()
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = exp.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (exp.quantity != null && exp.unit != null) {
                                    Text(text = "Qty: ${exp.quantity} ${exp.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "MWK ${currencyFormat.format(exp.amount)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { expenseToDelete = exp }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (expenseToDelete != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) expenseToDelete = null },
            title = { Text("Delete record?") },
            text = { Text("Are you sure you want to delete this expense? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        expenseToDelete?.let { exp ->
                            isDeleting = true
                            scope.launch {
                                val res = viewModel.deleteExpense(exp.id)
                                isDeleting = false
                                if (res.isSuccess) {
                                    viewModel.showMessage(FeedbackMessages.RECORD_DELETED)
                                    expenseToDelete = null
                                } else {
                                    viewModel.showMessage(FeedbackMessages.DELETE_FAILED)
                                }
                            }
                        }
                    },
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onError, strokeWidth = 2.dp)
                    } else {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }, enabled = !isDeleting) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpensesScreenPreview() {
    MyApplicationTheme {
        ExpensesScreen(viewModel = AgriTrackViewModel(), onBack = {}, onNavigateToAddExpense = {})
    }
}

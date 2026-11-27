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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.SyncStatus
import com.example.myapplication.model.SaleRecord
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.components.PendingSyncMarker
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    viewModel: AgriTrackViewModel,
    onBack: () -> Unit,
    onNavigateToRecordSale: () -> Unit
) {
    val sales = viewModel.currentSeasonSales
    val totalIncome = viewModel.totalIncomeForCurrentSeason
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    var saleToDelete by remember { mutableStateOf<SaleRecord?>(null) }
    var isDeleting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crop Sales & Income", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToRecordSale) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Record Sale")
            }
        }
    ) { padding ->
        if (sales.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(text = "No sales recorded yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No sales recorded yet. Tap Add to record your first crop sale.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateToRecordSale, modifier = Modifier.height(48.dp)) {
                        Text(text = "Add Sale")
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
                            Text(text = "Total Income", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "MWK ${currencyFormat.format(totalIncome)}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    Text(text = "Sales History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(sales) { sale ->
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
                                    Text(text = sale.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    if (sale.syncStatus != SyncStatus.SYNCED) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        PendingSyncMarker()
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "${currencyFormat.format(sale.quantitySoldKg)} kg sold", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Price: MWK ${currencyFormat.format(sale.pricePerUnit)} per kg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Total: MWK ${currencyFormat.format(sale.totalIncome)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { saleToDelete = sale }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (saleToDelete != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) saleToDelete = null },
            title = { Text("Delete record?") },
            text = { Text("Are you sure you want to delete this sale? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        saleToDelete?.let { sale ->
                            isDeleting = true
                            scope.launch {
                                val res = viewModel.deleteSale(sale.id)
                                isDeleting = false
                                if (res.isSuccess) {
                                    viewModel.showMessage(FeedbackMessages.RECORD_DELETED)
                                    saleToDelete = null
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
                TextButton(onClick = { saleToDelete = null }, enabled = !isDeleting) {
                    Text("Cancel")
                }
            }
        )
    }
}

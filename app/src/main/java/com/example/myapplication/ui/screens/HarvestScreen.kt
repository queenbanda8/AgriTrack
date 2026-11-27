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
import com.example.myapplication.model.HarvestRecord
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.components.PendingSyncMarker
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HarvestScreen(
    viewModel: AgriTrackViewModel,
    onBack: () -> Unit,
    onNavigateToRecordHarvest: () -> Unit
) {
    val harvests = viewModel.currentSeasonHarvests
    val totalHarvestKg = viewModel.totalHarvestKg
    val totalBags = harvests.sumOf { it.bagsCount }
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    var harvestToDelete by remember { mutableStateOf<HarvestRecord?>(null) }
    var isDeleting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Harvest Records", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToRecordHarvest) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Record Harvest")
            }
        }
    ) { padding ->
        if (harvests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(text = "No harvest records yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No harvest records yet. Tap Add to record your first harvest.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateToRecordHarvest, modifier = Modifier.height(48.dp)) {
                        Text(text = "Add Harvest")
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Total Harvest", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "${currencyFormat.format(totalHarvestKg)} kg", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = "Total Bags", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "$totalBags bags", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Text(text = "Harvest History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(harvests) { har ->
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
                                    Text(text = har.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    if (har.syncStatus != SyncStatus.SYNCED) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        PendingSyncMarker()
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "${har.crop} Harvest", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Quantity: ${currencyFormat.format(har.quantityKg)} kg (${har.bagsCount} bags @ ${har.avgWeightPerBag}kg)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { harvestToDelete = har }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (harvestToDelete != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) harvestToDelete = null },
            title = { Text("Delete record?") },
            text = { Text("Are you sure you want to delete this harvest? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        harvestToDelete?.let { har ->
                            isDeleting = true
                            scope.launch {
                                val res = viewModel.deleteHarvest(har.id)
                                isDeleting = false
                                if (res.isSuccess) {
                                    viewModel.showMessage(FeedbackMessages.RECORD_DELETED)
                                    harvestToDelete = null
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
                TextButton(onClick = { harvestToDelete = null }, enabled = !isDeleting) {
                    Text("Cancel")
                }
            }
        )
    }
}

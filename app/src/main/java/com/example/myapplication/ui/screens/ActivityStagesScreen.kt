package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.utils.ActivityStage
import com.example.myapplication.ui.utils.CropStages
import com.example.myapplication.ui.utils.SeasonCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityStagesScreen(
    viewModel: AgriTrackViewModel,
    seasonId: String,
    onBack: () -> Unit,
    onSelectStage: (ActivityStage) -> Unit
) {
    val season = viewModel.seasons.find { it.id == seasonId } ?: viewModel.currentSeason
    val cropName = season.cropType.displayName
    val stages = if (cropName.equals("Rice", true)) CropStages.riceStages else CropStages.maizeStages
    
    val seasonExpenses = viewModel.expenses.filter { it.seasonId == seasonId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$cropName Farming Stages", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Select a stage to record activities & expenses:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(stages) { stage ->
                val stageExpenses = seasonExpenses.filter { 
                    it.description.contains(stage.title, true) || 
                    (it.category.displayName.equals(stage.category, true) && it.description.contains(stage.title, true))
                }
                val count = stageExpenses.size
                val totalCost = stageExpenses.sumOf { it.amount }
                val statusText = if (count == 0) "No records yet" else "$count record(s)"

                Card(
                    onClick = { onSelectStage(stage) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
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
                            Text(
                                text = stage.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Category: [${stage.category}]",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (totalCost > 0) {
                                    Text(
                                        text = SeasonCalculator.formatMwk(totalCost),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

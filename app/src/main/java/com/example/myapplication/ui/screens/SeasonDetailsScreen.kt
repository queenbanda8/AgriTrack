package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.components.SyncIndicatorHeader
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonDetailsScreen(
    viewModel: AgriTrackViewModel,
    seasonId: String,
    onBack: () -> Unit,
    onNavigateToActivityStages: () -> Unit,
    onNavigateToHarvest: () -> Unit,
    onNavigateToSales: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    val season = viewModel.seasons.find { it.id == seasonId } ?: viewModel.currentSeason
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    val seasonExpenses = viewModel.expenses.filter { it.seasonId == seasonId }
    val seasonSales = viewModel.sales.filter { it.seasonId == seasonId }
    val seasonHarvests = viewModel.harvests.filter { it.seasonId == seasonId }

    val totalCost = seasonExpenses.sumOf { it.amount }
    val totalIncome = seasonSales.sumOf { it.totalIncome }
    val profit = totalIncome - totalCost
    val totalHarvest = seasonHarvests.sumOf { it.quantityKg }
    val hasHarvest = seasonHarvests.isNotEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(season.seasonName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Seasons")
                    }
                },
                actions = {
                    SyncIndicatorHeader(snackbarHostState = snackbarHostState)
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Farm Details card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Farm: ${season.farmName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Location: ${season.farmLocation} | Size: ${season.farmSize} hectares", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "Crop: ${season.cropType.displayName} | Started: ${season.startDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Financial Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Season Financial Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = "Total Cost", style = MaterialTheme.typography.bodySmall)
                            Text(text = "MWK ${currencyFormat.format(totalCost)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Total Income", style = MaterialTheme.typography.bodySmall)
                            Text(text = "MWK ${currencyFormat.format(totalIncome)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(text = if (profit >= 0) "Profit" else "Loss", fontWeight = FontWeight.Bold)
                            Text(text = "MWK ${currencyFormat.format(abs(profit))}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = if (profit >= 0) MaterialTheme.colorScheme.primary else Color(0xFFC62828))
                        }
                        Surface(shape = MaterialTheme.shapes.small, color = if (profit >= 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)) {
                            Text(text = if (profit >= 0) "Profitable" else "In Loss", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = if (profit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Season Stages Checklist
            Text(text = "Season Stages Checklist", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            val activityCount = seasonExpenses.size
            val harvestCount = seasonHarvests.size
            val salesCount = seasonSales.size

            StageChecklistCard(
                stageNumber = "Stage 1",
                title = "Add Farm Activity",
                status = if (activityCount == 0) "No records yet" else "$activityCount record(s)",
                amountText = if (totalCost > 0) "MWK ${currencyFormat.format(totalCost)}" else null,
                icon = Icons.Default.Agriculture,
                isLocked = false,
                onClick = onNavigateToActivityStages
            )

            StageChecklistCard(
                stageNumber = "Stage 2",
                title = "Record Harvest",
                status = if (harvestCount == 0) "No records yet" else "$harvestCount record(s)",
                amountText = if (totalHarvest > 0) "${currencyFormat.format(totalHarvest)} kg" else null,
                icon = Icons.Default.Inventory,
                isLocked = false,
                onClick = onNavigateToHarvest
            )

            StageChecklistCard(
                stageNumber = "Stage 3",
                title = "Record Sales",
                status = if (!hasHarvest) "LOCKED (Record harvest first)" else if (salesCount == 0) "No sales yet" else "$salesCount sale(s)",
                amountText = if (totalIncome > 0) "MWK ${currencyFormat.format(totalIncome)}" else null,
                icon = Icons.Default.PointOfSale,
                isLocked = !hasHarvest,
                onClick = {
                    if (hasHarvest) {
                        onNavigateToSales()
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Record your harvest first")
                        }
                    }
                }
            )

            StageChecklistCard(
                stageNumber = "Stage 4",
                title = "Season Summary",
                status = "Financial & production report",
                amountText = "View Report",
                icon = Icons.Default.Assessment,
                isLocked = false,
                onClick = onNavigateToReports
            )
        }
    }
}

@Composable
fun StageChecklistCard(
    stageNumber: String,
    title: String,
    status: String,
    amountText: String?,
    icon: ImageVector,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isLocked) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else icon,
                            contentDescription = null,
                            tint = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Badge { Text(text = stageNumber) }
                        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (amountText != null) {
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

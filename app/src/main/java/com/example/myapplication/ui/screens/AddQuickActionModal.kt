package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuickActionModal(
    onDismiss: () -> Unit,
    onNavigateToAddExpense: () -> Unit,
    onNavigateToAddActivity: () -> Unit,
    onNavigateToRecordHarvest: () -> Unit,
    onNavigateToRecordSale: () -> Unit,
    onNavigateToCreateSeason: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            ActionRowItem(
                icon = Icons.Default.Receipt,
                title = "Add Farm Expense",
                subtitle = "Record fertilizer, seeds, labour, etc.",
                onClick = { onDismiss(); onNavigateToAddExpense() }
            )

            ActionRowItem(
                icon = Icons.Default.Agriculture,
                title = "Add Farming Activity",
                subtitle = "Record land prep, weeding, spraying",
                onClick = { onDismiss(); onNavigateToAddActivity() }
            )

            ActionRowItem(
                icon = Icons.Default.Inventory,
                title = "Record Harvest",
                subtitle = "Track harvested crop quantities",
                onClick = { onDismiss(); onNavigateToRecordHarvest() }
            )

            ActionRowItem(
                icon = Icons.Default.PointOfSale,
                title = "Record Crop Sale",
                subtitle = "Record buyer purchases and income",
                onClick = { onDismiss(); onNavigateToRecordSale() }
            )

            ActionRowItem(
                icon = Icons.Default.Eco,
                title = "Create New Season",
                subtitle = "Start a new farming season",
                onClick = { onDismiss(); onNavigateToCreateSeason() }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ActionRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.AgriTrackViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    viewModel: AgriTrackViewModel,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How Can We Help?", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HelpCard(
                question = "How do I create a season?",
                answer = "Go to the Seasons tab at the bottom, tap the '+' button, enter your farm name, location, size, and select whether you are growing Maize or Rice."
            )
            HelpCard(
                question = "How do I add an expense?",
                answer = "Tap 'Add Expense' from the dashboard or season details, select the category (e.g. Fertilizer, Seeds, Labour), enter the amount in MWK, and save."
            )
            HelpCard(
                question = "How do I record my harvest?",
                answer = "Go to Harvest and record your total harvest in kilograms or bags. AgriTrack will automatically calculate total kilograms."
            )
            HelpCard(
                question = "How do I record a sale?",
                answer = "Record your crop sales by entering quantity sold and price per kg. AgriTrack automatically calculates total income."
            )
            HelpCard(
                question = "How is profit calculated?",
                answer = "Profit = Total Income from Sales minus Total Farming Expenses. If expenses are higher than income, it shows as a loss."
            )
        }
    }
}

@Composable
fun HelpCard(question: String, answer: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

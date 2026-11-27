package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.local.SyncStatus
import com.example.myapplication.model.CropType
import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseCategory
import com.example.myapplication.ui.AgriTrackViewModel
import com.example.myapplication.ui.components.PendingSyncMarker
import com.example.myapplication.ui.utils.ActivityStage
import com.example.myapplication.ui.utils.DateUtils
import com.example.myapplication.ui.utils.FeedbackMessages
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StageRecordsScreen(
    viewModel: AgriTrackViewModel,
    seasonId: String,
    stage: ActivityStage,
    onBack: () -> Unit
) {
    val season = viewModel.seasons.find { it.id == seasonId } ?: viewModel.currentSeason
    val isRice = season.cropType == CropType.RICE
    val titleLower = stage.title.lowercase()

    val seasonExpenses = viewModel.expenses.filter { it.seasonId == seasonId }
    val stageExpenses = seasonExpenses.filter {
        it.description.contains(stage.title, true) || it.category.displayName.equals(stage.category, true)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var addMode by remember { mutableStateOf("LABOUR") } // "LABOUR", "MATERIAL", or "CHOOSE"
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var isDeleting by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Determine allowed labour options for this stage
    val allowedLabourTypes = when {
        isRice -> {
            when {
                titleLower.contains("puddling") || titleLower.contains("land preparation") -> listOf("Manual labour", "Tractor")
                titleLower.contains("transport") -> listOf("Manual labour", "Pickup", "Truck")
                else -> listOf("Manual labour")
            }
        }
        else -> { // Maize
            when {
                titleLower.contains("land preparation") -> listOf("Manual labour", "Tractor")
                titleLower.contains("planting") -> listOf("Manual labour", "Tractor")
                titleLower.contains("transport") -> listOf("Manual labour", "Pickup", "Truck")
                else -> listOf("Manual labour")
            }
        }
    }

    // Labour Form state
    var labourType by remember { mutableStateOf(allowedLabourTypes.first()) }
    var numberOfPeopleStr by remember { mutableStateOf("2") }
    var amountPerPersonStr by remember { mutableStateOf("5000") }
    var tractorAmountStr by remember { mutableStateOf("50000") }
    var numberOfPickupsStr by remember { mutableStateOf("1") }
    var costPerPickupStr by remember { mutableStateOf("25000") }
    var numberOfTonsStr by remember { mutableStateOf("2.5") }
    var costPerTonStr by remember { mutableStateOf("15000") }

    var labourDate by remember { mutableStateOf("25 Nov 2026") }
    var labourNote by remember { mutableStateOf(stage.title) }

    // Material Form state
    var materialItem by remember { mutableStateOf(stage.title) }
    var materialQtyStr by remember { mutableStateOf("2") }
    var materialUnit by remember { mutableStateOf("Bags") }
    var materialCostStr by remember { mutableStateOf("50000") }
    var materialDate by remember { mutableStateOf("25 Nov 2026") }
    var materialNote by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currencyFormat = NumberFormat.getNumberInstance(Locale.US)

    val isFertilizerOrPest = titleLower.contains("fertilizer") || titleLower.contains("pest") || titleLower.contains("disease")
    val isPlantingOrNursery = titleLower.contains("planting") || titleLower.contains("nursery")

    val initialMode = when {
        isFertilizerOrPest -> "CHOOSE"
        isPlantingOrNursery -> "CHOOSE"
        else -> "LABOUR"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stage.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                labourType = allowedLabourTypes.first()
                addMode = initialMode
                errorMessage = ""
                showAddDialog = true
            }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Record")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Category: [${stage.category}]", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    val total = stageExpenses.sumOf { it.amount }
                    Text(text = "Total Cost: MWK ${currencyFormat.format(total)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (stageExpenses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "No records added for this stage yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = {
                            labourType = allowedLabourTypes.first()
                            addMode = initialMode
                            errorMessage = ""
                            showAddDialog = true
                        }) {
                            Text(text = "Add First Record")
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(stageExpenses) { exp ->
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
                                        if (exp.syncStatus != SyncStatus.SYNCED) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            PendingSyncMarker()
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = exp.description, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (exp.labourType != null) {
                                        Text(text = "Labour: ${exp.labourType}" + if (exp.numberOfPeople != null) " (${exp.numberOfPeople} people)" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else if (exp.quantity != null && exp.unit != null) {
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

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { if (!isSaving) showAddDialog = false },
                title = { Text(if ((isFertilizerOrPest || isPlantingOrNursery) && addMode == "CHOOSE") "Select Record Type" else "Add Stage Record") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isFertilizerOrPest && addMode == "CHOOSE") {
                            Button(onClick = { addMode = "MATERIAL"; errorMessage = "" }, modifier = Modifier.fillMaxWidth()) {
                                Text("Add fertilizer record")
                            }
                            Button(onClick = { addMode = "LABOUR"; errorMessage = "" }, modifier = Modifier.fillMaxWidth()) {
                                Text("Add labour record")
                            }
                        } else if (isPlantingOrNursery && addMode == "CHOOSE") {
                            Button(onClick = { addMode = "MATERIAL"; errorMessage = "" }, modifier = Modifier.fillMaxWidth()) {
                                Text("Seed")
                            }
                            Button(onClick = { addMode = "LABOUR"; errorMessage = "" }, modifier = Modifier.fillMaxWidth()) {
                                Text("Planting labour")
                            }
                        } else {
                            if (isFertilizerOrPest || isPlantingOrNursery) {
                                TextButton(onClick = { addMode = "CHOOSE"; errorMessage = "" }) {
                                    Text("← Back to choices")
                                }
                            }

                            if (addMode == "LABOUR") {
                                // FORM TYPE 1: LABOUR FORM
                                if (allowedLabourTypes.size > 1) {
                                    var labourExpanded by remember { mutableStateOf(false) }
                                    ExposedDropdownMenuBox(
                                        expanded = labourExpanded,
                                        onExpandedChange = { labourExpanded = !labourExpanded },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = labourType,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Labour") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = labourExpanded) },
                                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true).fillMaxWidth()
                                        )
                                        ExposedDropdownMenu(
                                            expanded = labourExpanded,
                                            onDismissRequest = { labourExpanded = false }
                                        ) {
                                            allowedLabourTypes.forEach { lType ->
                                                DropdownMenuItem(text = { Text(lType) }, onClick = { labourType = lType; labourExpanded = false })
                                            }
                                        }
                                    }
                                }

                                when (labourType) {
                                    "Manual labour" -> {
                                        OutlinedTextField(
                                            value = numberOfPeopleStr,
                                            onValueChange = { numberOfPeopleStr = it; errorMessage = "" },
                                            label = { Text("Number of people") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = amountPerPersonStr,
                                            onValueChange = { amountPerPersonStr = it; errorMessage = "" },
                                            label = { Text("Amount paid per person (MWK)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        val people = numberOfPeopleStr.toIntOrNull() ?: 0
                                        val amtPerPers = amountPerPersonStr.toDoubleOrNull() ?: 0.0
                                        val liveTotal = people * amtPerPers
                                        Text(text = "Total: MWK ${currencyFormat.format(liveTotal)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    "Tractor" -> {
                                        OutlinedTextField(
                                            value = tractorAmountStr,
                                            onValueChange = { tractorAmountStr = it; errorMessage = "" },
                                            label = { Text("Amount paid (MWK)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                    }
                                    "Pickup" -> {
                                        OutlinedTextField(
                                            value = numberOfPickupsStr,
                                            onValueChange = { numberOfPickupsStr = it; errorMessage = "" },
                                            label = { Text("Number of pickups") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = costPerPickupStr,
                                            onValueChange = { costPerPickupStr = it; errorMessage = "" },
                                            label = { Text("Cost per pickup (MWK)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        val pickups = numberOfPickupsStr.toIntOrNull() ?: 0
                                        val costPkup = costPerPickupStr.toDoubleOrNull() ?: 0.0
                                        val liveTotal = pickups * costPkup
                                        Text(text = "Total: MWK ${currencyFormat.format(liveTotal)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    "Truck" -> {
                                        OutlinedTextField(
                                            value = numberOfTonsStr,
                                            onValueChange = { numberOfTonsStr = it; errorMessage = "" },
                                            label = { Text("Number of tons") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = costPerTonStr,
                                            onValueChange = { costPerTonStr = it; errorMessage = "" },
                                            label = { Text("Cost per ton (MWK)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        val tons = numberOfTonsStr.toDoubleOrNull() ?: 0.0
                                        val costTn = costPerTonStr.toDoubleOrNull() ?: 0.0
                                        val liveTotal = tons * costTn
                                        Text(text = "Total: MWK ${currencyFormat.format(liveTotal)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                OutlinedTextField(
                                    value = labourDate,
                                    onValueChange = { labourDate = it },
                                    label = { Text("Date") },
                                    trailingIcon = {
                                        IconButton(onClick = { DateUtils.showDatePicker(context) { labourDate = it } }) {
                                            Icon(imageVector = Icons.Default.DateRange, contentDescription = "Select Date")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    enabled = false
                                )
                                OutlinedTextField(
                                    value = labourNote,
                                    onValueChange = { labourNote = it },
                                    label = { Text("Note (optional)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                            } else {
                                // FORM TYPE 2: MATERIAL FORM
                                OutlinedTextField(
                                    value = materialItem,
                                    onValueChange = { materialItem = it; errorMessage = "" },
                                    label = { Text("Item / Description") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = materialQtyStr,
                                        onValueChange = { materialQtyStr = it; errorMessage = "" },
                                        label = { Text("Quantity") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = materialUnit,
                                        onValueChange = { materialUnit = it },
                                        label = { Text("Unit") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                OutlinedTextField(
                                    value = materialCostStr,
                                    onValueChange = { materialCostStr = it; errorMessage = "" },
                                    label = { Text("Total Cost (MWK)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = materialDate,
                                    onValueChange = { materialDate = it },
                                    label = { Text("Date") },
                                    trailingIcon = {
                                        IconButton(onClick = { DateUtils.showDatePicker(context) { materialDate = it } }) {
                                            Icon(imageVector = Icons.Default.DateRange, contentDescription = "Select Date")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    enabled = false
                                )
                                OutlinedTextField(
                                    value = materialNote,
                                    onValueChange = { materialNote = it },
                                    label = { Text("Note (optional)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }
                        }

                        if (errorMessage.isNotEmpty()) {
                            Text(text = errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    if (!((isFertilizerOrPest || isPlantingOrNursery) && addMode == "CHOOSE")) {
                        Button(
                            onClick = {
                                if (addMode == "LABOUR") {
                                    when (labourType) {
                                        "Manual labour" -> {
                                            val people = numberOfPeopleStr.toIntOrNull()
                                            val amt = amountPerPersonStr.toDoubleOrNull()
                                            if (people == null || people < 1) {
                                                errorMessage = "Enter the number of people"
                                            } else if (amt == null || amt <= 0) {
                                                errorMessage = "Enter a valid amount paid"
                                            } else {
                                                errorMessage = ""
                                                isSaving = true
                                                scope.launch {
                                                    val catEnum = ExpenseCategory.entries.find { it.displayName.equals(stage.category, true) } ?: ExpenseCategory.LABOUR
                                                    val totalCost = people * amt
                                                    val res = viewModel.addExpense(
                                                        category = catEnum,
                                                        description = if (labourNote.isBlank()) stage.title else labourNote,
                                                        amount = totalCost,
                                                        date = labourDate,
                                                        quantity = null,
                                                        unit = null,
                                                        workersCount = people,
                                                        pricePerWorker = amt,
                                                        labourType = "Manual labour",
                                                        numberOfPeople = people,
                                                        amountPerPerson = amt,
                                                        numberOfPickups = null,
                                                        costPerPickup = null,
                                                        numberOfTons = null,
                                                        costPerTon = null
                                                    )
                                                    isSaving = false
                                                    if (res.isSuccess) {
                                                        viewModel.showMessage(FeedbackMessages.RECORD_SAVED)
                                                        showAddDialog = false
                                                    } else {
                                                        errorMessage = FeedbackMessages.SAVE_FAILED
                                                    }
                                                }
                                            }
                                        }
                                        "Tractor" -> {
                                            val tractorAmt = tractorAmountStr.toDoubleOrNull()
                                            if (tractorAmt == null || tractorAmt <= 0) {
                                                errorMessage = "Enter a valid amount paid"
                                            } else {
                                                errorMessage = ""
                                                isSaving = true
                                                scope.launch {
                                                    val catEnum = ExpenseCategory.entries.find { it.displayName.equals(stage.category, true) } ?: ExpenseCategory.LABOUR
                                                    val res = viewModel.addExpense(
                                                        category = catEnum,
                                                        description = if (labourNote.isBlank()) stage.title else labourNote,
                                                        amount = tractorAmt,
                                                        date = labourDate,
                                                        quantity = null,
                                                        unit = null,
                                                        workersCount = null,
                                                        pricePerWorker = null,
                                                        labourType = "Tractor",
                                                        numberOfPeople = null,
                                                        amountPerPerson = null,
                                                        numberOfPickups = null,
                                                        costPerPickup = null,
                                                        numberOfTons = null,
                                                        costPerTon = null
                                                    )
                                                    isSaving = false
                                                    if (res.isSuccess) {
                                                        viewModel.showMessage(FeedbackMessages.RECORD_SAVED)
                                                        showAddDialog = false
                                                    } else {
                                                        errorMessage = FeedbackMessages.SAVE_FAILED
                                                    }
                                                }
                                            }
                                        }
                                        "Pickup" -> {
                                            val pickups = numberOfPickupsStr.toIntOrNull()
                                            val costPkup = costPerPickupStr.toDoubleOrNull()
                                            if (pickups == null || pickups < 1) {
                                                errorMessage = "Enter the number of pickups"
                                            } else if (costPkup == null || costPkup <= 0) {
                                                errorMessage = "Enter a valid cost per pickup"
                                            } else {
                                                errorMessage = ""
                                                isSaving = true
                                                scope.launch {
                                                    val catEnum = ExpenseCategory.entries.find { it.displayName.equals(stage.category, true) } ?: ExpenseCategory.TRANSPORT
                                                    val totalCost = pickups * costPkup
                                                    val res = viewModel.addExpense(
                                                        category = catEnum,
                                                        description = if (labourNote.isBlank()) stage.title else labourNote,
                                                        amount = totalCost,
                                                        date = labourDate,
                                                        quantity = pickups.toDouble(),
                                                        unit = "Pickups",
                                                        workersCount = null,
                                                        pricePerWorker = null,
                                                        labourType = "Pickup",
                                                        numberOfPeople = null,
                                                        amountPerPerson = null,
                                                        numberOfPickups = pickups,
                                                        costPerPickup = costPkup,
                                                        numberOfTons = null,
                                                        costPerTon = null
                                                    )
                                                    isSaving = false
                                                    if (res.isSuccess) {
                                                        viewModel.showMessage(FeedbackMessages.RECORD_SAVED)
                                                        showAddDialog = false
                                                    } else {
                                                        errorMessage = FeedbackMessages.SAVE_FAILED
                                                    }
                                                }
                                            }
                                        }
                                        "Truck" -> {
                                            val tons = numberOfTonsStr.toDoubleOrNull()
                                            val costTn = costPerTonStr.toDoubleOrNull()
                                            if (tons == null || tons <= 0) {
                                                errorMessage = "Enter a valid number of tons"
                                            } else if (costTn == null || costTn <= 0) {
                                                errorMessage = "Enter a valid cost per ton"
                                            } else {
                                                errorMessage = ""
                                                isSaving = true
                                                scope.launch {
                                                    val catEnum = ExpenseCategory.entries.find { it.displayName.equals(stage.category, true) } ?: ExpenseCategory.TRANSPORT
                                                    val totalCost = tons * costTn
                                                    val res = viewModel.addExpense(
                                                        category = catEnum,
                                                        description = if (labourNote.isBlank()) stage.title else labourNote,
                                                        amount = totalCost,
                                                        date = labourDate,
                                                        quantity = tons,
                                                        unit = "Tons",
                                                        workersCount = null,
                                                        pricePerWorker = null,
                                                        labourType = "Truck",
                                                        numberOfPeople = null,
                                                        amountPerPerson = null,
                                                        numberOfPickups = null,
                                                        costPerPickup = null,
                                                        numberOfTons = tons,
                                                        costPerTon = costTn
                                                    )
                                                    isSaving = false
                                                    if (res.isSuccess) {
                                                        viewModel.showMessage(FeedbackMessages.RECORD_SAVED)
                                                        showAddDialog = false
                                                    } else {
                                                        errorMessage = FeedbackMessages.SAVE_FAILED
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Material form
                                    val cost = materialCostStr.toDoubleOrNull()
                                    val qty = materialQtyStr.toDoubleOrNull()
                                    if (materialItem.isBlank() || cost == null || cost <= 0) {
                                        errorMessage = "Enter a description / item name and valid amount"
                                    } else {
                                        errorMessage = ""
                                        isSaving = true
                                        scope.launch {
                                            val catEnum = ExpenseCategory.entries.find { it.displayName.equals(stage.category, true) } ?: ExpenseCategory.FERTILIZER
                                            val res = viewModel.addExpense(
                                                category = catEnum,
                                                description = if (materialNote.isBlank()) materialItem else "$materialItem: $materialNote",
                                                amount = cost,
                                                date = materialDate,
                                                quantity = qty,
                                                unit = materialUnit,
                                                workersCount = null,
                                                pricePerWorker = null,
                                                labourType = null,
                                                numberOfPeople = null,
                                                amountPerPerson = null,
                                                numberOfPickups = null,
                                                costPerPickup = null,
                                                numberOfTons = null,
                                                costPerTon = null
                                            )
                                            isSaving = false
                                            if (res.isSuccess) {
                                                viewModel.showMessage(FeedbackMessages.RECORD_SAVED)
                                                showAddDialog = false
                                            } else {
                                                errorMessage = FeedbackMessages.SAVE_FAILED
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = !isSaving
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Text("Save")
                            }
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }, enabled = !isSaving) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (expenseToDelete != null) {
            AlertDialog(
                onDismissRequest = { if (!isDeleting) expenseToDelete = null },
                title = { Text("Delete record?") },
                text = { Text("Are you sure you want to delete this record? This cannot be undone.") },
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
}

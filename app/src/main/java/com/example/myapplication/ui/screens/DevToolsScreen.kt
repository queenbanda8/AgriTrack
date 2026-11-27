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
import com.example.myapplication.data.AuthRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevToolsScreen(onBack: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val authRepo = AuthRepository()
    val scope = rememberCoroutineScope()
    var statusMessage by remember { mutableStateOf("Ready. Select a test scenario.") }
    var isLoading by remember { mutableStateOf(false) }

    suspend fun wipeUserAndData(phone: String, pass: String) {
        try {
            val email = "$phone@agritrack.app"
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid
            if (uid != null) {
                val userRef = db.collection("users").document(uid)
                val seasons = userRef.collection("seasons").get().await()
                for (sDoc in seasons.documents) {
                    val sRef = sDoc.reference
                    for (col in listOf("expenses", "harvests", "sales")) {
                        val docs = sRef.collection(col).get().await()
                        for (d in docs.documents) {
                            d.reference.delete().await()
                        }
                    }
                    sRef.delete().await()
                }
                userRef.delete().await()
                result.user?.delete()?.await()
            }
        } catch (_: Exception) {
        } finally {
            auth.signOut()
        }
    }

    suspend fun setupFarmerA(phone: String = "0991234567", name: String = "Chikondi Phiri", pass: String = "Password123"): String {
        wipeUserAndData(phone, pass)
        val regResult = authRepo.register(name, phone, pass)
        if (regResult.isFailure) throw regResult.exceptionOrNull() ?: Exception("Failed to create Farmer A")
        val uid = auth.currentUser?.uid ?: throw Exception("Auth failed")
        auth.signOut()
        return uid
    }

    suspend fun setupFarmerB() {
        wipeUserAndData("0881234567", "Password456")
        authRepo.register("Mercy Banda", "0881234567", "Password456")
        auth.signOut()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developer Tools (Test Loader)", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Status: $statusMessage", fontWeight = FontWeight.Bold)
                    if (isLoading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val scenarios: List<Pair<String, suspend () -> Unit>> = listOf(
                "SC_CLEAN" to {
                    wipeUserAndData("0991234567", "Password123")
                    wipeUserAndData("0881234567", "Password456")
                    statusMessage = "SC_CLEAN: Both test accounts wiped."
                },
                "SC_A_NO_SEASONS" to {
                    setupFarmerA()
                    statusMessage = "SC_A_NO_SEASONS: Farmer A created with 0 seasons."
                },
                "SC_TWO_FARMERS" to {
                    val uidA = setupFarmerA()
                    setupFarmerB()
                    val userRef = db.collection("users").document(uidA)
                    userRef.collection("seasons").add(
                        mapOf("seasonName" to "2025/2026", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp(1000, 0))
                    ).await()
                    userRef.collection("seasons").add(
                        mapOf("seasonName" to "2026/2027", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp(2000, 0))
                    ).await()
                    statusMessage = "SC_TWO_FARMERS: Farmer A has 2 seasons, Farmer B exists."
                },
                "SC_SEASON_EMPTY" to {
                    val uidA = setupFarmerA()
                    db.collection("users").document(uidA).collection("seasons").add(
                        mapOf("seasonName" to "2026/2027", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp.now())
                    ).await()
                    statusMessage = "SC_SEASON_EMPTY: Farmer A has 1 empty season."
                },
                "SC_NEXT_SEASON_EMPTY" to {
                    val uidA = setupFarmerA()
                    db.collection("users").document(uidA).collection("seasons").add(
                        mapOf("seasonName" to "2027/2028", "farmName" to "Lakeshore Rice Plot", "location" to "Nkhotakota", "fieldSize" to 3.0, "crop" to "Rice", "createdAt" to Timestamp.now())
                    ).await()
                    statusMessage = "SC_NEXT_SEASON_EMPTY: Farmer A has 1 empty Rice season."
                },
                "SC_HARVEST_500" to {
                    val uidA = setupFarmerA()
                    val sRef = db.collection("users").document(uidA).collection("seasons").add(
                        mapOf("seasonName" to "2026/2027", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp.now())
                    ).await()
                    sRef.collection("harvests").add(
                        mapOf("quantity" to 500.0, "unit" to "Kilograms", "createdAt" to Timestamp.now())
                    ).await()
                    statusMessage = "SC_HARVEST_500: Season with 500kg harvest created."
                },
                "SC_PROFIT" to {
                    val uidA = setupFarmerA()
                    val sRef = db.collection("users").document(uidA).collection("seasons").add(
                        mapOf("seasonName" to "2026/2027", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp.now())
                    ).await()
                    for ((cat, amt) in listOf("Seeds" to 80000.0, "Fertilizer" to 300000.0, "Pesticides" to 100000.0, "Labour" to 250000.0, "Transport" to 70000.0)) {
                        sRef.collection("expenses").add(mapOf("category" to cat, "amount" to amt, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    }
                    sRef.collection("sales").add(mapOf("quantitySold" to 600.0, "unit" to "Kilograms", "pricePerUnit" to 1000.0, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    sRef.collection("sales").add(mapOf("quantitySold" to 400.0, "unit" to "Kilograms", "pricePerUnit" to 1500.0, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    statusMessage = "SC_PROFIT: Profitable season loaded (Cost 800k, Inc 1.2m)."
                },
                "SC_BREAK_EVEN" to {
                    val uidA = setupFarmerA()
                    val sRef = db.collection("users").document(uidA).collection("seasons").add(
                        mapOf("seasonName" to "2026/2027", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp.now())
                    ).await()
                    for ((cat, amt) in listOf("Seeds" to 80000.0, "Fertilizer" to 300000.0, "Pesticides" to 100000.0, "Labour" to 250000.0, "Transport" to 70000.0)) {
                        sRef.collection("expenses").add(mapOf("category" to cat, "amount" to amt, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    }
                    sRef.collection("sales").add(mapOf("quantitySold" to 800.0, "unit" to "Kilograms", "pricePerUnit" to 1000.0, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    statusMessage = "SC_BREAK_EVEN: Break-even season loaded (Cost 800k, Inc 800k)."
                },
                "SC_SUMMARY" to {
                    val uidA = setupFarmerA()
                    val sRef = db.collection("users").document(uidA).collection("seasons").add(
                        mapOf("seasonName" to "2026/2027", "farmName" to "Phiri Family Farm", "location" to "Lilongwe", "fieldSize" to 3.5, "crop" to "Maize", "createdAt" to Timestamp.now())
                    ).await()
                    for ((cat, amt) in listOf("Land Preparation" to 100000.0, "Seeds" to 80000.0, "Fertilizer" to 300000.0, "Labour" to 250000.0, "Transport" to 70000.0)) {
                        sRef.collection("expenses").add(mapOf("category" to cat, "amount" to amt, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    }
                    sRef.collection("harvests").add(mapOf("quantity" to 2500.0, "unit" to "Kilograms", "createdAt" to Timestamp.now())).await()
                    sRef.collection("sales").add(mapOf("quantitySold" to 600.0, "unit" to "Kilograms", "pricePerUnit" to 1000.0, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    sRef.collection("sales").add(mapOf("quantitySold" to 400.0, "unit" to "Kilograms", "pricePerUnit" to 1500.0, "date" to Timestamp.now(), "createdAt" to Timestamp.now())).await()
                    statusMessage = "SC_SUMMARY: Full summary test data loaded."
                }
            )

            for ((title, action) in scenarios) {
                Button(
                    onClick = {
                        isLoading = true
                        statusMessage = "Running $title..."
                        scope.launch(Dispatchers.IO) {
                            try {
                                action()
                                withContext(Dispatchers.Main) {
                                    statusMessage = "$title completed successfully."
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    statusMessage = "Error in $title: ${e.message}"
                                }
                            } finally {
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = title)
                }
            }
        }
    }
}

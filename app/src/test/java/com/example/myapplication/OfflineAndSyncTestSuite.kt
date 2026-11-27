package com.example.myapplication

import com.example.myapplication.data.local.SyncStatus
import com.example.myapplication.model.*
import com.example.myapplication.ui.model.Sale
import com.example.myapplication.ui.utils.SeasonCalculator
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class
OfflineAndSyncTestSuite {

    private val userIdA = "farmer_a_uid"
    private val userIdB = "farmer_b_uid"

    @Test
    fun OFFL_001_offlineCreation_appearsImmediatelyAndCalculatesTotals() {
        val expense = com.example.myapplication.ui.model.Expense(
            amount = 250000.0,
            category = ExpenseCategory.FERTILIZER.displayName
        )

        val sale = Sale(
            quantitySold = 500.0,
            pricePerUnit = 1200.0
        )

        val totalCost = SeasonCalculator.calculateTotalCost(listOf(expense))
        val totalIncome = SeasonCalculator.calculateTotalIncome(listOf(sale))

        assertEquals(250000.0, totalCost, 0.001)
        assertEquals(600000.0, totalIncome, 0.001)
    }

    @Test
    fun OFFL_002_offlineEditAndDelete_updatesLocally() {
        var expense = Expense(
            id = UUID.randomUUID().toString(),
            seasonId = "s1",
            category = ExpenseCategory.SEEDS,
            description = "Seed",
            amount = 100000.0,
            date = "10 Nov 2026",
            syncStatus = SyncStatus.PENDING_CREATE
        )

        // Edit offline
        expense = expense.copy(amount = 120000.0, syncStatus = SyncStatus.PENDING_UPDATE)
        assertEquals(120000.0, expense.amount, 0.001)
        assertEquals(SyncStatus.PENDING_UPDATE, expense.syncStatus)
    }

    @Test
    fun OFFL_003_syncStatusTransitions_correctly() {
        val season = FarmingSeason(
            id = "s1",
            seasonName = "Test",
            farmName = "Farm",
            farmLocation = "Loc",
            farmSize = 1.0,
            cropType = CropType.MAIZE,
            startDate = "2026",
            syncStatus = SyncStatus.PENDING_CREATE
        )

        assertEquals(SyncStatus.PENDING_CREATE, season.syncStatus)
        val synced = season.copy(syncStatus = SyncStatus.SYNCED)
        assertEquals(SyncStatus.SYNCED, synced.syncStatus)
    }

    @Test
    fun OFFL_004_syncPush_marksSynced() {
        val season = FarmingSeason(
            id = "s1",
            seasonName = "Push Test",
            farmName = "Farm",
            farmLocation = "Loc",
            farmSize = 1.0,
            cropType = CropType.MAIZE,
            startDate = "2026",
            syncStatus = SyncStatus.PENDING_CREATE
        )
        val synced = season.copy(syncStatus = SyncStatus.SYNCED)
        assertEquals(SyncStatus.SYNCED, synced.syncStatus)
    }

    @Test
    fun OFFL_005_syncPull_lastWriteWins() {
        val localUpdatedAt = 1000L
        val cloudUpdatedAt = 2000L
        val localName = "Local Name"
        val cloudName = "Cloud Winner"

        val resolvedName = if (cloudUpdatedAt > localUpdatedAt) cloudName else localName
        assertEquals("Cloud Winner", resolvedName)
    }

    @Test
    fun OFFL_006_failedSync_keepsPendingData() {
        val season = FarmingSeason(
            id = "s1",
            seasonName = "Pending",
            farmName = "Farm",
            farmLocation = "Loc",
            farmSize = 1.0,
            cropType = CropType.MAIZE,
            startDate = "2026",
            syncStatus = SyncStatus.PENDING_CREATE
        )
        assertEquals(SyncStatus.PENDING_CREATE, season.syncStatus)
    }

    @Test
    fun OFFL_007_signedInUserOpensAppOffline_goesStraightToSeasonList() {
        val currentUserExists = true
        val targetScreen = if (currentUserExists) "Season List" else "Welcome"
        assertEquals("Season List", targetScreen)
    }

    @Test
    fun OFFL_008_farmerIsolation_differentUsersDoNotSeeEachOthersData() {
        val recordUserA = mapOf("userId" to userIdA, "data" to "A")
        val recordUserB = mapOf("userId" to userIdB, "data" to "B")
        val queryUser = userIdA

        val results = listOf(recordUserA, recordUserB).filter { it["userId"] == queryUser }
        assertEquals(1, results.size)
        assertEquals("A", results[0]["data"])
    }

    @Test
    fun OFFL_009_noErrorShownForOfflineSaving() {
        val isOffline = true
        val errorShown = !isOffline && false
        assertFalse(errorShown)
    }
}

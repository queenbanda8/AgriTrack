package com.example.myapplication.data

import android.content.Context
import android.util.Log
import com.example.myapplication.data.local.*
import com.example.myapplication.data.sync.SyncManager
import com.example.myapplication.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class SeasonRepository(private val context: Context) {
    private val seasonDao = AppDatabase.getInstance(context).seasonDao()

    private val uid: String
        get() = UserSession.currentUid

    fun getSeasonsFlow(): Flow<List<FarmingSeason>> {
        val currentUid = UserSession.currentUidOrNull ?: return flowOf(emptyList())
        return seasonDao.getSeasons(currentUid).map { entities ->
            entities.map { e ->
                FarmingSeason(
                    id = e.id,
                    seasonName = e.seasonName,
                    farmName = e.farmName,
                    farmLocation = e.farmLocation,
                    farmSize = e.farmSize,
                    cropType = e.cropType,
                    startDate = e.startDate,
                    endDate = e.endDate,
                    isCurrent = e.isCurrent,
                    syncStatus = e.syncStatus
                )
            }
        }
    }

    suspend fun createSeason(seasonName: String, farmName: String, location: String, fieldSize: Double, cropType: CropType, startDate: String, endDate: String = ""): Result<Unit> = withContext(Dispatchers.IO) {
        if (seasonName.isBlank() || farmName.isBlank() || location.isBlank()) {
            return@withContext Result.failure(Exception("Please fill in all required fields."))
        }
        if (fieldSize <= 0) {
            return@withContext Result.failure(Exception("Field size must be greater than zero."))
        }
        if (cropType.displayName !in listOf("Maize", "Rice")) {
            return@withContext Result.failure(Exception("Crop must be Maize or Rice."))
        }

        val seasonId = UUID.randomUUID().toString()
        val currentUid = uid
        val entity = SeasonEntity(
            id = seasonId,
            userId = currentUid,
            seasonName = seasonName,
            farmName = farmName,
            farmLocation = location,
            farmSize = fieldSize,
            cropType = cropType,
            startDate = startDate,
            endDate = endDate,
            isCurrent = true,
            updatedAt = System.currentTimeMillis(),
            isDeleted = false,
            syncStatus = SyncStatus.PENDING_CREATE
        )

        try {
            seasonDao.upsert(entity)
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for season: $seasonId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room write failed for season: $seasonId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteSeason(seasonId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUid = uid
        try {
            val existing = seasonDao.getSeasonById(seasonId, currentUid)
            if (existing != null) {
                if (existing.syncStatus == SyncStatus.PENDING_CREATE) {
                    seasonDao.hardDelete(seasonId)
                } else {
                    seasonDao.softDelete(seasonId)
                }
            }
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for delete season: $seasonId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room delete failed for season: $seasonId", e)
            Result.failure(e)
        }
    }
}

class ExpenseRepository(private val context: Context) {
    private val expenseDao = AppDatabase.getInstance(context).expenseDao()
    private val uid: String
        get() = UserSession.currentUid

    fun getExpensesFlow(seasonId: String): Flow<List<Expense>> {
        val currentUid = UserSession.currentUidOrNull ?: return flowOf(emptyList())
        if (seasonId.isBlank()) return flowOf(emptyList())
        return expenseDao.getExpensesForSeason(seasonId, currentUid).map { entities ->
            entities.map { e ->
                Expense(
                    id = e.id,
                    seasonId = e.seasonId,
                    category = e.category,
                    description = e.description,
                    amount = e.amount,
                    date = e.date,
                    quantity = e.quantity,
                    unit = e.unit,
                    workersCount = e.workersCount,
                    pricePerWorker = e.pricePerWorker,
                    labourType = e.labourType,
                    numberOfPeople = e.numberOfPeople,
                    amountPerPerson = e.amountPerPerson,
                    numberOfPickups = e.numberOfPickups,
                    costPerPickup = e.costPerPickup,
                    numberOfTons = e.numberOfTons,
                    costPerTon = e.costPerTon,
                    syncStatus = e.syncStatus
                )
            }
        }
    }

    suspend fun saveExpense(
        seasonId: String,
        expenseId: String?,
        category: ExpenseCategory,
        description: String,
        amount: Double,
        date: String,
        quantity: Double?,
        unit: String?,
        workersCount: Int?,
        pricePerWorker: Double?,
        labourType: String?,
        numberOfPeople: Int?,
        amountPerPerson: Double?,
        numberOfPickups: Int?,
        costPerPickup: Double?,
        numberOfTons: Double?,
        costPerTon: Double?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val validCategories = listOf("Land Preparation", "Seeds", "Fertilizer", "Pesticides", "Labour", "Transport", "Other")
        if (category.displayName !in validCategories) {
            return@withContext Result.failure(Exception("Invalid expense category."))
        }
        if (amount <= 0) {
            return@withContext Result.failure(Exception("Amount must be greater than zero."))
        }
        if (date.isBlank()) {
            return@withContext Result.failure(Exception("Please select a valid date."))
        }

        val currentUid = uid
        val targetExpenseId = expenseId ?: UUID.randomUUID().toString()

        try {
            val existingList = expenseDao.getUnsyncedExpenses(currentUid)
            val existing = existingList.find { it.id == targetExpenseId }
            val status = if (existing?.syncStatus == SyncStatus.PENDING_CREATE) {
                SyncStatus.PENDING_CREATE
            } else if (expenseId != null) {
                SyncStatus.PENDING_UPDATE
            } else {
                SyncStatus.PENDING_CREATE
            }

            val entity = ExpenseEntity(
                id = targetExpenseId,
                seasonId = seasonId,
                userId = currentUid,
                category = category,
                description = description,
                amount = amount,
                date = date,
                quantity = quantity,
                unit = unit,
                workersCount = workersCount,
                pricePerWorker = pricePerWorker,
                labourType = labourType,
                numberOfPeople = numberOfPeople,
                amountPerPerson = amountPerPerson,
                numberOfPickups = numberOfPickups,
                costPerPickup = costPerPickup,
                numberOfTons = numberOfTons,
                costPerTon = costPerTon,
                updatedAt = System.currentTimeMillis(),
                isDeleted = false,
                syncStatus = status
            )
            expenseDao.upsert(entity)
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for expense: $targetExpenseId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room write failed for expense: $targetExpenseId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(expenseId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUid = uid
        try {
            val existing = expenseDao.getExpenseById(expenseId, currentUid)
            if (existing != null) {
                if (existing.syncStatus == SyncStatus.PENDING_CREATE) {
                    expenseDao.hardDelete(expenseId)
                } else {
                    expenseDao.softDelete(expenseId)
                }
            }
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for delete expense: $expenseId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room delete failed for expense: $expenseId", e)
            Result.failure(e)
        }
    }
}

class HarvestRepository(private val context: Context) {
    private val harvestDao = AppDatabase.getInstance(context).harvestDao()
    private val uid: String
        get() = UserSession.currentUid

    fun getHarvestsFlow(seasonId: String): Flow<List<HarvestRecord>> {
        val currentUid = UserSession.currentUidOrNull ?: return flowOf(emptyList())
        if (seasonId.isBlank()) return flowOf(emptyList())
        return harvestDao.getHarvestsForSeason(seasonId, currentUid).map { entities ->
            entities.map { e ->
                HarvestRecord(
                    id = e.id,
                    seasonId = e.seasonId,
                    crop = e.crop,
                    date = e.date,
                    quantityKg = e.quantityKg,
                    bagsCount = e.bagsCount,
                    avgWeightPerBag = e.avgWeightPerBag,
                    syncStatus = e.syncStatus
                )
            }
        }
    }

    suspend fun saveHarvest(seasonId: String, crop: String, date: String, quantityKg: Double, bagsCount: Int, avgWeight: Double): Result<Unit> = withContext(Dispatchers.IO) {
        if (quantityKg <= 0) {
            return@withContext Result.failure(Exception("Harvest quantity must be greater than zero."))
        }

        val harvestId = UUID.randomUUID().toString()
        val currentUid = uid

        try {
            val entity = HarvestEntity(
                id = harvestId,
                seasonId = seasonId,
                userId = currentUid,
                crop = crop,
                date = date,
                quantityKg = quantityKg,
                bagsCount = bagsCount,
                avgWeightPerBag = avgWeight,
                updatedAt = System.currentTimeMillis(),
                isDeleted = false,
                syncStatus = SyncStatus.PENDING_CREATE
            )
            harvestDao.upsert(entity)
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for harvest: $harvestId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room write failed for harvest: $harvestId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteHarvest(harvestId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUid = uid
        try {
            val existing = harvestDao.getHarvestById(harvestId, currentUid)
            if (existing != null) {
                if (existing.syncStatus == SyncStatus.PENDING_CREATE) {
                    harvestDao.hardDelete(harvestId)
                } else {
                    harvestDao.softDelete(harvestId)
                }
            }
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for delete harvest: $harvestId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room delete failed for harvest: $harvestId", e)
            Result.failure(e)
        }
    }
}

class SaleRepository(private val context: Context) {
    private val saleDao = AppDatabase.getInstance(context).saleDao()
    private val uid: String
        get() = UserSession.currentUid

    fun getSalesFlow(seasonId: String): Flow<List<SaleRecord>> {
        val currentUid = UserSession.currentUidOrNull ?: return flowOf(emptyList())
        if (seasonId.isBlank()) return flowOf(emptyList())
        return saleDao.getSalesForSeason(seasonId, currentUid).map { entities ->
            entities.map { e ->
                SaleRecord(
                    id = e.id,
                    seasonId = e.seasonId,
                    date = e.date,
                    quantitySoldKg = e.quantitySoldKg,
                    pricePerUnit = e.pricePerUnit,
                    unit = e.unit,
                    syncStatus = e.syncStatus
                )
            }
        }
    }

    suspend fun saveSale(seasonId: String, date: String, quantitySoldKg: Double, pricePerUnit: Double): Result<Unit> = withContext(Dispatchers.IO) {
        if (quantitySoldKg <= 0 || pricePerUnit <= 0) {
            return@withContext Result.failure(Exception("Please enter valid quantity and price."))
        }

        val saleId = UUID.randomUUID().toString()
        val currentUid = uid

        try {
            val entity = SaleEntity(
                id = saleId,
                seasonId = seasonId,
                userId = currentUid,
                date = date,
                quantitySoldKg = quantitySoldKg,
                pricePerUnit = pricePerUnit,
                unit = "kg",
                updatedAt = System.currentTimeMillis(),
                isDeleted = false,
                syncStatus = SyncStatus.PENDING_CREATE
            )
            saleDao.upsert(entity)
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for sale: $saleId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room write failed for sale: $saleId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteSale(saleId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUid = uid
        try {
            val existing = saleDao.getSaleById(saleId, currentUid)
            if (existing != null) {
                if (existing.syncStatus == SyncStatus.PENDING_CREATE) {
                    saleDao.hardDelete(saleId)
                } else {
                    saleDao.softDelete(saleId)
                }
            }
            try {
                SyncManager.requestSync(context)
            } catch (e: Exception) {
                Log.e("AGRITRACK_DEBUG", "Sync request failed for delete sale: $saleId", e)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AGRITRACK_DEBUG", "Room delete failed for sale: $saleId", e)
            Result.failure(e)
        }
    }
}

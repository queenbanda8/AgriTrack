package com.example.myapplication.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.example.myapplication.data.local.*
import com.example.myapplication.model.CropType
import com.example.myapplication.model.ExpenseCategory
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    private fun parseDateToTimestamp(dateStr: String): Timestamp {
        return try {
            val formatter = SimpleDateFormat("d MMM yyyy", Locale.US)
            val date = formatter.parse(dateStr)
            if (date != null) Timestamp(date) else Timestamp.now()
        } catch (e: Exception) {
            Timestamp.now()
        }
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@withContext Result.success()
        val db = FirebaseFirestore.getInstance()
        val database = AppDatabase.getInstance(applicationContext)
        val seasonDao = database.seasonDao()
        val expenseDao = database.expenseDao()
        val harvestDao = database.harvestDao()
        val saleDao = database.saleDao()

        try {
            // ==================== A) PUSH ====================
            // 1. Seasons PUSH
            val unsyncedSeasons = seasonDao.getUnsyncedSeasons(uid)
            for (season in unsyncedSeasons) {
                val ref = db.collection("users").document(uid).collection("seasons").document(season.id)
                if (season.isDeleted || season.syncStatus == SyncStatus.PENDING_DELETE) {
                    ref.delete().await()
                    seasonDao.hardDelete(season.id)
                } else {
                    val map = mapOf(
                        "id" to season.id,
                        "userId" to season.userId,
                        "seasonName" to season.seasonName,
                        "farmName" to season.farmName,
                        "farmLocation" to season.farmLocation,
                        "location" to season.farmLocation,
                        "farmSize" to season.farmSize,
                        "fieldSize" to season.farmSize,
                        "cropType" to season.cropType.name,
                        "crop" to season.cropType.displayName,
                        "startDate" to season.startDate,
                        "endDate" to season.endDate,
                        "isCurrent" to season.isCurrent,
                        "updatedAt" to season.updatedAt,
                        "isDeleted" to season.isDeleted,
                        "syncStatus" to SyncStatus.SYNCED.name
                    )
                    ref.set(map, SetOptions.merge()).await()
                    seasonDao.upsert(season.copy(syncStatus = SyncStatus.SYNCED))
                }
            }

            // 2. Expenses PUSH
            val unsyncedExpenses = expenseDao.getUnsyncedExpenses(uid)
            for (exp in unsyncedExpenses) {
                val ref = db.collection("users").document(uid)
                    .collection("seasons").document(exp.seasonId)
                    .collection("expenses").document(exp.id)
                if (exp.isDeleted || exp.syncStatus == SyncStatus.PENDING_DELETE) {
                    ref.delete().await()
                    expenseDao.hardDelete(exp.id)
                } else {
                    val map = mapOf(
                        "id" to exp.id,
                        "seasonId" to exp.seasonId,
                        "userId" to exp.userId,
                        "category" to exp.category.displayName,
                        "description" to exp.description,
                        "amount" to exp.amount,
                        "date" to parseDateToTimestamp(exp.date),
                        "quantity" to exp.quantity,
                        "unit" to exp.unit,
                        "workersCount" to exp.workersCount,
                        "pricePerWorker" to exp.pricePerWorker,
                        "labourType" to exp.labourType,
                        "numberOfPeople" to exp.numberOfPeople,
                        "amountPerPerson" to exp.amountPerPerson,
                        "numberOfPickups" to exp.numberOfPickups,
                        "costPerPickup" to exp.costPerPickup,
                        "numberOfTons" to exp.numberOfTons,
                        "costPerTon" to exp.costPerTon,
                        "updatedAt" to exp.updatedAt,
                        "isDeleted" to exp.isDeleted,
                        "syncStatus" to SyncStatus.SYNCED.name
                    )
                    ref.set(map, SetOptions.merge()).await()
                    expenseDao.upsert(exp.copy(syncStatus = SyncStatus.SYNCED))
                }
            }

            // 3. Harvests PUSH
            val unsyncedHarvests = harvestDao.getUnsyncedHarvests(uid)
            for (har in unsyncedHarvests) {
                val ref = db.collection("users").document(uid)
                    .collection("seasons").document(har.seasonId)
                    .collection("harvests").document(har.id)
                if (har.isDeleted || har.syncStatus == SyncStatus.PENDING_DELETE) {
                    ref.delete().await()
                    harvestDao.hardDelete(har.id)
                } else {
                    val map = mapOf(
                        "id" to har.id,
                        "seasonId" to har.seasonId,
                        "userId" to har.userId,
                        "crop" to har.crop,
                        "date" to parseDateToTimestamp(har.date),
                        "quantityKg" to har.quantityKg,
                        "quantity" to har.quantityKg,
                        "unit" to "Kilograms",
                        "bagsCount" to har.bagsCount,
                        "avgWeightPerBag" to har.avgWeightPerBag,
                        "updatedAt" to har.updatedAt,
                        "isDeleted" to har.isDeleted,
                        "syncStatus" to SyncStatus.SYNCED.name
                    )
                    ref.set(map, SetOptions.merge()).await()
                    harvestDao.upsert(har.copy(syncStatus = SyncStatus.SYNCED))
                }
            }

            // 4. Sales PUSH
            val unsyncedSales = saleDao.getUnsyncedSales(uid)
            for (sale in unsyncedSales) {
                val ref = db.collection("users").document(uid)
                    .collection("seasons").document(sale.seasonId)
                    .collection("sales").document(sale.id)
                if (sale.isDeleted || sale.syncStatus == SyncStatus.PENDING_DELETE) {
                    ref.delete().await()
                    saleDao.hardDelete(sale.id)
                } else {
                    val map = mapOf(
                        "id" to sale.id,
                        "seasonId" to sale.seasonId,
                        "userId" to sale.userId,
                        "date" to parseDateToTimestamp(sale.date),
                        "quantitySoldKg" to sale.quantitySoldKg,
                        "quantitySold" to sale.quantitySoldKg,
                        "pricePerUnit" to sale.pricePerUnit,
                        "unit" to sale.unit,
                        "updatedAt" to sale.updatedAt,
                        "isDeleted" to sale.isDeleted,
                        "syncStatus" to SyncStatus.SYNCED.name
                    )
                    ref.set(map, SetOptions.merge()).await()
                    saleDao.upsert(sale.copy(syncStatus = SyncStatus.SYNCED))
                }
            }

            // ==================== B) PULL ====================
            val seasonsSnapshot = db.collection("users").document(uid).collection("seasons").get().await()
            for (seasonDoc in seasonsSnapshot.documents) {
                val seasonId = seasonDoc.id
                val cloudUpdatedAt = seasonDoc.getLong("updatedAt") ?: System.currentTimeMillis()
                val cloudIsDeleted = seasonDoc.getBoolean("isDeleted") ?: false

                val seasonName = seasonDoc.getString("seasonName") ?: "Farming Season"
                val farmName = seasonDoc.getString("farmName") ?: "My Farm"
                val farmLocation = seasonDoc.getString("farmLocation")
                    ?: seasonDoc.getString("location")
                    ?: "Malawi"
                val farmSize = seasonDoc.getDouble("farmSize")
                    ?: seasonDoc.getDouble("fieldSize")
                    ?: 1.0
                val cropTypeStr = seasonDoc.getString("cropType")
                    ?: seasonDoc.getString("crop")
                    ?: "MAIZE"
                val cropType = try {
                    CropType.valueOf(cropTypeStr.uppercase())
                } catch (e: Exception) {
                    if (cropTypeStr.equals("Rice", true)) CropType.RICE else CropType.MAIZE
                }

                val localSeason = seasonDao.getSeasonById(seasonId, uid)
                if (localSeason == null) {
                    if (!cloudIsDeleted) {
                        val newEntity = SeasonEntity(
                            id = seasonId,
                            userId = uid,
                            seasonName = seasonName,
                            farmName = farmName,
                            farmLocation = farmLocation,
                            farmSize = farmSize,
                            cropType = cropType,
                            startDate = seasonDoc.getString("startDate") ?: "Nov 2026",
                            endDate = seasonDoc.getString("endDate") ?: "",
                            isCurrent = seasonDoc.getBoolean("isCurrent") ?: true,
                            updatedAt = cloudUpdatedAt,
                            isDeleted = false,
                            syncStatus = SyncStatus.SYNCED
                        )
                        seasonDao.upsert(newEntity)
                    }
                } else {
                    if (localSeason.syncStatus == SyncStatus.SYNCED) {
                        if (cloudIsDeleted) {
                            seasonDao.hardDelete(seasonId)
                        } else if (cloudUpdatedAt > localSeason.updatedAt) {
                            val updatedEntity = localSeason.copy(
                                seasonName = seasonName,
                                farmName = farmName,
                                farmLocation = farmLocation,
                                farmSize = farmSize,
                                cropType = cropType,
                                startDate = seasonDoc.getString("startDate") ?: localSeason.startDate,
                                endDate = seasonDoc.getString("endDate") ?: localSeason.endDate,
                                isCurrent = seasonDoc.getBoolean("isCurrent") ?: localSeason.isCurrent,
                                updatedAt = cloudUpdatedAt,
                                isDeleted = false,
                                syncStatus = SyncStatus.SYNCED
                            )
                            seasonDao.upsert(updatedEntity)
                        }
                    }
                }

                // Pull expenses
                val expSnapshot = db.collection("users").document(uid).collection("seasons").document(seasonId).collection("expenses").get().await()
                for (expDoc in expSnapshot.documents) {
                    val expId = expDoc.id
                    val cloudExpUpdatedAt = expDoc.getLong("updatedAt") ?: System.currentTimeMillis()
                    val cloudExpIsDeleted = expDoc.getBoolean("isDeleted") ?: false
                    val localExp = expenseDao.getExpenseById(expId, uid)

                    val catStr = expDoc.getString("category") ?: "Labour"
                    val cat = ExpenseCategory.entries.find { it.displayName.equals(catStr, true) } ?: ExpenseCategory.LABOUR

                    val dateTs = expDoc.getTimestamp("date")
                    val dateStr = if (dateTs != null) {
                        SimpleDateFormat("d MMM yyyy", Locale.US).format(dateTs.toDate())
                    } else {
                        expDoc.getString("date") ?: "15 Nov 2026"
                    }

                    if (localExp == null) {
                        if (!cloudExpIsDeleted) {
                            val newExp = ExpenseEntity(
                                id = expId,
                                seasonId = seasonId,
                                userId = uid,
                                category = cat,
                                description = expDoc.getString("description") ?: expDoc.getString("note") ?: "",
                                amount = expDoc.getDouble("amount") ?: 0.0,
                                date = dateStr,
                                quantity = expDoc.getDouble("quantity"),
                                unit = expDoc.getString("unit"),
                                workersCount = expDoc.getLong("workersCount")?.toInt(),
                                pricePerWorker = expDoc.getDouble("pricePerWorker"),
                                labourType = expDoc.getString("labourType"),
                                numberOfPeople = expDoc.getLong("numberOfPeople")?.toInt(),
                                amountPerPerson = expDoc.getDouble("amountPerPerson"),
                                numberOfPickups = expDoc.getLong("numberOfPickups")?.toInt(),
                                costPerPickup = expDoc.getDouble("costPerPickup"),
                                numberOfTons = expDoc.getDouble("numberOfTons"),
                                costPerTon = expDoc.getDouble("costPerTon"),
                                updatedAt = cloudExpUpdatedAt,
                                isDeleted = false,
                                syncStatus = SyncStatus.SYNCED
                            )
                            expenseDao.upsert(newExp)
                        }
                    } else {
                        if (localExp.syncStatus == SyncStatus.SYNCED) {
                            if (cloudExpIsDeleted) {
                                expenseDao.hardDelete(expId)
                            } else if (cloudExpUpdatedAt > localExp.updatedAt) {
                                val updatedExp = localExp.copy(
                                    category = cat,
                                    description = expDoc.getString("description") ?: localExp.description,
                                    amount = expDoc.getDouble("amount") ?: localExp.amount,
                                    date = dateStr,
                                    quantity = expDoc.getDouble("quantity") ?: localExp.quantity,
                                    unit = expDoc.getString("unit") ?: localExp.unit,
                                    workersCount = expDoc.getLong("workersCount")?.toInt() ?: localExp.workersCount,
                                    pricePerWorker = expDoc.getDouble("pricePerWorker") ?: localExp.pricePerWorker,
                                    labourType = expDoc.getString("labourType") ?: localExp.labourType,
                                    numberOfPeople = expDoc.getLong("numberOfPeople")?.toInt() ?: localExp.numberOfPeople,
                                    amountPerPerson = expDoc.getDouble("amountPerPerson") ?: localExp.amountPerPerson,
                                    numberOfPickups = expDoc.getLong("numberOfPickups")?.toInt() ?: localExp.numberOfPickups,
                                    costPerPickup = expDoc.getDouble("costPerPickup") ?: localExp.costPerPickup,
                                    numberOfTons = expDoc.getDouble("numberOfTons") ?: localExp.numberOfTons,
                                    costPerTon = expDoc.getDouble("costPerTon") ?: localExp.costPerTon,
                                    updatedAt = cloudExpUpdatedAt,
                                    isDeleted = false,
                                    syncStatus = SyncStatus.SYNCED
                                )
                                expenseDao.upsert(updatedExp)
                            }
                        }
                    }
                }

                // Pull harvests
                val harSnapshot = db.collection("users").document(uid).collection("seasons").document(seasonId).collection("harvests").get().await()
                for (harDoc in harSnapshot.documents) {
                    val harId = harDoc.id
                    val cloudHarUpdatedAt = harDoc.getLong("updatedAt") ?: System.currentTimeMillis()
                    val cloudHarIsDeleted = harDoc.getBoolean("isDeleted") ?: false
                    val localHar = harvestDao.getHarvestById(harId, uid)

                    val dateTs = harDoc.getTimestamp("date")
                    val dateStr = if (dateTs != null) {
                        SimpleDateFormat("d MMM yyyy", Locale.US).format(dateTs.toDate())
                    } else {
                        harDoc.getString("date") ?: "20 Apr 2027"
                    }

                    if (localHar == null) {
                        if (!cloudHarIsDeleted) {
                            val newHar = HarvestEntity(
                                id = harId,
                                seasonId = seasonId,
                                userId = uid,
                                crop = harDoc.getString("crop") ?: "Maize",
                                date = dateStr,
                                quantityKg = harDoc.getDouble("quantityKg") ?: harDoc.getDouble("quantity") ?: 0.0,
                                bagsCount = harDoc.getLong("bagsCount")?.toInt() ?: 0,
                                avgWeightPerBag = harDoc.getDouble("avgWeightPerBag") ?: 50.0,
                                updatedAt = cloudHarUpdatedAt,
                                isDeleted = false,
                                syncStatus = SyncStatus.SYNCED
                            )
                            harvestDao.upsert(newHar)
                        }
                    } else {
                        if (localHar.syncStatus == SyncStatus.SYNCED) {
                            if (cloudHarIsDeleted) {
                                harvestDao.hardDelete(harId)
                            } else if (cloudHarUpdatedAt > localHar.updatedAt) {
                                val updatedHar = localHar.copy(
                                    crop = harDoc.getString("crop") ?: localHar.crop,
                                    date = dateStr,
                                    quantityKg = harDoc.getDouble("quantityKg") ?: harDoc.getDouble("quantity") ?: localHar.quantityKg,
                                    bagsCount = harDoc.getLong("bagsCount")?.toInt() ?: localHar.bagsCount,
                                    avgWeightPerBag = harDoc.getDouble("avgWeightPerBag") ?: localHar.avgWeightPerBag,
                                    updatedAt = cloudHarUpdatedAt,
                                    isDeleted = false,
                                    syncStatus = SyncStatus.SYNCED
                                )
                                harvestDao.upsert(updatedHar)
                            }
                        }
                    }
                }

                // Pull sales
                val saleSnapshot = db.collection("users").document(uid).collection("seasons").document(seasonId).collection("sales").get().await()
                for (saleDoc in saleSnapshot.documents) {
                    val saleId = saleDoc.id
                    val cloudSaleUpdatedAt = saleDoc.getLong("updatedAt") ?: System.currentTimeMillis()
                    val cloudSaleIsDeleted = saleDoc.getBoolean("isDeleted") ?: false
                    val localSale = saleDao.getSaleById(saleId, uid)

                    val dateTs = saleDoc.getTimestamp("date")
                    val dateStr = if (dateTs != null) {
                        SimpleDateFormat("d MMM yyyy", Locale.US).format(dateTs.toDate())
                    } else {
                        saleDoc.getString("date") ?: "25 Apr 2027"
                    }

                    if (localSale == null) {
                        if (!cloudSaleIsDeleted) {
                            val newSale = SaleEntity(
                                id = saleId,
                                seasonId = seasonId,
                                userId = uid,
                                date = dateStr,
                                quantitySoldKg = saleDoc.getDouble("quantitySoldKg") ?: saleDoc.getDouble("quantitySold") ?: 0.0,
                                pricePerUnit = saleDoc.getDouble("pricePerUnit") ?: 0.0,
                                unit = saleDoc.getString("unit") ?: "kg",
                                updatedAt = cloudSaleUpdatedAt,
                                isDeleted = false,
                                syncStatus = SyncStatus.SYNCED
                            )
                            saleDao.upsert(newSale)
                        }
                    } else {
                        if (localSale.syncStatus == SyncStatus.SYNCED) {
                            if (cloudSaleIsDeleted) {
                                harvestDao.hardDelete(saleId)
                            } else if (cloudSaleUpdatedAt > localSale.updatedAt) {
                                val updatedSale = localSale.copy(
                                    date = dateStr,
                                    quantitySoldKg = saleDoc.getDouble("quantitySoldKg") ?: saleDoc.getDouble("quantitySold") ?: localSale.quantitySoldKg,
                                    pricePerUnit = saleDoc.getDouble("pricePerUnit") ?: localSale.pricePerUnit,
                                    unit = saleDoc.getString("unit") ?: localSale.unit,
                                    updatedAt = cloudSaleUpdatedAt,
                                    isDeleted = false,
                                    syncStatus = SyncStatus.SYNCED
                                )
                                saleDao.upsert(updatedSale)
                            }
                        }
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

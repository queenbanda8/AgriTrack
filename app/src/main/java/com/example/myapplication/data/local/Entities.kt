package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.model.CropType
import com.example.myapplication.model.ExpenseCategory

@Entity(tableName = "seasons")
data class SeasonEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val seasonName: String,
    val farmName: String,
    val farmLocation: String,
    val farmSize: Double,
    val cropType: CropType,
    val startDate: String,
    val endDate: String = "",
    val isCurrent: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val seasonId: String,
    val userId: String,
    val category: ExpenseCategory,
    val description: String,
    val amount: Double,
    val date: String,
    val quantity: Double? = null,
    val unit: String? = null,
    val workersCount: Int? = null,
    val pricePerWorker: Double? = null,
    val labourType: String? = null,
    val numberOfPeople: Int? = null,
    val amountPerPerson: Double? = null,
    val numberOfPickups: Int? = null,
    val costPerPickup: Double? = null,
    val numberOfTons: Double? = null,
    val costPerTon: Double? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Entity(tableName = "harvests")
data class HarvestEntity(
    @PrimaryKey val id: String,
    val seasonId: String,
    val userId: String,
    val crop: String,
    val date: String,
    val quantityKg: Double,
    val bagsCount: Int = 0,
    val avgWeightPerBag: Double = 50.0,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val id: String,
    val seasonId: String,
    val userId: String,
    val date: String,
    val quantitySoldKg: Double,
    val pricePerUnit: Double,
    val unit: String = "kg",
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

package com.example.myapplication.model

import com.example.myapplication.data.local.SyncStatus

enum class CropType(val displayName: String, val icon: String) {
    MAIZE("Maize", ""),
    RICE("Rice", "")
}

enum class ExpenseCategory(val displayName: String) {
    LAND_PREPARATION("Land Preparation"),
    SEEDS("Seeds"),
    FERTILIZER("Fertilizer"),
    PESTICIDES("Pesticides"),
    LABOUR("Labour"),
    TRANSPORT("Transport")
}

data class FarmerProfile(
    val name: String = "Chimwemwe Banda",
    val phone: String = "+265 99 123 4567",
    val email: String = "chimwemwe.banda@agritrack.mw",
    val location: String = "Zomba, Malawi",
    val profilePicturePath: String? = null,
    val profilePictureUrl: String? = null
)

data class FarmingSeason(
    val id: String,
    val seasonName: String,
    val farmName: String,
    val farmLocation: String,
    val farmSize: Double, // in hectares
    val cropType: CropType,
    val startDate: String,
    val endDate: String = "",
    val isCurrent: Boolean = true,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class Expense(
    val id: String,
    val seasonId: String,
    val category: ExpenseCategory,
    val description: String,
    val amount: Double, // in MWK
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
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class ActivityRecord(
    val id: String,
    val seasonId: String,
    val activityName: String,
    val date: String,
    val description: String,
    val cost: Double = 0.0,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class HarvestRecord(
    val id: String,
    val seasonId: String,
    val crop: String,
    val date: String,
    val quantityKg: Double,
    val bagsCount: Int = 0,
    val avgWeightPerBag: Double = 50.0,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class SaleRecord(
    val id: String,
    val seasonId: String,
    val date: String,
    val quantitySoldKg: Double,
    val pricePerUnit: Double, // MWK per kg
    val unit: String = "kg",
    val syncStatus: SyncStatus = SyncStatus.SYNCED
) {
    val totalIncome: Double
        get() = quantitySoldKg * pricePerUnit
}

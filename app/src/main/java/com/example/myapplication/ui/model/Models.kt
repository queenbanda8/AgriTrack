package com.example.myapplication.ui.model

import com.google.firebase.Timestamp

data class FarmerUser(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val createdAt: Timestamp? = null
)

data class Season(
    val id: String = "",
    val seasonName: String = "",
    val farmName: String = "",
    val location: String = "",
    val fieldSize: Double = 0.0,
    val crop: String = "Maize",
    val createdAt: Timestamp? = null
) {
    val isCurrent: Boolean
        get() = true // Handled by sorting
}

data class Expense(
    val id: String = "",
    val category: String = "Fertilizer",
    val date: Timestamp? = null,
    val amount: Double = 0.0,
    val quantity: String? = null,
    val note: String? = null,
    val createdAt: Timestamp? = null
)

data class Harvest(
    val id: String = "",
    val quantity: Double = 0.0,
    val unit: String = "Kilograms",
    val createdAt: Timestamp? = null
)

data class Sale(
    val id: String = "",
    val quantitySold: Double = 0.0,
    val unit: String = "Kilograms",
    val pricePerUnit: Double = 0.0,
    val date: Timestamp? = null,
    val createdAt: Timestamp? = null
) {
    val totalIncome: Double
        get() = quantitySold * pricePerUnit
}

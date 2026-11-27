package com.example.myapplication.data.local

import androidx.room.TypeConverter
import com.example.myapplication.model.CropType
import com.example.myapplication.model.ExpenseCategory

class Converters {
    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = try {
        SyncStatus.valueOf(value)
    } catch (e: Exception) {
        SyncStatus.SYNCED
    }

    @TypeConverter
    fun fromCropType(cropType: CropType): String = cropType.name

    @TypeConverter
    fun toCropType(value: String): CropType = try {
        CropType.valueOf(value)
    } catch (e: Exception) {
        CropType.MAIZE
    }

    @TypeConverter
    fun fromExpenseCategory(category: ExpenseCategory): String = category.name

    @TypeConverter
    fun toExpenseCategory(value: String): ExpenseCategory = try {
        ExpenseCategory.valueOf(value)
    } catch (e: Exception) {
        ExpenseCategory.LABOUR
    }
}

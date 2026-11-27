package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(
    val category: String,
    val totalAmount: Double
)

@Dao
interface SeasonDao {
    @Query("SELECT * FROM seasons WHERE userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getSeasons(userId: String): Flow<List<SeasonEntity>>

    @Query("SELECT * FROM seasons WHERE id = :seasonId AND userId = :userId AND isDeleted = 0")
    fun getSeasonById(seasonId: String, userId: String): SeasonEntity?

    @Query("SELECT * FROM seasons WHERE userId = :userId AND syncStatus != 'SYNCED'")
    fun getUnsyncedSeasons(userId: String): List<SeasonEntity>

    @Upsert
    fun upsert(season: SeasonEntity): Long

    @Upsert
    fun upsertAll(seasons: List<SeasonEntity>): List<Long>

    @Query("UPDATE seasons SET isDeleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :seasonId")
    fun softDelete(seasonId: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM seasons WHERE id = :seasonId")
    fun hardDelete(seasonId: String): Int
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE seasonId = :seasonId AND userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getExpensesForSeason(seasonId: String, userId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllExpenses(userId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :expenseId AND userId = :userId")
    fun getExpenseById(expenseId: String, userId: String): ExpenseEntity?

    @Query("SELECT category, SUM(amount) as totalAmount FROM expenses WHERE seasonId = :seasonId AND userId = :userId AND isDeleted = 0 GROUP BY category")
    fun getCategoryTotals(seasonId: String, userId: String): Flow<List<CategoryTotal>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND syncStatus != 'SYNCED'")
    fun getUnsyncedExpenses(userId: String): List<ExpenseEntity>

    @Upsert
    fun upsert(expense: ExpenseEntity): Long

    @Upsert
    fun upsertAll(expenses: List<ExpenseEntity>): List<Long>

    @Query("UPDATE expenses SET isDeleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :expenseId")
    fun softDelete(expenseId: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    fun hardDelete(expenseId: String): Int
}

@Dao
interface HarvestDao {
    @Query("SELECT * FROM harvests WHERE seasonId = :seasonId AND userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getHarvestsForSeason(seasonId: String, userId: String): Flow<List<HarvestEntity>>

    @Query("SELECT * FROM harvests WHERE userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllHarvests(userId: String): Flow<List<HarvestEntity>>

    @Query("SELECT * FROM harvests WHERE id = :harvestId AND userId = :userId")
    fun getHarvestById(harvestId: String, userId: String): HarvestEntity?

    @Query("SELECT * FROM harvests WHERE userId = :userId AND syncStatus != 'SYNCED'")
    fun getUnsyncedHarvests(userId: String): List<HarvestEntity>

    @Upsert
    fun upsert(harvest: HarvestEntity): Long

    @Upsert
    fun upsertAll(harvests: List<HarvestEntity>): List<Long>

    @Query("UPDATE harvests SET isDeleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :harvestId")
    fun softDelete(harvestId: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM harvests WHERE id = :harvestId")
    fun hardDelete(harvestId: String): Int
}

@Dao
interface SaleDao {
    @Query("SELECT * FROM sales WHERE seasonId = :seasonId AND userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getSalesForSeason(seasonId: String, userId: String): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE userId = :userId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllSales(userId: String): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :saleId AND userId = :userId")
    fun getSaleById(saleId: String, userId: String): SaleEntity?

    @Query("SELECT * FROM sales WHERE userId = :userId AND syncStatus != 'SYNCED'")
    fun getUnsyncedSales(userId: String): List<SaleEntity>

    @Upsert
    fun upsert(sale: SaleEntity): Long

    @Upsert
    fun upsertAll(sales: List<SaleEntity>): List<Long>

    @Query("UPDATE sales SET isDeleted = 1, syncStatus = 'PENDING_DELETE', updatedAt = :timestamp WHERE id = :saleId")
    fun softDelete(saleId: String, timestamp: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM sales WHERE id = :saleId")
    fun hardDelete(saleId: String): Int
}

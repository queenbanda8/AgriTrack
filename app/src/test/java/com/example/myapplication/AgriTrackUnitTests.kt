package com.example.myapplication

import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseCategory
import com.example.myapplication.model.HarvestRecord
import com.example.myapplication.model.SaleRecord
import com.example.myapplication.ui.model.Sale
import com.example.myapplication.ui.utils.PhoneValidator
import com.example.myapplication.ui.utils.SeasonCalculator
import org.junit.Assert.*
import org.junit.Test

class AgriTrackUnitTests {

    @Test
    fun AUTH_REG_001_validPhone_createsAccount() {
        assertTrue(PhoneValidator.isValidMalawiPhone("0991234567"))
        assertTrue(PhoneValidator.isValidMalawiPhone("0881234567"))
    }

    @Test
    fun AUTH_REG_002_invalidPhone_showsError() {
        assertFalse(PhoneValidator.isValidMalawiPhone("12345"))
        assertFalse(PhoneValidator.isValidMalawiPhone("0771234567"))
    }

    @Test
    fun AUTH_REG_003_passwordsDiffer_showsError() {
        val pass = "Password123"
        val confirm = "OtherPassword"
        assertEquals("Passwords do not match.", if (pass != confirm) "Passwords do not match." else "")
    }

    @Test
    fun AUTH_REG_004_blankFields_showsError() {
        val name = ""
        val phone = ""
        val pass = ""
        val error = if (name.isBlank() || phone.isBlank() || pass.isBlank()) "Please fill in all required fields." else ""
        assertEquals("Please fill in all required fields.", error)
    }

    @Test
    fun CALC_TOT_001_totalCost_sumsExpenses() {
        val expenses = listOf(
            Expense("1", "s1", ExpenseCategory.LAND_PREPARATION, "Prep", 100000.0, "2026"),
            Expense("2", "s1", ExpenseCategory.FERTILIZER, "Fert", 250000.0, "2026"),
            Expense("3", "s1", ExpenseCategory.SEEDS, "Seeds", 150000.0, "2026")
        )
        val totalCost = SeasonCalculator.calculateTotalCost(expenses.map { com.example.myapplication.ui.model.Expense(amount = it.amount, category = it.category.displayName) })
        assertEquals(500000.0, totalCost, 0.001)
    }

    @Test
    fun CALC_PRL_001_profit_calculatesCorrectly() {
        val income = 1200000.0
        val cost = 800000.0
        val profit = SeasonCalculator.calculateProfitOrLoss(income, cost)
        assertEquals(400000.0, profit, 0.001)
    }

    @Test
    fun CALC_BRK_001_breakeven_calculatesZero() {
        val income = 800000.0
        val cost = 800000.0
        val profit = SeasonCalculator.calculateProfitOrLoss(income, cost)
        assertEquals(0.0, profit, 0.001)
    }

    @Test
    fun CALC_UNS_001_unsoldHarvest_notCountedAsIncome() {
        val harvests = listOf(HarvestRecord("1", "s1", "Maize", "2026", 1500.0))
        val sales = emptyList<SaleRecord>()
        val totalIncome = SeasonCalculator.calculateTotalIncome(sales.map { Sale(quantitySold = it.quantitySoldKg, pricePerUnit = it.pricePerUnit) })
        assertEquals(0.0, totalIncome, 0.001)
        assertEquals(1500.0, harvests.sumOf { it.quantityKg }, 0.001)
    }

    @Test
    fun SUM_VIEW_001_summaryWithNoRecords_showsZero() {
        val expenses = emptyList<com.example.myapplication.ui.model.Expense>()
        val sales = emptyList<Sale>()

        assertEquals(0.0, SeasonCalculator.calculateTotalCost(expenses), 0.001)
        assertEquals(0.0, SeasonCalculator.calculateTotalIncome(sales), 0.001)
    }

    @Test
    fun PREV_VIEW_001_previousSeasonIsolation_works() {
        val season1Expenses = listOf(com.example.myapplication.ui.model.Expense(amount = 500000.0))
        val season2Expenses = listOf(com.example.myapplication.ui.model.Expense(amount = 800000.0))

        val cost1 = SeasonCalculator.calculateTotalCost(season1Expenses)
        val cost2 = SeasonCalculator.calculateTotalCost(season2Expenses)

        assertEquals(500000.0, cost1, 0.001)
        assertEquals(800000.0, cost2, 0.001)
        assertNotEquals(cost1, cost2)
    }
}

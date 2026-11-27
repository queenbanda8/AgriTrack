package com.example.myapplication

import com.example.myapplication.ui.model.Expense
import com.example.myapplication.ui.model.Harvest
import com.example.myapplication.ui.model.Sale
import com.example.myapplication.ui.utils.SeasonCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonCalculatorTest {

    @Test
    fun testTotalCostCalculation() {
        val expenses = listOf(
            Expense(amount = 100000.0, category = "Land Preparation"),
            Expense(amount = 250000.0, category = "Fertilizer")
        )
        val totalCost = SeasonCalculator.calculateTotalCost(expenses)
        assertEquals(350000.0, totalCost, 0.001)
    }

    @Test
    fun testCategoryCostsBreakdown() {
        val expenses = listOf(
            Expense(amount = 100000.0, category = "Land Preparation"),
            Expense(amount = 150000.0, category = "Seeds")
        )
        val breakdown = SeasonCalculator.calculateCategoryCosts(expenses)
        assertEquals(100000.0, breakdown["Land Preparation"] ?: 0.0, 0.001)
        assertEquals(150000.0, breakdown["Seeds"] ?: 0.0, 0.001)
        assertEquals(0.0, breakdown["Transport"] ?: 0.0, 0.001)
        assertEquals(7, breakdown.size) // All 7 categories included
    }

    @Test
    fun testTotalIncomeCalculation() {
        val sales = listOf(
            Sale(quantitySold = 500.0, pricePerUnit = 1200.0), // 600,000
            Sale(quantitySold = 300.0, pricePerUnit = 1300.0)  // 390,000
        )
        val totalIncome = SeasonCalculator.calculateTotalIncome(sales)
        assertEquals(990000.0, totalIncome, 0.001)
    }

    @Test
    fun testProfitAndLossCalculation() {
        // Profit case
        val profit = SeasonCalculator.calculateProfitOrLoss(1200000.0, 800000.0)
        assertEquals(400000.0, profit, 0.001)

        // Loss case
        val loss = SeasonCalculator.calculateProfitOrLoss(500000.0, 800000.0)
        assertEquals(-300000.0, loss, 0.001)

        // Break-even case
        val breakeven = SeasonCalculator.calculateProfitOrLoss(800000.0, 800000.0)
        assertEquals(0.0, breakeven, 0.001)
    }

    @Test
    fun testMwkCurrencyFormatting() {
        val formatted = SeasonCalculator.formatMwk(1200000.0)
        assertEquals("MWK 1,200,000", formatted)
    }
}

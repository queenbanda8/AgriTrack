package com.example.myapplication.ui.utils

import com.example.myapplication.ui.model.Expense
import com.example.myapplication.ui.model.Harvest
import com.example.myapplication.ui.model.Sale
import java.text.NumberFormat
import java.util.Locale

object SeasonCalculator {
    val categories = listOf("Land Preparation", "Seeds", "Fertilizer", "Pesticides", "Labour", "Transport", "Other")

    fun formatMwk(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "MWK ${formatter.format(amount.toLong())}"
    }

    fun calculateTotalCost(expenses: List<Expense>): Double {
        return expenses.sumOf { it.amount }
    }

    fun calculateCategoryCosts(expenses: List<Expense>): Map<String, Double> {
        val map = categories.associateWith { 0.0 }.toMutableMap()
        for (exp in expenses) {
            val cat = if (categories.contains(exp.category)) exp.category else "Other"
            map[cat] = (map[cat] ?: 0.0) + exp.amount
        }
        return map
    }

    fun calculateTotalIncome(sales: List<Sale>): Double {
        return sales.sumOf { it.totalIncome }
    }

    fun calculateProfitOrLoss(totalIncome: Double, totalCost: Double): Double {
        return totalIncome - totalCost
    }

    fun calculateHarvestPerUnit(harvests: List<Harvest>): Map<String, Double> {
        val map = mutableMapOf<String, Double>()
        for (h in harvests) {
            map[h.unit] = (map[h.unit] ?: 0.0) + h.quantity
        }
        return map
    }

    fun calculateTotalSold(sales: List<Sale>): Double {
        return sales.sumOf { it.quantitySold }
    }
}

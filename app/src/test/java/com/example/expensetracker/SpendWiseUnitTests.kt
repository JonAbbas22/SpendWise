package com.example.expensetracker

import com.example.expensetracker.data.SeedData
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.utils.CurrencyFormatter
import com.example.expensetracker.utils.DateUtils
import com.example.expensetracker.utils.ReportExporter
import com.example.expensetracker.utils.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpendWiseUnitTests {

    @Test
    fun validators_validateEmailCorrectly() {
        assertNotNull(Validators.validateEmail(""))
        assertNotNull(Validators.validateEmail("invalid-email"))
        assertNull(Validators.validateEmail("alex@spendwise.app"))
    }

    @Test
    fun validators_validatePasswordsAndAmounts() {
        assertNotNull(Validators.validatePassword("12345"))
        assertNull(Validators.validatePassword("SpendWise123"))
        assertNotNull(Validators.validateConfirmPassword("abc123", "xyz123"))
        assertNull(Validators.validateConfirmPassword("abc123", "abc123"))

        assertNotNull(Validators.validatePositiveAmount("0"))
        assertNotNull(Validators.validatePositiveAmount("-10"))
        assertNotNull(Validators.validatePositiveAmount("abc"))
        assertNull(Validators.validatePositiveAmount("42.50"))
    }

    @Test
    fun currencyFormatter_formatsStandardSignedAndCompact() {
        assertEquals("$1,250.50", CurrencyFormatter.format(1250.5, "$"))
        assertEquals("+$500.00", CurrencyFormatter.format(500.0, "$", includeSign = true))
        assertEquals("-$42.75", CurrencyFormatter.format(-42.75, "$", includeSign = true))
        assertEquals("$1.5k", CurrencyFormatter.formatCompact(1500.0, "$"))
    }

    @Test
    fun budgetProgress_computesRemainingPercentAndStatus() {
        val safe = BudgetProgress(
            budgetId = 1L,
            monthKey = "2026-12",
            categoryId = 1L,
            categoryName = "Food",
            categoryIconName = "restaurant",
            categoryColorHex = 0xFFFF7043,
            limitAmount = 500.0,
            spentAmount = 250.0
        )
        assertEquals(250.0, safe.remainingAmount, 0.01)
        assertEquals(50f, safe.utilizationPercent, 0.01f)
        assertEquals(BudgetStatus.SAFE, safe.status)

        val warning = safe.copy(spentAmount = 425.0)
        assertEquals(85f, warning.utilizationPercent, 0.01f)
        assertEquals(BudgetStatus.WARNING, warning.status)

        val exceeded = safe.copy(spentAmount = 550.0)
        assertEquals(-50.0, exceeded.remainingAmount, 0.01)
        assertEquals(110f, exceeded.utilizationPercent, 0.01f)
        assertEquals(BudgetStatus.EXCEEDED, exceeded.status)
    }

    @Test
    fun seedData_containsAllRequiredCategories() {
        val names = SeedData.defaultCategories().map { it.name }.toSet()
        val expected = setOf(
            "Food", "Shopping", "Transport", "Education", "Entertainment",
            "Health", "Bills", "Salary", "Freelancing", "Other"
        )
        assertTrue(names.containsAll(expected))
    }

    @Test
    fun reportExporter_escapesCsvValuesCorrectly() {
        val tx = Transaction(
            id = 7L,
            title = "Coffee, Bagel",
            amount = 12.5,
            type = TransactionType.EXPENSE,
            categoryId = 1L,
            categoryName = "Food",
            categoryIconName = "restaurant",
            categoryColorHex = 0xFFFF7043,
            dateMillis = DateUtils.startOfDay(1765774800000L),
            description = "Morning \"meeting\""
        )
        val csv = ReportExporter.buildCsvContent(listOf(tx), "USD")
        assertTrue(csv.contains("\"Coffee, Bagel\""))
        assertTrue(csv.contains("\"Morning \"\"meeting\"\"\""))
        assertTrue(csv.contains("12.50"))
    }
}

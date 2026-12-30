package com.example.expensetracker.models

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income")
}

enum class CategoryScope(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income"),
    BOTH("Both")
}

enum class BudgetStatus {
    SAFE,
    WARNING,
    EXCEEDED
}

enum class AnalyticsTimeframe(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

enum class DateFilterOption(val label: String) {
    ALL("All Time"),
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    CUSTOM("Custom Range")
}

data class Transaction(
    val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val categoryName: String,
    val categoryIconName: String,
    val categoryColorHex: Long,
    val dateMillis: Long,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Category(
    val id: Long = 0L,
    val name: String,
    val iconName: String,
    val colorHex: Long,
    val scope: CategoryScope,
    val isDefault: Boolean = false
)

data class Budget(
    val id: Long = 0L,
    val monthKey: String,
    val categoryId: Long?, // null means overall monthly budget
    val limitAmount: Double
)

data class BudgetProgress(
    val budgetId: Long,
    val monthKey: String,
    val categoryId: Long?,
    val categoryName: String,
    val categoryIconName: String,
    val categoryColorHex: Long,
    val limitAmount: Double,
    val spentAmount: Double
) {
    val remainingAmount: Double
        get() = limitAmount - spentAmount

    val utilizationPercent: Float
        get() = if (limitAmount <= 0.0) 0f else ((spentAmount / limitAmount) * 100.0).toFloat()

    val status: BudgetStatus
        get() = when {
            limitAmount <= 0.0 -> BudgetStatus.SAFE
            utilizationPercent >= 100f -> BudgetStatus.EXCEEDED
            utilizationPercent >= 80f -> BudgetStatus.WARNING
            else -> BudgetStatus.SAFE
        }
}

data class ChartPoint(
    val label: String,
    val income: Double,
    val expense: Double
)

data class CategoryBreakdown(
    val categoryId: Long,
    val categoryName: String,
    val iconName: String,
    val colorHex: Long,
    val amount: Double,
    val percentage: Float
)

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val name: String
)

val SupportedCurrencies = listOf(
    CurrencyOption("USD", "$", "US Dollar"),
    CurrencyOption("EUR", "€", "Euro"),
    CurrencyOption("GBP", "£", "British Pound"),
    CurrencyOption("INR", "₹", "Indian Rupee"),
    CurrencyOption("PKR", "Rs", "Pakistani Rupee"),
    CurrencyOption("JPY", "¥", "Japanese Yen"),
    CurrencyOption("CAD", "C$", "Canadian Dollar"),
    CurrencyOption("AUD", "A$", "Australian Dollar")
)

data class UserProfile(
    val id: Long = 0L,
    val fullName: String,
    val email: String
)

data class UserSettings(
    val userName: String = "Alex Morgan",
    val userEmail: String = "alex@spendwise.app",
    val currencyCode: String = "USD",
    val currencySymbol: String = "$",
    val isDarkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val budgetWarningThreshold: Int = 80
)

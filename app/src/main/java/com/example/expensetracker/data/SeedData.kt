package com.example.expensetracker.data

import com.example.expensetracker.database.BudgetEntity
import com.example.expensetracker.database.CategoryEntity
import com.example.expensetracker.database.TransactionEntity
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.utils.DateUtils

object SeedData {

    fun defaultCategories(): List<CategoryEntity> = listOf(
        CategoryEntity(name = "Food", iconName = "restaurant", colorHex = 0xFFFF7043, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Shopping", iconName = "shopping_bag", colorHex = 0xFFAB47BC, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Transport", iconName = "directions_car", colorHex = 0xFF29B6F6, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Education", iconName = "school", colorHex = 0xFF5C6BC0, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Entertainment", iconName = "movie", colorHex = 0xFFEC407A, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Health", iconName = "favorite", colorHex = 0xFF26A69A, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Bills", iconName = "receipt_long", colorHex = 0xFFFFA726, scope = CategoryScope.EXPENSE, isDefault = true),
        CategoryEntity(name = "Salary", iconName = "payments", colorHex = 0xFF22C55E, scope = CategoryScope.INCOME, isDefault = true),
        CategoryEntity(name = "Freelancing", iconName = "laptop_mac", colorHex = 0xFFB6F23A, scope = CategoryScope.INCOME, isDefault = true),
        CategoryEntity(name = "Other", iconName = "category", colorHex = 0xFF78909C, scope = CategoryScope.BOTH, isDefault = true)
    )

    fun sampleTransactions(categories: List<CategoryEntity>): List<TransactionEntity> {
        fun cat(name: String): CategoryEntity =
            categories.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: categories.first()

        val food = cat("Food")
        val shopping = cat("Shopping")
        val transport = cat("Transport")
        val education = cat("Education")
        val entertainment = cat("Entertainment")
        val health = cat("Health")
        val bills = cat("Bills")
        val salary = cat("Salary")
        val freelance = cat("Freelancing")

        fun tx(
            title: String,
            amount: Double,
            type: TransactionType,
            c: CategoryEntity,
            daysAgo: Int,
            desc: String
        ) = TransactionEntity(
            title = title,
            amount = amount,
            type = type,
            categoryId = c.id,
            categoryName = c.name,
            categoryIconName = c.iconName,
            categoryColorHex = c.colorHex,
            dateMillis = DateUtils.daysAgo(daysAgo),
            description = desc
        )

        return listOf(
            tx("Monthly Tech Salary", 4200.00, TransactionType.INCOME, salary, 2, "Direct deposit payroll"),
            tx("UI/UX Consulting Project", 850.00, TransactionType.INCOME, freelance, 6, "Mobile app design sprint"),
            tx("Whole Foods Groceries", 142.50, TransactionType.EXPENSE, food, 0, "Weekly fresh groceries and produce"),
            tx("Metro Transit & Uber", 48.20, TransactionType.EXPENSE, transport, 1, "Commute rides"),
            tx("Electric & Fiber Internet", 165.00, TransactionType.EXPENSE, bills, 3, "Monthly utility bills"),
            tx("Wireless Headphones", 199.99, TransactionType.EXPENSE, shopping, 4, "Noise cancelling audio gear"),
            tx("Specialty Coffee & Lunch", 34.75, TransactionType.EXPENSE, food, 5, "Team lunch downtown"),
            tx("Kotlin & Compose Course", 79.00, TransactionType.EXPENSE, education, 8, "Annual developer subscription"),
            tx("Cinema & Streaming", 46.50, TransactionType.EXPENSE, entertainment, 10, "Movie night & streaming plan"),
            tx("Gym & Pharmacy", 68.00, TransactionType.EXPENSE, health, 12, "Monthly fitness membership"),
            tx("Previous Month Salary", 4200.00, TransactionType.INCOME, salary, 33, "Last month payroll"),
            tx("Apartment Rent & Utilities", 1180.00, TransactionType.EXPENSE, bills, 35, "Monthly housing bill"),
            tx("Dining Out & Groceries", 285.00, TransactionType.EXPENSE, food, 38, "Restaurants & groceries"),
            tx("Freelance Brand Audit", 620.00, TransactionType.INCOME, freelance, 63, "Design audit invoice"),
            tx("Flight & City Transit", 310.00, TransactionType.EXPENSE, transport, 66, "Weekend trip")
        )
    }

    fun sampleBudgets(categories: List<CategoryEntity>): List<BudgetEntity> {
        val monthKey = DateUtils.monthKey()
        fun catId(name: String): Long? =
            categories.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id

        return buildList {
            add(BudgetEntity(monthKey = monthKey, categoryId = null, limitAmount = 2000.0))
            catId("Food")?.let { add(BudgetEntity(monthKey = monthKey, categoryId = it, limitAmount = 450.0)) }
            catId("Shopping")?.let { add(BudgetEntity(monthKey = monthKey, categoryId = it, limitAmount = 300.0)) }
            catId("Bills")?.let { add(BudgetEntity(monthKey = monthKey, categoryId = it, limitAmount = 500.0)) }
        }
    }
}

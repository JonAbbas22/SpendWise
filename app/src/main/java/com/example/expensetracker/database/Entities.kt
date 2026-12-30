package com.example.expensetracker.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.models.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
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

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val iconName: String,
    val colorHex: Long,
    val scope: CategoryScope,
    val isDefault: Boolean = false
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["monthKey", "categoryId"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val monthKey: String,
    val categoryId: Long?, // null = overall monthly budget
    val limitAmount: Double
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey
    val id: Int = 1,
    val userName: String = "Alex Morgan",
    val userEmail: String = "alex@spendwise.app",
    val currencyCode: String = "USD",
    val currencySymbol: String = "$",
    val isDarkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val budgetWarningThreshold: Int = 80
)

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis()
)

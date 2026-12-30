package com.example.expensetracker.repository

import com.example.expensetracker.data.PreferencesManager
import com.example.expensetracker.data.SeedData
import com.example.expensetracker.data.SessionPreferences
import com.example.expensetracker.database.BudgetEntity
import com.example.expensetracker.database.CategoryEntity
import com.example.expensetracker.database.SpendWiseDatabase
import com.example.expensetracker.database.TransactionEntity
import com.example.expensetracker.database.UserAccountEntity
import com.example.expensetracker.database.UserPreferencesEntity
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.Category
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.models.SupportedCurrencies
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.models.UserProfile
import com.example.expensetracker.models.UserSettings
import com.example.expensetracker.utils.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest

class SpendWiseRepository(
    private val database: SpendWiseDatabase,
    private val preferencesManager: PreferencesManager
) {
    private val transactionDao = database.transactionDao()
    private val categoryDao = database.categoryDao()
    private val budgetDao = database.budgetDao()
    private val userPrefsDao = database.userPreferencesDao()
    private val userAccountDao = database.userAccountDao()

    private val seedMutex = Mutex()

    val sessionFlow: Flow<SessionPreferences> = preferencesManager.sessionFlow

    val transactionsFlow: Flow<List<Transaction>> = transactionDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val categoriesFlow: Flow<List<Category>> = categoryDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val userSettingsFlow: Flow<UserSettings> = combine(
        userPrefsDao.observePreferences(),
        preferencesManager.sessionFlow
    ) { dbPrefs, session ->
        val currencyCode = dbPrefs?.currencyCode ?: session.currencyCode
        val currencySymbol = dbPrefs?.currencySymbol
            ?: SupportedCurrencies.firstOrNull { it.code == currencyCode }?.symbol
            ?: "$"
        UserSettings(
            userName = dbPrefs?.userName ?: "Alex Morgan",
            userEmail = dbPrefs?.userEmail ?: session.activeUserEmail.ifBlank { "alex@spendwise.app" },
            currencyCode = currencyCode,
            currencySymbol = currencySymbol,
            isDarkTheme = dbPrefs?.isDarkTheme ?: session.isDarkTheme,
            notificationsEnabled = dbPrefs?.notificationsEnabled ?: session.notificationsEnabled,
            budgetWarningThreshold = dbPrefs?.budgetWarningThreshold ?: 80
        )
    }

    fun observeBudgetsWithProgress(monthKey: String): Flow<List<BudgetProgress>> {
        return combine(
            budgetDao.observeForMonth(monthKey),
            transactionsFlow,
            categoriesFlow
        ) { budgets, transactions, categories ->
            val monthExpenses = transactions.filter {
                it.type == TransactionType.EXPENSE && DateUtils.monthKey(it.dateMillis) == monthKey
            }
            val totalMonthSpent = monthExpenses.sumOf { it.amount }

            budgets.map { entity ->
                if (entity.categoryId == null) {
                    BudgetProgress(
                        budgetId = entity.id,
                        monthKey = entity.monthKey,
                        categoryId = null,
                        categoryName = "Monthly Overall Budget",
                        categoryIconName = "wallet",
                        categoryColorHex = 0xFFB6F23A,
                        limitAmount = entity.limitAmount,
                        spentAmount = totalMonthSpent
                    )
                } else {
                    val category = categories.firstOrNull { it.id == entity.categoryId }
                    val spent = monthExpenses
                        .filter { it.categoryId == entity.categoryId }
                        .sumOf { it.amount }
                    BudgetProgress(
                        budgetId = entity.id,
                        monthKey = entity.monthKey,
                        categoryId = entity.categoryId,
                        categoryName = category?.name ?: "Category",
                        categoryIconName = category?.iconName ?: "category",
                        categoryColorHex = category?.colorHex ?: 0xFFB6F23A,
                        limitAmount = entity.limitAmount,
                        spentAmount = spent
                    )
                }
            }
        }
    }

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (categoryDao.count() == 0) {
                categoryDao.insertAll(SeedData.defaultCategories())
            }
            val categories = categoryDao.getAllOnce()

            if (userPrefsDao.getPreferencesOnce() == null) {
                userPrefsDao.upsert(UserPreferencesEntity())
            }

            if (userAccountDao.count() == 0) {
                userAccountDao.insert(
                    UserAccountEntity(
                        fullName = "Alex Morgan",
                        email = "alex@spendwise.app",
                        passwordHash = hashPassword("SpendWise123")
                    )
                )
            }

            if (transactionDao.getAllOnce().isEmpty() && categories.isNotEmpty()) {
                transactionDao.insertAll(SeedData.sampleTransactions(categories))
                val currentMonth = DateUtils.monthKey()
                if (budgetDao.getOverallForMonth(currentMonth) == null) {
                    SeedData.sampleBudgets(categories).forEach { budgetDao.upsert(it) }
                }
            }
        }
    }

    // --- Transactions ---
    suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getById(id)?.toDomain()

    suspend fun saveTransaction(transaction: Transaction): Long {
        val entity = transaction.toEntity()
        return if (entity.id == 0L) {
            transactionDao.insert(entity)
        } else {
            transactionDao.update(entity)
            entity.id
        }
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun restoreTransaction(transaction: Transaction) {
        transactionDao.insert(transaction.toEntity())
    }

    // --- Categories ---
    suspend fun addCustomCategory(
        name: String,
        iconName: String,
        colorHex: Long,
        scope: CategoryScope
    ): Result<Category> = runCatching {
        val trimmed = name.trim()
        val existing = categoryDao.getAllOnce().firstOrNull {
            it.name.equals(trimmed, ignoreCase = true)
        }
        if (existing != null) {
            error("Category '$trimmed' already exists")
        }
        val entity = CategoryEntity(
            name = trimmed,
            iconName = iconName,
            colorHex = colorHex,
            scope = scope,
            isDefault = false
        )
        val newId = categoryDao.insert(entity)
        entity.copy(id = newId).toDomain()
    }

    // --- Budgets ---
    suspend fun upsertBudget(monthKey: String, categoryId: Long?, limitAmount: Double) {
        val existing = if (categoryId == null) {
            budgetDao.getOverallForMonth(monthKey)
        } else {
            budgetDao.getCategoryBudget(monthKey, categoryId)
        }
        val entity = BudgetEntity(
            id = existing?.id ?: 0L,
            monthKey = monthKey,
            categoryId = categoryId,
            limitAmount = limitAmount
        )
        budgetDao.upsert(entity)
    }

    suspend fun deleteBudget(budgetId: Long) {
        budgetDao.deleteById(budgetId)
    }

    // --- Onboarding & Authentication ---
    suspend fun completeOnboarding() {
        preferencesManager.setOnboardingCompleted(true)
    }

    suspend fun login(email: String, password: String, rememberMe: Boolean): Result<UserProfile> {
        val trimmedEmail = email.trim()
        val account = userAccountDao.findByEmail(trimmedEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $trimmedEmail"))
        if (account.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        preferencesManager.saveLoginSession(account.email, rememberMe)
        val currentPrefs = userPrefsDao.getPreferencesOnce() ?: UserPreferencesEntity()
        userPrefsDao.upsert(
            currentPrefs.copy(
                userName = account.fullName,
                userEmail = account.email
            )
        )
        return Result.success(UserProfile(account.id, account.fullName, account.email))
    }

    suspend fun register(fullName: String, email: String, password: String): Result<UserProfile> {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val existing = userAccountDao.findByEmail(trimmedEmail)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists"))
        }
        val entity = UserAccountEntity(
            fullName = trimmedName,
            email = trimmedEmail,
            passwordHash = hashPassword(password)
        )
        val id = userAccountDao.insert(entity)
        preferencesManager.saveLoginSession(trimmedEmail, rememberMe = true)
        val currentPrefs = userPrefsDao.getPreferencesOnce() ?: UserPreferencesEntity()
        userPrefsDao.upsert(
            currentPrefs.copy(
                userName = trimmedName,
                userEmail = trimmedEmail
            )
        )
        return Result.success(UserProfile(id, trimmedName, trimmedEmail))
    }

    suspend fun checkAccountExists(email: String): Result<String> {
        val trimmedEmail = email.trim()
        val account = userAccountDao.findByEmail(trimmedEmail)
            ?: return Result.failure(IllegalArgumentException("No account registered with $trimmedEmail"))
        return Result.success(account.email)
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<Unit> {
        val updated = userAccountDao.updatePassword(email.trim(), hashPassword(newPassword))
        return if (updated > 0) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Account not found for password reset"))
        }
    }

    suspend fun logout() {
        preferencesManager.clearSession()
    }

    // --- Profile & Settings ---
    suspend fun updateProfile(fullName: String, newEmail: String): Result<Unit> = runCatching {
        val trimmedName = fullName.trim()
        val trimmedEmail = newEmail.trim()
        val currentPrefs = userPrefsDao.getPreferencesOnce() ?: UserPreferencesEntity()
        val oldEmail = currentPrefs.userEmail
        if (!oldEmail.equals(trimmedEmail, ignoreCase = true)) {
            val collision = userAccountDao.findByEmail(trimmedEmail)
            if (collision != null) {
                error("Another account already uses $trimmedEmail")
            }
        }
        userAccountDao.updateProfile(oldEmail, trimmedName, trimmedEmail)
        userPrefsDao.upsert(currentPrefs.copy(userName = trimmedName, userEmail = trimmedEmail))
        preferencesManager.updateActiveEmail(trimmedEmail)
    }

    suspend fun setCurrency(code: String, symbol: String) {
        val current = userPrefsDao.getPreferencesOnce() ?: UserPreferencesEntity()
        userPrefsDao.upsert(current.copy(currencyCode = code, currencySymbol = symbol))
        preferencesManager.setCurrencyCode(code)
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        val current = userPrefsDao.getPreferencesOnce() ?: UserPreferencesEntity()
        userPrefsDao.upsert(current.copy(isDarkTheme = isDark))
        preferencesManager.setDarkTheme(isDark)
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        val current = userPrefsDao.getPreferencesOnce() ?: UserPreferencesEntity()
        userPrefsDao.upsert(current.copy(notificationsEnabled = enabled))
        preferencesManager.setNotificationsEnabled(enabled)
    }

    suspend fun clearAllFinancialData() {
        transactionDao.deleteAll()
        budgetDao.deleteAll()
    }

    suspend fun reloadDemoData() {
        val categories = categoryDao.getAllOnce()
        if (categories.isNotEmpty()) {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            transactionDao.insertAll(SeedData.sampleTransactions(categories))
            SeedData.sampleBudgets(categories).forEach { budgetDao.upsert(it) }
        }
    }

    private fun hashPassword(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun TransactionEntity.toDomain() = Transaction(
        id = id,
        title = title,
        amount = amount,
        type = type,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIconName = categoryIconName,
        categoryColorHex = categoryColorHex,
        dateMillis = dateMillis,
        description = description,
        createdAt = createdAt
    )

    private fun Transaction.toEntity() = TransactionEntity(
        id = id,
        title = title.trim(),
        amount = amount,
        type = type,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIconName = categoryIconName,
        categoryColorHex = categoryColorHex,
        dateMillis = dateMillis,
        description = description.trim(),
        createdAt = createdAt
    )

    private fun CategoryEntity.toDomain() = Category(
        id = id,
        name = name,
        iconName = iconName,
        colorHex = colorHex,
        scope = scope,
        isDefault = isDefault
    )
}

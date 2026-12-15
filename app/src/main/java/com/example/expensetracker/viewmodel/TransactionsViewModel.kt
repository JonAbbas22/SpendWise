package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.Category
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.models.DateFilterOption
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.repository.SpendWiseRepository
import com.example.expensetracker.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransactionFilterState(
    val searchQuery: String = "",
    val typeFilter: TransactionType? = null, // null = All
    val dateFilter: DateFilterOption = DateFilterOption.ALL,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val selectedCategoryId: Long? = null
)

data class TransactionsUiState(
    val allTransactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val filter: TransactionFilterState = TransactionFilterState(),
    val currencySymbol: String = "$",
    val filteredIncomeTotal: Double = 0.0,
    val filteredExpenseTotal: Double = 0.0
)

class TransactionsViewModel(
    private val repository: SpendWiseRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(TransactionFilterState())

    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.transactionsFlow,
        repository.categoriesFlow,
        repository.userSettingsFlow,
        _filterState
    ) { transactions, categories, settings, filter ->
        val filtered = applyFilters(transactions, filter)
        TransactionsUiState(
            allTransactions = transactions,
            filteredTransactions = filtered,
            categories = categories,
            filter = filter,
            currencySymbol = settings.currencySymbol,
            filteredIncomeTotal = filtered.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
            filteredExpenseTotal = filtered.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState()
    )

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun updateTypeFilter(type: TransactionType?) {
        _filterState.update { it.copy(typeFilter = type) }
    }

    fun updateDateFilter(option: DateFilterOption, startMillis: Long? = null, endMillis: Long? = null) {
        _filterState.update {
            it.copy(
                dateFilter = option,
                customStartMillis = if (option == DateFilterOption.CUSTOM) startMillis else null,
                customEndMillis = if (option == DateFilterOption.CUSTOM) endMillis else null
            )
        }
    }

    fun updateCategoryFilter(categoryId: Long?) {
        _filterState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun clearFilters() {
        _filterState.value = TransactionFilterState()
    }

    suspend fun getTransactionById(id: Long): Transaction? = repository.getTransactionById(id)

    fun saveTransaction(
        id: Long = 0L,
        title: String,
        amount: Double,
        type: TransactionType,
        category: Category,
        dateMillis: Long,
        description: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                Transaction(
                    id = id,
                    title = title.trim(),
                    amount = amount,
                    type = type,
                    categoryId = category.id,
                    categoryName = category.name,
                    categoryIconName = category.iconName,
                    categoryColorHex = category.colorHex,
                    dateMillis = dateMillis,
                    description = description.trim()
                )
            )
            onSaved()
        }
    }

    fun deleteTransaction(id: Long, onDeleted: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            onDeleted?.invoke()
        }
    }

    fun restoreTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.restoreTransaction(transaction)
        }
    }

    fun addCustomCategory(
        name: String,
        iconName: String,
        colorHex: Long,
        scope: CategoryScope,
        onResult: (Result<Category>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.addCustomCategory(name, iconName, colorHex, scope)
            onResult(result)
        }
    }

    private fun applyFilters(
        transactions: List<Transaction>,
        filter: TransactionFilterState
    ): List<Transaction> {
        val query = filter.searchQuery.trim().lowercase()
        val now = System.currentTimeMillis()
        val (dateStart, dateEnd) = when (filter.dateFilter) {
            DateFilterOption.ALL -> null to null
            DateFilterOption.TODAY -> DateUtils.startOfDay(now) to DateUtils.endOfDay(now)
            DateFilterOption.THIS_WEEK -> DateUtils.startOfWeek(now) to DateUtils.endOfDay(now)
            DateFilterOption.THIS_MONTH -> DateUtils.startOfMonth(now) to DateUtils.endOfMonth(now)
            DateFilterOption.CUSTOM -> {
                val start = filter.customStartMillis?.let { DateUtils.startOfDay(it) }
                val end = filter.customEndMillis?.let { DateUtils.endOfDay(it) }
                start to end
            }
        }

        return transactions.filter { tx ->
            val matchesQuery = query.isEmpty() ||
                tx.title.lowercase().contains(query) ||
                tx.categoryName.lowercase().contains(query) ||
                tx.description.lowercase().contains(query)

            val matchesType = filter.typeFilter == null || tx.type == filter.typeFilter
            val matchesCategory = filter.selectedCategoryId == null || tx.categoryId == filter.selectedCategoryId
            val matchesDate = (dateStart == null || tx.dateMillis >= dateStart) &&
                (dateEnd == null || tx.dateMillis <= dateEnd)

            matchesQuery && matchesType && matchesCategory && matchesDate
        }
    }
}

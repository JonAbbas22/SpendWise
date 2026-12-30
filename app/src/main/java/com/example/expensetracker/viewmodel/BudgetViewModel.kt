package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.models.Category
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.repository.SpendWiseRepository
import com.example.expensetracker.utils.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetUiState(
    val monthKey: String = DateUtils.monthKey(),
    val monthLabel: String = DateUtils.formatMonthYear(DateUtils.monthKey()),
    val currencySymbol: String = "$",
    val overallBudget: BudgetProgress? = null,
    val categoryBudgets: List<BudgetProgress> = emptyList(),
    val expenseCategories: List<Category> = emptyList(),
    val alerts: List<BudgetProgress> = emptyList()
)

class BudgetViewModel(
    private val repository: SpendWiseRepository
) : ViewModel() {

    private val currentMonthKey = DateUtils.monthKey()

    val uiState: StateFlow<BudgetUiState> = combine(
        repository.observeBudgetsWithProgress(currentMonthKey),
        repository.categoriesFlow,
        repository.userSettingsFlow
    ) { budgets, categories, settings ->
        val overall = budgets.firstOrNull { it.categoryId == null }
        val categoryBudgets = budgets.filter { it.categoryId != null }
        val alerts = budgets.filter {
            it.status == BudgetStatus.WARNING || it.status == BudgetStatus.EXCEEDED
        }
        BudgetUiState(
            monthKey = currentMonthKey,
            monthLabel = DateUtils.formatMonthYear(currentMonthKey),
            currencySymbol = settings.currencySymbol,
            overallBudget = overall,
            categoryBudgets = categoryBudgets,
            expenseCategories = categories.filter { it.scope != CategoryScope.INCOME },
            alerts = alerts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetUiState()
    )

    fun saveMonthlyBudget(limitAmount: Double) {
        viewModelScope.launch {
            repository.upsertBudget(currentMonthKey, categoryId = null, limitAmount = limitAmount)
        }
    }

    fun saveCategoryBudget(categoryId: Long, limitAmount: Double) {
        viewModelScope.launch {
            repository.upsertBudget(currentMonthKey, categoryId = categoryId, limitAmount = limitAmount)
        }
    }

    fun deleteBudget(budgetId: Long) {
        viewModelScope.launch {
            repository.deleteBudget(budgetId)
        }
    }
}

package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.models.ChartPoint
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.models.UserSettings
import com.example.expensetracker.repository.SpendWiseRepository
import com.example.expensetracker.utils.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val userName: String = "Alex Morgan",
    val currencySymbol: String = "$",
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val monthlySpending: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val monthlyExpenseChart: List<ChartPoint> = emptyList(),
    val overallBudget: BudgetProgress? = null,
    val budgetWarnings: List<BudgetProgress> = emptyList(),
    val currentMonthLabel: String = DateUtils.formatMonthYear(DateUtils.monthKey())
)

class DashboardViewModel(
    repository: SpendWiseRepository
) : ViewModel() {

    private val currentMonthKey = DateUtils.monthKey()

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.transactionsFlow,
        repository.observeBudgetsWithProgress(currentMonthKey),
        repository.userSettingsFlow
    ) { transactions, budgets, settings ->
        buildDashboardState(transactions, budgets, settings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    private fun buildDashboardState(
        transactions: List<Transaction>,
        budgets: List<BudgetProgress>,
        settings: UserSettings
    ): DashboardUiState {
        val totalIncome = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val totalExpenses = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val totalBalance = totalIncome - totalExpenses

        val monthStart = DateUtils.startOfMonth()
        val monthEnd = DateUtils.endOfMonth()
        val monthTx = transactions.filter { it.dateMillis in monthStart..monthEnd }
        val monthlySpending = monthTx
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val monthlyIncome = monthTx
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }

        // Last 6 months expense bar chart using real transaction data
        val monthlyPoints = (5 downTo 0).map { monthsAgo ->
            val (start, end) = DateUtils.monthsAgoStart(monthsAgo)
            val label = DateUtils.formatShortMonth(start)
            val periodTx = transactions.filter { it.dateMillis in start..end }
            ChartPoint(
                label = label,
                income = periodTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = periodTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }

        val overallBudget = budgets.firstOrNull { it.categoryId == null }
        val warnings = budgets.filter {
            it.status == BudgetStatus.WARNING || it.status == BudgetStatus.EXCEEDED
        }

        return DashboardUiState(
            userName = settings.userName,
            currencySymbol = settings.currencySymbol,
            totalBalance = totalBalance,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            monthlySpending = monthlySpending,
            monthlyIncome = monthlyIncome,
            recentTransactions = transactions.take(5),
            monthlyExpenseChart = monthlyPoints,
            overallBudget = overallBudget,
            budgetWarnings = warnings,
            currentMonthLabel = DateUtils.formatMonthYear(currentMonthKey)
        )
    }
}

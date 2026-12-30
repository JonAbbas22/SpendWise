package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.AnalyticsTimeframe
import com.example.expensetracker.models.CategoryBreakdown
import com.example.expensetracker.models.ChartPoint
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.repository.SpendWiseRepository
import com.example.expensetracker.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class AnalyticsUiState(
    val selectedTimeframe: AnalyticsTimeframe = AnalyticsTimeframe.MONTHLY,
    val currencySymbol: String = "$",
    val weeklyExpensesTotal: Double = 0.0,
    val monthlyExpensesTotal: Double = 0.0,
    val yearlyExpensesTotal: Double = 0.0,
    val periodIncome: Double = 0.0,
    val periodExpenses: Double = 0.0,
    val netSavings: Double = 0.0,
    val incomeVsExpensePoints: List<ChartPoint> = emptyList(),
    val spendingTrendPoints: List<ChartPoint> = emptyList(),
    val categoryBreakdowns: List<CategoryBreakdown> = emptyList(),
    val highestSpendingCategory: CategoryBreakdown? = null
)

class AnalyticsViewModel(
    repository: SpendWiseRepository
) : ViewModel() {

    private val _selectedTimeframe = MutableStateFlow(AnalyticsTimeframe.MONTHLY)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        repository.transactionsFlow,
        repository.userSettingsFlow,
        _selectedTimeframe
    ) { transactions, settings, timeframe ->
        computeAnalytics(transactions, settings.currencySymbol, timeframe)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    fun selectTimeframe(timeframe: AnalyticsTimeframe) {
        _selectedTimeframe.value = timeframe
    }

    private fun computeAnalytics(
        transactions: List<Transaction>,
        currencySymbol: String,
        timeframe: AnalyticsTimeframe
    ): AnalyticsUiState {
        val now = System.currentTimeMillis()
        val weekStart = DateUtils.startOfWeek(now)
        val monthStart = DateUtils.startOfMonth(now)
        val yearStart = DateUtils.startOfYear(now)
        val endToday = DateUtils.endOfDay(now)

        val weeklyExpensesTotal = transactions
            .filter { it.type == TransactionType.EXPENSE && it.dateMillis in weekStart..endToday }
            .sumOf { it.amount }
        val monthlyExpensesTotal = transactions
            .filter { it.type == TransactionType.EXPENSE && it.dateMillis in monthStart..DateUtils.endOfMonth(now) }
            .sumOf { it.amount }
        val yearlyExpensesTotal = transactions
            .filter { it.type == TransactionType.EXPENSE && it.dateMillis in yearStart..endToday }
            .sumOf { it.amount }

        val periodRangeStart = when (timeframe) {
            AnalyticsTimeframe.WEEKLY -> weekStart
            AnalyticsTimeframe.MONTHLY -> monthStart
            AnalyticsTimeframe.YEARLY -> yearStart
        }
        val periodTransactions = transactions.filter { it.dateMillis >= periodRangeStart }

        val periodIncome = periodTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val periodExpenses = periodTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val chartPoints = when (timeframe) {
            AnalyticsTimeframe.WEEKLY -> buildWeeklyPoints(transactions)
            AnalyticsTimeframe.MONTHLY -> buildMonthlyPoints(transactions)
            AnalyticsTimeframe.YEARLY -> buildYearlyPoints(transactions)
        }

        val expenseTx = periodTransactions.filter { it.type == TransactionType.EXPENSE }
        val breakdowns = if (periodExpenses > 0.0) {
            expenseTx
                .groupBy { it.categoryId }
                .map { (catId, group) ->
                    val first = group.first()
                    val sum = group.sumOf { it.amount }
                    CategoryBreakdown(
                        categoryId = catId,
                        categoryName = first.categoryName,
                        iconName = first.categoryIconName,
                        colorHex = first.categoryColorHex,
                        amount = sum,
                        percentage = ((sum / periodExpenses) * 100.0).toFloat()
                    )
                }
                .sortedByDescending { it.amount }
        } else {
            emptyList()
        }

        return AnalyticsUiState(
            selectedTimeframe = timeframe,
            currencySymbol = currencySymbol,
            weeklyExpensesTotal = weeklyExpensesTotal,
            monthlyExpensesTotal = monthlyExpensesTotal,
            yearlyExpensesTotal = yearlyExpensesTotal,
            periodIncome = periodIncome,
            periodExpenses = periodExpenses,
            netSavings = periodIncome - periodExpenses,
            incomeVsExpensePoints = chartPoints,
            spendingTrendPoints = chartPoints,
            categoryBreakdowns = breakdowns,
            highestSpendingCategory = breakdowns.firstOrNull()
        )
    }

    private fun buildWeeklyPoints(transactions: List<Transaction>): List<ChartPoint> {
        return (6 downTo 0).map { daysAgo ->
            val dayMillis = DateUtils.daysAgo(daysAgo)
            val start = DateUtils.startOfDay(dayMillis)
            val end = DateUtils.endOfDay(dayMillis)
            val dayTx = transactions.filter { it.dateMillis in start..end }
            ChartPoint(
                label = DateUtils.formatDayOfWeek(dayMillis),
                income = dayTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = dayTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }
    }

    private fun buildMonthlyPoints(transactions: List<Transaction>): List<ChartPoint> {
        // 4 week buckets inside the current month
        val cal = Calendar.getInstance()
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthStart = DateUtils.startOfMonth(cal.timeInMillis)
        val ranges = listOf(
            1..7,
            8..14,
            15..21,
            22..maxDay
        )
        return ranges.mapIndexed { idx, dayRange ->
            val startCal = Calendar.getInstance().apply {
                timeInMillis = monthStart
                set(Calendar.DAY_OF_MONTH, dayRange.first)
            }
            val endCal = Calendar.getInstance().apply {
                timeInMillis = monthStart
                set(Calendar.DAY_OF_MONTH, dayRange.last)
            }
            val start = DateUtils.startOfDay(startCal.timeInMillis)
            val end = DateUtils.endOfDay(endCal.timeInMillis)
            val bucketTx = transactions.filter { it.dateMillis in start..end }
            ChartPoint(
                label = "W${idx + 1}",
                income = bucketTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = bucketTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }
    }

    private fun buildYearlyPoints(transactions: List<Transaction>): List<ChartPoint> {
        return (5 downTo 0).map { monthsAgo ->
            val (start, end) = DateUtils.monthsAgoStart(monthsAgo)
            val monthTx = transactions.filter { it.dateMillis in start..end }
            ChartPoint(
                label = DateUtils.formatShortMonth(start),
                income = monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }
    }
}

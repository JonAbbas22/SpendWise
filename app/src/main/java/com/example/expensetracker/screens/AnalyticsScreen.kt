package com.example.expensetracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.CategoryDonutChart
import com.example.expensetracker.components.EmptyStateView
import com.example.expensetracker.components.IncomeExpenseComparisonChart
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.SpendingTrendLineChart
import com.example.expensetracker.models.AnalyticsTimeframe
import com.example.expensetracker.models.CategoryBreakdown
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.CategoryIcons
import com.example.expensetracker.utils.CurrencyFormatter
import com.example.expensetracker.viewmodel.AnalyticsUiState

@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onSelectTimeframe: (AnalyticsTimeframe) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Analytics & Reports",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live financial insights from your recorded transactions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpendWiseTheme.colors.textSecondary
                    )
                }
            }

            // Timeframe Segmented Selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SpendWiseTheme.colors.card)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnalyticsTimeframe.entries.forEach { timeframe ->
                        val selected = uiState.selectedTimeframe == timeframe
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTimeframe(timeframe) },
                            color = if (selected) NeonLime else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = timeframe.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) DarkBackground else SpendWiseTheme.colors.textSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Weekly / Monthly / Yearly Expense Summary Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpenseSummaryMiniCard(
                        label = "Weekly",
                        amount = CurrencyFormatter.formatCompact(uiState.weeklyExpensesTotal, uiState.currencySymbol),
                        isHighlighted = uiState.selectedTimeframe == AnalyticsTimeframe.WEEKLY,
                        modifier = Modifier.weight(1f)
                    )
                    ExpenseSummaryMiniCard(
                        label = "Monthly",
                        amount = CurrencyFormatter.formatCompact(uiState.monthlyExpensesTotal, uiState.currencySymbol),
                        isHighlighted = uiState.selectedTimeframe == AnalyticsTimeframe.MONTHLY,
                        modifier = Modifier.weight(1f)
                    )
                    ExpenseSummaryMiniCard(
                        label = "Yearly",
                        amount = CurrencyFormatter.formatCompact(uiState.yearlyExpensesTotal, uiState.currencySymbol),
                        isHighlighted = uiState.selectedTimeframe == AnalyticsTimeframe.YEARLY,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Period Cash Flow & Highest Spending Category
            item {
                SpendWiseCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${uiState.selectedTimeframe.label} Summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryMetricColumn(
                            label = "Income",
                            value = CurrencyFormatter.format(uiState.periodIncome, uiState.currencySymbol),
                            color = SpendWiseTheme.colors.income
                        )
                        SummaryMetricColumn(
                            label = "Expenses",
                            value = CurrencyFormatter.format(uiState.periodExpenses, uiState.currencySymbol),
                            color = SpendWiseTheme.colors.expense
                        )
                        SummaryMetricColumn(
                            label = "Net Savings",
                            value = CurrencyFormatter.format(uiState.netSavings, uiState.currencySymbol),
                            color = if (uiState.netSavings >= 0) SpendWiseTheme.colors.accentText else SpendWiseTheme.colors.expense
                        )
                    }
                }
            }

            // Highest Spending Category Spotlight
            if (uiState.highestSpendingCategory != null) {
                val top = uiState.highestSpendingCategory
                val topColor = Color(top.colorHex)
                item {
                    SpendWiseCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = topColor.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(topColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = CategoryIcons.fromKey(top.iconName),
                                    contentDescription = top.categoryName,
                                    tint = topColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = SpendWiseTheme.colors.warning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Highest Spending Category",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SpendWiseTheme.colors.textSecondary
                                    )
                                }
                                Text(
                                    text = top.categoryName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SpendWiseTheme.colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(top.amount, uiState.currencySymbol),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SpendWiseTheme.colors.expense,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${top.percentage.toInt()}% of spend",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpendWiseTheme.colors.accentText
                                )
                            }
                        }
                    }
                }
            }

            // Charts Section
            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IncomeExpenseChartCard(uiState = uiState, modifier = Modifier.weight(1f))
                        SpendingTrendChartCard(uiState = uiState, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                item { IncomeExpenseChartCard(uiState = uiState) }
                item { SpendingTrendChartCard(uiState = uiState) }
            }

            // Category-Wise Spending Donut Chart
            item {
                SpendWiseCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Category-wise Spending",
                        style = MaterialTheme.typography.titleMedium,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap a ring segment to inspect details",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpendWiseTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    CategoryDonutChart(
                        breakdowns = uiState.categoryBreakdowns,
                        currencySymbol = uiState.currencySymbol
                    )
                }
            }

            if (uiState.categoryBreakdowns.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.Analytics,
                        title = "No Expense Breakdown Available",
                        subtitle = "Record expenses in this ${uiState.selectedTimeframe.label.lowercase()} period to see detailed category analytics."
                    )
                }
            } else {
                items(
                    items = uiState.categoryBreakdowns,
                    key = { it.categoryId }
                ) { breakdown ->
                    CategoryBreakdownRow(
                        breakdown = breakdown,
                        currencySymbol = uiState.currencySymbol
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun IncomeExpenseChartCard(
    uiState: AnalyticsUiState,
    modifier: Modifier = Modifier
) {
    SpendWiseCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Income vs Expenses",
            style = MaterialTheme.typography.titleMedium,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${uiState.selectedTimeframe.label} cash flow comparison",
            style = MaterialTheme.typography.bodyMedium,
            color = SpendWiseTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        IncomeExpenseComparisonChart(
            points = uiState.incomeVsExpensePoints,
            currencySymbol = uiState.currencySymbol
        )
    }
}

@Composable
private fun SpendingTrendChartCard(
    uiState: AnalyticsUiState,
    modifier: Modifier = Modifier
) {
    SpendWiseCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Spending Trends",
            style = MaterialTheme.typography.titleMedium,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tap points to inspect period spending",
            style = MaterialTheme.typography.bodyMedium,
            color = SpendWiseTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        SpendingTrendLineChart(
            points = uiState.spendingTrendPoints,
            currencySymbol = uiState.currencySymbol
        )
    }
}

@Composable
private fun ExpenseSummaryMiniCard(
    label: String,
    amount: String,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    SpendWiseCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        borderColor = if (isHighlighted) NeonLime else SpendWiseTheme.colors.outlineSubtle.copy(alpha = 0.6f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isHighlighted) SpendWiseTheme.colors.accentText else SpendWiseTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            color = SpendWiseTheme.colors.textPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryMetricColumn(
    label: String,
    value: String,
    color: Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SpendWiseTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CategoryBreakdownRow(
    breakdown: CategoryBreakdown,
    currencySymbol: String
) {
    val color = Color(breakdown.colorHex)
    SpendWiseCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryIcons.fromKey(breakdown.iconName),
                    contentDescription = breakdown.categoryName,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = breakdown.categoryName,
                        style = MaterialTheme.typography.titleSmall,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = CurrencyFormatter.format(breakdown.amount, currencySymbol),
                        style = MaterialTheme.typography.titleSmall,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { (breakdown.percentage / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = color,
                        trackColor = SpendWiseTheme.colors.cardElevated,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "${breakdown.percentage.toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpendWiseTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

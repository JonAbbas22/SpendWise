package com.example.expensetracker.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.EmptyStateView
import com.example.expensetracker.components.MonthlyExpenseBarChart
import com.example.expensetracker.components.SectionHeader
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.TransactionItemCard
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.CurrencyFormatter
import com.example.expensetracker.viewmodel.DashboardUiState

@Composable
fun HomeDashboardScreen(
    uiState: DashboardUiState,
    onQuickAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onSeeAllTransactions: () -> Unit,
    onNavigateToBudget: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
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
            // Greeting Header + Quick Add
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hello, ${uiState.userName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SpendWiseTheme.colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${uiState.currentMonthLabel} • Smart Overview",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpendWiseTheme.colors.textSecondary
                        )
                    }

                    Button(
                        onClick = onQuickAddTransaction,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonLime,
                            contentColor = DarkBackground
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Quick Add Transaction",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quick Add",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Total Balance & Cash Flow Card
            item {
                BalanceHeroCard(uiState = uiState)
            }

            // Budget Warning Alert if any
            if (uiState.budgetWarnings.isNotEmpty()) {
                item {
                    val topWarning = uiState.budgetWarnings.first()
                    val isExceeded = topWarning.status == BudgetStatus.EXCEEDED
                    val alertColor = if (isExceeded) SpendWiseTheme.colors.expense else SpendWiseTheme.colors.warning
                    val alertBg = if (isExceeded) SpendWiseTheme.colors.expenseSoft else SpendWiseTheme.colors.warningSoft
                    SpendWiseCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = alertBg,
                        borderColor = alertColor.copy(alpha = 0.45f),
                        onClick = onNavigateToBudget,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = alertColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isExceeded) {
                                        "${topWarning.categoryName} budget exceeded"
                                    } else {
                                        "${topWarning.categoryName} at ${topWarning.utilizationPercent.toInt()}% of budget"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = alertColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap to review your monthly spending limits",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SpendWiseTheme.colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Add Entry",
                        icon = Icons.Rounded.Add,
                        accent = NeonLime,
                        onClick = onQuickAddTransaction,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "Analytics",
                        icon = Icons.Rounded.BarChart,
                        accent = Color(0xFF29B6F6),
                        onClick = onNavigateToAnalytics,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "Budgets",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accent = SpendWiseTheme.colors.income,
                        onClick = onNavigateToBudget,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Monthly Expense Chart + Budget Overview (responsive 2-col on tablets)
            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MonthlyExpenseChartCard(
                            uiState = uiState,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetOverviewCard(
                            budget = uiState.overallBudget,
                            monthlySpending = uiState.monthlySpending,
                            currencySymbol = uiState.currencySymbol,
                            onNavigateToBudget = onNavigateToBudget,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    MonthlyExpenseChartCard(uiState = uiState)
                }
                item {
                    BudgetOverviewCard(
                        budget = uiState.overallBudget,
                        monthlySpending = uiState.monthlySpending,
                        currencySymbol = uiState.currencySymbol,
                        onNavigateToBudget = onNavigateToBudget
                    )
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = "Recent Transactions",
                    actionLabel = if (uiState.recentTransactions.isNotEmpty()) "See All" else null,
                    onActionClick = onSeeAllTransactions
                )
            }

            if (uiState.recentTransactions.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        title = "No Transactions Yet",
                        subtitle = "Tap Quick Add to record your first income or expense in SpendWise.",
                        actionText = "Add Transaction",
                        onAction = onQuickAddTransaction
                    )
                }
            } else {
                items(
                    items = uiState.recentTransactions,
                    key = { it.id }
                ) { transaction ->
                    TransactionItemCard(
                        transaction = transaction,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { onEditTransaction(transaction.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun BalanceHeroCard(uiState: DashboardUiState) {
    val balanceColor = if (uiState.totalBalance >= 0) SpendWiseTheme.colors.textPrimary else SpendWiseTheme.colors.expense
    val cardGradient = if (SpendWiseTheme.colors.isDark) {
        Brush.linearGradient(listOf(Color(0xFF23281A), Color(0xFF1A1A1A)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF0F6E3)))
    }

    SpendWiseCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        borderColor = NeonLime.copy(alpha = 0.28f),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Balance",
                    style = MaterialTheme.typography.titleSmall,
                    color = SpendWiseTheme.colors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonLime.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "This Month: ${CurrencyFormatter.formatCompact(uiState.monthlySpending, uiState.currencySymbol)} spent",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpendWiseTheme.colors.accentText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = CurrencyFormatter.format(uiState.totalBalance, uiState.currencySymbol),
                style = MaterialTheme.typography.displaySmall,
                color = balanceColor,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CashFlowPill(
                    label = "Total Income",
                    amount = CurrencyFormatter.format(uiState.totalIncome, uiState.currencySymbol),
                    icon = Icons.Rounded.ArrowDownward,
                    tint = SpendWiseTheme.colors.income,
                    background = SpendWiseTheme.colors.incomeSoft,
                    modifier = Modifier.weight(1f)
                )
                CashFlowPill(
                    label = "Total Expenses",
                    amount = CurrencyFormatter.format(uiState.totalExpenses, uiState.currencySymbol),
                    icon = Icons.Rounded.ArrowUpward,
                    tint = SpendWiseTheme.colors.expense,
                    background = SpendWiseTheme.colors.expenseSoft,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CashFlowPill(
    label: String,
    amount: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SpendWiseTheme.colors.card.copy(alpha = 0.72f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SpendWiseTheme.colors.textSecondary
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.titleSmall,
                color = tint,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SpendWiseCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = SpendWiseTheme.colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MonthlyExpenseChartCard(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier
) {
    SpendWiseCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Monthly Expense Chart",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "6-month spending overview (tap bars)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textSecondary
                )
            }
            Text(
                text = CurrencyFormatter.formatCompact(uiState.monthlySpending, uiState.currencySymbol),
                style = MaterialTheme.typography.titleMedium,
                color = SpendWiseTheme.colors.accentText,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        MonthlyExpenseBarChart(
            points = uiState.monthlyExpenseChart,
            currencySymbol = uiState.currencySymbol
        )
    }
}

@Composable
private fun BudgetOverviewCard(
    budget: BudgetProgress?,
    monthlySpending: Double,
    currencySymbol: String,
    onNavigateToBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    SpendWiseCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onNavigateToBudget
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Budget Overview",
                style = MaterialTheme.typography.titleMedium,
                color = SpendWiseTheme.colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (budget == null) "Set Budget" else "Manage",
                style = MaterialTheme.typography.labelLarge,
                color = SpendWiseTheme.colors.accentText,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (budget == null) {
            Text(
                text = "Spent ${CurrencyFormatter.format(monthlySpending, currencySymbol)} this month",
                style = MaterialTheme.typography.bodyLarge,
                color = SpendWiseTheme.colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap to set a monthly budget limit and receive smart spending warnings.",
                style = MaterialTheme.typography.bodyMedium,
                color = SpendWiseTheme.colors.textSecondary
            )
        } else {
            val targetProgress = (budget.utilizationPercent / 100f).coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = tween(700),
                label = "dashboardBudgetProgress"
            )
            val barColor = when (budget.status) {
                BudgetStatus.SAFE -> NeonLime
                BudgetStatus.WARNING -> SpendWiseTheme.colors.warning
                BudgetStatus.EXCEEDED -> SpendWiseTheme.colors.expense
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${CurrencyFormatter.format(budget.spentAmount, currencySymbol)} spent",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "of ${CurrencyFormatter.format(budget.limitAmount, currencySymbol)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = barColor,
                trackColor = SpendWiseTheme.colors.cardElevated,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (budget.remainingAmount >= 0) {
                        "${CurrencyFormatter.format(budget.remainingAmount, currencySymbol)} remaining"
                    } else {
                        "${CurrencyFormatter.format(-budget.remainingAmount, currencySymbol)} over budget"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (budget.remainingAmount >= 0) SpendWiseTheme.colors.income else SpendWiseTheme.colors.expense,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${budget.utilizationPercent.toInt()}% used",
                    style = MaterialTheme.typography.labelMedium,
                    color = barColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

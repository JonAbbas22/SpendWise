package com.example.expensetracker.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.EmptyStateView
import com.example.expensetracker.components.PrimaryLimeButton
import com.example.expensetracker.components.SectionHeader
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.SpendWiseTextField
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.models.Category
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.CategoryIcons
import com.example.expensetracker.utils.CurrencyFormatter
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.viewmodel.BudgetUiState

@Composable
fun BudgetScreen(
    uiState: BudgetUiState,
    onSaveMonthlyBudget: (Double) -> Unit,
    onSaveCategoryBudget: (Long, Double) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthlyDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategoryBudget by remember { mutableStateOf<BudgetProgress?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Budget Management",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.monthLabel} Spending Limits",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpendWiseTheme.colors.textSecondary
                    )
                }
                IconButton(onClick = { showCategoryDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add category budget",
                        tint = SpendWiseTheme.colors.accentText
                    )
                }
            }
        }

        // Budget Warning Alerts
        if (uiState.alerts.isNotEmpty()) {
            items(uiState.alerts, key = { "alert_${it.budgetId}" }) { alert ->
                val isExceeded = alert.status == BudgetStatus.EXCEEDED
                val color = if (isExceeded) SpendWiseTheme.colors.expense else SpendWiseTheme.colors.warning
                val bg = if (isExceeded) SpendWiseTheme.colors.expenseSoft else SpendWiseTheme.colors.warningSoft
                SpendWiseCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = bg,
                    borderColor = color.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isExceeded) {
                                    "Budget Exceeded: ${alert.categoryName}"
                                } else {
                                    "Approaching Limit: ${alert.categoryName}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = color,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isExceeded) {
                                    "Over by ${CurrencyFormatter.format(-alert.remainingAmount, uiState.currencySymbol)} (${alert.utilizationPercent.toInt()}% used)"
                                } else {
                                    "${alert.utilizationPercent.toInt()}% utilized — ${CurrencyFormatter.format(alert.remainingAmount, uiState.currencySymbol)} left"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = SpendWiseTheme.colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Monthly Overall Budget Card
        item {
            MonthlyBudgetCard(
                budget = uiState.overallBudget,
                currencySymbol = uiState.currencySymbol,
                onEditClick = { showMonthlyDialog = true }
            )
        }

        // Category Budgets Header
        item {
            SectionHeader(
                title = "Category Budgets",
                actionLabel = "+ Add",
                onActionClick = { showCategoryDialog = true }
            )
        }

        if (uiState.categoryBudgets.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No Category Budgets Set",
                    subtitle = "Create limits for Food, Shopping, Transport, or any category to keep spending on track.",
                    actionText = "Set Category Budget",
                    onAction = { showCategoryDialog = true }
                )
            }
        } else {
            items(uiState.categoryBudgets, key = { it.budgetId }) { item ->
                CategoryBudgetCard(
                    budget = item,
                    currencySymbol = uiState.currencySymbol,
                    onEdit = { editingCategoryBudget = item },
                    onDelete = { onDeleteBudget(item.budgetId) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showMonthlyDialog) {
        EditAmountDialog(
            title = "Set Monthly Budget",
            subtitle = "Overall spending target for ${uiState.monthLabel}",
            initialAmount = uiState.overallBudget?.limitAmount?.toString().orEmpty(),
            currencySymbol = uiState.currencySymbol,
            onDismiss = { showMonthlyDialog = false },
            onConfirm = { amount ->
                onSaveMonthlyBudget(amount)
                showMonthlyDialog = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryBudgetDialog(
            categories = uiState.expenseCategories,
            currencySymbol = uiState.currencySymbol,
            onDismiss = { showCategoryDialog = false },
            onConfirm = { categoryId, amount ->
                onSaveCategoryBudget(categoryId, amount)
                showCategoryDialog = false
            }
        )
    }

    if (editingCategoryBudget != null) {
        val target = editingCategoryBudget!!
        EditAmountDialog(
            title = "Edit ${target.categoryName} Budget",
            subtitle = "Update monthly spending limit for ${target.categoryName}",
            initialAmount = target.limitAmount.toString(),
            currencySymbol = uiState.currencySymbol,
            onDismiss = { editingCategoryBudget = null },
            onConfirm = { amount ->
                val catId = target.categoryId
                if (catId != null) {
                    onSaveCategoryBudget(catId, amount)
                }
                editingCategoryBudget = null
            }
        )
    }
}

@Composable
private fun MonthlyBudgetCard(
    budget: BudgetProgress?,
    currencySymbol: String,
    onEditClick: () -> Unit
) {
    SpendWiseCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        borderColor = NeonLime.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Monthly Overall Budget",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total limit across all expense categories",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textSecondary
                )
            }
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit Monthly Budget",
                    tint = SpendWiseTheme.colors.accentText
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (budget == null) {
            PrimaryLimeButton(
                text = "Set Monthly Budget",
                onClick = onEditClick,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            BudgetProgressSection(budget = budget, currencySymbol = currencySymbol)
        }
    }
}

@Composable
private fun CategoryBudgetCard(
    budget: BudgetProgress,
    currencySymbol: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryColor = Color(budget.categoryColorHex)
    SpendWiseCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(categoryColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryIcons.fromKey(budget.categoryIconName),
                    contentDescription = budget.categoryName,
                    tint = categoryColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = budget.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${CurrencyFormatter.format(budget.spentAmount, currencySymbol)} of ${CurrencyFormatter.format(budget.limitAmount, currencySymbol)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textSecondary
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit budget",
                    tint = SpendWiseTheme.colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete budget",
                    tint = SpendWiseTheme.colors.expense,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BudgetProgressSection(budget = budget, currencySymbol = currencySymbol)
    }
}

@Composable
private fun BudgetProgressSection(
    budget: BudgetProgress,
    currencySymbol: String
) {
    val target = (budget.utilizationPercent / 100f).coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(700),
        label = "budgetProgress"
    )
    val barColor = when (budget.status) {
        BudgetStatus.SAFE -> NeonLime
        BudgetStatus.WARNING -> SpendWiseTheme.colors.warning
        BudgetStatus.EXCEEDED -> SpendWiseTheme.colors.expense
    }

    LinearProgressIndicator(
        progress = { animated },
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(8.dp)),
        color = barColor,
        trackColor = SpendWiseTheme.colors.cardElevated,
        strokeCap = StrokeCap.Round
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (budget.remainingAmount >= 0) {
                "Remaining: ${CurrencyFormatter.format(budget.remainingAmount, currencySymbol)}"
            } else {
                "Exceeded by ${CurrencyFormatter.format(-budget.remainingAmount, currencySymbol)}"
            },
            style = MaterialTheme.typography.labelMedium,
            color = if (budget.remainingAmount >= 0) SpendWiseTheme.colors.income else SpendWiseTheme.colors.expense,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${budget.utilizationPercent.toInt()}% utilized",
            style = MaterialTheme.typography.labelMedium,
            color = barColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EditAmountDialog(
    title: String,
    subtitle: String,
    initialAmount: String,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf(initialAmount) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpendWiseTheme.colors.textSecondary
                )
                SpendWiseTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val cleaned = input.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) {
                            amountText = cleaned
                            error = null
                        }
                    },
                    label = "Budget Limit ($currencySymbol)",
                    placeholder = "1000.00",
                    errorMessage = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val err = Validators.validatePositiveAmount(amountText)
                    error = err
                    if (err == null) {
                        onConfirm(amountText.toDouble())
                    }
                }
            ) {
                Text("Save", color = SpendWiseTheme.colors.accentText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryBudgetDialog(
    categories: List<Category>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (Long, Double) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Category Budget", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Select Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = selectedCategory?.id == cat.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonLime,
                                selectedLabelColor = DarkBackground
                            )
                        )
                    }
                }
                SpendWiseTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val cleaned = input.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) {
                            amountText = cleaned
                            error = null
                        }
                    },
                    label = "Monthly Limit ($currencySymbol)",
                    placeholder = "300.00",
                    errorMessage = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val err = Validators.validatePositiveAmount(amountText)
                    val cat = selectedCategory
                    error = err ?: if (cat == null) "Select a category" else null
                    if (error == null && cat != null) {
                        onConfirm(cat.id, amountText.toDouble())
                    }
                }
            ) {
                Text("Save", color = SpendWiseTheme.colors.accentText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

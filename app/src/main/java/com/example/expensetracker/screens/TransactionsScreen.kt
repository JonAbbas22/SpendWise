package com.example.expensetracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.EmptyStateView
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.TransactionItemCard
import com.example.expensetracker.models.DateFilterOption
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.CurrencyFormatter
import com.example.expensetracker.utils.DateUtils
import com.example.expensetracker.viewmodel.TransactionsUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onDateFilterChange: (DateFilterOption, Long?, Long?) -> Unit,
    onCategoryFilterChange: (Long?) -> Unit,
    onClearFilters: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onRestoreTransaction: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingDelete by remember { mutableStateOf<Transaction?>(null) }
    var showDateRangePicker by remember { mutableStateOf(false) }

    val hasActiveFilters = uiState.filter.searchQuery.isNotBlank() ||
        uiState.filter.typeFilter != null ||
        uiState.filter.dateFilter != DateFilterOption.ALL ||
        uiState.filter.selectedCategoryId != null

    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Transaction History",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SpendWiseTheme.colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${uiState.filteredTransactions.size} of ${uiState.allTransactions.size} entries",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpendWiseTheme.colors.textSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hasActiveFilters) {
                            IconButton(onClick = onClearFilters) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterListOff,
                                    contentDescription = "Clear filters",
                                    tint = SpendWiseTheme.colors.accentText
                                )
                            }
                        }
                        IconButton(onClick = onAddTransaction) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add transaction",
                                tint = SpendWiseTheme.colors.accentText
                            )
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.filter.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Search title, category, or notes...",
                            color = SpendWiseTheme.colors.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = SpendWiseTheme.colors.accentText
                        )
                    },
                    trailingIcon = {
                        if (uiState.filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = SpendWiseTheme.colors.textSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = SpendWiseTheme.colors.outlineSubtle,
                        focusedContainerColor = SpendWiseTheme.colors.card,
                        unfocusedContainerColor = SpendWiseTheme.colors.card,
                        focusedTextColor = SpendWiseTheme.colors.textPrimary,
                        unfocusedTextColor = SpendWiseTheme.colors.textPrimary
                    )
                )
            }

            // Type Filter Chips (All / Expense / Income)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.filter.typeFilter == null,
                            onClick = { onTypeFilterChange(null) },
                            label = { Text("All Types") },
                            colors = filterChipColors(uiState.filter.typeFilter == null)
                        )
                    }
                    items(TransactionType.entries) { type ->
                        val selected = uiState.filter.typeFilter == type
                        FilterChip(
                            selected = selected,
                            onClick = { onTypeFilterChange(if (selected) null else type) },
                            label = { Text(type.label) },
                            colors = filterChipColors(selected)
                        )
                    }
                }
            }

            // Date Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DateFilterOption.entries) { option ->
                        val selected = uiState.filter.dateFilter == option
                        val label = if (option == DateFilterOption.CUSTOM && selected &&
                            uiState.filter.customStartMillis != null &&
                            uiState.filter.customEndMillis != null
                        ) {
                            "${DateUtils.formatDayMonth(uiState.filter.customStartMillis)} - ${DateUtils.formatDayMonth(uiState.filter.customEndMillis)}"
                        } else {
                            option.label
                        }

                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (option == DateFilterOption.CUSTOM) {
                                    showDateRangePicker = true
                                } else {
                                    onDateFilterChange(option, null, null)
                                }
                            },
                            label = { Text(label) },
                            colors = filterChipColors(selected)
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val selected = uiState.filter.selectedCategoryId == null
                        FilterChip(
                            selected = selected,
                            onClick = { onCategoryFilterChange(null) },
                            label = { Text("All Categories") },
                            colors = filterChipColors(selected)
                        )
                    }
                    items(uiState.categories, key = { it.id }) { category ->
                        val selected = uiState.filter.selectedCategoryId == category.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onCategoryFilterChange(if (selected) null else category.id)
                            },
                            label = { Text(category.name) },
                            colors = filterChipColors(selected)
                        )
                    }
                }
            }

            // Filtered Totals Banner
            item {
                SpendWiseCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Filtered Income",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpendWiseTheme.colors.textSecondary
                            )
                            Text(
                                text = CurrencyFormatter.format(uiState.filteredIncomeTotal, uiState.currencySymbol),
                                style = MaterialTheme.typography.titleSmall,
                                color = SpendWiseTheme.colors.income,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Filtered Expenses",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpendWiseTheme.colors.textSecondary
                            )
                            Text(
                                text = CurrencyFormatter.format(uiState.filteredExpenseTotal, uiState.currencySymbol),
                                style = MaterialTheme.typography.titleSmall,
                                color = SpendWiseTheme.colors.expense,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Transaction List or Empty State
            if (uiState.filteredTransactions.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.SearchOff,
                        title = if (uiState.allTransactions.isEmpty()) {
                            "No Transactions Recorded"
                        } else {
                            "No Matching Transactions"
                        },
                        subtitle = if (uiState.allTransactions.isEmpty()) {
                            "Start adding your income and expenses to see your complete history here."
                        } else {
                            "Try adjusting your search query, date range, or category filters."
                        },
                        actionText = if (hasActiveFilters) "Reset Filters" else "Add Transaction",
                        onAction = if (hasActiveFilters) onClearFilters else onAddTransaction
                    )
                }
            } else {
                items(
                    items = uiState.filteredTransactions,
                    key = { it.id }
                ) { transaction ->
                    TransactionItemCard(
                        transaction = transaction,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { onEditTransaction(transaction.id) },
                        showActions = true,
                        onEdit = { onEditTransaction(transaction.id) },
                        onDelete = { pendingDelete = transaction }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(64.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Transaction") },
            text = { Text("Delete \"${target.title}\" (${CurrencyFormatter.format(target.amount, uiState.currencySymbol)})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDeleteTransaction(target.id)
                        scope.launch {
                            val res = snackbarHostState.showSnackbar(
                                message = "Deleted \"${target.title}\"",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (res == SnackbarResult.ActionPerformed) {
                                onRestoreTransaction(target)
                            }
                        }
                    }
                ) {
                    Text("Delete", color = SpendWiseTheme.colors.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDateRangePicker) {
        val rangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = uiState.filter.customStartMillis,
            initialSelectedEndDateMillis = uiState.filter.customEndMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = rangeState.selectedStartDateMillis
                        val end = rangeState.selectedEndDateMillis ?: start
                        if (start != null) {
                            onDateFilterChange(DateFilterOption.CUSTOM, start, end)
                        }
                        showDateRangePicker = false
                    }
                ) {
                    Text("Apply", color = SpendWiseTheme.colors.accentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(
                state = rangeState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            )
        }
    }
}

@Composable
private fun filterChipColors(selected: Boolean) = FilterChipDefaults.filterChipColors(
    selectedContainerColor = NeonLime,
    selectedLabelColor = DarkBackground,
    containerColor = SpendWiseTheme.colors.card,
    labelColor = if (selected) DarkBackground else SpendWiseTheme.colors.textPrimary
)

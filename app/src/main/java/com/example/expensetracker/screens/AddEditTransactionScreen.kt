package com.example.expensetracker.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.PrimaryLimeButton
import com.example.expensetracker.components.SecondaryOutlinedButton
import com.example.expensetracker.components.SpendWiseCard
import com.example.expensetracker.components.SpendWiseTextField
import com.example.expensetracker.models.Category
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.models.Transaction
import com.example.expensetracker.models.TransactionType
import com.example.expensetracker.theme.CategoryColors
import com.example.expensetracker.theme.DarkBackground
import com.example.expensetracker.theme.NeonLime
import com.example.expensetracker.theme.SpendWiseTheme
import com.example.expensetracker.utils.CategoryIcons
import com.example.expensetracker.utils.DateUtils
import com.example.expensetracker.utils.Validators

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionScreen(
    transactionId: Long,
    categories: List<Category>,
    currencySymbol: String,
    loadTransaction: suspend (Long) -> Transaction?,
    onSaveTransaction: (
        id: Long,
        title: String,
        amount: Double,
        type: TransactionType,
        category: Category,
        dateMillis: Long,
        description: String
    ) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onAddCustomCategory: (
        name: String,
        iconName: String,
        colorHex: Long,
        scope: CategoryScope,
        onResult: (Result<Category>) -> Unit
    ) -> Unit,
    onCancel: () -> Unit
) {
    val isEditing = transactionId > 0L

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var description by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(!isEditing) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(transactionId) {
        if (isEditing) {
            val existing = loadTransaction(transactionId)
            if (existing != null) {
                title = existing.title
                amountText = existing.amount.toString()
                type = existing.type
                dateMillis = existing.dateMillis
                description = existing.description
                selectedCategory = categories.firstOrNull { it.id == existing.categoryId }
            }
            loaded = true
        }
    }

    // Filter categories relevant to selected transaction type, keeping "Both" always visible
    val visibleCategories = remember(categories, type) {
        val matching = categories.filter { cat ->
            cat.scope == CategoryScope.BOTH ||
                (type == TransactionType.EXPENSE && cat.scope == CategoryScope.EXPENSE) ||
                (type == TransactionType.INCOME && cat.scope == CategoryScope.INCOME)
        }
        matching.ifEmpty { categories }
    }

    LaunchedEffect(visibleCategories, loaded) {
        if (loaded && (selectedCategory == null || visibleCategories.none { it.id == selectedCategory?.id })) {
            selectedCategory = visibleCategories.firstOrNull()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = SpendWiseTheme.colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isEditing) "Edit Transaction" else "Add Transaction",
                    style = MaterialTheme.typography.titleLarge,
                    color = SpendWiseTheme.colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isEditing) {
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Transaction",
                        tint = SpendWiseTheme.colors.expense
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Income / Expense Segmented Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SpendWiseTheme.colors.card)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransactionType.entries.forEach { option ->
                    val selected = type == option
                    val activeColor = if (option == TransactionType.INCOME) {
                        SpendWiseTheme.colors.income
                    } else {
                        SpendWiseTheme.colors.expense
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { type = option },
                        color = if (selected) activeColor.copy(alpha = 0.2f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        border = if (selected) BorderStroke(1.dp, activeColor) else null
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) activeColor else SpendWiseTheme.colors.textSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Title Field
            SpendWiseTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = null
                },
                label = "Transaction Title",
                placeholder = "e.g., Grocery Shopping or Monthly Salary",
                leadingIcon = Icons.Rounded.Title,
                errorMessage = titleError,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // Amount Field
            SpendWiseTextField(
                value = amountText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountText = filtered
                        amountError = null
                    }
                },
                label = "Amount ($currencySymbol)",
                placeholder = "0.00",
                leadingIcon = null,
                errorMessage = amountError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                )
            )

            // Date Field (clickable)
            SpendWiseCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                onClick = { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Date",
                            tint = SpendWiseTheme.colors.accentText
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Date",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpendWiseTheme.colors.textSecondary
                            )
                            Text(
                                text = DateUtils.formatDateShort(dateMillis),
                                style = MaterialTheme.typography.bodyLarge,
                                color = SpendWiseTheme.colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = SpendWiseTheme.colors.accentText
                    )
                }
            }

            // Category Selection
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.titleMedium,
                        color = SpendWiseTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showAddCategoryDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = SpendWiseTheme.colors.accentText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Custom Category",
                            color = SpendWiseTheme.colors.accentText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    visibleCategories.forEach { category ->
                        val isSelected = selectedCategory?.id == category.id
                        val catColor = Color(category.colorHex)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = category
                                categoryError = null
                            },
                            label = { Text(category.name) },
                            leadingIcon = {
                                Icon(
                                    imageVector = CategoryIcons.fromKey(category.iconName),
                                    contentDescription = null,
                                    tint = if (isSelected) DarkBackground else catColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonLime,
                                selectedLabelColor = DarkBackground,
                                containerColor = SpendWiseTheme.colors.card,
                                labelColor = SpendWiseTheme.colors.textPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = SpendWiseTheme.colors.outlineSubtle,
                                selectedBorderColor = NeonLime
                            )
                        )
                    }
                }

                if (categoryError != null) {
                    Text(
                        text = categoryError!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = SpendWiseTheme.colors.expense,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Description Field
            SpendWiseTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description (Optional)",
                placeholder = "Add notes, receipt details, or merchant...",
                leadingIcon = Icons.Rounded.Description,
                singleLine = false,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Bottom Save & Cancel Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryOutlinedButton(
                text = "Cancel",
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            )
            PrimaryLimeButton(
                text = if (isEditing) "Update" else "Save",
                onClick = {
                    val tErr = Validators.validateTransactionTitle(title)
                    val aErr = Validators.validatePositiveAmount(amountText)
                    val cat = selectedCategory
                    val cErr = if (cat == null) "Please select a category" else null

                    titleError = tErr
                    amountError = aErr
                    categoryError = cErr

                    if (tErr == null && aErr == null && cat != null) {
                        onSaveTransaction(
                            if (isEditing) transactionId else 0L,
                            title,
                            amountText.toDouble(),
                            type,
                            cat,
                            dateMillis,
                            description
                        )
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Confirm", color = SpendWiseTheme.colors.accentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAddCategoryDialog) {
        AddCustomCategoryDialog(
            defaultScope = if (type == TransactionType.INCOME) CategoryScope.INCOME else CategoryScope.EXPENSE,
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name, iconKey, colorHex, scope ->
                onAddCustomCategory(name, iconKey, colorHex, scope) { result ->
                    result.onSuccess { newCat ->
                        selectedCategory = newCat
                        categoryError = null
                        showAddCategoryDialog = false
                    }
                }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Transaction?") },
            text = { Text("Are you sure you want to permanently delete this transaction?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteTransaction(transactionId)
                    }
                ) {
                    Text("Delete", color = SpendWiseTheme.colors.expense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomCategoryDialog(
    defaultScope: CategoryScope,
    onDismiss: () -> Unit,
    onConfirm: (name: String, iconName: String, colorHex: Long, scope: CategoryScope) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var selectedIconKey by remember { mutableStateOf(CategoryIcons.allOptions.first().key) }
    var selectedColor by remember { mutableStateOf(CategoryColors.first()) }
    var scope by remember { mutableStateOf(defaultScope) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Custom Category",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpendWiseTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = "Category Name",
                    placeholder = "e.g., Subscriptions",
                    errorMessage = nameError
                )

                Text(
                    text = "Applies To",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryScope.entries.forEach { option ->
                        FilterChip(
                            selected = scope == option,
                            onClick = { scope = option },
                            label = { Text(option.label) }
                        )
                    }
                }

                Text(
                    text = "Pick Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryColors.forEach { color ->
                        val isChosen = selectedColor == color
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isChosen) {
                                        Modifier.border(2.5.dp, SpendWiseTheme.colors.textPrimary, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }

                Text(
                    text = "Pick Icon",
                    style = MaterialTheme.typography.labelLarge,
                    color = SpendWiseTheme.colors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIcons.allOptions.forEach { iconOpt ->
                        val isChosen = selectedIconKey == iconOpt.key
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isChosen) NeonLime else SpendWiseTheme.colors.cardElevated
                                )
                                .clickable { selectedIconKey = iconOpt.key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconOpt.icon,
                                contentDescription = iconOpt.label,
                                tint = if (isChosen) DarkBackground else SpendWiseTheme.colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val err = Validators.validateCategoryName(name)
                    nameError = err
                    if (err == null) {
                        onConfirm(
                            name.trim(),
                            selectedIconKey,
                            selectedColor.toArgb().toLong() and 0xFFFFFFFFL,
                            scope
                        )
                    }
                }
            ) {
                Text("Add", color = SpendWiseTheme.colors.accentText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

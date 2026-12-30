package com.example.expensetracker.database

import androidx.room.TypeConverter
import com.example.expensetracker.models.CategoryScope
import com.example.expensetracker.models.TransactionType

class Converters {

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.entries.firstOrNull { it.name == value } ?: TransactionType.EXPENSE

    @TypeConverter
    fun fromCategoryScope(scope: CategoryScope): String = scope.name

    @TypeConverter
    fun toCategoryScope(value: String): CategoryScope =
        CategoryScope.entries.firstOrNull { it.name == value } ?: CategoryScope.EXPENSE
}

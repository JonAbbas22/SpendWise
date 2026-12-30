package com.example.expensetracker;

/**
 * Callback interface notifying the host Activity when expenses are mutated.
 */
public interface ExpenseChangeListener {
    void onExpensesChanged();
}

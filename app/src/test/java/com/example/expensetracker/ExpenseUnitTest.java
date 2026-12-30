package com.example.expensetracker;

import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying Expense formatting and sample ArrayList data integrity.
 */
public class ExpenseUnitTest {

    @Test
    public void formatPkr_formatsWholeAndDecimalAmounts() {
        assertEquals("Rs. 2,500", Expense.formatPkr(2500.0));
        assertEquals("Rs. 10,300", Expense.formatPkr(10300.0));
        assertEquals("Rs. 125.50", Expense.formatPkr(125.5));
    }

    @Test
    public void sampleExpenses_containsRequiredFiveItemsAndCorrectTotal() {
        ArrayList<Expense> samples = DatabaseHelper.getSampleExpenses();
        assertEquals(5, samples.size());

        double total = 0.0;
        int foodCount = 0;
        for (Expense expense : samples) {
            total += expense.getAmount();
            if ("Food".equalsIgnoreCase(expense.getCategory())) {
                foodCount++;
            }
        }
        assertEquals(10300.0, total, 0.001);
        assertEquals(1, foodCount);
    }

    @Test
    public void toShareText_containsAllExpenseFields() {
        Expense expense = new Expense(1, "Grocery", 2500.0, "Food", "29 Dec 2026", "Cash");
        String text = expense.toShareText();
        assertTrue(text.contains("Grocery"));
        assertTrue(text.contains("Rs. 2,500"));
        assertTrue(text.contains("Food"));
        assertTrue(text.contains("29 Dec 2026"));
        assertTrue(text.contains("Cash"));
    }
}

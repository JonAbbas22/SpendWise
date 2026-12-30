package com.example.expensetracker;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Instrumented tests verifying SQLite CRUD operations and totals in DatabaseHelper.
 */
@RunWith(AndroidJUnit4.class)
public class DatabaseHelperInstrumentedTest {

    private DatabaseHelper dbHelper;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        dbHelper = new DatabaseHelper(context);
        dbHelper.restoreSampleExpenses();
    }

    @After
    public void tearDown() {
        dbHelper.restoreSampleExpenses();
        dbHelper.close();
    }

    @Test
    public void packageName_isExpenseTracker() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.expensetracker", context.getPackageName());
    }

    @Test
    public void sampleData_seededCorrectly() {
        ArrayList<Expense> all = dbHelper.getAllExpenses();
        assertEquals(5, all.size());
        assertEquals(10300.0, dbHelper.getTotalExpenses(), 0.001);
        assertEquals(1, dbHelper.getExpensesByCategory("Food").size());
        assertEquals(4, dbHelper.getOtherExpensesExcludingFood().size());
    }

    @Test
    public void insertUpdateDelete_workEndToEnd() {
        Expense newExpense = new Expense("Coffee", 450.0, "Food", "29 Dec 2026", "Cash");
        long id = dbHelper.insertExpense(newExpense);
        assertTrue(id > 0);
        assertEquals(6, dbHelper.getExpenseCount());
        assertEquals(10750.0, dbHelper.getTotalExpenses(), 0.001);

        newExpense.setTitle("Iced Coffee");
        newExpense.setAmount(600.0);
        assertEquals(1, dbHelper.updateExpense(newExpense));

        Expense fetched = dbHelper.getExpenseById((int) id);
        assertNotNull(fetched);
        assertEquals("Iced Coffee", fetched.getTitle());
        assertEquals(600.0, fetched.getAmount(), 0.001);

        assertEquals(1, dbHelper.deleteExpense((int) id));
        assertNull(dbHelper.getExpenseById((int) id));
        assertEquals(5, dbHelper.getExpenseCount());
    }
}

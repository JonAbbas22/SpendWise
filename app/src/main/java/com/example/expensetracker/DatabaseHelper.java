package com.example.expensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * SQLite database helper managing the SpendWise expenses table and CRUD operations.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "spendwise.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_EXPENSES = "expenses";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PAYMENT_METHOD = "payment_method";

    private static final String CREATE_TABLE_EXPENSES =
            "CREATE TABLE " + TABLE_EXPENSES + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_TITLE + " TEXT NOT NULL, "
                    + COLUMN_AMOUNT + " REAL NOT NULL, "
                    + COLUMN_CATEGORY + " TEXT NOT NULL, "
                    + COLUMN_DATE + " TEXT NOT NULL, "
                    + COLUMN_PAYMENT_METHOD + " TEXT NOT NULL"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_EXPENSES);
        seedSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        onCreate(db);
    }

    /**
     * Builds the initial demonstration dataset using a Java ArrayList.
     */
    public static ArrayList<Expense> getSampleExpenses() {
        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        ArrayList<Expense> samples = new ArrayList<>();
        samples.add(new Expense("Grocery", 2500.0, "Food", today, "Cash"));
        samples.add(new Expense("Transport", 800.0, "Transport", today, "Cash"));
        samples.add(new Expense("Shopping", 3500.0, "Shopping", today, "Card"));
        samples.add(new Expense("Electricity Bill", 2000.0, "Bills", today, "Bank"));
        samples.add(new Expense("Education", 1500.0, "Education", today, "Online Payment"));
        return samples;
    }

    private void seedSampleData(SQLiteDatabase db) {
        ArrayList<Expense> sampleExpenses = getSampleExpenses();
        for (Expense expense : sampleExpenses) {
            ContentValues values = toContentValues(expense);
            db.insert(TABLE_EXPENSES, null, values);
        }
    }

    private ContentValues toContentValues(Expense expense) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, expense.getTitle());
        values.put(COLUMN_AMOUNT, expense.getAmount());
        values.put(COLUMN_CATEGORY, expense.getCategory());
        values.put(COLUMN_DATE, expense.getDate());
        values.put(COLUMN_PAYMENT_METHOD, expense.getPaymentMethod());
        return values;
    }

    private Expense cursorToExpense(Cursor cursor) {
        return new Expense(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PAYMENT_METHOD))
        );
    }

    /**
     * Inserts a new expense into SQLite and returns the generated row ID.
     */
    public long insertExpense(Expense expense) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE_EXPENSES, null, toContentValues(expense));
        if (id != -1) {
            expense.setId((int) id);
        }
        return id;
    }

    /**
     * Reads all expenses from SQLite ordered newest first.
     */
    public ArrayList<Expense> getAllExpenses() {
        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " DESC"
        );
        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /**
     * Reads expenses matching a specific category (case-insensitive).
     */
    public ArrayList<Expense> getExpensesByCategory(String category) {
        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                "LOWER(" + COLUMN_CATEGORY + ") = LOWER(?)",
                new String[]{category},
                null,
                null,
                COLUMN_ID + " DESC"
        );
        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /**
     * Reads all expenses except those in the Food category.
     */
    public ArrayList<Expense> getOtherExpensesExcludingFood() {
        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                "LOWER(" + COLUMN_CATEGORY + ") != LOWER(?)",
                new String[]{"Food"},
                null,
                null,
                COLUMN_ID + " DESC"
        );
        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /**
     * Reads the most recent expenses up to the given limit.
     */
    public ArrayList<Expense> getRecentExpenses(int limit) {
        ArrayList<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " DESC",
                String.valueOf(limit)
        );
        try {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    /**
     * Fetches a single expense by its database ID.
     */
    public Expense getExpenseById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EXPENSES,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                return cursorToExpense(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    /**
     * Updates an existing expense record identified by expense.getId().
     */
    public int updateExpense(Expense expense) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(
                TABLE_EXPENSES,
                toContentValues(expense),
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(expense.getId())}
        );
    }

    /**
     * Deletes an expense record by database ID.
     */
    public int deleteExpense(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_EXPENSES,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    /**
     * Calculates the total amount of all expenses in SQLite.
     */
    public double getTotalExpenses() {
        return querySum("SELECT COALESCE(SUM(" + COLUMN_AMOUNT + "), 0) FROM " + TABLE_EXPENSES, null);
    }

    /**
     * Calculates the total amount for a specific category.
     */
    public double getTotalExpensesByCategory(String category) {
        return querySum(
                "SELECT COALESCE(SUM(" + COLUMN_AMOUNT + "), 0) FROM " + TABLE_EXPENSES
                        + " WHERE LOWER(" + COLUMN_CATEGORY + ") = LOWER(?)",
                new String[]{category}
        );
    }

    /**
     * Calculates the total amount for all non-Food expenses.
     */
    public double getTotalOtherExpensesExcludingFood() {
        return querySum(
                "SELECT COALESCE(SUM(" + COLUMN_AMOUNT + "), 0) FROM " + TABLE_EXPENSES
                        + " WHERE LOWER(" + COLUMN_CATEGORY + ") != LOWER(?)",
                new String[]{"Food"}
        );
    }

    /**
     * Returns the highest single expense amount, or 0 if empty.
     */
    public double getHighestExpenseAmount() {
        return querySum("SELECT COALESCE(MAX(" + COLUMN_AMOUNT + "), 0) FROM " + TABLE_EXPENSES, null);
    }

    private double querySum(String sql, String[] args) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        } finally {
            cursor.close();
        }
        return 0.0;
    }

    /**
     * Returns total number of expense transactions stored in SQLite.
     */
    public int getExpenseCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_EXPENSES, null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }
        return 0;
    }

    /**
     * Deletes all expenses from SQLite.
     */
    public void clearAllExpenses() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_EXPENSES, null, null);
    }

    /**
     * Restores the default 5 sample expenses (clears existing rows first).
     */
    public void restoreSampleExpenses() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_EXPENSES, null, null);
            seedSampleData(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}

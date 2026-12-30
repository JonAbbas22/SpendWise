package com.example.expensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Activity allowing users to validate and save a new expense to SQLite.
 */
public class AddExpenseActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etAmount;
    private EditText etDate;
    private Spinner spinnerCategory;
    private Spinner spinnerPaymentMethod;
    private DatabaseHelper dbHelper;
    private final Calendar selectedCalendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerPaymentMethod = findViewById(R.id.spinnerPaymentMethod);
        Button btnSave = findViewById(R.id.btnSaveExpense);

        setupSpinners();

        // Default date to today
        etDate.setText(dateFormat.format(selectedCalendar.getTime()));
        etDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveExpense());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.expense_categories,
                android.R.layout.simple_spinner_item
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        ArrayAdapter<CharSequence> paymentAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.payment_methods,
                android.R.layout.simple_spinner_item
        );
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaymentMethod.setAdapter(paymentAdapter);

        // Pre-select user's default payment method from Settings
        String defaultMethod = SpendWisePrefs.getDefaultPaymentMethod(this);
        String[] methods = getResources().getStringArray(R.array.payment_methods);
        for (int i = 0; i < methods.length; i++) {
            if (methods[i].equalsIgnoreCase(defaultMethod)) {
                spinnerPaymentMethod.setSelection(i);
                break;
            }
        }
    }

    private void showDatePicker() {
        int year = selectedCalendar.get(Calendar.YEAR);
        int month = selectedCalendar.get(Calendar.MONTH);
        int day = selectedCalendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    selectedCalendar.set(y, m, d);
                    etDate.setText(dateFormat.format(selectedCalendar.getTime()));
                },
                year,
                month,
                day
        );
        dialog.show();
    }

    private void saveExpense() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String paymentMethod = spinnerPaymentMethod.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError(getString(R.string.err_title_required));
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError(getString(R.string.err_amount_required));
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            etAmount.setError(getString(R.string.err_amount_invalid));
            etAmount.requestFocus();
            return;
        }

        if (amount <= 0) {
            etAmount.setError(getString(R.string.err_amount_invalid));
            etAmount.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(date)) {
            etDate.setError(getString(R.string.err_date_required));
            etDate.requestFocus();
            return;
        }

        Expense expense = new Expense(title, amount, category, date, paymentMethod);
        long insertedId = dbHelper.insertExpense(expense);

        if (insertedId != -1) {
            Toast.makeText(this, R.string.msg_expense_saved, Toast.LENGTH_SHORT).show();
            checkBudgetAlert();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to save expense. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkBudgetAlert() {
        if (!SpendWisePrefs.isNotificationsEnabled(this)) {
            return;
        }
        double total = dbHelper.getTotalExpenses();
        double budget = SpendWisePrefs.getMonthlyBudget(this);
        if (budget > 0 && total > budget) {
            Toast.makeText(
                    this,
                    "Budget alert: You exceeded your monthly limit of " + Expense.formatPkr(budget),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}

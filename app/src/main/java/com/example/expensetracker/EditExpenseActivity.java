package com.example.expensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Activity for editing or deleting an existing expense stored in SQLite.
 */
public class EditExpenseActivity extends AppCompatActivity {

    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";

    private EditText etTitle;
    private EditText etAmount;
    private EditText etDate;
    private Spinner spinnerCategory;
    private Spinner spinnerPaymentMethod;
    private DatabaseHelper dbHelper;
    private Expense currentExpense;
    private final Calendar selectedCalendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        int expenseId = getIntent().getIntExtra(EXTRA_EXPENSE_ID, -1);
        if (expenseId == -1) {
            Toast.makeText(this, "Expense not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentExpense = dbHelper.getExpenseById(expenseId);
        if (currentExpense == null) {
            Toast.makeText(this, "Expense record no longer exists", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvIdBadge = findViewById(R.id.tvEditIdBadge);
        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerPaymentMethod = findViewById(R.id.spinnerPaymentMethod);
        Button btnUpdate = findViewById(R.id.btnUpdateExpense);
        MaterialButton btnDelete = findViewById(R.id.btnDeleteExpense);

        tvIdBadge.setText("Record ID: #" + currentExpense.getId());
        setupSpinners();
        populateFields();

        etDate.setOnClickListener(v -> showDatePicker());
        btnUpdate.setOnClickListener(v -> updateExpense());
        btnDelete.setOnClickListener(v -> confirmDelete());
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
    }

    private void populateFields() {
        etTitle.setText(currentExpense.getTitle());
        double amt = currentExpense.getAmount();
        if (Math.floor(amt) == amt) {
            etAmount.setText(String.valueOf((long) amt));
        } else {
            etAmount.setText(String.valueOf(amt));
        }
        etDate.setText(currentExpense.getDate());

        try {
            Date parsed = dateFormat.parse(currentExpense.getDate());
            if (parsed != null) {
                selectedCalendar.setTime(parsed);
            }
        } catch (ParseException ignored) {
        }

        selectSpinnerValue(spinnerCategory, R.array.expense_categories, currentExpense.getCategory());
        selectSpinnerValue(spinnerPaymentMethod, R.array.payment_methods, currentExpense.getPaymentMethod());
    }

    private void selectSpinnerValue(Spinner spinner, int arrayResId, String target) {
        String[] values = getResources().getStringArray(arrayResId);
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(target)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    selectedCalendar.set(y, m, d);
                    etDate.setText(dateFormat.format(selectedCalendar.getTime()));
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void updateExpense() {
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

        currentExpense.setTitle(title);
        currentExpense.setAmount(amount);
        currentExpense.setCategory(category);
        currentExpense.setDate(date);
        currentExpense.setPaymentMethod(paymentMethod);

        int rows = dbHelper.updateExpense(currentExpense);
        if (rows > 0) {
            Toast.makeText(this, R.string.msg_expense_updated, Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Unable to update expense.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, currentExpense.getTitle()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (dialog, which) -> {
                    dbHelper.deleteExpense(currentExpense.getId());
                    Toast.makeText(this, R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .show();
    }
}

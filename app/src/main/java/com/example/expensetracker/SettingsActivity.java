package com.example.expensetracker;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/**
 * Settings screen managing app preferences and SQLite sample/clear data controls.
 */
public class SettingsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private boolean spinnerInitialized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        SwitchCompat switchNotifications = findViewById(R.id.switchNotifications);
        Spinner spinnerDefaultPayment = findViewById(R.id.spinnerDefaultPayment);
        MaterialButton btnRestoreSample = findViewById(R.id.btnRestoreSample);
        MaterialButton btnClearAll = findViewById(R.id.btnClearAllData);

        switchNotifications.setChecked(SpendWisePrefs.isNotificationsEnabled(this));
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SpendWisePrefs.setNotificationsEnabled(this, isChecked);
            Toast.makeText(
                    this,
                    isChecked ? "Budget alerts enabled" : "Budget alerts disabled",
                    Toast.LENGTH_SHORT
            ).show();
        });

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.payment_methods,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDefaultPayment.setAdapter(adapter);

        String savedMethod = SpendWisePrefs.getDefaultPaymentMethod(this);
        String[] methods = getResources().getStringArray(R.array.payment_methods);
        for (int i = 0; i < methods.length; i++) {
            if (methods[i].equalsIgnoreCase(savedMethod)) {
                spinnerDefaultPayment.setSelection(i);
                break;
            }
        }

        spinnerDefaultPayment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!spinnerInitialized) {
                    spinnerInitialized = true;
                    return;
                }
                String selected = parent.getItemAtPosition(position).toString();
                SpendWisePrefs.setDefaultPaymentMethod(SettingsActivity.this, selected);
                Toast.makeText(SettingsActivity.this, "Default payment: " + selected, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnRestoreSample.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Restore Sample Data")
                .setMessage("This will replace existing expenses with the 5 SpendWise sample expenses.")
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton("Restore", (dialog, which) -> {
                    dbHelper.restoreSampleExpenses();
                    Toast.makeText(this, "Sample expenses restored", Toast.LENGTH_SHORT).show();
                })
                .show());

        btnClearAll.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Clear All Expenses")
                .setMessage("Are you sure you want to delete all expense records from SQLite?")
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton("Clear All", (dialog, which) -> {
                    dbHelper.clearAllExpenses();
                    Toast.makeText(this, "All expenses cleared", Toast.LENGTH_SHORT).show();
                })
                .show());
    }
}

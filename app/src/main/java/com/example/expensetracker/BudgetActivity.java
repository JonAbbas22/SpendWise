package com.example.expensetracker;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Budget Management screen backed by SharedPreferences and SQLite totals.
 */
public class BudgetActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvBudgetAmount;
    private TextView tvBudgetSpent;
    private TextView tvBudgetRemaining;
    private ProgressBar progressBudget;
    private EditText etBudgetInput;
    private LinearLayout layoutCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvBudgetAmount = findViewById(R.id.tvBudgetAmount);
        tvBudgetSpent = findViewById(R.id.tvBudgetSpent);
        tvBudgetRemaining = findViewById(R.id.tvBudgetRemaining);
        progressBudget = findViewById(R.id.progressBudget);
        etBudgetInput = findViewById(R.id.etBudgetInput);
        layoutCategories = findViewById(R.id.layoutBudgetCategories);
        Button btnSaveBudget = findViewById(R.id.btnSaveBudget);

        btnSaveBudget.setOnClickListener(v -> saveBudget());
        loadBudget();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBudget();
    }

    private void loadBudget() {
        double budget = SpendWisePrefs.getMonthlyBudget(this);
        double spent = dbHelper.getTotalExpenses();
        double remaining = budget - spent;

        tvBudgetAmount.setText(Expense.formatPkr(budget));
        tvBudgetSpent.setText("Spent: " + Expense.formatPkr(spent));
        if (remaining >= 0) {
            tvBudgetRemaining.setText("Left: " + Expense.formatPkr(remaining));
            tvBudgetRemaining.setTextColor(getColor(R.color.secondary_green));
        } else {
            tvBudgetRemaining.setText("Over: " + Expense.formatPkr(Math.abs(remaining)));
            tvBudgetRemaining.setTextColor(getColor(R.color.error_red));
        }

        int percent = budget > 0 ? (int) Math.min(100, Math.round((spent / budget) * 100)) : 0;
        progressBudget.setProgress(percent);
        progressBudget.setProgressTintList(ColorStateList.valueOf(
                getColor(percent >= 90 ? R.color.error_red : R.color.secondary_green)
        ));

        etBudgetInput.setText(String.valueOf((long) budget));

        layoutCategories.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        String[] categories = getResources().getStringArray(R.array.expense_categories);
        for (String category : categories) {
            double catTotal = dbHelper.getTotalExpensesByCategory(category);
            int catPercent = budget > 0 ? (int) Math.min(100, Math.round((catTotal / budget) * 100)) : 0;

            View row = inflater.inflate(R.layout.item_category_report, layoutCategories, false);
            FrameLayout iconBg = row.findViewById(R.id.reportIconBg);
            ImageView ivIcon = row.findViewById(R.id.ivReportIcon);
            TextView tvName = row.findViewById(R.id.tvReportCatName);
            TextView tvAmount = row.findViewById(R.id.tvReportCatAmount);
            ProgressBar bar = row.findViewById(R.id.progressReportCat);

            int accent = CategoryStyle.getAccentColor(this, category);
            int bgColor = CategoryStyle.getBackgroundColor(this, category);
            ivIcon.setImageResource(CategoryStyle.getIconRes(category));
            ivIcon.setColorFilter(accent);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(bgColor);
            iconBg.setBackground(circle);

            tvName.setText(category);
            tvAmount.setText(Expense.formatPkr(catTotal) + " (" + catPercent + "%)");
            bar.setProgress(catPercent);
            bar.setProgressTintList(ColorStateList.valueOf(accent));

            layoutCategories.addView(row);
        }
    }

    private void saveBudget() {
        String value = etBudgetInput.getText().toString().trim();
        if (TextUtils.isEmpty(value)) {
            etBudgetInput.setError("Please enter a budget amount");
            return;
        }
        double newBudget;
        try {
            newBudget = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            etBudgetInput.setError("Invalid amount");
            return;
        }
        if (newBudget <= 0) {
            etBudgetInput.setError("Budget must be greater than zero");
            return;
        }
        SpendWisePrefs.setMonthlyBudget(this, newBudget);
        Toast.makeText(this, "Monthly budget updated", Toast.LENGTH_SHORT).show();
        loadBudget();
    }
}

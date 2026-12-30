package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

/**
 * Dashboard screen displaying SpendWise overview, totals, budget progress,
 * and the 5 most recent expenses.
 */
public class DashboardActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseActionListener {

    private static final int RECENT_LIMIT = 5;

    private DatabaseHelper dbHelper;
    private ExpenseAdapter recentAdapter;
    private TextView tvTotal;
    private TextView tvCount;
    private TextView tvRemaining;
    private TextView tvBudgetPercent;
    private TextView tvBudgetHint;
    private TextView tvEmpty;
    private ProgressBar progressBudget;
    private RecyclerView rvRecent;
    private Expense contextSelectedExpense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTotal = findViewById(R.id.tvDashboardTotal);
        tvCount = findViewById(R.id.tvDashboardCount);
        tvRemaining = findViewById(R.id.tvDashboardRemaining);
        tvBudgetPercent = findViewById(R.id.tvDashboardBudgetPercent);
        tvBudgetHint = findViewById(R.id.tvDashboardBudgetHint);
        tvEmpty = findViewById(R.id.tvDashboardEmpty);
        progressBudget = findViewById(R.id.progressDashboardBudget);
        rvRecent = findViewById(R.id.rvRecentExpenses);
        MaterialButton btnAddExpense = findViewById(R.id.btnDashboardAddExpense);
        TextView tvViewAll = findViewById(R.id.tvDashboardViewAll);

        rvRecent.setLayoutManager(new LinearLayoutManager(this));
        recentAdapter = new ExpenseAdapter(this, new ArrayList<>(), this);
        rvRecent.setAdapter(recentAdapter);
        registerForContextMenu(rvRecent);

        btnAddExpense.setOnClickListener(v -> startActivity(new Intent(this, AddExpenseActivity.class)));
        tvViewAll.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        double total = dbHelper.getTotalExpenses();
        int count = dbHelper.getExpenseCount();
        double budget = SpendWisePrefs.getMonthlyBudget(this);
        double remaining = budget - total;

        tvTotal.setText(Expense.formatPkr(total));
        tvCount.setText(String.valueOf(count));
        tvRemaining.setText(Expense.formatPkr(Math.max(remaining, 0)));
        if (remaining < 0) {
            tvRemaining.setTextColor(getColor(R.color.error_red));
        } else {
            tvRemaining.setTextColor(getColor(R.color.secondary_green_dark));
        }

        int percent = budget > 0 ? (int) Math.min(100, Math.round((total / budget) * 100)) : 0;
        progressBudget.setProgress(percent);
        progressBudget.setProgressTintList(android.content.res.ColorStateList.valueOf(
                getColor(percent >= 90 ? R.color.error_red : R.color.secondary_green)
        ));
        tvBudgetPercent.setText(percent + "%");
        tvBudgetHint.setText("Spent " + Expense.formatPkr(total) + " of " + Expense.formatPkr(budget));

        ArrayList<Expense> recent = dbHelper.getRecentExpenses(RECENT_LIMIT);
        recentAdapter.updateExpenses(recent);
        boolean isEmpty = recent.isEmpty();
        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvRecent.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.rvRecentExpenses && contextSelectedExpense != null) {
            menu.setHeaderTitle(contextSelectedExpense.getTitle());
            getMenuInflater().inflate(R.menu.context_menu, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextSelectedExpense == null) {
            return super.onContextItemSelected(item);
        }
        Expense target = contextSelectedExpense;
        contextSelectedExpense = null;
        recentAdapter.clearSelectedExpense();

        int id = item.getItemId();
        if (id == R.id.ctx_edit_expense) {
            onEditExpense(target);
            return true;
        } else if (id == R.id.ctx_delete_expense) {
            onDeleteExpense(target);
            return true;
        } else if (id == R.id.ctx_view_details) {
            onItemClick(target);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onItemClick(Expense expense) {
        Intent intent = new Intent(this, ExpenseDetailsActivity.class);
        intent.putExtra(ExpenseDetailsActivity.EXTRA_EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    @Override
    public void onEditExpense(Expense expense) {
        Intent intent = new Intent(this, EditExpenseActivity.class);
        intent.putExtra(EditExpenseActivity.EXTRA_EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteExpense(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, expense.getTitle()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (dialog, which) -> {
                    dbHelper.deleteExpense(expense.getId());
                    Toast.makeText(this, R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                    loadDashboardData();
                })
                .show();
    }

    @Override
    public void onShareExpense(Expense expense) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, expense.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, expense.toShareText());
        startActivity(Intent.createChooser(shareIntent, getString(R.string.msg_share_via)));
    }

    @Override
    public void onContextMenuPrepare(Expense expense) {
        this.contextSelectedExpense = expense;
    }
}

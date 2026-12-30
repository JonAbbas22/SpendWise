package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Main SpendWise Activity hosting DrawerLayout, NavigationView, Options Menu,
 * summary totals, TabLayout + ViewPager2, and FloatingActionButton.
 */
public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, ExpenseChangeListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TextView tvTotalExpenses;
    private TextView tvExpenseCount;
    private TextView tvNavSubtitle;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        tvTotalExpenses = findViewById(R.id.tvMainTotalExpenses);
        tvExpenseCount = findViewById(R.id.tvMainExpenseCount);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddExpense);

        // Configure Navigation Drawer toggle
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.nav_open,
                R.string.nav_close
        );
        toggle.getDrawerArrowDrawable().setColor(getColor(R.color.white));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            tvNavSubtitle = headerView.findViewById(R.id.tvNavSubtitle);
        }

        // Configure TabLayout + ViewPager2 with 3 Fragment tabs
        ExpensePagerAdapter pagerAdapter = new ExpensePagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case ExpensePagerAdapter.TAB_FOOD:
                    tab.setText(R.string.tab_food_expenses);
                    break;
                case ExpensePagerAdapter.TAB_OTHER:
                    tab.setText(R.string.tab_other_expenses);
                    break;
                case ExpensePagerAdapter.TAB_ALL:
                default:
                    tab.setText(R.string.tab_all_expenses);
                    break;
            }
        }).attach();

        // FAB opens Add Expense screen
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddExpenseActivity.class)));

        // Close drawer on back press if open
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        refreshSummaryAndFragments();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshSummaryAndFragments();
        navigationView.setCheckedItem(R.id.nav_expense_history);
        if (tvNavSubtitle != null) {
            tvNavSubtitle.setText(SpendWisePrefs.getUserName(this));
        }
    }

    @Override
    public void onExpensesChanged() {
        refreshSummaryAndFragments();
    }

    private void refreshSummaryAndFragments() {
        double total = dbHelper.getTotalExpenses();
        int count = dbHelper.getExpenseCount();
        tvTotalExpenses.setText(Expense.formatPkr(total));
        tvExpenseCount.setText(String.valueOf(count));

        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof AllExpensesFragment) {
                ((AllExpensesFragment) fragment).loadExpenses();
            } else if (fragment instanceof FoodExpensesFragment) {
                ((FoodExpensesFragment) fragment).loadExpenses();
            } else if (fragment instanceof OtherExpensesFragment) {
                ((OtherExpensesFragment) fragment).loadExpenses();
            }
        }
    }

    // ==================== OPTIONS MENU ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.opt_home) {
            startActivity(new Intent(this, DashboardActivity.class));
            return true;
        } else if (id == R.id.opt_add_expense) {
            startActivity(new Intent(this, AddExpenseActivity.class));
            return true;
        } else if (id == R.id.opt_expense_history) {
            viewPager.setCurrentItem(ExpensePagerAdapter.TAB_ALL, true);
            Toast.makeText(this, "Showing Expense History", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.opt_budget) {
            startActivity(new Intent(this, BudgetActivity.class));
            return true;
        } else if (id == R.id.opt_reports) {
            startActivity(new Intent(this, ReportsActivity.class));
            return true;
        } else if (id == R.id.opt_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.opt_logout) {
            showLogoutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ==================== NAVIGATION DRAWER ====================

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            startActivity(new Intent(this, DashboardActivity.class));
        } else if (id == R.id.nav_add_expense) {
            startActivity(new Intent(this, AddExpenseActivity.class));
        } else if (id == R.id.nav_expense_history) {
            viewPager.setCurrentItem(ExpensePagerAdapter.TAB_ALL, true);
        } else if (id == R.id.nav_budget) {
            startActivity(new Intent(this, BudgetActivity.class));
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportsActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_logout) {
            showLogoutDialog();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_message)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_logout, (dialog, which) -> {
                    SpendWisePrefs.setLoggedIn(this, false);
                    Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }
}

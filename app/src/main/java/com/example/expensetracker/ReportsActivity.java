package com.example.expensetracker;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Reports screen presenting spending analytics and category percentages from SQLite.
 */
public class ReportsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvTotal;
    private TextView tvCount;
    private TextView tvAverage;
    private TextView tvHighest;
    private LinearLayout layoutCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTotal = findViewById(R.id.tvReportTotal);
        tvCount = findViewById(R.id.tvReportCount);
        tvAverage = findViewById(R.id.tvReportAverage);
        tvHighest = findViewById(R.id.tvReportHighest);
        layoutCategories = findViewById(R.id.layoutReportCategories);

        loadReports();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    private void loadReports() {
        double total = dbHelper.getTotalExpenses();
        int count = dbHelper.getExpenseCount();
        double average = count > 0 ? total / count : 0.0;
        double highest = dbHelper.getHighestExpenseAmount();

        tvTotal.setText(Expense.formatPkr(total));
        tvCount.setText(String.valueOf(count));
        tvAverage.setText(Expense.formatPkr(average));
        tvHighest.setText(Expense.formatPkr(highest));

        layoutCategories.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        String[] categories = getResources().getStringArray(R.array.expense_categories);

        for (String category : categories) {
            double catTotal = dbHelper.getTotalExpensesByCategory(category);
            int percent = total > 0 ? (int) Math.round((catTotal / total) * 100) : 0;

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
            tvAmount.setText(Expense.formatPkr(catTotal) + " (" + percent + "%)");
            bar.setProgress(percent);
            bar.setProgressTintList(ColorStateList.valueOf(accent));

            layoutCategories.addView(row);
        }
    }
}

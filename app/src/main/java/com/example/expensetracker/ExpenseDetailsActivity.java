package com.example.expensetracker;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

/**
 * Displays complete details of a selected expense with Edit, Share, and Delete actions.
 */
public class ExpenseDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_EXPENSE_ID = "extra_expense_id";

    private DatabaseHelper dbHelper;
    private int expenseId;
    private Expense currentExpense;

    private FrameLayout iconContainer;
    private ImageView ivCategoryIcon;
    private TextView tvTitle;
    private TextView tvAmount;
    private TextView tvId;
    private TextView tvCategory;
    private TextView tvDate;
    private TextView tvPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_details);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        expenseId = getIntent().getIntExtra(EXTRA_EXPENSE_ID, -1);
        if (expenseId == -1) {
            Toast.makeText(this, "Expense not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        iconContainer = findViewById(R.id.detailIconContainer);
        ivCategoryIcon = findViewById(R.id.ivDetailCategoryIcon);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvAmount = findViewById(R.id.tvDetailAmount);
        tvId = findViewById(R.id.tvDetailId);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvDate = findViewById(R.id.tvDetailDate);
        tvPayment = findViewById(R.id.tvDetailPayment);

        MaterialButton btnEdit = findViewById(R.id.btnDetailEdit);
        MaterialButton btnShare = findViewById(R.id.btnDetailShare);
        MaterialButton btnDelete = findViewById(R.id.btnDetailDelete);

        btnEdit.setOnClickListener(v -> {
            if (currentExpense != null) {
                Intent intent = new Intent(this, EditExpenseActivity.class);
                intent.putExtra(EditExpenseActivity.EXTRA_EXPENSE_ID, currentExpense.getId());
                startActivity(intent);
            }
        });

        btnShare.setOnClickListener(v -> {
            if (currentExpense != null) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, currentExpense.getTitle());
                shareIntent.putExtra(Intent.EXTRA_TEXT, currentExpense.toShareText());
                startActivity(Intent.createChooser(shareIntent, getString(R.string.msg_share_via)));
            }
        });

        btnDelete.setOnClickListener(v -> confirmDelete());

        loadExpenseDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenseDetails();
    }

    private void loadExpenseDetails() {
        currentExpense = dbHelper.getExpenseById(expenseId);
        if (currentExpense == null) {
            finish();
            return;
        }

        tvTitle.setText(currentExpense.getTitle());
        tvAmount.setText(currentExpense.getFormattedAmount());
        tvId.setText("#" + currentExpense.getId());
        tvCategory.setText(currentExpense.getCategory());
        tvDate.setText(currentExpense.getDate());
        tvPayment.setText(currentExpense.getPaymentMethod());

        int accentColor = CategoryStyle.getAccentColor(this, currentExpense.getCategory());
        int bgColor = CategoryStyle.getBackgroundColor(this, currentExpense.getCategory());

        ivCategoryIcon.setImageResource(CategoryStyle.getIconRes(currentExpense.getCategory()));
        ivCategoryIcon.setColorFilter(accentColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        iconContainer.setBackground(bg);
    }

    private void confirmDelete() {
        if (currentExpense == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, currentExpense.getTitle()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (dialog, which) -> {
                    dbHelper.deleteExpense(currentExpense.getId());
                    Toast.makeText(this, R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}

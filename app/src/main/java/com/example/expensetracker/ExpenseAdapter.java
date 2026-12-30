package com.example.expensetracker;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * Custom RecyclerView adapter for displaying SpendWise expense items.
 * Supports item click, long-press context menu selection, and three-dot PopupMenu.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseActionListener {
        void onItemClick(Expense expense);
        void onEditExpense(Expense expense);
        void onDeleteExpense(Expense expense);
        void onShareExpense(Expense expense);
        void onContextMenuPrepare(Expense expense);
    }

    private final Context context;
    private final ArrayList<Expense> expenses;
    private final OnExpenseActionListener listener;
    private Expense selectedExpense;

    public ExpenseAdapter(Context context, ArrayList<Expense> expenses, OnExpenseActionListener listener) {
        this.context = context;
        this.expenses = expenses != null ? expenses : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        final Expense expense = expenses.get(position);

        holder.tvTitle.setText(expense.getTitle());
        holder.tvAmount.setText(expense.getFormattedAmount());
        holder.tvCategory.setText(expense.getCategory());
        holder.tvDate.setText(expense.getDate());
        holder.tvPaymentMethod.setText(expense.getPaymentMethod());

        int accentColor = CategoryStyle.getAccentColor(context, expense.getCategory());
        int bgColor = CategoryStyle.getBackgroundColor(context, expense.getCategory());

        // Style circular category icon container
        holder.ivCategoryIcon.setImageResource(CategoryStyle.getIconRes(expense.getCategory()));
        holder.ivCategoryIcon.setColorFilter(accentColor);
        GradientDrawable circleBg = new GradientDrawable();
        circleBg.setShape(GradientDrawable.OVAL);
        circleBg.setColor(bgColor);
        holder.categoryIconContainer.setBackground(circleBg);

        // Style category pill badge
        holder.tvCategory.setTextColor(accentColor);
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(999f);
        pillBg.setColor(bgColor);
        holder.tvCategory.setBackground(pillBg);

        // Item click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(expense);
            }
        });

        // Track long-pressed item so Activity/Fragment Context Menu knows which expense was selected
        holder.itemView.setOnLongClickListener(v -> {
            selectedExpense = expense;
            if (listener != null) {
                listener.onContextMenuPrepare(expense);
            }
            return false; // Allow framework ContextMenu to open
        });

        // Three-dot PopupMenu
        holder.btnMoreOptions.setOnClickListener(v -> showPopupMenu(v, expense));
    }

    private void showPopupMenu(View anchor, Expense expense) {
        PopupMenu popupMenu = new PopupMenu(context, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.popup_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener((MenuItem item) -> {
            if (listener == null) {
                return false;
            }
            int itemId = item.getItemId();
            if (itemId == R.id.popup_edit) {
                listener.onEditExpense(expense);
                return true;
            } else if (itemId == R.id.popup_delete) {
                listener.onDeleteExpense(expense);
                return true;
            } else if (itemId == R.id.popup_share) {
                listener.onShareExpense(expense);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    public void updateExpenses(ArrayList<Expense> newExpenses) {
        expenses.clear();
        if (newExpenses != null) {
            expenses.addAll(newExpenses);
        }
        notifyDataSetChanged();
    }

    public Expense getExpenseAt(int position) {
        if (position >= 0 && position < expenses.size()) {
            return expenses.get(position);
        }
        return null;
    }

    public Expense getSelectedExpense() {
        return selectedExpense;
    }

    public void clearSelectedExpense() {
        this.selectedExpense = null;
    }

    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout categoryIconContainer;
        final ImageView ivCategoryIcon;
        final TextView tvTitle;
        final TextView tvAmount;
        final TextView tvCategory;
        final TextView tvDate;
        final TextView tvPaymentMethod;
        final ImageButton btnMoreOptions;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryIconContainer = itemView.findViewById(R.id.categoryIconContainer);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvTitle = itemView.findViewById(R.id.tvExpenseTitle);
            tvAmount = itemView.findViewById(R.id.tvExpenseAmount);
            tvCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvDate = itemView.findViewById(R.id.tvExpenseDate);
            tvPaymentMethod = itemView.findViewById(R.id.tvExpensePaymentMethod);
            btnMoreOptions = itemView.findViewById(R.id.btnMoreOptions);
        }
    }
}

package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * Tab fragment displaying all expenses stored in SQLite.
 */
public class AllExpensesFragment extends Fragment implements ExpenseAdapter.OnExpenseActionListener {

    private DatabaseHelper dbHelper;
    private ExpenseAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyView;
    private TextView tvSubtitle;
    private TextView tvTotal;
    private Expense contextSelectedExpense;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_all_expenses, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        recyclerView = view.findViewById(R.id.rvAllExpenses);
        emptyView = view.findViewById(R.id.layoutEmptyAll);
        tvSubtitle = view.findViewById(R.id.tvTabSubtitle);
        tvTotal = view.findViewById(R.id.tvTabTotal);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExpenseAdapter(requireContext(), new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        // Register RecyclerView for the standard Android Context Menu
        registerForContextMenu(recyclerView);

        loadExpenses();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadExpenses();
    }

    public void loadExpenses() {
        if (dbHelper == null || adapter == null || getContext() == null) {
            return;
        }
        ArrayList<Expense> list = dbHelper.getAllExpenses();
        double total = dbHelper.getTotalExpenses();
        adapter.updateExpenses(list);

        int count = list.size();
        tvSubtitle.setText(count + (count == 1 ? " transaction" : " transactions"));
        tvTotal.setText(Expense.formatPkr(total));

        boolean isEmpty = list.isEmpty();
        emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.rvAllExpenses && contextSelectedExpense != null) {
            menu.setHeaderTitle(contextSelectedExpense.getTitle());
            requireActivity().getMenuInflater().inflate(R.menu.context_menu, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextSelectedExpense == null) {
            return super.onContextItemSelected(item);
        }
        Expense target = contextSelectedExpense;
        contextSelectedExpense = null;
        adapter.clearSelectedExpense();

        int itemId = item.getItemId();
        if (itemId == R.id.ctx_edit_expense) {
            onEditExpense(target);
            return true;
        } else if (itemId == R.id.ctx_delete_expense) {
            onDeleteExpense(target);
            return true;
        } else if (itemId == R.id.ctx_view_details) {
            onItemClick(target);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onItemClick(Expense expense) {
        Intent intent = new Intent(requireContext(), ExpenseDetailsActivity.class);
        intent.putExtra(ExpenseDetailsActivity.EXTRA_EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    @Override
    public void onEditExpense(Expense expense) {
        Intent intent = new Intent(requireContext(), EditExpenseActivity.class);
        intent.putExtra(EditExpenseActivity.EXTRA_EXPENSE_ID, expense.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteExpense(Expense expense) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, expense.getTitle()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (dialog, which) -> {
                    dbHelper.deleteExpense(expense.getId());
                    Toast.makeText(requireContext(), R.string.msg_expense_deleted, Toast.LENGTH_SHORT).show();
                    loadExpenses();
                    if (getActivity() instanceof ExpenseChangeListener) {
                        ((ExpenseChangeListener) getActivity()).onExpensesChanged();
                    }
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

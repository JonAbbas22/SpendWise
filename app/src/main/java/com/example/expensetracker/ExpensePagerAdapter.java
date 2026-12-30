package com.example.expensetracker;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * ViewPager2 adapter supplying the three SpendWise expense tab fragments.
 */
public class ExpensePagerAdapter extends FragmentStateAdapter {

    public static final int TAB_COUNT = 3;
    public static final int TAB_ALL = 0;
    public static final int TAB_FOOD = 1;
    public static final int TAB_OTHER = 2;

    public ExpensePagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_FOOD:
                return new FoodExpensesFragment();
            case TAB_OTHER:
                return new OtherExpensesFragment();
            case TAB_ALL:
            default:
                return new AllExpensesFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}

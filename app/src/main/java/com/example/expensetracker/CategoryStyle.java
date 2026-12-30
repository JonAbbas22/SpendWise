package com.example.expensetracker;

import android.content.Context;

import androidx.core.content.ContextCompat;

/**
 * Maps SpendWise expense categories to consistent icons and colors.
 */
public final class CategoryStyle {

    private CategoryStyle() {
    }

    public static int getIconRes(String category) {
        if (category == null) {
            return R.drawable.ic_category_other;
        }
        switch (category.toLowerCase()) {
            case "food":
                return R.drawable.ic_category_food;
            case "transport":
                return R.drawable.ic_category_transport;
            case "shopping":
                return R.drawable.ic_category_shopping;
            case "education":
                return R.drawable.ic_category_education;
            case "bills":
                return R.drawable.ic_category_bills;
            default:
                return R.drawable.ic_category_other;
        }
    }

    public static int getAccentColor(Context context, String category) {
        int resId = R.color.cat_other;
        if (category != null) {
            switch (category.toLowerCase()) {
                case "food":
                    resId = R.color.cat_food;
                    break;
                case "transport":
                    resId = R.color.cat_transport;
                    break;
                case "shopping":
                    resId = R.color.cat_shopping;
                    break;
                case "education":
                    resId = R.color.cat_education;
                    break;
                case "bills":
                    resId = R.color.cat_bills;
                    break;
                default:
                    resId = R.color.cat_other;
                    break;
            }
        }
        return ContextCompat.getColor(context, resId);
    }

    public static int getBackgroundColor(Context context, String category) {
        int resId = R.color.cat_other_bg;
        if (category != null) {
            switch (category.toLowerCase()) {
                case "food":
                    resId = R.color.cat_food_bg;
                    break;
                case "transport":
                    resId = R.color.cat_transport_bg;
                    break;
                case "shopping":
                    resId = R.color.cat_shopping_bg;
                    break;
                case "education":
                    resId = R.color.cat_education_bg;
                    break;
                case "bills":
                    resId = R.color.cat_bills_bg;
                    break;
                default:
                    resId = R.color.cat_other_bg;
                    break;
            }
        }
        return ContextCompat.getColor(context, resId);
    }
}

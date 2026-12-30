package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences helper for user profile, monthly budget, and app settings.
 */
public final class SpendWisePrefs {

    private static final String PREF_NAME = "spendwise_prefs";
    private static final String KEY_MONTHLY_BUDGET = "monthly_budget";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_DEFAULT_PAYMENT = "default_payment";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_LOGGED_IN = "is_logged_in";

    public static final double DEFAULT_BUDGET = 25000.0;

    private SpendWisePrefs() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static double getMonthlyBudget(Context context) {
        return Double.longBitsToDouble(
                getPrefs(context).getLong(KEY_MONTHLY_BUDGET, Double.doubleToRawLongBits(DEFAULT_BUDGET))
        );
    }

    public static void setMonthlyBudget(Context context, double budget) {
        getPrefs(context).edit()
                .putLong(KEY_MONTHLY_BUDGET, Double.doubleToRawLongBits(budget))
                .apply();
    }

    public static String getUserName(Context context) {
        return getPrefs(context).getString(KEY_USER_NAME, "SpendWise User");
    }

    public static void setUserName(Context context, String name) {
        getPrefs(context).edit().putString(KEY_USER_NAME, name).apply();
    }

    public static String getUserEmail(Context context) {
        return getPrefs(context).getString(KEY_USER_EMAIL, "user@spendwise.app");
    }

    public static void setUserEmail(Context context, String email) {
        getPrefs(context).edit().putString(KEY_USER_EMAIL, email).apply();
    }

    public static String getDefaultPaymentMethod(Context context) {
        return getPrefs(context).getString(KEY_DEFAULT_PAYMENT, "Cash");
    }

    public static void setDefaultPaymentMethod(Context context, String method) {
        getPrefs(context).edit().putString(KEY_DEFAULT_PAYMENT, method).apply();
    }

    public static boolean isNotificationsEnabled(Context context) {
        return getPrefs(context).getBoolean(KEY_NOTIFICATIONS, true);
    }

    public static void setNotificationsEnabled(Context context, boolean enabled) {
        getPrefs(context).edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public static boolean isLoggedIn(Context context) {
        return getPrefs(context).getBoolean(KEY_LOGGED_IN, true);
    }

    public static void setLoggedIn(Context context, boolean loggedIn) {
        getPrefs(context).edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }
}

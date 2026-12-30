package com.example.expensetracker;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Model class representing a single expense record in SpendWise.
 */
public class Expense {

    private int id;
    private String title;
    private double amount;
    private String category;
    private String date;
    private String paymentMethod;

    public Expense() {
    }

    public Expense(String title, double amount, String category, String date, String paymentMethod) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.paymentMethod = paymentMethod;
    }

    public Expense(int id, String title, double amount, String category, String date, String paymentMethod) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.paymentMethod = paymentMethod;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Formats an amount in Pakistani Rupees (e.g., "Rs. 2,500" or "Rs. 2,500.50").
     */
    public static String formatPkr(double value) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        if (Math.floor(value) == value) {
            formatter.setMaximumFractionDigits(0);
            formatter.setMinimumFractionDigits(0);
        } else {
            formatter.setMaximumFractionDigits(2);
            formatter.setMinimumFractionDigits(2);
        }
        return "Rs. " + formatter.format(value);
    }

    public String getFormattedAmount() {
        return formatPkr(amount);
    }

    /**
     * Returns formatted plain-text details suitable for sharing via Intent.ACTION_SEND.
     */
    public String toShareText() {
        return "SpendWise Expense Details\n"
                + "-------------------------\n"
                + "Title: " + title + "\n"
                + "Amount: " + getFormattedAmount() + "\n"
                + "Category: " + category + "\n"
                + "Date: " + date + "\n"
                + "Payment Method: " + paymentMethod;
    }
}

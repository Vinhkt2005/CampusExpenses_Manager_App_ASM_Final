package com.example.se07101campusexpenses.models;

import android.content.Context;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;

public class CategoryBreakdown {
    private String categoryName;
    private double amount;
    private double percentage;
    private int color;
    private int transactionCount;
    
    public CategoryBreakdown() {
    }
    
    public CategoryBreakdown(String categoryName, double amount, double percentage, int color) {
        this.categoryName = categoryName;
        this.amount = amount;
        this.percentage = percentage;
        this.color = color;
    }
    
    // Getters and Setters
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public double getPercentage() {
        return percentage;
    }
    
    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
    
    public int getColor() {
        return color;
    }
    
    public void setColor(int color) {
        this.color = color;
    }
    
    public int getTransactionCount() {
        return transactionCount;
    }
    
    public void setTransactionCount(int transactionCount) {
        this.transactionCount = transactionCount;
    }
    
    // Utility methods
    public String getFormattedAmount() {
        return String.format("$%.2f", amount);
    }
    
    public String getFormattedAmount(Context context) {
        return CurrencyFormatter.formatAmount(context, amount);
    }
    
    public String getFormattedPercentage() {
        return String.format("%.1f%%", percentage);
    }
    
    @Override
    public String toString() {
        return categoryName + ": " + getFormattedAmount() + " (" + getFormattedPercentage() + ")";
    }
}
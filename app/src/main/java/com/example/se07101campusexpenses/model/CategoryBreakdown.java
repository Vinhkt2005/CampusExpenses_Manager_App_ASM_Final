package com.example.se07101campusexpenses.model;

/**
 * ✅ CATEGORY BREAKDOWN MODEL
 * Model để hiển thị phân tích chi tiêu theo danh mục
 */
public class CategoryBreakdown {
    private String categoryName;
    private double amount;
    private double percentage;
    
    public CategoryBreakdown() {
    }
    
    public CategoryBreakdown(String categoryName, double amount, double percentage) {
        this.categoryName = categoryName;
        this.amount = amount;
        this.percentage = percentage;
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
    
    @Override
    public String toString() {
        return "CategoryBreakdown{" +
                "categoryName='" + categoryName + '\'' +
                ", amount=" + amount +
                ", percentage=" + percentage +
                '}';
    }
}

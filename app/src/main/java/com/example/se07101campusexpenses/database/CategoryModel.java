package com.example.se07101campusexpenses.database;

import java.util.Date;

public class CategoryModel {
    // Basic fields
    private int id;
    private String name;
    private String description;
    private String iconName; // Icon resource name
    private String color; // Hex color code
    private int userId; // 0 for system categories, user ID for custom categories
    
    // Category metadata
    private boolean isSystemCategory; // System vs user-created
    private boolean isActive;
    private int sortOrder; // For custom ordering
    private String type; // INCOME, EXPENSE, BOTH
    
    // Budget tracking
    private double monthlyBudgetLimit;
    private double currentMonthSpent;
    private boolean hasMonthlyLimit;
    
    // Statistics
    private int expenseCount;
    private double totalSpent;
    private double averageExpense;
    private Date lastUsed;
    
    // Timestamps
    private Date createdAt;
    private Date updatedAt;
    
    // Constructors
    public CategoryModel() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.isActive = true;
        this.isSystemCategory = false;
        this.type = "EXPENSE";
        this.hasMonthlyLimit = false;
        this.sortOrder = 0;
        this.expenseCount = 0;
        this.totalSpent = 0.0;
        this.currentMonthSpent = 0.0;
    }
    
    public CategoryModel(int id, String name, String iconName, String color) {
        this();
        this.id = id;
        this.name = name;
        this.iconName = iconName;
        this.color = color;
    }
    
    public CategoryModel(String name, String description, String iconName, String color, String type) {
        this();
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.color = color;
        this.type = type;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be null or empty");
        }
        this.name = name.trim();
        this.updatedAt = new Date();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = new Date();
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
        this.updatedAt = new Date();
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
        this.updatedAt = new Date();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isSystemCategory() {
        return isSystemCategory;
    }

    public void setSystemCategory(boolean systemCategory) {
        isSystemCategory = systemCategory;
        this.updatedAt = new Date();
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
        this.updatedAt = new Date();
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
        this.updatedAt = new Date();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        this.updatedAt = new Date();
    }

    public double getMonthlyBudgetLimit() {
        return monthlyBudgetLimit;
    }

    public void setMonthlyBudgetLimit(double monthlyBudgetLimit) {
        this.monthlyBudgetLimit = monthlyBudgetLimit;
        this.hasMonthlyLimit = monthlyBudgetLimit > 0;
        this.updatedAt = new Date();
    }

    public double getCurrentMonthSpent() {
        return currentMonthSpent;
    }

    public void setCurrentMonthSpent(double currentMonthSpent) {
        this.currentMonthSpent = currentMonthSpent;
        this.updatedAt = new Date();
    }

    public boolean isHasMonthlyLimit() {
        return hasMonthlyLimit;
    }

    public void setHasMonthlyLimit(boolean hasMonthlyLimit) {
        this.hasMonthlyLimit = hasMonthlyLimit;
        this.updatedAt = new Date();
    }

    public int getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(int expenseCount) {
        this.expenseCount = expenseCount;
        this.averageExpense = expenseCount > 0 ? totalSpent / expenseCount : 0;
        this.updatedAt = new Date();
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
        this.averageExpense = expenseCount > 0 ? totalSpent / expenseCount : 0;
        this.updatedAt = new Date();
    }

    public double getAverageExpense() {
        return averageExpense;
    }

    public void setAverageExpense(double averageExpense) {
        this.averageExpense = averageExpense;
    }

    public Date getLastUsed() {
        return lastUsed;
    }

    public void setLastUsed(Date lastUsed) {
        this.lastUsed = lastUsed;
        this.updatedAt = new Date();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Utility methods
    public void addExpense(double amount) {
        this.expenseCount++;
        this.totalSpent += amount;
        this.currentMonthSpent += amount;
        this.averageExpense = totalSpent / expenseCount;
        this.lastUsed = new Date();
        this.updatedAt = new Date();
    }
    
    public void removeExpense(double amount) {
        if (expenseCount > 0) {
            this.expenseCount--;
            this.totalSpent -= amount;
            this.currentMonthSpent -= amount;
            this.averageExpense = expenseCount > 0 ? totalSpent / expenseCount : 0;
            this.updatedAt = new Date();
        }
    }
    
    public double getRemainingMonthlyBudget() {
        if (!hasMonthlyLimit) return 0;
        return monthlyBudgetLimit - currentMonthSpent;
    }
    
    public double getMonthlyBudgetPercentage() {
        if (!hasMonthlyLimit || monthlyBudgetLimit <= 0) return 0;
        return (currentMonthSpent / monthlyBudgetLimit) * 100;
    }
    
    public boolean isOverMonthlyBudget() {
        return hasMonthlyLimit && currentMonthSpent > monthlyBudgetLimit;
    }
    
    public boolean isNearMonthlyBudgetLimit(double threshold) {
        if (!hasMonthlyLimit) return false;
        return getMonthlyBudgetPercentage() >= threshold;
    }
    
    public String getFormattedTotalSpent() {
        return String.format("$%.2f", totalSpent);
    }
    
    public String getFormattedAverageExpense() {
        return String.format("$%.2f", averageExpense);
    }
    
    public String getFormattedMonthlyBudgetLimit() {
        return String.format("$%.2f", monthlyBudgetLimit);
    }
    
    public String getFormattedCurrentMonthSpent() {
        return String.format("$%.2f", currentMonthSpent);
    }
    
    public String getFormattedRemainingMonthlyBudget() {
        return String.format("$%.2f", getRemainingMonthlyBudget());
    }
    
    @Override
    public String toString() {
        return name;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CategoryModel that = (CategoryModel) obj;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
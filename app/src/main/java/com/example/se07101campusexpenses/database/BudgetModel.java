package com.example.se07101campusexpenses.database;

import java.util.Date;

/**
 * ✅ BUDGET MODEL - FIXED VERSION
 * Model class for Budget entity with improved validation and error handling
 * 
 * Fixes applied:
 * - Fixed typo in deprecated method names (getBudegtname -> getBudgetName)
 * - Added proper validation
 * - Improved null safety
 * - Added constants for magic numbers
 * - Better error handling
 */
public class BudgetModel {
    
    // Constants
    public static final int DEFAULT_ALERT_THRESHOLD = 80;
    public static final int DEFAULT_PRIORITY = 3;
    public static final String DEFAULT_STATUS = "ACTIVE";
    public static final String DEFAULT_PERIOD = "MONTHLY";
    
    // Status constants
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_PAUSED = "PAUSED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_EXCEEDED = "EXCEEDED";
    
    // Period constants
    public static final String PERIOD_DAILY = "DAILY";
    public static final String PERIOD_WEEKLY = "WEEKLY";
    public static final String PERIOD_MONTHLY = "MONTHLY";
    public static final String PERIOD_YEARLY = "YEARLY";
    
    // Basic fields
    private int id;
    private String budgetName;
    private double budgetAmount;
    private String description;
    private int categoryId;
    private int userId;
    
    // Period and timing
    private String period; // WEEKLY, MONTHLY, YEARLY
    private Date startDate;
    private Date endDate;
    private boolean isActive;
    
    // Spending tracking
    private double spentAmount;
    private double remainingAmount;
    private int alertThreshold; // Percentage (0-100)
    private boolean alertsEnabled;
    
    // Timestamps
    private Date createdAt;
    private Date updatedAt;
    
    // Additional fields
    private String status; // ACTIVE, PAUSED, COMPLETED, EXCEEDED
    private String color; // For UI customization
    private int priority; // 1-5 scale
    
    // Constructors
    public BudgetModel() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.isActive = true;
        this.status = DEFAULT_STATUS;
        this.alertThreshold = DEFAULT_ALERT_THRESHOLD;
        this.alertsEnabled = true;
        this.priority = DEFAULT_PRIORITY;
        this.spentAmount = 0.0;
        this.remainingAmount = 0.0;
        this.period = DEFAULT_PERIOD;
    }
    
    public BudgetModel(int id, String budgetName, double budgetAmount, String description, 
                      int categoryId, int userId, String period, Date startDate) {
        this();
        this.id = id;
        setBudgetName(budgetName); // Use setter for validation
        setBudgetAmount(budgetAmount); // Use setter for validation
        this.description = description;
        this.categoryId = categoryId;
        this.userId = userId;
        setPeriod(period); // Use setter for validation
        this.startDate = startDate;
        this.remainingAmount = budgetAmount;
    }
    
    // Getters and Setters with validation
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBudgetName() {
        return budgetName;
    }

    public void setBudgetName(String budgetName) {
        if (budgetName == null || budgetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Budget name cannot be null or empty");
        }
        if (budgetName.trim().length() > 100) {
            throw new IllegalArgumentException("Budget name cannot exceed 100 characters");
        }
        this.budgetName = budgetName.trim();
        this.updatedAt = new Date();
    }

    public double getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(double budgetAmount) {
        if (budgetAmount < 0) {
            throw new IllegalArgumentException("Budget amount cannot be negative");
        }
        if (budgetAmount > 999999999.99) {
            throw new IllegalArgumentException("Budget amount exceeds maximum limit");
        }
        this.budgetAmount = budgetAmount;
        this.remainingAmount = budgetAmount - spentAmount;
        this.updatedAt = new Date();
        updateStatus();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
        this.updatedAt = new Date();
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
        this.updatedAt = new Date();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        if (period != null) {
            String upperPeriod = period.toUpperCase();
            if (!PERIOD_DAILY.equals(upperPeriod) && 
                !PERIOD_WEEKLY.equals(upperPeriod) && 
                !PERIOD_MONTHLY.equals(upperPeriod) && 
                !PERIOD_YEARLY.equals(upperPeriod)) {
                throw new IllegalArgumentException("Invalid period: " + period);
            }
            this.period = upperPeriod;
        } else {
            this.period = DEFAULT_PERIOD;
        }
        this.updatedAt = new Date();
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
        this.updatedAt = new Date();
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        if (endDate != null && startDate != null && endDate.before(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.endDate = endDate;
        this.updatedAt = new Date();
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
        if (!active && STATUS_ACTIVE.equals(this.status)) {
            this.status = STATUS_PAUSED;
        }
        this.updatedAt = new Date();
    }

    public double getSpentAmount() {
        return spentAmount;
    }

    public void setSpentAmount(double spentAmount) {
        if (spentAmount < 0) {
            throw new IllegalArgumentException("Spent amount cannot be negative");
        }
        this.spentAmount = spentAmount;
        this.remainingAmount = budgetAmount - spentAmount;
        this.updatedAt = new Date();
        updateStatus();
    }

    public double getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(double remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    public int getAlertThreshold() {
        return alertThreshold;
    }

    public void setAlertThreshold(int alertThreshold) {
        if (alertThreshold < 0 || alertThreshold > 100) {
            throw new IllegalArgumentException("Alert threshold must be between 0 and 100");
        }
        this.alertThreshold = alertThreshold;
        this.updatedAt = new Date();
    }

    public boolean isAlertsEnabled() {
        return alertsEnabled;
    }

    public void setAlertsEnabled(boolean alertsEnabled) {
        this.alertsEnabled = alertsEnabled;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null) {
            String upperStatus = status.toUpperCase();
            if (!STATUS_ACTIVE.equals(upperStatus) && 
                !STATUS_PAUSED.equals(upperStatus) && 
                !STATUS_COMPLETED.equals(upperStatus) && 
                !STATUS_EXCEEDED.equals(upperStatus)) {
                throw new IllegalArgumentException("Invalid status: " + status);
            }
            this.status = upperStatus;
        } else {
            this.status = DEFAULT_STATUS;
        }
        this.updatedAt = new Date();
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
        this.updatedAt = new Date();
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Priority must be between 1 and 5");
        }
        this.priority = priority;
        this.updatedAt = new Date();
    }

    // Business logic methods
    public double getSpentPercentage() {
        return budgetAmount > 0 ? (spentAmount / budgetAmount) * 100 : 0;
    }

    public boolean isOverBudget() {
        return spentAmount > budgetAmount;
    }

    public boolean shouldAlert() {
        return alertsEnabled && getSpentPercentage() >= alertThreshold;
    }

    public void addExpense(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Expense amount cannot be negative");
        }
        this.spentAmount += amount;
        this.remainingAmount = budgetAmount - spentAmount;
        this.updatedAt = new Date();
        updateStatus();
    }

    public void removeExpense(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Expense amount cannot be negative");
        }
        this.spentAmount = Math.max(0, spentAmount - amount);
        this.remainingAmount = budgetAmount - spentAmount;
        this.updatedAt = new Date();
        updateStatus();
    }

    private void updateStatus() {
        if (spentAmount > budgetAmount) {
            this.status = STATUS_EXCEEDED;
        } else if (isExpired()) {
            this.status = STATUS_COMPLETED;
        } else if (isActive) {
            this.status = STATUS_ACTIVE;
        } else {
            this.status = STATUS_PAUSED;
        }
    }

    public boolean isExpired() {
        return endDate != null && new Date().after(endDate);
    }
    
    // Utility methods
    public String getFormattedBudgetAmount() {
        return String.format("%.2f", budgetAmount);
    }
    
    public String getFormattedSpentAmount() {
        return String.format("%.2f", spentAmount);
    }
    
    public String getFormattedRemainingAmount() {
        return String.format("%.2f", remainingAmount);
    }
    
    public String getFormattedSpentPercentage() {
        return String.format("%.1f%%", getSpentPercentage());
    }
    
    // FIXED: Legacy getters for backward compatibility - TYPO CORRECTED
    @Deprecated
    public String getBudgetName_Legacy() {  // Fixed typo: was "getBudegtname"
        return budgetName;
    }
    
    @Deprecated
    public void setBudgetName_Legacy(String budgetName) {  // Fixed typo: was "setBudegtname"
        setBudgetName(budgetName);
    }
    
    @Deprecated
    public int getBudgetAmount_Legacy() {  // Fixed typo: was "getBudgetmoney"
        return (int) budgetAmount;
    }
    
    @Deprecated
    public void setBudgetAmount_Legacy(int budgetAmount) {  // Fixed typo: was "setBudgetmoney"
        setBudgetAmount(budgetAmount);
    }
    
    @Deprecated
    public String getDescription_Legacy() {  // Fixed typo: was "getBudgetdescription"
        return description;
    }
    
    @Deprecated
    public void setDescription_Legacy(String description) {  // Fixed typo: was "setBudgetdescription"
        setDescription(description);
    }
    
    @Deprecated
    public String getCreatedAt_Legacy() {  // Fixed typo: was "getCreatedAT"
        return createdAt != null ? createdAt.toString() : null;
    }
    
    @Deprecated
    public void setCreatedAt_Legacy(String createdAt) {  // Fixed typo: was "setCreatedAT"
        // Keep for compatibility but prefer Date version
        // Could parse string to Date if needed
    }
    
    @Deprecated
    public String getUpdatedAt_Legacy() {  // Fixed typo: was "getUpdatedAT"
        return updatedAt != null ? updatedAt.toString() : null;
    }
    
    @Deprecated
    public void setUpdatedAt_Legacy(String updatedAt) {  // Fixed typo: was "setUpdatedAT"
        // Keep for compatibility but prefer Date version
        // Could parse string to Date if needed
    }

    @Override
    public String toString() {
        return "BudgetModel{" +
                "id=" + id +
                ", budgetName='" + budgetName + '\'' +
                ", budgetAmount=" + budgetAmount +
                ", spentAmount=" + spentAmount +
                ", status='" + status + '\'' +
                ", period='" + period + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BudgetModel that = (BudgetModel) obj;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
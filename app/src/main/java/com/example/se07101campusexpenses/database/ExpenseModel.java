package com.example.se07101campusexpenses.database;

import java.util.Date;
import java.util.Calendar;

public class ExpenseModel {
    // Basic fields
    private int id;
    private String title;
    private String description;
    private double amount;
    private int categoryId;
    private int budgetId;
    private int userId;
    
    // Transaction details
    private Date transactionDate;
    private String paymentMethod; // CASH, CARD, BANK_TRANSFER, DIGITAL_WALLET
    private String location;
    private String vendor;
    private String receiptPath; // Path to receipt image
    
    // Recurring expense fields
    private boolean isRecurring;
    private String recurringType; // DAILY, WEEKLY, MONTHLY, YEARLY
    private int recurringInterval; // Every X days/weeks/months
    private Date recurringStartDate;
    private Date recurringEndDate;
    private int parentExpenseId; // For recurring expense instances
    private int dayOfMonth; // For monthly recurring (1-31)
    private int dayOfWeek; // For weekly recurring (1-7, Sunday=1)
    
    // Status and metadata
    private String status; // PENDING, CONFIRMED, CANCELLED, REFUNDED
    private String tags; // Comma-separated tags
    private String notes;
    private boolean isEssential; // Essential vs discretionary spending
    private int priority; // 1-5 scale
    private boolean reminderEnabled;
    
    // Timestamps
    private Date createdAt;
    private Date updatedAt;
    
    // Constructors
    public ExpenseModel() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.transactionDate = new Date();
        this.status = "CONFIRMED";
        this.paymentMethod = "CASH";
        this.isRecurring = false;
        this.isEssential = false;
        this.priority = 3;
        this.recurringInterval = 1;
        this.reminderEnabled = false;
        this.dayOfMonth = 1;
        this.dayOfWeek = 1;
    }
    
    public ExpenseModel(int id, String title, double amount, int categoryId, int userId) {
        this();
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.categoryId = categoryId;
        this.userId = userId;
    }
    
    public ExpenseModel(String title, String description, double amount, int categoryId, int userId) {
        this();
        this.title = title;
        this.description = description;
        this.amount = amount;
        this.categoryId = categoryId;
        this.userId = userId;
    }
    
    // Getters and Setters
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
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title.trim();
        this.updatedAt = new Date();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = new Date();
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
        this.updatedAt = new Date();
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
        this.updatedAt = new Date();
    }

    public int getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(int budgetId) {
        this.budgetId = budgetId;
        this.updatedAt = new Date();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
        this.updatedAt = new Date();
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        this.updatedAt = new Date();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
        this.updatedAt = new Date();
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
        this.updatedAt = new Date();
    }

    public String getReceiptPath() {
        return receiptPath;
    }

    public void setReceiptPath(String receiptPath) {
        this.receiptPath = receiptPath;
        this.updatedAt = new Date();
    }

    public boolean isRecurring() {
        return isRecurring;
    }

    public void setRecurring(boolean recurring) {
        isRecurring = recurring;
        this.updatedAt = new Date();
    }

    public String getRecurringType() {
        return recurringType;
    }

    public void setRecurringType(String recurringType) {
        this.recurringType = recurringType;
        this.updatedAt = new Date();
    }

    public int getRecurringInterval() {
        return recurringInterval;
    }

    public void setRecurringInterval(int recurringInterval) {
        this.recurringInterval = recurringInterval;
        this.updatedAt = new Date();
    }

    public Date getRecurringStartDate() {
        return recurringStartDate;
    }

    public void setRecurringStartDate(Date recurringStartDate) {
        this.recurringStartDate = recurringStartDate;
        this.updatedAt = new Date();
    }

    public Date getRecurringEndDate() {
        return recurringEndDate;
    }

    public void setRecurringEndDate(Date recurringEndDate) {
        this.recurringEndDate = recurringEndDate;
        this.updatedAt = new Date();
    }

    public int getParentExpenseId() {
        return parentExpenseId;
    }

    public void setParentExpenseId(int parentExpenseId) {
        this.parentExpenseId = parentExpenseId;
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public void setDayOfMonth(int dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
        this.updatedAt = new Date();
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
        this.updatedAt = new Date();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = new Date();
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
        this.updatedAt = new Date();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        this.updatedAt = new Date();
    }

    public boolean isEssential() {
        return isEssential;
    }

    public void setEssential(boolean essential) {
        isEssential = essential;
        this.updatedAt = new Date();
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
        this.updatedAt = new Date();
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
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
    
    // Utility methods for recurring expenses
    public Date getNextOccurrenceDate() {
        if (!isRecurring || recurringStartDate == null) {
            return null;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(recurringStartDate);
        
        switch (recurringType.toUpperCase()) {
            case "DAILY":
                calendar.add(Calendar.DAY_OF_MONTH, recurringInterval);
                break;
            case "WEEKLY":
                calendar.add(Calendar.WEEK_OF_YEAR, recurringInterval);
                break;
            case "MONTHLY":
                calendar.add(Calendar.MONTH, recurringInterval);
                if (dayOfMonth > 0) {
                    calendar.set(Calendar.DAY_OF_MONTH, Math.min(dayOfMonth, calendar.getActualMaximum(Calendar.DAY_OF_MONTH)));
                }
                break;
            case "YEARLY":
                calendar.add(Calendar.YEAR, recurringInterval);
                break;
        }
        
        return calendar.getTime();
    }
    
    public boolean isRecurringActive() {
        if (!isRecurring) return false;
        if (recurringEndDate == null) return true;
        return new Date().before(recurringEndDate);
    }
    
    public String getRecurringDescription() {
        if (!isRecurring) return "";
        
        StringBuilder desc = new StringBuilder();
        desc.append("Every ");
        
        if (recurringInterval > 1) {
            desc.append(recurringInterval).append(" ");
        }
        
        switch (recurringType.toLowerCase()) {
            case "daily":
                desc.append(recurringInterval == 1 ? "day" : "days");
                break;
            case "weekly":
                desc.append(recurringInterval == 1 ? "week" : "weeks");
                break;
            case "monthly":
                desc.append(recurringInterval == 1 ? "month" : "months");
                if (dayOfMonth > 0) {
                    desc.append(" on day ").append(dayOfMonth);
                }
                break;
            case "yearly":
                desc.append(recurringInterval == 1 ? "year" : "years");
                break;
        }
        
        if (recurringEndDate != null) {
            desc.append(" until ").append(android.text.format.DateFormat.format("MMM dd, yyyy", recurringEndDate));
        }
        
        return desc.toString();
    }
    
    public String getFormattedAmount() {
        return String.format("$%.2f", amount);
    }
    
    public String getFormattedTransactionDate() {
        return android.text.format.DateFormat.format("MMM dd, yyyy", transactionDate).toString();
    }
    
    @Override
    public String toString() {
        return title + " - " + getFormattedAmount();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ExpenseModel that = (ExpenseModel) obj;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
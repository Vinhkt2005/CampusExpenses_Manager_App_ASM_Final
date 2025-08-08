package com.example.se07101campusexpenses.database;

import java.util.Date;

public class BudgetHistoryModel {
    // Basic fields
    private int id;
    private int budgetId;
    private int userId;
    private String changeType; // CREATED, UPDATED, DELETED, AMOUNT_CHANGED, STATUS_CHANGED
    private String description;
    
    // Change details
    private double oldAmount;
    private double newAmount;
    private String oldStatus;
    private String newStatus;
    private String oldName;
    private String newName;
    
    // Additional data
    private String changeReason;
    private String changedFields; // Comma-separated list of changed fields
    private String metadata; // JSON string for additional data
    
    // Timestamps
    private Date createdAt;
    
    // Constructors
    public BudgetHistoryModel() {
        this.createdAt = new Date();
    }
    
    public BudgetHistoryModel(int budgetId, int userId, String changeType, String description) {
        this();
        this.budgetId = budgetId;
        this.userId = userId;
        this.changeType = changeType;
        this.description = description;
    }
    
    public BudgetHistoryModel(int budgetId, int userId, String changeType, String description,
                             double oldAmount, double newAmount) {
        this();
        this.budgetId = budgetId;
        this.userId = userId;
        this.changeType = changeType;
        this.description = description;
        this.oldAmount = oldAmount;
        this.newAmount = newAmount;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(int budgetId) {
        this.budgetId = budgetId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getOldAmount() {
        return oldAmount;
    }

    public void setOldAmount(double oldAmount) {
        this.oldAmount = oldAmount;
    }

    public double getNewAmount() {
        return newAmount;
    }

    public void setNewAmount(double newAmount) {
        this.newAmount = newAmount;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getOldName() {
        return oldName;
    }

    public void setOldName(String oldName) {
        this.oldName = oldName;
    }

    public String getNewName() {
        return newName;
    }

    public void setNewName(String newName) {
        this.newName = newName;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public String getChangedFields() {
        return changedFields;
    }

    public void setChangedFields(String changedFields) {
        this.changedFields = changedFields;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    // Utility methods
    public double getAmountChange() {
        return newAmount - oldAmount;
    }
    
    public boolean isAmountIncrease() {
        return newAmount > oldAmount;
    }
    
    public boolean isAmountDecrease() {
        return newAmount < oldAmount;
    }
    
    public String getFormattedAmountChange() {
        double change = getAmountChange();
        String sign = change >= 0 ? "+" : "";
        return String.format("%s$%.2f", sign, change);
    }
    
    public String getFormattedOldAmount() {
        return String.format("$%.2f", oldAmount);
    }
    
    public String getFormattedNewAmount() {
        return String.format("$%.2f", newAmount);
    }
    
    public String getTimeAgo() {
        if (createdAt == null) return "Unknown";
        
        Date now = new Date();
        long diffInMillis = now.getTime() - createdAt.getTime();
        long diffInMinutes = diffInMillis / (60 * 1000);
        long diffInHours = diffInMinutes / 60;
        long diffInDays = diffInHours / 24;
        
        if (diffInMinutes < 1) {
            return "Just now";
        } else if (diffInMinutes < 60) {
            return diffInMinutes + " minutes ago";
        } else if (diffInHours < 24) {
            return diffInHours + " hours ago";
        } else if (diffInDays < 7) {
            return diffInDays + " days ago";
        } else {
            return diffInDays / 7 + " weeks ago";
        }
    }
    
    public String getChangeIcon() {
        switch (changeType) {
            case "CREATED":
                return "add_circle_24dp";
            case "UPDATED":
                return "edit_24dp";
            case "DELETED":
                return "delete_24dp";
            case "AMOUNT_CHANGED":
                return isAmountIncrease() ? "trending_up_24dp" : "trending_down_24dp";
            case "STATUS_CHANGED":
                return "swap_horiz_24dp";
            default:
                return "history_24dp";
        }
    }
    
    public String getChangeColor() {
        switch (changeType) {
            case "CREATED":
                return "#4CAF50"; // Green
            case "UPDATED":
                return "#2196F3"; // Blue
            case "DELETED":
                return "#F44336"; // Red
            case "AMOUNT_CHANGED":
                return isAmountIncrease() ? "#4CAF50" : "#FF9800"; // Green/Orange
            case "STATUS_CHANGED":
                return "#9C27B0"; // Purple
            default:
                return "#9E9E9E"; // Grey
        }
    }
    
    public String[] getChangedFieldsArray() {
        if (changedFields == null || changedFields.trim().isEmpty()) {
            return new String[0];
        }
        return changedFields.split(",");
    }
    
    public void addChangedField(String field) {
        if (field == null || field.trim().isEmpty()) return;
        
        if (changedFields == null || changedFields.trim().isEmpty()) {
            changedFields = field.trim();
        } else {
            changedFields += "," + field.trim();
        }
    }
    
    public boolean hasChangedField(String field) {
        if (changedFields == null || field == null) return false;
        
        String[] fields = getChangedFieldsArray();
        for (String f : fields) {
            if (f.trim().equalsIgnoreCase(field.trim())) {
                return true;
            }
        }
        return false;
    }
    
    public String getDisplayDescription() {
        if (description != null && !description.trim().isEmpty()) {
            return description;
        }
        
        // Generate description based on change type
        switch (changeType) {
            case "CREATED":
                return "Budget created";
            case "UPDATED":
                return "Budget updated";
            case "DELETED":
                return "Budget deleted";
            case "AMOUNT_CHANGED":
                return String.format("Amount changed from %s to %s", 
                                   getFormattedOldAmount(), getFormattedNewAmount());
            case "STATUS_CHANGED":
                return String.format("Status changed from %s to %s", oldStatus, newStatus);
            default:
                return "Budget modified";
        }
    }
    
    public String getShortDescription() {
        String desc = getDisplayDescription();
        if (desc.length() <= 30) {
            return desc;
        }
        return desc.substring(0, 27) + "...";
    }
    
    // Static factory methods
    public static BudgetHistoryModel createCreatedEntry(int budgetId, int userId, 
                                                       String budgetName, double amount) {
        String description = String.format("Created budget '%s' with amount %s", 
                                         budgetName, String.format("$%.2f", amount));
        BudgetHistoryModel history = new BudgetHistoryModel(budgetId, userId, "CREATED", description);
        history.setNewAmount(amount);
        history.setNewName(budgetName);
        history.setNewStatus("ACTIVE");
        return history;
    }
    
    public static BudgetHistoryModel createAmountChangedEntry(int budgetId, int userId,
                                                             double oldAmount, double newAmount,
                                                             String reason) {
        String description = String.format("Amount changed from $%.2f to $%.2f", oldAmount, newAmount);
        BudgetHistoryModel history = new BudgetHistoryModel(budgetId, userId, "AMOUNT_CHANGED", description);
        history.setOldAmount(oldAmount);
        history.setNewAmount(newAmount);
        history.setChangeReason(reason);
        history.addChangedField("amount");
        return history;
    }
    
    public static BudgetHistoryModel createStatusChangedEntry(int budgetId, int userId,
                                                             String oldStatus, String newStatus) {
        String description = String.format("Status changed from %s to %s", oldStatus, newStatus);
        BudgetHistoryModel history = new BudgetHistoryModel(budgetId, userId, "STATUS_CHANGED", description);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.addChangedField("status");
        return history;
    }
    
    public static BudgetHistoryModel createUpdatedEntry(int budgetId, int userId,
                                                       String description, String changedFields) {
        BudgetHistoryModel history = new BudgetHistoryModel(budgetId, userId, "UPDATED", description);
        history.setChangedFields(changedFields);
        return history;
    }
    
    public static BudgetHistoryModel createDeletedEntry(int budgetId, int userId,
                                                       String budgetName, double amount) {
        String description = String.format("Deleted budget '%s' (was $%.2f)", budgetName, amount);
        BudgetHistoryModel history = new BudgetHistoryModel(budgetId, userId, "DELETED", description);
        history.setOldAmount(amount);
        history.setOldName(budgetName);
        return history;
    }
}
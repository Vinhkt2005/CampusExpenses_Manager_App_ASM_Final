package com.example.se07101campusexpenses.database;

import java.util.Date;

public class NotificationModel {
    // Basic fields
    private int id;
    private int userId;
    private String title;
    private String message;
    private String type; // BUDGET_ALERT, EXPENSE_REMINDER, SYSTEM, PROMOTION
    private String priority; // LOW, MEDIUM, HIGH, URGENT
    
    // Action fields
    private String actionType; // OPEN_BUDGET, OPEN_EXPENSE, OPEN_SETTINGS, NONE
    private int relatedId; // ID of related budget/expense/etc
    private String iconName;
    private String color;
    
    // Status fields
    private boolean isRead;
    private boolean isArchived;
    private boolean isDeleted;
    private Date readAt;
    private Date archivedAt;
    
    // Delivery tracking
    private boolean isPushSent;
    private boolean isEmailSent;
    private Date pushSentAt;
    private Date emailSentAt;
    private int retryCount;
    
    // Timestamps
    private Date createdAt;
    private Date updatedAt;
    private Date scheduledFor; // For scheduled notifications
    
    // Constructors
    public NotificationModel() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.isRead = false;
        this.isArchived = false;
        this.isDeleted = false;
        this.isPushSent = false;
        this.isEmailSent = false;
        this.retryCount = 0;
        this.priority = "MEDIUM";
        this.actionType = "NONE";
    }
    
    public NotificationModel(int userId, String title, String message, String type) {
        this();
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
    }
    
    public NotificationModel(int userId, String title, String message, String type, 
                           String priority, String actionType, int relatedId) {
        this();
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.priority = priority;
        this.actionType = actionType;
        this.relatedId = relatedId;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = new Date();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
        this.updatedAt = new Date();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        this.updatedAt = new Date();
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
        this.updatedAt = new Date();
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
        this.updatedAt = new Date();
    }

    public int getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(int relatedId) {
        this.relatedId = relatedId;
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

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
        if (read && readAt == null) {
            this.readAt = new Date();
        }
        this.updatedAt = new Date();
    }

    public boolean isArchived() {
        return isArchived;
    }

    public void setArchived(boolean archived) {
        isArchived = archived;
        if (archived && archivedAt == null) {
            this.archivedAt = new Date();
        }
        this.updatedAt = new Date();
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
        this.updatedAt = new Date();
    }

    public Date getReadAt() {
        return readAt;
    }

    public void setReadAt(Date readAt) {
        this.readAt = readAt;
    }

    public Date getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(Date archivedAt) {
        this.archivedAt = archivedAt;
    }

    public boolean isPushSent() {
        return isPushSent;
    }

    public void setPushSent(boolean pushSent) {
        isPushSent = pushSent;
        if (pushSent && pushSentAt == null) {
            this.pushSentAt = new Date();
        }
        this.updatedAt = new Date();
    }

    public boolean isEmailSent() {
        return isEmailSent;
    }

    public void setEmailSent(boolean emailSent) {
        isEmailSent = emailSent;
        if (emailSent && emailSentAt == null) {
            this.emailSentAt = new Date();
        }
        this.updatedAt = new Date();
    }

    public Date getPushSentAt() {
        return pushSentAt;
    }

    public void setPushSentAt(Date pushSentAt) {
        this.pushSentAt = pushSentAt;
    }

    public Date getEmailSentAt() {
        return emailSentAt;
    }

    public void setEmailSentAt(Date emailSentAt) {
        this.emailSentAt = emailSentAt;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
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

    public Date getScheduledFor() {
        return scheduledFor;
    }

    public void setScheduledFor(Date scheduledFor) {
        this.scheduledFor = scheduledFor;
    }
    
    // Utility methods
    public void markAsRead() {
        setRead(true);
        this.readAt = new Date();
        this.updatedAt = new Date();
    }
    
    public void markAsArchived() {
        setArchived(true);
        this.archivedAt = new Date();
        this.updatedAt = new Date();
    }
    
    public void incrementRetryCount() {
        this.retryCount++;
        this.updatedAt = new Date();
    }
    
    public boolean isHighPriority() {
        return "HIGH".equals(priority) || "URGENT".equals(priority);
    }
    
    public boolean isUrgent() {
        return "URGENT".equals(priority);
    }
    
    public boolean hasAction() {
        return actionType != null && !"NONE".equals(actionType);
    }
    
    public boolean isScheduled() {
        return scheduledFor != null && scheduledFor.after(new Date());
    }
    
    public boolean isOverdue() {
        return scheduledFor != null && scheduledFor.before(new Date()) && !isPushSent;
    }
    
    public String getShortMessage() {
        if (message == null) return "";
        if (message.length() <= 50) {
            return message;
        }
        return message.substring(0, 47) + "...";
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
    
    public String getDefaultIcon() {
        if (iconName != null && !iconName.isEmpty()) {
        return iconName;
    }

        switch (type) {
            case "BUDGET_ALERT":
                return "warning_24dp";
            case "EXPENSE_REMINDER":
                return "schedule_24dp";
            case "SYSTEM":
                return "info_24dp";
            case "PROMOTION":
                return "star_24dp";
            default:
                return "notifications_24dp";
        }
    }
    
    public String getDefaultColor() {
        if (color != null && !color.isEmpty()) {
        return color;
    }

        switch (priority) {
            case "URGENT":
                return "#F44336"; // Red
            case "HIGH":
                return "#FF9800"; // Orange
            case "MEDIUM":
                return "#2196F3"; // Blue
            case "LOW":
                return "#9E9E9E"; // Grey
            default:
                return "#2196F3"; // Blue
        }
    }
    
    public boolean canBeRetried() {
        return retryCount < 3 && !isPushSent;
    }
    
    // Static factory methods
    public static NotificationModel createBudgetAlert(int userId, String budgetName, 
                                                     double spentPercentage, int budgetId) {
        String title = "Budget Alert";
        String message = String.format("You've spent %.1f%% of your '%s' budget", 
                                      spentPercentage, budgetName);
        
        NotificationModel notification = new NotificationModel(userId, title, message, "BUDGET_ALERT");
        notification.setPriority(spentPercentage >= 90 ? "URGENT" : "HIGH");
        notification.setActionType("OPEN_BUDGET");
        notification.setRelatedId(budgetId);
        notification.setIconName("warning_24dp");
        notification.setColor(spentPercentage >= 90 ? "#F44336" : "#FF9800");
        
        return notification;
    }
    
    public static NotificationModel createExpenseReminder(int userId, String message) {
        String title = "Expense Reminder";
        
        NotificationModel notification = new NotificationModel(userId, title, message, "EXPENSE_REMINDER");
        notification.setPriority("MEDIUM");
        notification.setActionType("OPEN_EXPENSE");
        notification.setIconName("schedule_24dp");
        notification.setColor("#2196F3");
        
        return notification;
    }
    
    public static NotificationModel createSystemNotification(int userId, String title, String message) {
        NotificationModel notification = new NotificationModel(userId, title, message, "SYSTEM");
        notification.setPriority("LOW");
        notification.setActionType("NONE");
        notification.setIconName("info_24dp");
        notification.setColor("#9E9E9E");
        
        return notification;
    }
}
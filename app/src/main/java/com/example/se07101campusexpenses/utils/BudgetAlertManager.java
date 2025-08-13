package com.example.se07101campusexpenses.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.BudgetsFragment;
import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;

import java.util.List;

/**
 * ✅ BUDGET ALERT MANAGER
 * Quản lý cảnh báo khi user tiêu vượt mức budget
 */
public class BudgetAlertManager {
    
    private static final String TAG = "BudgetAlertManager";
    private static final String CHANNEL_ID = "budget_alerts";
    private static final String CHANNEL_NAME = "Budget Alerts";
    private static final String CHANNEL_DESCRIPTION = "Notifications for budget warnings and alerts";
    
    // Alert thresholds
    public static final int THRESHOLD_EARLY_WARNING = 60;  // 60% - Early Warning
    public static final int THRESHOLD_WARNING = 80;        // 80% - Warning
    public static final int THRESHOLD_DANGER = 90;         // 90% - Danger
    public static final int THRESHOLD_EXCEEDED = 100;      // 100% - Exceeded
    
    private Context context;
    private BudgetRepository budgetRepository;
    private PreferenceManager preferenceManager;
    
    public BudgetAlertManager(Context context) {
        this.context = context;
        this.budgetRepository = new BudgetRepository(context);
        this.preferenceManager = new PreferenceManager(context);
        createNotificationChannel();
    }
    
    /**
     * Kiểm tra tất cả budgets và gửi alerts nếu cần
     */
    public void checkAllBudgets() {
        try {
            budgetRepository.open();
            int userId = preferenceManager.getUserId();
            List<BudgetModel> budgets = budgetRepository.getActiveBudgets(userId);
            
            for (BudgetModel budget : budgets) {
                checkBudgetAlert(budget);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking budgets", e);
        } finally {
            budgetRepository.close();
        }
    }
    
    /**
     * Kiểm tra một budget cụ thể và gửi alert nếu cần
     */
    public void checkBudgetAlert(BudgetModel budget) {
        if (budget == null || budget.getBudgetAmount() <= 0) {
            return;
        }
        
        try {
            // Tính toán spent amount - use separate repository instance
            BudgetRepository tempRepository = new BudgetRepository(context);
            double spentAmount = 0;
            
            try {
                tempRepository.open();
                spentAmount = tempRepository.getSpentAmountForBudget(budget.getId(), budget.getUserId());
            } finally {
                tempRepository.close();
            }
            
            double budgetAmount = budget.getBudgetAmount();
            double percentage = (spentAmount / budgetAmount) * 100;
            
            Log.d(TAG, String.format("Budget: %s, Spent: %.2f/%.2f (%.1f%%)", 
                budget.getBudgetName(), spentAmount, budgetAmount, percentage));
            
            // Check if should send alert (anti-spam)
            if (!shouldSendAlert(budget.getId(), percentage)) {
                Log.d(TAG, "Alert skipped (anti-spam): " + budget.getBudgetName());
                return;
            }
            
            // Kiểm tra ngưỡng và gửi notification
            if (percentage >= THRESHOLD_EXCEEDED) {
                sendBudgetExceededAlert(budget, spentAmount, budgetAmount, percentage);
            } else if (percentage >= THRESHOLD_DANGER) {
                sendBudgetDangerAlert(budget, spentAmount, budgetAmount, percentage);
            } else if (percentage >= THRESHOLD_WARNING) {
                sendBudgetWarningAlert(budget, spentAmount, budgetAmount, percentage);
            } else if (percentage >= THRESHOLD_EARLY_WARNING) {
                sendBudgetEarlyWarningAlert(budget, spentAmount, budgetAmount, percentage);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking budget alert for: " + budget.getBudgetName(), e);
        }
    }
    
    /**
     * Gửi cảnh báo khi budget bị vượt (>= 100%)
     */
    private void sendBudgetExceededAlert(BudgetModel budget, double spent, double total, double percentage) {
        String title = "⚠️ Budget Exceeded!";
        String message = String.format("%s: %.0f%% used\n%s / %s", 
            budget.getBudgetName(), 
            percentage,
            CurrencyFormatter.formatAmount(context, spent),
            CurrencyFormatter.formatAmount(context, total));
        
        sendNotification(budget.getId(), title, message, NotificationCompat.PRIORITY_HIGH);
        Log.w(TAG, "Budget exceeded: " + budget.getBudgetName() + " (" + percentage + "%)");
    }
    
    /**
     * Gửi cảnh báo nguy hiểm (90-99%)
     */
    private void sendBudgetDangerAlert(BudgetModel budget, double spent, double total, double percentage) {
        String title = "🚨 Budget Alert!";
        String message = String.format("%s: %.0f%% used\n%s / %s", 
            budget.getBudgetName(), 
            percentage,
            CurrencyFormatter.formatAmount(context, spent),
            CurrencyFormatter.formatAmount(context, total));
        
        sendNotification(budget.getId(), title, message, NotificationCompat.PRIORITY_HIGH);
        Log.w(TAG, "Budget danger: " + budget.getBudgetName() + " (" + percentage + "%)");
    }
    
    /**
     * Gửi cảnh báo sớm (60-79%)
     */
    private void sendBudgetEarlyWarningAlert(BudgetModel budget, double spent, double total, double percentage) {
        String title = "💡 Budget Notice";
        String message = String.format("%s: %.0f%% used\n%s / %s\n\nYou're approaching your budget limit.", 
            budget.getBudgetName(), 
            percentage,
            CurrencyFormatter.formatAmount(context, spent),
            CurrencyFormatter.formatAmount(context, total));
        
        sendNotification(budget.getId(), title, message, NotificationCompat.PRIORITY_LOW);
        Log.i(TAG, "Budget early warning: " + budget.getBudgetName() + " (" + percentage + "%)");
    }
    
    /**
     * Gửi cảnh báo cảnh báo (80-89%)
     */
    private void sendBudgetWarningAlert(BudgetModel budget, double spent, double total, double percentage) {
        String title = "⚡ Budget Warning";
        String message = String.format("%s: %.0f%% used\n%s / %s\n\nConsider reducing expenses in this category.", 
            budget.getBudgetName(), 
            percentage,
            CurrencyFormatter.formatAmount(context, spent),
            CurrencyFormatter.formatAmount(context, total));
        
        sendNotification(budget.getId(), title, message, NotificationCompat.PRIORITY_DEFAULT);
        Log.i(TAG, "Budget warning: " + budget.getBudgetName() + " (" + percentage + "%)");
    }
    
    /**
     * Gửi notification
     */
    private void sendNotification(int budgetId, String title, String message, int priority) {
        try {
            // Create intent to open BudgetsFragment
            Intent intent = new Intent(context, BudgetsFragment.class);
            intent.putExtra("budget_id", budgetId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            
            PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 
                budgetId, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            
            // Build notification
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.notifications_24dp)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(priority)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 500, 200, 500});
            
            // Show notification
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
            notificationManager.notify(budgetId, builder.build());
            
        } catch (Exception e) {
            Log.e(TAG, "Error sending notification", e);
        }
    }
    
    /**
     * Tạo notification channel (Android 8.0+)
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 200, 500});
            
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
    
    /**
     * Kiểm tra xem có nên gửi alert không (tránh spam)
     */
    public boolean shouldSendAlert(int budgetId, double percentage) {
        String key = "last_alert_" + budgetId;
        long lastAlertTime = preferenceManager.getLong(key, 0);
        long currentTime = System.currentTimeMillis();
        
        // Chỉ gửi alert mỗi 1 giờ cho cùng một budget
        long oneHour = 60 * 60 * 1000;
        if (currentTime - lastAlertTime < oneHour) {
            return false;
        }
        
        // Lưu thời gian gửi alert
        preferenceManager.putLong(key, currentTime);
        return true;
    }
    
    /**
     * Get alert status for UI display
     */
    public static String getAlertStatus(double percentage) {
        if (percentage >= THRESHOLD_EXCEEDED) {
            return "EXCEEDED";
        } else if (percentage >= THRESHOLD_DANGER) {
            return "DANGER";
        } else if (percentage >= THRESHOLD_WARNING) {
            return "WARNING";
        } else if (percentage >= THRESHOLD_EARLY_WARNING) {
            return "EARLY_WARNING";
        } else {
            return "NORMAL";
        }
    }
    
    /**
     * Get alert color for UI display
     */
    public static int getAlertColor(Context context, double percentage) {
        if (percentage >= THRESHOLD_EXCEEDED) {
            return context.getResources().getColor(R.color.error, null);
        } else if (percentage >= THRESHOLD_DANGER) {
            return context.getResources().getColor(R.color.warning, null);
        } else if (percentage >= THRESHOLD_WARNING) {
            return context.getResources().getColor(R.color.warning, null);
        } else if (percentage >= THRESHOLD_EARLY_WARNING) {
            return context.getResources().getColor(R.color.primary, null);
        } else {
            return context.getResources().getColor(R.color.success, null);
        }
    }
}

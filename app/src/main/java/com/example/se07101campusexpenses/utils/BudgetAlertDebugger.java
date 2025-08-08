package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;

import java.util.List;

/**
 * ✅ BUDGET ALERT DEBUGGER
 * Debug tool để kiểm tra budget alert system
 */
public class BudgetAlertDebugger {
    
    private static final String TAG = "BudgetAlertDebugger";
    
    public static void debugBudgetAlerts(Context context) {
        Log.d(TAG, "=== BUDGET ALERT DEBUG START ===");
        
        BudgetRepository budgetRepository = new BudgetRepository(context);
        PreferenceManager preferenceManager = new PreferenceManager(context);
        
        try {
            budgetRepository.open();
            int userId = preferenceManager.getUserId();
            
            Log.d(TAG, "Current User ID: " + userId);
            
            // Get all budgets
            List<BudgetModel> budgets = budgetRepository.getActiveBudgets(userId);
            Log.d(TAG, "Active budgets found: " + budgets.size());
            
            for (BudgetModel budget : budgets) {
                debugSingleBudget(budgetRepository, budget);
            }
            
            // Test notification permission
            testNotificationPermission(context);
            
            // Test alert manager
            testAlertManager(context);
            
        } catch (Exception e) {
            Log.e(TAG, "Error in budget alert debug", e);
        } finally {
            budgetRepository.close();
        }
        
        Log.d(TAG, "=== BUDGET ALERT DEBUG END ===");
    }
    
    private static void debugSingleBudget(BudgetRepository budgetRepository, BudgetModel budget) {
        try {
            Log.d(TAG, "--- Budget: " + budget.getBudgetName() + " ---");
            Log.d(TAG, "Budget ID: " + budget.getId());
            Log.d(TAG, "Budget Amount: " + budget.getBudgetAmount());
            Log.d(TAG, "User ID: " + budget.getUserId());
            Log.d(TAG, "Is Active: " + budget.isActive());
            
            // Calculate spent amount
            double spentAmount = budgetRepository.getSpentAmountForBudget(budget.getId(), budget.getUserId());
            Log.d(TAG, "Spent Amount: " + spentAmount);
            
            double percentage = budget.getBudgetAmount() > 0 ? (spentAmount / budget.getBudgetAmount()) * 100 : 0;
            Log.d(TAG, "Usage Percentage: " + percentage + "%");
            
            // Check alert status
            String alertStatus = BudgetAlertManager.getAlertStatus(percentage);
            Log.d(TAG, "Alert Status: " + alertStatus);
            
            // Check thresholds
            Log.d(TAG, "Warning Threshold (80%): " + (percentage >= BudgetAlertManager.THRESHOLD_WARNING));
            Log.d(TAG, "Danger Threshold (90%): " + (percentage >= BudgetAlertManager.THRESHOLD_DANGER));
            Log.d(TAG, "Exceeded Threshold (100%): " + (percentage >= BudgetAlertManager.THRESHOLD_EXCEEDED));
            
        } catch (Exception e) {
            Log.e(TAG, "Error debugging budget: " + budget.getBudgetName(), e);
        }
    }
    
    private static void testNotificationPermission(Context context) {
        try {
            Log.d(TAG, "--- Notification Permission Test ---");
            
            // Check if notifications are enabled
            androidx.core.app.NotificationManagerCompat notificationManager = 
                androidx.core.app.NotificationManagerCompat.from(context);
            
            boolean areNotificationsEnabled = notificationManager.areNotificationsEnabled();
            Log.d(TAG, "Notifications Enabled: " + areNotificationsEnabled);
            
            if (!areNotificationsEnabled) {
                Log.w(TAG, "⚠️ NOTIFICATIONS ARE DISABLED! User needs to enable them in settings.");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking notification permission", e);
        }
    }
    
    private static void testAlertManager(Context context) {
        try {
            Log.d(TAG, "--- Alert Manager Test ---");
            
            BudgetAlertManager alertManager = new BudgetAlertManager(context);
            
            // Test checkAllBudgets
            Log.d(TAG, "Testing checkAllBudgets()...");
            alertManager.checkAllBudgets();
            Log.d(TAG, "checkAllBudgets() completed");
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing alert manager", e);
        }
    }
    
    /**
     * Force send a test notification
     */
    public static void sendTestNotification(Context context) {
        try {
            Log.d(TAG, "=== SENDING TEST NOTIFICATION ===");
            
            BudgetAlertManager alertManager = new BudgetAlertManager(context);
            
            // Create a dummy budget for testing
            BudgetModel testBudget = new BudgetModel();
            testBudget.setId(999);
            testBudget.setBudgetName("Test Budget");
            testBudget.setBudgetAmount(1000000); // 1M VND
            
            // Simulate 120% usage (exceeded)
            double spentAmount = 1200000; // 1.2M VND
            double budgetAmount = 1000000; // 1M VND
            double percentage = (spentAmount / budgetAmount) * 100; // 120%
            
            Log.d(TAG, "Test Budget: " + testBudget.getBudgetName());
            Log.d(TAG, "Test Spent: " + spentAmount);
            Log.d(TAG, "Test Budget Amount: " + budgetAmount);
            Log.d(TAG, "Test Percentage: " + percentage + "%");
            
            // Force send notification
            alertManager.checkBudgetAlert(testBudget);
            
            Log.d(TAG, "Test notification sent!");
            
        } catch (Exception e) {
            Log.e(TAG, "Error sending test notification", e);
        }
    }
}

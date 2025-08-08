package com.example.se07101campusexpenses.managers;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ✅ BUDGET RESET MANAGER
 * Quản lý việc reset budgets hàng tháng
 */
public class BudgetResetManager {
    private static final String TAG = "BudgetResetManager";
    
    private Context context;
    private PreferenceManager preferenceManager;
    private BudgetRepository budgetRepository;
    
    public BudgetResetManager(Context context) {
        this.context = context;
        this.preferenceManager = new PreferenceManager(context);
        this.budgetRepository = new BudgetRepository(context);
    }
    
    /**
     * Kiểm tra và thực hiện reset budgets nếu cần
     */
    public void checkAndResetBudgets(int userId) {
        try {
            if (!preferenceManager.isBudgetResetEnabled()) {
                Log.d(TAG, "Budget reset is disabled");
                return;
            }
            
            if (preferenceManager.isNewMonth()) {
                Log.i(TAG, "New month detected, resetting budgets for user: " + userId);
                resetMonthlyBudgets(userId);
                
                // Update last budget month
                preferenceManager.setLastBudgetMonth(preferenceManager.getCurrentMonthYear());
                
                Log.i(TAG, "Budget reset completed successfully");
            } else {
                Log.d(TAG, "Same month, no reset needed");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during budget reset check", e);
        }
    }
    
    /**
     * Reset tất cả monthly budgets cho user
     */
    private void resetMonthlyBudgets(int userId) {
        try {
            // Get all active budgets for user
            List<BudgetModel> userBudgets = budgetRepository.getAllBudgets(userId);
            
            if (userBudgets == null || userBudgets.isEmpty()) {
                Log.d(TAG, "No budgets found for user: " + userId);
                return;
            }
            
            Calendar calendar = Calendar.getInstance();
            Date currentDate = calendar.getTime();
            
            // Set new month start and end dates
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date monthStart = calendar.getTime();
            
            calendar.add(Calendar.MONTH, 1);
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            Date monthEnd = calendar.getTime();
            
            int resetCount = 0;
            
            for (BudgetModel budget : userBudgets) {
                if (budget != null && shouldResetBudget(budget)) {
                    // Archive old budget (set inactive)
                    archiveOldBudget(budget);
                    
                    // Create new budget for current month
                    createNewMonthlyBudget(budget, monthStart, monthEnd);
                    
                    resetCount++;
                }
            }
            
            Log.i(TAG, "Reset " + resetCount + " budgets for new month");
            
        } catch (Exception e) {
            Log.e(TAG, "Error resetting monthly budgets", e);
        }
    }
    
    /**
     * Kiểm tra budget có cần reset không
     */
    private boolean shouldResetBudget(BudgetModel budget) {
        return budget.isActive() && 
               "MONTHLY".equals(budget.getPeriod()) &&
               budget.getBudgetAmount() > 0;
    }
    
    /**
     * Archive budget cũ (set inactive)
     */
    private void archiveOldBudget(BudgetModel budget) {
        try {
            budget.setActive(false);
            budget.setStatus("ARCHIVED");
            budgetRepository.updateBudget(budget);
            
            Log.d(TAG, "Archived budget: " + budget.getBudgetName());
            
        } catch (Exception e) {
            Log.e(TAG, "Error archiving budget: " + budget.getBudgetName(), e);
        }
    }
    
    /**
     * Tạo budget mới cho tháng hiện tại
     */
    private void createNewMonthlyBudget(BudgetModel oldBudget, Date monthStart, Date monthEnd) {
        try {
            BudgetModel newBudget = new BudgetModel();
            
            // Copy thông tin từ budget cũ
            newBudget.setBudgetName(oldBudget.getBudgetName());
            newBudget.setBudgetAmount(oldBudget.getBudgetAmount());
            newBudget.setDescription(oldBudget.getDescription());
            newBudget.setCategoryId(oldBudget.getCategoryId());
            newBudget.setUserId(oldBudget.getUserId());
            newBudget.setPeriod("MONTHLY");
            
            // Set dates cho tháng mới
            newBudget.setStartDate(monthStart);
            newBudget.setEndDate(monthEnd);
            newBudget.setActive(true);
            newBudget.setStatus("ACTIVE");
            
            // Reset spending tracking
            newBudget.setSpentAmount(0.0);
            newBudget.setRemainingAmount(newBudget.getBudgetAmount());
            
            // Set alert threshold
            newBudget.setAlertThreshold(oldBudget.getAlertThreshold());
            newBudget.setAlertsEnabled(oldBudget.isAlertsEnabled());
            
            // Save new budget
            long newBudgetId = budgetRepository.addBudget(newBudget);
            
            if (newBudgetId > 0) {
                Log.d(TAG, "Created new monthly budget: " + newBudget.getBudgetName() + 
                          " with amount: " + newBudget.getBudgetAmount());
            } else {
                Log.e(TAG, "Failed to create new budget: " + newBudget.getBudgetName());
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error creating new monthly budget", e);
        }
    }
    
    /**
     * Force reset budgets (for testing or manual reset)
     */
    public void forceResetBudgets(int userId) {
        Log.i(TAG, "Force resetting budgets for user: " + userId);
        resetMonthlyBudgets(userId);
        preferenceManager.setLastBudgetMonth(preferenceManager.getCurrentMonthYear());
    }
    
    /**
     * Simulate new month for testing (sets last month to previous month)
     */
    public void simulateNewMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -1); // Go back one month
        String lastMonth = String.format("%04d-%02d", 
            calendar.get(Calendar.YEAR), 
            calendar.get(Calendar.MONTH) + 1);
        
        preferenceManager.setLastBudgetMonth(lastMonth);
        Log.i(TAG, "Simulated new month - set last month to: " + lastMonth);
    }
    
    /**
     * Get reset status info
     */
    public String getResetStatusInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Budget Reset Status:\n");
        info.append("- Enabled: ").append(preferenceManager.isBudgetResetEnabled()).append("\n");
        info.append("- Current Month: ").append(preferenceManager.getCurrentMonthYear()).append("\n");
        info.append("- Last Reset Month: ").append(preferenceManager.getLastBudgetMonth()).append("\n");
        info.append("- Is New Month: ").append(preferenceManager.isNewMonth()).append("\n");
        return info.toString();
    }
}

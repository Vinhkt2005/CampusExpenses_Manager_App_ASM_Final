package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ✅ DASHBOARD TEST HELPER
 * Helper class for testing dashboard functionality
 */
public class DashboardTestHelper {
    private static final String TAG = "DashboardTestHelper";
    
    public static void testDashboardData(Context context, int userId) {
        Log.d(TAG, "=== Testing Dashboard Data ===");
        
        // Test 1: User data
        testUserData(context, userId);
        
        // Test 2: Monthly expenses calculation
        testMonthlyExpenses(context, userId);
        
        // Test 3: Active budgets
        testActiveBudgets(context, userId);
        
        // Test 4: Recent expenses
        testRecentExpenses(context, userId);
        
        // Test 5: Budget remaining calculation
        testBudgetRemaining(context, userId);
        
        Log.d(TAG, "=== Dashboard Test Complete ===");
    }
    
    private static void testUserData(Context context, int userId) {
        Log.d(TAG, "Testing user data...");
        
        UserRepository userRepository = new UserRepository(context);
        try {
            userRepository.open();
            UserModel user = userRepository.getUserById(userId);
            
            if (user != null) {
                Log.d(TAG, "✅ User found: " + user.getUsername());
                Log.d(TAG, "Full name: " + user.getFullName());
                Log.d(TAG, "First name: " + user.getFirstName());
                Log.d(TAG, "Last name: " + user.getLastName());
                Log.d(TAG, "Email: " + user.getEmail());
            } else {
                Log.e(TAG, "❌ User not found for ID: " + userId);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing user data", e);
        } finally {
            userRepository.close();
        }
    }
    
    private static void testMonthlyExpenses(Context context, int userId) {
        Log.d(TAG, "Testing monthly expenses...");
        
        ExpenseRepository expenseRepository = new ExpenseRepository(context);
        try {
            // Get current month expenses
            Calendar calendar = Calendar.getInstance();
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
            
            // Get all expenses and filter by date and user manually
            // ⚠️ TEST ONLY: Using getAllExpenses() for testing purposes
            List<ExpenseModel> allExpenses = expenseRepository.getAllExpenses();
            List<ExpenseModel> monthlyExpenses = new java.util.ArrayList<>();
            
            for (ExpenseModel expense : allExpenses) {
                if (expense.getUserId() == userId && 
                    expense.getTransactionDate().compareTo(monthStart) >= 0 &&
                    expense.getTransactionDate().compareTo(monthEnd) <= 0) {
                    monthlyExpenses.add(expense);
                }
            }
            
            double totalMonthlySpent = 0.0;
            for (ExpenseModel expense : monthlyExpenses) {
                totalMonthlySpent += expense.getAmount();
                Log.d(TAG, "- " + expense.getTitle() + ": " + 
                      CurrencyFormatter.formatAmount(context, expense.getAmount()));
            }
            
            Log.d(TAG, "✅ Monthly expenses: " + monthlyExpenses.size() + " transactions");
            Log.d(TAG, "Total spent this month: " + 
                  CurrencyFormatter.formatAmount(context, totalMonthlySpent));
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing monthly expenses", e);
        }
    }
    
    private static void testActiveBudgets(Context context, int userId) {
        Log.d(TAG, "Testing active budgets...");
        
        BudgetRepository budgetRepository = new BudgetRepository(context);
        try {
            List<BudgetModel> activeBudgets = budgetRepository.getActiveBudgets(userId);
            
            double totalBudgetAmount = 0.0;
            double totalSpent = 0.0;
            
            Log.d(TAG, "✅ Active budgets: " + activeBudgets.size());
            
            for (BudgetModel budget : activeBudgets) {
                totalBudgetAmount += budget.getBudgetAmount();
                totalSpent += budget.getSpentAmount();
                
                Log.d(TAG, "- " + budget.getBudgetName() + 
                      ": " + CurrencyFormatter.formatAmount(context, budget.getSpentAmount()) + 
                      " / " + CurrencyFormatter.formatAmount(context, budget.getBudgetAmount()));
            }
            
            double totalBudgetRemaining = totalBudgetAmount - totalSpent;
            
            Log.d(TAG, "Total budget: " + CurrencyFormatter.formatAmount(context, totalBudgetAmount));
            Log.d(TAG, "Total spent: " + CurrencyFormatter.formatAmount(context, totalSpent));
            Log.d(TAG, "Total remaining: " + CurrencyFormatter.formatAmount(context, totalBudgetRemaining));
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing active budgets", e);
        }
    }
    
    private static void testRecentExpenses(Context context, int userId) {
        Log.d(TAG, "Testing recent expenses...");
        
        ExpenseRepository expenseRepository = new ExpenseRepository(context);
        try {
            List<ExpenseModel> recentExpenses = expenseRepository.getRecentExpenses(5);
            
            Log.d(TAG, "✅ Recent expenses: " + recentExpenses.size());
            
            for (ExpenseModel expense : recentExpenses) {
                Log.d(TAG, "- " + expense.getTitle() + 
                      ": " + CurrencyFormatter.formatAmount(context, expense.getAmount()) + 
                      " on " + expense.getTransactionDate());
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing recent expenses", e);
        }
    }
    
    private static void testBudgetRemaining(Context context, int userId) {
        Log.d(TAG, "Testing budget remaining calculation...");
        
        BudgetRepository budgetRepository = new BudgetRepository(context);
        ExpenseRepository expenseRepository = new ExpenseRepository(context);
        
        try {
            
            // Get active budgets
            List<BudgetModel> activeBudgets = budgetRepository.getActiveBudgets(userId);
            
            // Get current month expenses
            Calendar calendar = Calendar.getInstance();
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
            
            // Get all expenses and filter by date and user manually
            // ⚠️ TEST ONLY: Using getAllExpenses() for testing purposes
            List<ExpenseModel> allExpenses2 = expenseRepository.getAllExpenses();
            List<ExpenseModel> monthlyExpenses = new java.util.ArrayList<>();
            
            for (ExpenseModel expense : allExpenses2) {
                if (expense.getUserId() == userId && 
                    expense.getTransactionDate().compareTo(monthStart) >= 0 &&
                    expense.getTransactionDate().compareTo(monthEnd) <= 0) {
                    monthlyExpenses.add(expense);
                }
            }
            
            // Calculate totals
            double totalBudgetAmount = 0.0;
            double totalMonthlySpent = 0.0;
            
            for (BudgetModel budget : activeBudgets) {
                totalBudgetAmount += budget.getBudgetAmount();
            }
            
            for (ExpenseModel expense : monthlyExpenses) {
                totalMonthlySpent += expense.getAmount();
            }
            
            double budgetRemaining = totalBudgetAmount - totalMonthlySpent;
            int budgetUsagePercent = totalBudgetAmount > 0 ? 
                (int) ((totalMonthlySpent / totalBudgetAmount) * 100) : 0;
            
            Log.d(TAG, "✅ Budget calculation:");
            Log.d(TAG, "Total budget: " + CurrencyFormatter.formatAmount(context, totalBudgetAmount));
            Log.d(TAG, "Monthly spent: " + CurrencyFormatter.formatAmount(context, totalMonthlySpent));
            Log.d(TAG, "Budget remaining: " + CurrencyFormatter.formatAmount(context, budgetRemaining));
            Log.d(TAG, "Budget usage: " + budgetUsagePercent + "%");
            
            // Check budget status
            if (budgetUsagePercent >= 90) {
                Log.w(TAG, "⚠️ Budget usage is critical (>= 90%)");
            } else if (budgetUsagePercent >= 75) {
                Log.w(TAG, "⚠️ Budget usage is high (>= 75%)");
            } else {
                Log.d(TAG, "✅ Budget usage is healthy (< 75%)");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing budget remaining", e);
        }
    }
    
    public static void logDashboardDebugInfo(Context context, int userId) {
        Log.d(TAG, "=== Dashboard Debug Info ===");
        Log.d(TAG, "User ID: " + userId);
        
        if (userId <= 0) {
            Log.e(TAG, "❌ Invalid user ID");
            return;
        }
        
        // Check if user exists
        UserRepository userRepository = new UserRepository(context);
        try {
            userRepository.open();
            UserModel user = userRepository.getUserById(userId);
            
            if (user == null) {
                Log.e(TAG, "❌ User not found for ID: " + userId);
                return;
            }
            
            Log.d(TAG, "✅ User found: " + user.getUsername());
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking user", e);
            return;
        } finally {
            userRepository.close();
        }
        
        // Test all dashboard components
        testDashboardData(context, userId);
        
        Log.d(TAG, "=== End Debug Info ===");
    }
    
    public static void testCurrencyFormatting(Context context) {
        Log.d(TAG, "Testing currency formatting...");
        
        double[] testAmounts = {0.0, 1.5, 25.99, 100.0, 1234.56, 999999.99};
        
        for (double amount : testAmounts) {
            String formatted = CurrencyFormatter.formatAmount(context, amount);
            Log.d(TAG, "Amount " + amount + " formatted as: " + formatted);
        }
    }
}
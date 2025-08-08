package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.ExpenseRepository;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ✅ REPORTS TEST HELPER
 * Helper class for testing reports functionality
 */
public class ReportsTestHelper {
    private static final String TAG = "ReportsTestHelper";
    
    public static void testReportsData(Context context, int userId) {
        Log.d(TAG, "=== Testing Reports Data ===");
        
        // Test 1: Get categories
        testCategories(context);
        
        // Test 2: Get expenses for different periods
        testExpensesByPeriod(context, userId);
        
        // Test 3: Test currency formatting
        testCurrencyFormatting(context);
        
        Log.d(TAG, "=== Reports Test Complete ===");
    }
    
    private static void testCategories(Context context) {
        Log.d(TAG, "Testing categories...");
        
        try {
            // ⚠️ TEST ONLY: Using getActiveCategories() for testing purposes
        List<CategoryModel> categories = CategoryHelper.getActiveCategories(context);
            Log.d(TAG, "Found " + categories.size() + " active categories:");
            
            for (CategoryModel category : categories) {
                Log.d(TAG, "- " + category.getName() + " (ID: " + category.getId() + ")");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing categories", e);
        }
    }
    
    private static void testExpensesByPeriod(Context context, int userId) {
        Log.d(TAG, "Testing expenses by period...");
        
        ExpenseRepository expenseRepository = new ExpenseRepository(context);
        try {
            
            // Test this month
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date fromDate = calendar.getTime();
            
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            Date toDate = calendar.getTime();
            
            // Get all expenses and filter by date and user manually
            // ⚠️ TEST ONLY: Using getAllExpenses() for testing purposes
            List<ExpenseModel> allExpenses = expenseRepository.getAllExpenses();
            List<ExpenseModel> expenses = new java.util.ArrayList<>();
            
            for (ExpenseModel expense : allExpenses) {
                if (expense.getUserId() == userId && 
                    expense.getTransactionDate().compareTo(fromDate) >= 0 &&
                    expense.getTransactionDate().compareTo(toDate) <= 0) {
                    expenses.add(expense);
                }
            }
            
            Log.d(TAG, "Found " + expenses.size() + " expenses this month");
            
            double totalAmount = 0;
            for (ExpenseModel expense : expenses) {
                totalAmount += expense.getAmount();
                Log.d(TAG, "- " + expense.getTitle() + ": " + 
                      CurrencyFormatter.formatAmount(context, expense.getAmount()) + 
                      " (Category: " + expense.getCategoryId() + ")");
            }
            
            Log.d(TAG, "Total amount: " + CurrencyFormatter.formatAmount(context, totalAmount));
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing expenses by period", e);
        }
    }
    
    private static void testCurrencyFormatting(Context context) {
        Log.d(TAG, "Testing currency formatting...");
        
        try {
            double[] testAmounts = {0.0, 1.5, 25.99, 100.0, 1234.56};
            
            for (double amount : testAmounts) {
                String formatted = CurrencyFormatter.formatAmount(context, amount);
                Log.d(TAG, "Amount " + amount + " formatted as: " + formatted);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error testing currency formatting", e);
        }
    }
    
    public static void logReportsDebugInfo(Context context, int userId, Date fromDate, Date toDate) {
        Log.d(TAG, "=== Reports Debug Info ===");
        Log.d(TAG, "User ID: " + userId);
        Log.d(TAG, "From Date: " + fromDate);
        Log.d(TAG, "To Date: " + toDate);
        
        ExpenseRepository expenseRepository = new ExpenseRepository(context);
        try {
            // Get all expenses and filter by date and user manually
            // ⚠️ TEST ONLY: Using getAllExpenses() for testing purposes
            List<ExpenseModel> allExpenses2 = expenseRepository.getAllExpenses();
            List<ExpenseModel> expenses = new java.util.ArrayList<>();
            
            for (ExpenseModel expense : allExpenses2) {
                if (expense.getUserId() == userId && 
                    expense.getTransactionDate().compareTo(fromDate) >= 0 &&
                    expense.getTransactionDate().compareTo(toDate) <= 0) {
                    expenses.add(expense);
                }
            }
            
            Log.d(TAG, "Expenses found: " + expenses.size());
            
            if (expenses.isEmpty()) {
                Log.w(TAG, "No expenses found for the selected period!");
                Log.w(TAG, "Check if:");
                Log.w(TAG, "1. User has added any expenses");
                Log.w(TAG, "2. Date range is correct");
                Log.w(TAG, "3. User ID is correct");
            } else {
                double total = 0;
                for (ExpenseModel expense : expenses) {
                    total += expense.getAmount();
                    Log.d(TAG, "Expense: " + expense.getTitle() + 
                          " - " + expense.getAmount() + 
                          " - Category: " + expense.getCategoryId() +
                          " - Date: " + expense.getTransactionDate());
                }
                Log.d(TAG, "Total expenses: " + total);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in debug info", e);
        }
        
        Log.d(TAG, "=== End Debug Info ===");
    }
}
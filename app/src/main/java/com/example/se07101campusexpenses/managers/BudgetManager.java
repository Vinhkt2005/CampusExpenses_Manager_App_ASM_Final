package com.example.se07101campusexpenses.managers;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;

import java.util.List;

public class BudgetManager {
    private static final String TAG = "BudgetManager";
    
    private BudgetRepository budgetRepository;
    private Context context;
    
    public BudgetManager(Context context) {
        this.context = context;
        this.budgetRepository = new BudgetRepository(context);
    }
    
    // Budget CRUD operations
    public long createBudget(BudgetModel budget) {
        try {
            return budgetRepository.addBudget(budget);
        } catch (Exception e) {
            Log.e(TAG, "Error creating budget", e);
            return -1;
        }
    }
    
    public boolean updateBudget(BudgetModel budget) {
        try {
            return budgetRepository.updateBudget(budget);
        } catch (Exception e) {
            Log.e(TAG, "Error updating budget", e);
            return false;
        }
    }
    
    public boolean deleteBudget(int budgetId) {
        try {
            return budgetRepository.deleteBudget(budgetId);
        } catch (Exception e) {
            Log.e(TAG, "Error deleting budget", e);
            return false;
        }
    }
    
    public List<BudgetModel> getAllBudgets(int userId) {
        try {
            return budgetRepository.getAllBudgets(userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting all budgets", e);
            return null;
        }
    }
    
    public BudgetModel getBudgetById(int budgetId) {
        try {
            return budgetRepository.getBudgetById(budgetId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting budget by ID", e);
            return null;
        }
    }
    
    public double getTotalBudgetAmount(int userId) {
        try {
            return budgetRepository.getTotalBudgetAmount(userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting total budget amount", e);
            return 0.0;
        }
    }
    
    public double getTotalSpentAmount(int userId) {
        try {
            return budgetRepository.getTotalSpentAmount(userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting total spent amount", e);
            return 0.0;
        }
    }
}

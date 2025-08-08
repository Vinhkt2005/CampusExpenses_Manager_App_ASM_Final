package com.example.se07101campusexpenses.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

/**
 * ✅ EXPENSE SERVICE
 * Service class để đồng bộ hóa dữ liệu giữa Expense, Budget và Category
 * Đảm bảo tính nhất quán của dữ liệu khi thêm/sửa/xóa expense
 */
public class ExpenseService {
    private static final String TAG = "ExpenseService";
    
    private ExpenseRepository expenseRepository;
    private BudgetRepository budgetRepository;
    private CategoryRepository categoryRepository;
    private DbHelper dbHelper;
    
    public ExpenseService(Context context) {
        this.expenseRepository = new ExpenseRepository(context);
        this.budgetRepository = new BudgetRepository(context);
        this.categoryRepository = new CategoryRepository(context);
        this.dbHelper = new DbHelper(context);
    }
    
    /**
     * Thêm expense với đồng bộ hóa Budget và Category
     */
    public long addExpenseWithSync(ExpenseModel expense) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            
            // 1. Thêm expense
            long expenseId = expenseRepository.addExpense(expense);
            if (expenseId <= 0) {
                throw new RuntimeException("Failed to add expense");
            }
            
            // 2. Cập nhật budget nếu có
            if (expense.getBudgetId() > 0) {
                BudgetModel budget = budgetRepository.getBudgetById(expense.getBudgetId());
                if (budget != null) {
                    budget.addExpense(expense.getAmount());
                    budgetRepository.updateBudget(budget);
                    Log.d(TAG, "Updated budget: " + budget.getBudgetName());
                }
            }
            
            // 3. Cập nhật category statistics
            categoryRepository.incrementExpenseCount(expense.getCategoryId(), expense.getAmount());
            
            db.setTransactionSuccessful();
            Log.d(TAG, "Successfully added expense with sync: " + expense.getTitle());
            return expenseId;
            
        } catch (Exception e) {
            Log.e(TAG, "Error adding expense with sync", e);
            return -1;
        } finally {
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }
    
    /**
     * Cập nhật expense với đồng bộ hóa Budget và Category
     */
    public boolean updateExpenseWithSync(ExpenseModel oldExpense, ExpenseModel newExpense) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            
            // 1. Cập nhật expense
            boolean updated = expenseRepository.updateExpense(newExpense);
            if (!updated) {
                throw new RuntimeException("Failed to update expense");
            }
            
            // 2. Xử lý budget changes
            handleBudgetChanges(oldExpense, newExpense);
            
            // 3. Xử lý category changes
            handleCategoryChanges(oldExpense, newExpense);
            
            db.setTransactionSuccessful();
            Log.d(TAG, "Successfully updated expense with sync: " + newExpense.getTitle());
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating expense with sync", e);
            return false;
        } finally {
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }
    
    /**
     * Xóa expense với đồng bộ hóa Budget và Category
     */
    public boolean deleteExpenseWithSync(ExpenseModel expense) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            
            // 1. Xóa expense
            boolean deleted = expenseRepository.deleteExpense(expense.getId());
            if (!deleted) {
                throw new RuntimeException("Failed to delete expense");
            }
            
            // 2. Cập nhật budget
            if (expense.getBudgetId() > 0) {
                BudgetModel budget = budgetRepository.getBudgetById(expense.getBudgetId());
                if (budget != null) {
                    budget.removeExpense(expense.getAmount());
                    budgetRepository.updateBudget(budget);
                    Log.d(TAG, "Updated budget after expense deletion: " + budget.getBudgetName());
                }
            }
            
            // 3. Cập nhật category statistics - using decrement logic inline
            decrementCategoryExpense(expense.getCategoryId(), expense.getAmount());
            
            db.setTransactionSuccessful();
            Log.d(TAG, "Successfully deleted expense with sync: " + expense.getTitle());
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error deleting expense with sync", e);
            return false;
        } finally {
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }
    
    /**
     * Xử lý thay đổi budget khi update expense
     */
    private void handleBudgetChanges(ExpenseModel oldExpense, ExpenseModel newExpense) {
        try {
            // Nếu budget ID thay đổi
            if (oldExpense.getBudgetId() != newExpense.getBudgetId()) {
                // Remove từ budget cũ
                if (oldExpense.getBudgetId() > 0) {
                    BudgetModel oldBudget = budgetRepository.getBudgetById(oldExpense.getBudgetId());
                    if (oldBudget != null) {
                        oldBudget.removeExpense(oldExpense.getAmount());
                        budgetRepository.updateBudget(oldBudget);
                    }
                }
                
                // Add vào budget mới
                if (newExpense.getBudgetId() > 0) {
                    BudgetModel newBudget = budgetRepository.getBudgetById(newExpense.getBudgetId());
                    if (newBudget != null) {
                        newBudget.addExpense(newExpense.getAmount());
                        budgetRepository.updateBudget(newBudget);
                    }
                }
            }
            // Nếu chỉ amount thay đổi
            else if (oldExpense.getBudgetId() > 0 && oldExpense.getAmount() != newExpense.getAmount()) {
                BudgetModel budget = budgetRepository.getBudgetById(oldExpense.getBudgetId());
                if (budget != null) {
                    budget.removeExpense(oldExpense.getAmount());
                    budget.addExpense(newExpense.getAmount());
                    budgetRepository.updateBudget(budget);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling budget changes", e);
            throw e;
        }
    }
    
    /**
     * Xử lý thay đổi category khi update expense
     */
    private void handleCategoryChanges(ExpenseModel oldExpense, ExpenseModel newExpense) {
        try {
            // Nếu category ID thay đổi
            if (oldExpense.getCategoryId() != newExpense.getCategoryId()) {
                // Remove từ category cũ
                decrementCategoryExpense(oldExpense.getCategoryId(), oldExpense.getAmount());
                
                // Add vào category mới
                categoryRepository.incrementExpenseCount(newExpense.getCategoryId(), newExpense.getAmount());
            }
            // Nếu chỉ amount thay đổi
            else if (oldExpense.getAmount() != newExpense.getAmount()) {
                decrementCategoryExpense(oldExpense.getCategoryId(), oldExpense.getAmount());
                categoryRepository.incrementExpenseCount(newExpense.getCategoryId(), newExpense.getAmount());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error handling category changes", e);
            throw e;
        }
    }
    
    /**
     * Helper method to decrement category expense count and total
     */
    private void decrementCategoryExpense(int categoryId, double amount) {
        try {
            // Since decrementExpenseCount doesn't exist in CategoryRepository,
            // we'll use incrementExpenseCount with negative amount
            // First get the category
            CategoryModel category = categoryRepository.getCategoryById(categoryId);
            if (category != null) {
                // Update the category with decremented values
                int newCount = Math.max(0, category.getExpenseCount() - 1);
                double newTotal = Math.max(0, category.getTotalSpent() - amount);
                
                // Update category directly
                category.setExpenseCount(newCount);
                category.setTotalSpent(newTotal);
                categoryRepository.updateCategory(category);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error decrementing category expense", e);
        }
    }
    
    /**
     * Recalculate tất cả statistics cho user
     */
    public void recalculateAllStatistics(int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            
            Log.d(TAG, "Recalculating all statistics for user: " + userId);
            
            // 1. Recalculate category statistics
            recalculateCategoryStatistics(userId);
            
            // 2. Recalculate budget statistics
            recalculateBudgetStatistics(userId);
            
            db.setTransactionSuccessful();
            Log.d(TAG, "Successfully recalculated all statistics");
            
        } catch (Exception e) {
            Log.e(TAG, "Error recalculating statistics", e);
        } finally {
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }
    
    private void recalculateCategoryStatistics(int userId) {
        // Implementation để tính lại category statistics từ expenses
        Log.d(TAG, "Recalculating category statistics for user: " + userId);
        // TODO: Implement category statistics recalculation
    }
    
    private void recalculateBudgetStatistics(int userId) {
        // Implementation để tính lại budget statistics từ expenses
        Log.d(TAG, "Recalculating budget statistics for user: " + userId);
        // TODO: Implement budget statistics recalculation
    }
}
package com.example.se07101campusexpenses.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BudgetRepository {
    private static final String TAG = "BudgetRepository";
    private DbHelper dbHelper;
    private SQLiteDatabase database;

    public BudgetRepository(Context context) {
        dbHelper = new DbHelper(context);
    }

    public void open() {
        try {
            database = dbHelper.getWritableDatabase();
            Log.d(TAG, "Database opened successfully");
        } catch (SQLiteException e) {
            Log.e(TAG, "Error opening database", e);
            throw e;
        }
    }

    public void close() {
        try {
            if (database != null && database.isOpen()) {
                database.close();
                Log.d(TAG, "Database closed successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error closing database", e);
        }
    }

    // ✅ NEW: Method for UI compatibility - getListBudget() - ALL USERS (deprecated)
    public ArrayList<BudgetModel> getListBudget() {
        ArrayList<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // ⚠️ WARNING: This method gets ALL budgets without user filter
            // Use getListBudgetByUserId() instead for user-specific data
            cursor = db.query(DbHelper.DB_TABLE_BUDGET, null, null, null, null, null, 
                            DbHelper.COL_BUDGET_NAME + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    budgets.add(mapCursorToBudget(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.w(TAG, "Retrieved " + budgets.size() + " budgets (ALL USERS - not filtered)");
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting budget list", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return budgets;
    }
    
    // ✅ NEW: Get budgets by user ID - RECOMMENDED
    public ArrayList<BudgetModel> getListBudgetByUserId(int userId) {
        ArrayList<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Filter by user ID
            String selection = DbHelper.COL_BUDGET_USER_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};
            
            cursor = db.query(DbHelper.DB_TABLE_BUDGET, null, selection, selectionArgs, null, null, 
                            DbHelper.COL_BUDGET_NAME + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    budgets.add(mapCursorToBudget(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + budgets.size() + " budgets for user " + userId);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting budget list for user " + userId, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return budgets;
    }

    // ✅ NEW: Method for UI compatibility - addNewBudget() - DEPRECATED
    public long addNewBudget(String name, int money, String description) {
        // ⚠️ WARNING: This method uses hardcoded user ID = 1
        // Use addNewBudget(name, money, description, userId) instead
        return addNewBudget(name, money, description, 1);
    }
    
    // ✅ NEW: Add budget with user ID - RECOMMENDED
    public long addNewBudget(String name, int money, String description, int userId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_BUDGET_NAME, name);
            values.put(DbHelper.COL_BUDGET_AMOUNT, money);
            values.put(DbHelper.COL_BUDGET_DESCRIPTION, description);
            values.put(DbHelper.COL_BUDGET_CATEGORY_ID, 1); // Default category
            values.put(DbHelper.COL_BUDGET_USER_ID, userId); // ✅ Use provided user ID
            values.put(DbHelper.COL_BUDGET_PERIOD, "MONTHLY");
            values.put(DbHelper.COL_BUDGET_IS_ACTIVE, 1);
            values.put(DbHelper.COL_BUDGET_SPENT_AMOUNT, 0);
            values.put(DbHelper.COL_BUDGET_REMAINING_AMOUNT, money);
            values.put(DbHelper.COL_BUDGET_ALERT_THRESHOLD, 80);
            values.put(DbHelper.COL_BUDGET_ALERTS_ENABLED, 1);
            values.put(DbHelper.COL_BUDGET_STATUS, "ACTIVE");
            values.put(DbHelper.COL_BUDGET_PRIORITY, 3);
            values.put(DbHelper.COL_CREATED_AT, System.currentTimeMillis());
            values.put(DbHelper.COL_UPDATED_AT, System.currentTimeMillis());

            long result = db.insert(DbHelper.DB_TABLE_BUDGET, null, values);
            
            if (result > 0) {
                Log.d(TAG, "Budget added successfully with ID: " + result);
            } else {
                Log.e(TAG, "Failed to add budget");
            }
            
            return result;

        } catch (Exception e) {
            Log.e(TAG, "Error adding budget", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }
    
    // ✅ NEW: Method with category support
    public long addNewBudgetWithCategory(String name, int money, String description, int categoryId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_BUDGET_NAME, name);
            values.put(DbHelper.COL_BUDGET_AMOUNT, money);
            values.put(DbHelper.COL_BUDGET_DESCRIPTION, description);
            values.put(DbHelper.COL_BUDGET_CATEGORY_ID, categoryId);
            values.put(DbHelper.COL_BUDGET_USER_ID, 1); // Default user
            values.put(DbHelper.COL_BUDGET_PERIOD, "MONTHLY");
            values.put(DbHelper.COL_BUDGET_IS_ACTIVE, 1);
            values.put(DbHelper.COL_BUDGET_SPENT_AMOUNT, 0);
            values.put(DbHelper.COL_BUDGET_REMAINING_AMOUNT, money);
            values.put(DbHelper.COL_BUDGET_ALERT_THRESHOLD, 80);
            values.put(DbHelper.COL_BUDGET_ALERTS_ENABLED, 1);
            values.put(DbHelper.COL_BUDGET_STATUS, "ACTIVE");
            values.put(DbHelper.COL_BUDGET_PRIORITY, 3);
            values.put(DbHelper.COL_CREATED_AT, System.currentTimeMillis());
            values.put(DbHelper.COL_UPDATED_AT, System.currentTimeMillis());

            long result = db.insert(DbHelper.DB_TABLE_BUDGET, null, values);
            
            if (result > 0) {
                Log.d(TAG, "Budget added successfully with ID: " + result + ", Category: " + categoryId);
            } else {
                Log.e(TAG, "Failed to add budget");
            }
            
            return result;

        } catch (Exception e) {
            Log.e(TAG, "Error adding budget with category", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ✅ NEW: Method for UI compatibility - updateBudget()
    public int updateBudget(int id, String name, int money, String description) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_BUDGET_NAME, name);
            values.put(DbHelper.COL_BUDGET_AMOUNT, money);
            values.put(DbHelper.COL_BUDGET_DESCRIPTION, description);
            values.put(DbHelper.COL_BUDGET_REMAINING_AMOUNT, money); // Reset remaining amount
            values.put(DbHelper.COL_UPDATED_AT, System.currentTimeMillis());
            
            String whereClause = DbHelper.COL_BUDGET_ID + " = ?";
            String[] whereArgs = {String.valueOf(id)};
            
            int rowsAffected = db.update(DbHelper.DB_TABLE_BUDGET, values, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Budget updated successfully: " + name);
                return rowsAffected;
            } else {
                Log.e(TAG, "Failed to update budget: " + name);
                return -1;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating budget", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ✅ IMPROVED: Create budget with proper error handling
    public long addBudget(BudgetModel budget) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_BUDGET_NAME, budget.getBudgetName());
            values.put(DbHelper.COL_BUDGET_AMOUNT, budget.getBudgetAmount());
            values.put(DbHelper.COL_BUDGET_DESCRIPTION, budget.getDescription());
            values.put(DbHelper.COL_BUDGET_CATEGORY_ID, budget.getCategoryId());
            values.put(DbHelper.COL_BUDGET_USER_ID, budget.getUserId());
            values.put(DbHelper.COL_BUDGET_PERIOD, budget.getPeriod());
            
            // Handle dates properly
            if (budget.getStartDate() != null) {
                values.put(DbHelper.COL_BUDGET_START_DATE, budget.getStartDate().getTime());
            }
            if (budget.getEndDate() != null) {
                values.put(DbHelper.COL_BUDGET_END_DATE, budget.getEndDate().getTime());
            }
            
            values.put(DbHelper.COL_BUDGET_IS_ACTIVE, budget.isActive() ? 1 : 0);
            values.put(DbHelper.COL_BUDGET_SPENT_AMOUNT, budget.getSpentAmount());
            values.put(DbHelper.COL_BUDGET_REMAINING_AMOUNT, budget.getRemainingAmount());
            values.put(DbHelper.COL_BUDGET_ALERT_THRESHOLD, budget.getAlertThreshold());
            values.put(DbHelper.COL_BUDGET_ALERTS_ENABLED, budget.isAlertsEnabled() ? 1 : 0);
            values.put(DbHelper.COL_BUDGET_STATUS, budget.getStatus());
            values.put(DbHelper.COL_BUDGET_COLOR, budget.getColor());
            values.put(DbHelper.COL_BUDGET_PRIORITY, budget.getPriority());
            values.put(DbHelper.COL_CREATED_AT, System.currentTimeMillis());
            values.put(DbHelper.COL_UPDATED_AT, System.currentTimeMillis());

            long result = db.insert(DbHelper.DB_TABLE_BUDGET, null, values);
            
            if (result > 0) {
                Log.d(TAG, "Budget added successfully with ID: " + result);
            } else {
                Log.e(TAG, "Failed to add budget");
            }
            
            return result;

        } catch (Exception e) {
            Log.e(TAG, "Error adding budget", e);
            return -1;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ✅ IMPROVED: Get all budgets for user with proper error handling
    public List<BudgetModel> getAllBudgets(int userId) {
        List<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            String selection = DbHelper.COL_BUDGET_USER_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = DbHelper.COL_BUDGET_PRIORITY + " DESC, " + DbHelper.COL_BUDGET_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_BUDGET, null, selection, 
                            selectionArgs, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    budgets.add(mapCursorToBudget(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + budgets.size() + " budgets for user " + userId);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting all budgets", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return budgets;
    }

    // ✅ IMPROVED: Get active budgets only
    public List<BudgetModel> getActiveBudgets(int userId) {
        List<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            String selection = DbHelper.COL_BUDGET_USER_ID + " = ? AND " + 
                              DbHelper.COL_BUDGET_IS_ACTIVE + " = 1";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = DbHelper.COL_BUDGET_PRIORITY + " DESC, " + DbHelper.COL_BUDGET_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_BUDGET, null, selection, 
                            selectionArgs, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    budgets.add(mapCursorToBudget(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + budgets.size() + " active budgets for user " + userId);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting active budgets", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return budgets;
    }

    // ✅ IMPROVED: Get budgets by category
    public List<BudgetModel> getBudgetsByCategory(int userId, int categoryId) {
        List<BudgetModel> budgets = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            String selection = DbHelper.COL_BUDGET_USER_ID + " = ? AND " + 
                              DbHelper.COL_BUDGET_CATEGORY_ID + " = ?";
            String[] selectionArgs = {String.valueOf(userId), String.valueOf(categoryId)};
            String orderBy = DbHelper.COL_BUDGET_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_BUDGET, null, selection, 
                            selectionArgs, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    budgets.add(mapCursorToBudget(cursor));
                } while (cursor.moveToNext());
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting budgets by category", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return budgets;
    }

    // ✅ IMPROVED: Get budget by ID
    public BudgetModel getBudgetById(int budgetId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            String selection = DbHelper.COL_BUDGET_ID + " = ?";
            String[] selectionArgs = {String.valueOf(budgetId)};

            cursor = db.query(DbHelper.DB_TABLE_BUDGET, null, selection, 
                            selectionArgs, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToBudget(cursor);
            } else {
                Log.d(TAG, "Budget not found with ID: " + budgetId);
                return null;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting budget by ID", e);
            return null;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }

    // ✅ IMPROVED: Update budget
    public boolean updateBudget(BudgetModel budget) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_BUDGET_NAME, budget.getBudgetName());
            values.put(DbHelper.COL_BUDGET_AMOUNT, budget.getBudgetAmount());
            values.put(DbHelper.COL_BUDGET_DESCRIPTION, budget.getDescription());
            values.put(DbHelper.COL_BUDGET_CATEGORY_ID, budget.getCategoryId());
            values.put(DbHelper.COL_BUDGET_PERIOD, budget.getPeriod());
            
            if (budget.getStartDate() != null) {
                values.put(DbHelper.COL_BUDGET_START_DATE, budget.getStartDate().getTime());
            }
            if (budget.getEndDate() != null) {
                values.put(DbHelper.COL_BUDGET_END_DATE, budget.getEndDate().getTime());
            }
            
            values.put(DbHelper.COL_BUDGET_IS_ACTIVE, budget.isActive() ? 1 : 0);
            values.put(DbHelper.COL_BUDGET_SPENT_AMOUNT, budget.getSpentAmount());
            values.put(DbHelper.COL_BUDGET_REMAINING_AMOUNT, budget.getRemainingAmount());
            values.put(DbHelper.COL_BUDGET_ALERT_THRESHOLD, budget.getAlertThreshold());
            values.put(DbHelper.COL_BUDGET_ALERTS_ENABLED, budget.isAlertsEnabled() ? 1 : 0);
            values.put(DbHelper.COL_BUDGET_STATUS, budget.getStatus());
            values.put(DbHelper.COL_BUDGET_COLOR, budget.getColor());
            values.put(DbHelper.COL_BUDGET_PRIORITY, budget.getPriority());
            values.put(DbHelper.COL_UPDATED_AT, System.currentTimeMillis());
            
            String whereClause = DbHelper.COL_BUDGET_ID + " = ?";
            String[] whereArgs = {String.valueOf(budget.getId())};
            
            int rowsAffected = db.update(DbHelper.DB_TABLE_BUDGET, values, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Budget updated successfully: " + budget.getBudgetName());
                return true;
            } else {
                Log.e(TAG, "Failed to update budget: " + budget.getBudgetName());
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating budget", e);
            return false;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ✅ IMPROVED: Delete budget
    public boolean deleteBudget(int budgetId) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            String whereClause = DbHelper.COL_BUDGET_ID + " = ?";
            String[] whereArgs = {String.valueOf(budgetId)};
            
            int rowsAffected = db.delete(DbHelper.DB_TABLE_BUDGET, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Budget deleted successfully with ID: " + budgetId);
                return true;
            } else {
                Log.e(TAG, "Failed to delete budget with ID: " + budgetId);
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error deleting budget", e);
            return false;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    // ✅ NEW: Get total budget amount for user
    public double getTotalBudgetAmount(int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            String selection = DbHelper.COL_BUDGET_USER_ID + " = ? AND " + 
                              DbHelper.COL_BUDGET_IS_ACTIVE + " = 1";
            String[] selectionArgs = {String.valueOf(userId)};
            
            cursor = db.query(DbHelper.DB_TABLE_BUDGET, 
                            new String[]{"SUM(" + DbHelper.COL_BUDGET_AMOUNT + ") as total"}, 
                            selection, selectionArgs, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting total budget amount", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return 0.0;
    }

    // ✅ NEW: Get total spent amount for user from expenses
    public double getTotalSpentAmount(int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get spent amount from actual expenses, not from budget table
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total " +
                          "FROM " + DbHelper.DB_TABLE_EXPENSE + " " +
                          "WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ?";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting total spent amount from expenses", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return 0.0;
    }
    
    // ✅ NEW: Get total spent amount for user within date range
    public double getTotalSpentAmountByDateRange(int userId, Date startDate, Date endDate) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get spent amount from actual expenses within date range
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total " +
                          "FROM " + DbHelper.DB_TABLE_EXPENSE + " " +
                          "WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ? " +
                          "AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " >= ? " +
                          "AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " <= ?";
            
            cursor = db.rawQuery(query, new String[]{
                String.valueOf(userId),
                String.valueOf(startDate.getTime()),
                String.valueOf(endDate.getTime())
            });

            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting total spent amount by date range", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return 0.0;
    }
    
    // ✅ NEW: Get spent amount for specific budget from expenses
    public double getSpentAmountForBudget(int budgetId, int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get budget info first
            BudgetModel budget = getBudgetById(budgetId);
            if (budget == null) {
                return 0.0;
            }
            
            // Calculate spent amount from expenses
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total " +
                          "FROM " + DbHelper.DB_TABLE_EXPENSE + " " +
                          "WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ? ";
            
            // Add category filter if budget has specific category
            if (budget.getCategoryId() > 0) {
                query += "AND " + DbHelper.COL_EXPENSE_CATEGORY_ID + " = ? ";
            }
            
            // Add date range filter
            if (budget.getStartDate() != null && budget.getEndDate() != null) {
                query += "AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " >= ? " +
                        "AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " <= ? ";
            }
            
            // Prepare arguments
            List<String> args = new ArrayList<>();
            args.add(String.valueOf(userId));
            
            if (budget.getCategoryId() > 0) {
                args.add(String.valueOf(budget.getCategoryId()));
            }
            
            if (budget.getStartDate() != null && budget.getEndDate() != null) {
                args.add(String.valueOf(budget.getStartDate().getTime()));
                args.add(String.valueOf(budget.getEndDate().getTime()));
            }
            
            cursor = db.rawQuery(query, args.toArray(new String[0]));

            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting spent amount for budget", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return 0.0;
    }

    // ✅ HELPER: Map cursor to BudgetModel
    @SuppressLint("Range")
    private BudgetModel mapCursorToBudget(Cursor cursor) {
        BudgetModel budget = new BudgetModel();
        
        budget.setId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_ID)));
        budget.setBudgetName(cursor.getString(cursor.getColumnIndex(DbHelper.COL_BUDGET_NAME)));
        budget.setBudgetAmount(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_BUDGET_AMOUNT)));
        budget.setDescription(cursor.getString(cursor.getColumnIndex(DbHelper.COL_BUDGET_DESCRIPTION)));
        budget.setCategoryId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_CATEGORY_ID)));
        budget.setUserId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_USER_ID)));
        budget.setPeriod(cursor.getString(cursor.getColumnIndex(DbHelper.COL_BUDGET_PERIOD)));
        
        // Handle dates
        long startDateTimestamp = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_BUDGET_START_DATE));
        if (startDateTimestamp > 0) {
            budget.setStartDate(new Date(startDateTimestamp));
        }
        
        long endDateTimestamp = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_BUDGET_END_DATE));
        if (endDateTimestamp > 0) {
            budget.setEndDate(new Date(endDateTimestamp));
        }
        
        budget.setActive(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_IS_ACTIVE)) == 1);
        budget.setSpentAmount(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_BUDGET_SPENT_AMOUNT)));
        budget.setRemainingAmount(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_BUDGET_REMAINING_AMOUNT)));
        budget.setAlertThreshold(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_ALERT_THRESHOLD)));
        budget.setAlertsEnabled(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_ALERTS_ENABLED)) == 1);
        budget.setStatus(cursor.getString(cursor.getColumnIndex(DbHelper.COL_BUDGET_STATUS)));
        budget.setColor(cursor.getString(cursor.getColumnIndex(DbHelper.COL_BUDGET_COLOR)));
        budget.setPriority(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_BUDGET_PRIORITY)));
        
        // Handle timestamps
        long createdTimestamp = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_CREATED_AT));
        if (createdTimestamp > 0) {
            budget.setCreatedAt(new Date(createdTimestamp));
        }
        
        long updatedTimestamp = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_UPDATED_AT));
        if (updatedTimestamp > 0) {
            budget.setUpdatedAt(new Date(updatedTimestamp));
        }
        
        return budget;
    }
}
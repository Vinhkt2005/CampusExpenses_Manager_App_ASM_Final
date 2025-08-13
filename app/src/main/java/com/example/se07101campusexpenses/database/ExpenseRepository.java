package com.example.se07101campusexpenses.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExpenseRepository {
    private static final String TAG = "ExpenseRepository";
    private final DbHelper dbHelper;

    public ExpenseRepository(Context context) {
        dbHelper = new DbHelper(context);
    }
    
    public void open() {
        // Method for consistency with other repositories
    }
    
    public void close() {
        // Method for consistency with other repositories
    }

    public long addExpense(ExpenseModel expense) {
        return createExpense(expense);
    }
    
    public long createExpense(ExpenseModel expense) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            
            values.put(DbHelper.COL_EXPENSE_TITLE, expense.getTitle());
            values.put(DbHelper.COL_EXPENSE_AMOUNT, expense.getAmount());
            values.put(DbHelper.COL_EXPENSE_CATEGORY_ID, expense.getCategoryId());
            values.put(DbHelper.COL_EXPENSE_TRANSACTION_DATE, expense.getTransactionDate().getTime());
            values.put(DbHelper.COL_EXPENSE_DESCRIPTION, expense.getDescription());
            values.put(DbHelper.COL_EXPENSE_IS_ESSENTIAL, expense.isEssential() ? 1 : 0);
            values.put(DbHelper.COL_EXPENSE_IS_RECURRING, 0); // Always false now
            values.put(DbHelper.COL_EXPENSE_USER_ID, expense.getUserId());
            values.put(DbHelper.COL_EXPENSE_BUDGET_ID, expense.getBudgetId());
            values.put(DbHelper.COL_CREATED_AT, new Date().getTime());
            values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());
            
            long id = db.insert(DbHelper.DB_TABLE_EXPENSE, null, values);
            Log.d(TAG, "Added expense with ID: " + id);
            return id;
        } catch (Exception e) {
            Log.e(TAG, "Error adding expense", e);
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    @SuppressLint("Range")
    public List<ExpenseModel> getAllExpenses() {
        List<ExpenseModel> expenses = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DbHelper.DB_TABLE_EXPENSE + " ORDER BY " + 
                          DbHelper.COL_EXPENSE_TRANSACTION_DATE + " DESC";
            
            cursor = db.rawQuery(query, null);
            
            if (cursor.moveToFirst()) {
                do {
                    expenses.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all expenses", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expenses;
    }
    
    /**
     * ✅ Get expenses by user ID
     */
    @SuppressLint("Range")
    public List<ExpenseModel> getExpensesByUserId(int userId) {
        List<ExpenseModel> expenses = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DbHelper.DB_TABLE_EXPENSE + 
                          " WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ? " +
                          " ORDER BY " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " DESC";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
            
            if (cursor.moveToFirst()) {
                do {
                    expenses.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Found " + expenses.size() + " expenses for user ID: " + userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting expenses by user ID: " + userId, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expenses;
    }
    
    /**
     * ✅ Get total expenses amount by user ID
     */
    public double getTotalExpensesByUserId(int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        double total = 0.0;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total FROM " + 
                          DbHelper.DB_TABLE_EXPENSE + " WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ?";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
            
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
            }
            
            Log.d(TAG, "Total expenses for user " + userId + ": " + total);
        } catch (Exception e) {
            Log.e(TAG, "Error getting total expenses by user ID: " + userId, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return total;
    }
    
    /**
     * ✅ Get expenses by user ID and date range
     */
    @SuppressLint("Range")
    public List<ExpenseModel> getExpensesByUserIdAndDateRange(int userId, Date startDate, Date endDate) {
        List<ExpenseModel> expenses = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DbHelper.DB_TABLE_EXPENSE + 
                          " WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ? " +
                          " AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " >= ? " +
                          " AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " <= ? " +
                          " ORDER BY " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " DESC";
            
            cursor = db.rawQuery(query, new String[]{
                String.valueOf(userId),
                String.valueOf(startDate.getTime()),
                String.valueOf(endDate.getTime())
            });
            
            if (cursor.moveToFirst()) {
                do {
                    expenses.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Found " + expenses.size() + " expenses for user " + userId + 
                      " between " + startDate + " and " + endDate);
        } catch (Exception e) {
            Log.e(TAG, "Error getting expenses by user ID and date range", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expenses;
    }

    @SuppressLint("Range")
    public List<ExpenseModel> getRecentExpenses(int limit) {
        List<ExpenseModel> expenses = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DbHelper.DB_TABLE_EXPENSE + 
                          " ORDER BY " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " DESC LIMIT " + limit;
            
            cursor = db.rawQuery(query, null);

            if (cursor.moveToFirst()) {
                do {
                    expenses.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting recent expenses", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expenses;
    }

    public List<ExpenseModel> getExpensesByCategory(int categoryId) {
        List<ExpenseModel> expenses = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DbHelper.COL_EXPENSE_CATEGORY_ID + " = ?";
            String[] selectionArgs = {String.valueOf(categoryId)};
            String orderBy = DbHelper.COL_EXPENSE_TRANSACTION_DATE + " DESC";

            cursor = db.query(DbHelper.DB_TABLE_EXPENSE, null, selection, 
                            selectionArgs, null, null, orderBy);

            if (cursor.moveToFirst()) {
                do {
                    expenses.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting expenses by category", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expenses;
    }

    public ExpenseModel getExpenseById(int expenseId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        ExpenseModel expense = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DbHelper.COL_EXPENSE_ID + " = ?";
            String[] selectionArgs = {String.valueOf(expenseId)};

            cursor = db.query(DbHelper.DB_TABLE_EXPENSE, null, selection, 
                             selectionArgs, null, null, null);

            if (cursor.moveToFirst()) {
                expense = cursorToExpense(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting expense by id", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expense;
    }

    public boolean updateExpense(ExpenseModel expense) {
        SQLiteDatabase db = null;
        
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            
            values.put(DbHelper.COL_EXPENSE_TITLE, expense.getTitle());
            values.put(DbHelper.COL_EXPENSE_AMOUNT, expense.getAmount());
            values.put(DbHelper.COL_EXPENSE_CATEGORY_ID, expense.getCategoryId());
            values.put(DbHelper.COL_EXPENSE_TRANSACTION_DATE, expense.getTransactionDate().getTime());
            values.put(DbHelper.COL_EXPENSE_DESCRIPTION, expense.getDescription());
            values.put(DbHelper.COL_EXPENSE_IS_ESSENTIAL, expense.isEssential() ? 1 : 0);
            values.put(DbHelper.COL_EXPENSE_IS_RECURRING, 0); // Always false now
            values.put(DbHelper.COL_EXPENSE_BUDGET_ID, expense.getBudgetId());
            values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());

            String whereClause = DbHelper.COL_EXPENSE_ID + " = ?";
            String[] whereArgs = {String.valueOf(expense.getId())};

            int rowsAffected = db.update(DbHelper.DB_TABLE_EXPENSE, values, whereClause, whereArgs);
            
            Log.d(TAG, "Updated expense ID: " + expense.getId() + ", rows affected: " + rowsAffected);
            return rowsAffected > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error updating expense", e);
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    public boolean deleteExpense(int expenseId) {
        SQLiteDatabase db = null;
        
        try {
            db = dbHelper.getWritableDatabase();
            String whereClause = DbHelper.COL_EXPENSE_ID + " = ?";
            String[] whereArgs = {String.valueOf(expenseId)};

            int rowsAffected = db.delete(DbHelper.DB_TABLE_EXPENSE, whereClause, whereArgs);
            
            Log.d(TAG, "Deleted expense ID: " + expenseId + ", rows affected: " + rowsAffected);
            return rowsAffected > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting expense", e);
            return false;
        } finally {
            if (db != null) db.close();
        }
    }

    public double getTotalExpenses() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        double total = 0;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total FROM " + 
                          DbHelper.DB_TABLE_EXPENSE;
            
            cursor = db.rawQuery(query, null);
            
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting total expenses", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return total;
    }

    public double getTotalExpensesByCategory(int categoryId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        double total = 0;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total FROM " + 
                          DbHelper.DB_TABLE_EXPENSE + " WHERE " + DbHelper.COL_EXPENSE_CATEGORY_ID + " = ?";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId)});
            
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting total expenses by category", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return total;
    }

    public double getTotalExpensesByUser(int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        double total = 0;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT SUM(" + DbHelper.COL_EXPENSE_AMOUNT + ") as total FROM " + 
                          DbHelper.DB_TABLE_EXPENSE + " WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ?";
            
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
            
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting total expenses by user", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return total;
    }
    
    /**
     * ✅ Get expenses by date range for a specific user
     */
    @SuppressLint("Range")
    public List<ExpenseModel> getExpensesByDateRange(int userId, Date startDate, Date endDate) {
        List<ExpenseModel> expenses = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String query = "SELECT * FROM " + DbHelper.DB_TABLE_EXPENSE + 
                          " WHERE " + DbHelper.COL_EXPENSE_USER_ID + " = ? " +
                          " AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " >= ? " +
                          " AND " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " <= ? " +
                          " ORDER BY " + DbHelper.COL_EXPENSE_TRANSACTION_DATE + " DESC";
            
            cursor = db.rawQuery(query, new String[]{
                    String.valueOf(userId),
                    String.valueOf(startDate.getTime()),
                    String.valueOf(endDate.getTime())
            });
            
            if (cursor.moveToFirst()) {
                do {
                    expenses.add(cursorToExpense(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + expenses.size() + " expenses for user " + userId + 
                    " between " + startDate + " and " + endDate);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting expenses by date range", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return expenses;
    }

    // Helper method to convert cursor to ExpenseModel
    @SuppressLint("Range")
    private ExpenseModel cursorToExpense(Cursor cursor) {
        ExpenseModel expense = new ExpenseModel();
        
            expense.setId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_EXPENSE_ID)));
            expense.setTitle(cursor.getString(cursor.getColumnIndex(DbHelper.COL_EXPENSE_TITLE)));
            expense.setAmount(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_EXPENSE_AMOUNT)));
            expense.setCategoryId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_EXPENSE_CATEGORY_ID)));
            expense.setUserId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_EXPENSE_USER_ID)));
        expense.setDescription(cursor.getString(cursor.getColumnIndex(DbHelper.COL_EXPENSE_DESCRIPTION)));
        expense.setEssential(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_EXPENSE_IS_ESSENTIAL)) == 1);
        // expense.setRecurring(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_EXPENSE_IS_RECURRING)) == 1); // Removed
            
        // Handle budget ID - might be null
            int budgetIdIndex = cursor.getColumnIndex(DbHelper.COL_EXPENSE_BUDGET_ID);
        if (!cursor.isNull(budgetIdIndex)) {
                expense.setBudgetId(cursor.getInt(budgetIdIndex));
            }
            
        long transactionDate = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_EXPENSE_TRANSACTION_DATE));
        expense.setTransactionDate(new Date(transactionDate));
        
        long createdAt = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_CREATED_AT));
        long updatedAt = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_UPDATED_AT));
        
        expense.setCreatedAt(new Date(createdAt));
        expense.setUpdatedAt(new Date(updatedAt));
        
        return expense;
    }
}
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

public class CategoryRepository {
    private static final String TAG = "CategoryRepository";
    private final DbHelper dbHelper;

    public CategoryRepository(Context context) {
        dbHelper = new DbHelper(context);
    }

    // Create
    public long addCategory(CategoryModel category) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_CATEGORY_NAME, category.getName());
            values.put(DbHelper.COL_CATEGORY_DESCRIPTION, category.getDescription());
            values.put(DbHelper.COL_CATEGORY_ICON_NAME, category.getIconName());
            values.put(DbHelper.COL_CATEGORY_COLOR, category.getColor());
            values.put(DbHelper.COL_CATEGORY_USER_ID, category.getUserId());
            values.put(DbHelper.COL_CATEGORY_IS_SYSTEM, category.isSystemCategory() ? 1 : 0);
            values.put(DbHelper.COL_CATEGORY_IS_ACTIVE, category.isActive() ? 1 : 0);
            values.put(DbHelper.COL_CATEGORY_TYPE, category.getType());
            values.put(DbHelper.COL_CATEGORY_EXPENSE_COUNT, category.getExpenseCount());
            values.put(DbHelper.COL_CATEGORY_TOTAL_SPENT, category.getTotalSpent());
            values.put(DbHelper.COL_CREATED_AT, new Date().getTime());
            values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());

            return db.insert(DbHelper.DB_TABLE_CATEGORY, null, values);
        } catch (Exception e) {
            Log.e(TAG, "Error adding category", e);
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    // Read - ALL USERS (deprecated)
    public List<CategoryModel> getAllCategories() {
        // ⚠️ WARNING: This method gets ALL categories without user filter
        // Use getCategoriesByUserId() instead for user-specific data
        List<CategoryModel> categories = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String orderBy = DbHelper.COL_CATEGORY_IS_SYSTEM + " DESC, " + DbHelper.COL_CATEGORY_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, null, null, 
                             null, null, null, orderBy);

            if (cursor.moveToFirst()) {
                do {
                    categories.add(cursorToCategory(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.w(TAG, "Retrieved " + categories.size() + " categories (ALL USERS - not filtered)");
        } catch (Exception e) {
            Log.e(TAG, "Error getting all categories", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return categories;
    }
    
    // ✅ NEW: Get categories by user ID - RECOMMENDED
    public List<CategoryModel> getCategoriesByUserId(int userId) {
        List<CategoryModel> categories = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get system categories + user's custom categories
            String selection = "(" + DbHelper.COL_CATEGORY_IS_SYSTEM + " = 1) OR " +
                              "(" + DbHelper.COL_CATEGORY_USER_ID + " = ?)";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = DbHelper.COL_CATEGORY_IS_SYSTEM + " DESC, " + DbHelper.COL_CATEGORY_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, null, selection, 
                             selectionArgs, null, null, orderBy);

            if (cursor.moveToFirst()) {
                do {
                    categories.add(cursorToCategory(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + categories.size() + " categories for user " + userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting categories for user " + userId, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return categories;
    }

    public List<CategoryModel> getActiveCategories() {
        // ⚠️ WARNING: This method gets ALL active categories without user filter
        // Use getActiveCategoriesByUserId() instead for user-specific data
        List<CategoryModel> categories = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DbHelper.COL_CATEGORY_IS_ACTIVE + " = 1";
            String orderBy = DbHelper.COL_CATEGORY_IS_SYSTEM + " DESC, " + DbHelper.COL_CATEGORY_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, null, selection, 
                             null, null, null, orderBy);

            if (cursor.moveToFirst()) {
                do {
                    categories.add(cursorToCategory(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.w(TAG, "Retrieved " + categories.size() + " active categories (ALL USERS - not filtered)");
        } catch (Exception e) {
            Log.e(TAG, "Error getting active categories", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return categories;
    }
    
    // ✅ NEW: Get active categories by user ID - RECOMMENDED
    public List<CategoryModel> getActiveCategoriesByUserId(int userId) {
        List<CategoryModel> categories = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get active system categories + user's active custom categories
            String selection = DbHelper.COL_CATEGORY_IS_ACTIVE + " = 1 AND " +
                              "((" + DbHelper.COL_CATEGORY_IS_SYSTEM + " = 1) OR " +
                              "(" + DbHelper.COL_CATEGORY_USER_ID + " = ?))";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = DbHelper.COL_CATEGORY_IS_SYSTEM + " DESC, " + DbHelper.COL_CATEGORY_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, null, selection, 
                             selectionArgs, null, null, orderBy);

            if (cursor.moveToFirst()) {
                do {
                    categories.add(cursorToCategory(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + categories.size() + " active categories for user " + userId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting active categories for user " + userId, e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return categories;
    }

    public List<CategoryModel> getUserCategories(int userId) {
        List<CategoryModel> categories = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DbHelper.COL_CATEGORY_USER_ID + " = ? OR " + 
                              DbHelper.COL_CATEGORY_IS_SYSTEM + " = 1";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = DbHelper.COL_CATEGORY_IS_SYSTEM + " DESC, " + DbHelper.COL_CATEGORY_NAME + " ASC";

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, null, selection, 
                             selectionArgs, null, null, orderBy);

            if (cursor.moveToFirst()) {
                do {
                    categories.add(cursorToCategory(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting user categories", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return categories;
    }

    public CategoryModel getCategoryById(int categoryId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        CategoryModel category = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DbHelper.COL_CATEGORY_ID + " = ?";
            String[] selectionArgs = {String.valueOf(categoryId)};

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, null, selection, 
                             selectionArgs, null, null, null);

            if (cursor.moveToFirst()) {
                category = cursorToCategory(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting category by id", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return category;
    }

    // Update
    public int updateCategory(CategoryModel category) {
        SQLiteDatabase db = null;
        
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_CATEGORY_NAME, category.getName());
            values.put(DbHelper.COL_CATEGORY_DESCRIPTION, category.getDescription());
            values.put(DbHelper.COL_CATEGORY_ICON_NAME, category.getIconName());
            values.put(DbHelper.COL_CATEGORY_COLOR, category.getColor());
            values.put(DbHelper.COL_CATEGORY_IS_ACTIVE, category.isActive() ? 1 : 0);
            values.put(DbHelper.COL_CATEGORY_TYPE, category.getType());
            values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());

            String whereClause = DbHelper.COL_CATEGORY_ID + " = ?";
            String[] whereArgs = {String.valueOf(category.getId())};

            return db.update(DbHelper.DB_TABLE_CATEGORY, values, whereClause, whereArgs);
        } catch (Exception e) {
            Log.e(TAG, "Error updating category", e);
            return 0;
        } finally {
            if (db != null) db.close();
        }
    }

    // Delete
    public int deleteCategory(int categoryId) {
        SQLiteDatabase db = null;
        
        try {
            db = dbHelper.getWritableDatabase();
            String whereClause = DbHelper.COL_CATEGORY_ID + " = ? AND " + 
                               DbHelper.COL_CATEGORY_IS_SYSTEM + " = 0"; // Only allow deleting custom categories
            String[] whereArgs = {String.valueOf(categoryId)};

            return db.delete(DbHelper.DB_TABLE_CATEGORY, whereClause, whereArgs);
        } catch (Exception e) {
            Log.e(TAG, "Error deleting category", e);
            return 0;
        } finally {
            if (db != null) db.close();
        }
    }

    // Utility methods
    public boolean categoryExists(String name, int userId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DbHelper.COL_CATEGORY_NAME + " = ? AND (" + 
                              DbHelper.COL_CATEGORY_USER_ID + " = ? OR " + 
                              DbHelper.COL_CATEGORY_IS_SYSTEM + " = 1)";
            String[] selectionArgs = {name, String.valueOf(userId)};

            cursor = db.query(DbHelper.DB_TABLE_CATEGORY, new String[]{DbHelper.COL_CATEGORY_ID}, 
                             selection, selectionArgs, null, null, null);

            return cursor.getCount() > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error checking if category exists", e);
            return false;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }

    public void incrementExpenseCount(int categoryId, double amount) {
        SQLiteDatabase db = null;
        
        try {
            db = dbHelper.getWritableDatabase();
            String sql = "UPDATE " + DbHelper.DB_TABLE_CATEGORY + 
                        " SET " + DbHelper.COL_CATEGORY_EXPENSE_COUNT + " = " + DbHelper.COL_CATEGORY_EXPENSE_COUNT + " + 1, " +
                        DbHelper.COL_CATEGORY_TOTAL_SPENT + " = " + DbHelper.COL_CATEGORY_TOTAL_SPENT + " + ?, " +
                               DbHelper.COL_UPDATED_AT + " = ? " +
                               " WHERE " + DbHelper.COL_CATEGORY_ID + " = ?";
            
            db.execSQL(sql, new Object[]{amount, new Date().getTime(), categoryId});
        } catch (Exception e) {
            Log.e(TAG, "Error incrementing expense count", e);
        } finally {
            if (db != null) db.close();
        }
    }

    // Helper method to convert cursor to CategoryModel
    @SuppressLint("Range")
    private CategoryModel cursorToCategory(Cursor cursor) {
        CategoryModel category = new CategoryModel();
        
        category.setId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_CATEGORY_ID)));
        category.setName(cursor.getString(cursor.getColumnIndex(DbHelper.COL_CATEGORY_NAME)));
        category.setDescription(cursor.getString(cursor.getColumnIndex(DbHelper.COL_CATEGORY_DESCRIPTION)));
        category.setIconName(cursor.getString(cursor.getColumnIndex(DbHelper.COL_CATEGORY_ICON_NAME)));
        category.setColor(cursor.getString(cursor.getColumnIndex(DbHelper.COL_CATEGORY_COLOR)));
        category.setUserId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_CATEGORY_USER_ID)));
        category.setSystemCategory(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_CATEGORY_IS_SYSTEM)) == 1);
        category.setActive(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_CATEGORY_IS_ACTIVE)) == 1);
        category.setType(cursor.getString(cursor.getColumnIndex(DbHelper.COL_CATEGORY_TYPE)));
        category.setExpenseCount(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_CATEGORY_EXPENSE_COUNT)));
        category.setTotalSpent(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_CATEGORY_TOTAL_SPENT)));
        
        long createdAtLong = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_CREATED_AT));
        long updatedAtLong = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_UPDATED_AT));
        
        category.setCreatedAt(new Date(createdAtLong));
        category.setUpdatedAt(new Date(updatedAtLong));

        return category;
    }
}
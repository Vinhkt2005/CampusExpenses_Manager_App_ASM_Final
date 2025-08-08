package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.database.DbHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * ✅ CATEGORY HELPER
 * Helper class for category operations
 */
public class CategoryHelper {
    private static final String TAG = "CategoryHelper";
    
    public static List<CategoryModel> getAllCategories(Context context) {
        // ⚠️ WARNING: This method gets ALL categories without user filter
        // Use getCategoriesForUser() instead for user-specific data
        List<CategoryModel> categories = new ArrayList<>();
        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String orderBy = "is_system_category DESC, name ASC";

            cursor = db.query("category", null, null, 
                                         null, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    CategoryModel category = cursorToCategory(cursor);
                    if (category != null) {
                        categories.add(category);
                    }
                } while (cursor.moveToNext());
            }
            
            Log.w(TAG, "Retrieved " + categories.size() + " categories (ALL USERS - not filtered)");
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting categories", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        
        return categories;
    }
    
    // ✅ NEW: Get categories for specific user - RECOMMENDED
    public static List<CategoryModel> getCategoriesForUser(Context context, int userId) {
        List<CategoryModel> categories = new ArrayList<>();
        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get system categories + user's custom categories
            String selection = "(is_system_category = 1) OR (user_id = ?)";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = "is_system_category DESC, name ASC";

            cursor = db.query("category", null, selection, 
                             selectionArgs, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    CategoryModel category = cursorToCategory(cursor);
                    if (category != null) {
                        categories.add(category);
                    }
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
    
    public static List<CategoryModel> getActiveCategories(Context context) {
        // ⚠️ WARNING: This method gets ALL active categories without user filter
        // Use getActiveCategoriesForUser() instead for user-specific data
        List<CategoryModel> categories = new ArrayList<>();
        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            String selection = "is_active = 1";
            String orderBy = "is_system_category DESC, name ASC";

            cursor = db.query("category", null, selection, 
                                         null, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    CategoryModel category = cursorToCategory(cursor);
                    if (category != null) {
                        categories.add(category);
                    }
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
    
    // ✅ NEW: Get active categories for specific user - RECOMMENDED
    public static List<CategoryModel> getActiveCategoriesForUser(Context context, int userId) {
        List<CategoryModel> categories = new ArrayList<>();
        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            // Get active system categories + user's active custom categories
            String selection = "is_active = 1 AND ((is_system_category = 1) OR (user_id = ?))";
            String[] selectionArgs = {String.valueOf(userId)};
            String orderBy = "is_system_category DESC, name ASC";

            cursor = db.query("category", null, selection, 
                             selectionArgs, null, null, orderBy);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    CategoryModel category = cursorToCategory(cursor);
                    if (category != null) {
                        categories.add(category);
                    }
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
    
    private static CategoryModel cursorToCategory(Cursor cursor) {
        try {
            CategoryModel category = new CategoryModel();
            
            category.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            category.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            category.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            category.setIconName(cursor.getString(cursor.getColumnIndexOrThrow("icon_name")));
            category.setColor(cursor.getString(cursor.getColumnIndexOrThrow("color")));
            category.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
            category.setSystemCategory(cursor.getInt(cursor.getColumnIndexOrThrow("is_system_category")) == 1);
            category.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
            category.setType(cursor.getString(cursor.getColumnIndexOrThrow("type")));
            category.setExpenseCount(cursor.getInt(cursor.getColumnIndexOrThrow("expense_count")));
            category.setTotalSpent(cursor.getDouble(cursor.getColumnIndexOrThrow("total_spent")));
            
            // Handle timestamps
            long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("_created_at"));
            if (createdAt > 0) {
                category.setCreatedAt(new java.util.Date(createdAt));
            }
            
            long updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("_updated_at"));
            if (updatedAt > 0) {
                category.setUpdatedAt(new java.util.Date(updatedAt));
            }
            
            return category;
            
        } catch (Exception e) {
            Log.e(TAG, "Error mapping cursor to category", e);
            return null;
        }
    }
}
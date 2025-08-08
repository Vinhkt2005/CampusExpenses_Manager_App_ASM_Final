package com.example.se07101campusexpenses.utils;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.se07101campusexpenses.database.DbHelper;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * ✅ PASSWORD HELPER
 * Helper class for password-related operations
 */
public class PasswordHelper {
    private static final String TAG = "PasswordHelper";
    private DbHelper dbHelper;
    
    public PasswordHelper(DbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }
    
    // ✅ Hash password using SHA-256
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            return password; // Fallback to plain text (not recommended for production)
        }
    }
    
    // ✅ Verify password
    private boolean verifyPassword(String plainPassword, String hashedPassword) {
        String hashedInput = hashPassword(plainPassword);
        return hashedInput.equals(hashedPassword);
    }
    
    // ✅ Verify user password by ID
    public boolean verifyUserPassword(int userId, String plainPassword) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = dbHelper.getReadableDatabase();
            
            String selection = "_id = ?";
            String[] selectionArgs = {String.valueOf(userId)};
            
            cursor = db.query("user", new String[]{"_password"}, 
                            selection, selectionArgs, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String storedPasswordHash = cursor.getString(0);
                return verifyPassword(plainPassword, storedPasswordHash);
            }
            
            return false;
            
        } catch (Exception e) {
            Log.e(TAG, "Error verifying password", e);
            return false;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }
    
    // ✅ Update user password
    public boolean updateUserPassword(int userId, String newPassword) {
        SQLiteDatabase db = null;
        
        try {
            db = dbHelper.getWritableDatabase();
            
            ContentValues values = new ContentValues();
            values.put("_password", hashPassword(newPassword));
            values.put("_updated_at", System.currentTimeMillis());
            
            String whereClause = "_id = ?";
            String[] whereArgs = {String.valueOf(userId)};
            
            int rowsAffected = db.update("user", values, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Password updated successfully for user ID: " + userId);
                return true;
            } else {
                Log.e(TAG, "Failed to update password for user ID: " + userId);
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating password", e);
            return false;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }
}
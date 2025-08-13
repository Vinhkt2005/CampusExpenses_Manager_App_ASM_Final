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
            Log.d(TAG, "Verifying password for user ID: " + userId);
            
            if (plainPassword == null || plainPassword.trim().isEmpty()) {
                Log.e(TAG, "Plain password is null or empty");
                return false;
            }
            
            db = dbHelper.getReadableDatabase();
            
            String selection = "_id = ?";
            String[] selectionArgs = {String.valueOf(userId)};
            
            cursor = db.query("user", new String[]{"_password"}, 
                            selection, selectionArgs, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String storedPasswordHash = cursor.getString(0);
                Log.d(TAG, "Stored password hash retrieved successfully");
                
                boolean isValid = verifyPassword(plainPassword, storedPasswordHash);
                Log.d(TAG, "Password verification result: " + isValid);
                return isValid;
            } else {
                Log.e(TAG, "User not found or cursor is null for user ID: " + userId);
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error verifying password for user ID: " + userId, e);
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
            Log.d(TAG, "Starting password update for user ID: " + userId);
            
            if (newPassword == null || newPassword.trim().isEmpty()) {
                Log.e(TAG, "New password is null or empty");
                return false;
            }
            
            db = dbHelper.getWritableDatabase();
            
            // Hash the new password
            String hashedPassword = hashPassword(newPassword);
            Log.d(TAG, "Password hashed successfully");
            
            ContentValues values = new ContentValues();
            values.put("_password", hashedPassword);
            values.put("_updated_at", System.currentTimeMillis());
            
            String whereClause = "_id = ?";
            String[] whereArgs = {String.valueOf(userId)};
            
            Log.d(TAG, "Executing database update...");
            int rowsAffected = db.update("user", values, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Password updated successfully for user ID: " + userId + " (rows affected: " + rowsAffected + ")");
                
                // Verify the update by reading back the password
                Cursor cursor = null;
                try {
                    cursor = db.query("user", new String[]{"_password"}, 
                                    whereClause, whereArgs, null, null, null);
                    
                    if (cursor != null && cursor.moveToFirst()) {
                        String storedHash = cursor.getString(0);
                        if (storedHash.equals(hashedPassword)) {
                            Log.d(TAG, "Password update verified successfully");
                return true;
            } else {
                            Log.e(TAG, "Password update verification failed - hash mismatch");
                            return false;
                        }
                    } else {
                        Log.e(TAG, "Password update verification failed - user not found");
                        return false;
                    }
                } finally {
                    if (cursor != null) cursor.close();
                }
            } else {
                Log.e(TAG, "Failed to update password for user ID: " + userId + " (rows affected: " + rowsAffected + ")");
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating password for user ID: " + userId, e);
            return false;
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }
}
package com.example.se07101campusexpenses.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import androidx.annotation.Nullable;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import com.example.se07101campusexpenses.utils.PasswordUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UserRepository {
    private static final String TAG = "UserRepository";
    private DbHelper dbHelper;
    private SQLiteDatabase database;

    public UserRepository(@Nullable Context context) {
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

    // User registration
    public long saveUserAccount(String username, String password, String email, String phone) {
        return saveUserAccount(username, password, email, phone, null, null);
    }

    public long saveUserAccount(String username, String password, String email, String phone, 
                               String firstName, String lastName) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            
            // ✅ Password is already hashed from RegisterActivity using PasswordUtils
            // No need to hash again here
            String hashedPassword = password;
            
        ContentValues values = new ContentValues();
            values.put(DbHelper.COL_USER_USERNAME, username);
            values.put(DbHelper.COL_USER_PASSWORD, hashedPassword);
        values.put(DbHelper.COL_USER_EMAIL, email);
        values.put(DbHelper.COL_USER_PHONE, phone);
            values.put(DbHelper.COL_USER_ROLE, 0); // Default to student
            
            // Optional fields
            if (firstName != null && !firstName.trim().isEmpty()) {
                values.put(DbHelper.COL_USER_FIRST_NAME, firstName.trim());
            }
            if (lastName != null && !lastName.trim().isEmpty()) {
                values.put(DbHelper.COL_USER_LAST_NAME, lastName.trim());
            }
            
            // Generate full name if we have first/last name
            if (firstName != null && lastName != null) {
                String fullName = (firstName.trim() + " " + lastName.trim()).trim();
                values.put(DbHelper.COL_USER_FULL_NAME, fullName);
            }
            
            // Default values
            values.put(DbHelper.COL_USER_CURRENCY, "VND");
            values.put(DbHelper.COL_USER_LANGUAGE, "vi");
            values.put(DbHelper.COL_USER_NOTIFICATIONS_ENABLED, 1);
            values.put(DbHelper.COL_USER_BUDGET_ALERTS_ENABLED, 1);
            values.put(DbHelper.COL_USER_IS_ACTIVE, 1);
            values.put(DbHelper.COL_USER_TOTAL_EXPENSES, 0.0);
            values.put(DbHelper.COL_USER_MONTHLY_EXPENSES, 0.0);
            values.put(DbHelper.COL_USER_EXPENSE_COUNT, 0);
            values.put(DbHelper.COL_USER_IS_EMAIL_VERIFIED, 0);
            values.put(DbHelper.COL_USER_IS_PHONE_VERIFIED, 0);
            values.put(DbHelper.COL_CREATED_AT, DbHelper.getCurrentTimestamp());
            values.put(DbHelper.COL_UPDATED_AT, DbHelper.getCurrentTimestamp());

            long result = db.insert(DbHelper.DB_TABLE_USER, null, values);
            
            if (result != -1) {
                Log.d(TAG, "User account created successfully with ID: " + result);
            } else {
                Log.e(TAG, "Failed to create user account");
            }
            
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error saving user account", e);
            return -1;
        } finally {
            if (db != null && db != database) {
        db.close();
            }
        }
    }

    // User authentication
    @SuppressLint("Range")
    public UserModel getInfoUsername(String username, String password) {
        UserModel user = null;
        Cursor cursor = null;
        
        try {
            String selection = DbHelper.COL_USER_USERNAME + " = ? AND " + 
                             DbHelper.COL_USER_IS_ACTIVE + " = 1";
            String[] selectionArgs = {username};
            
            cursor = database.query(DbHelper.DB_TABLE_USER, null, selection, 
                                  selectionArgs, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String storedPassword = cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_PASSWORD));

                // ✅ Use PasswordUtils for consistent verification
                if (PasswordUtils.verifyPassword(password, storedPassword)) {
                    user = mapCursorToUser(cursor);
                    
                    // Update last login date
                    updateLastLoginDate(user.getId());
                    
                    Log.d(TAG, "User authentication successful for: " + username);
                } else {
                    Log.w(TAG, "Invalid password for user: " + username);
                }
            } else {
                Log.w(TAG, "User not found: " + username);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during user authentication", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            }
        
        return user;
    }

    // Get user by email
    @SuppressLint("Range")
    public UserModel getUserByEmail(String email) {
        UserModel user = null;
        Cursor cursor = null;
        
        try {
            String selection = DbHelper.COL_USER_EMAIL + " = ? AND " + 
                             DbHelper.COL_USER_IS_ACTIVE + " = 1";
            String[] selectionArgs = {email};
            
            cursor = database.query(DbHelper.DB_TABLE_USER, null, selection, 
                                  selectionArgs, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                user = mapCursorToUser(cursor);
                Log.d(TAG, "User found by email: " + email);
            } else {
                Log.w(TAG, "User not found by email: " + email);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting user by email", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            }
        
        return user;
    }

    // Get user by ID
    @SuppressLint("Range")
    public UserModel getUserById(int userId) {
        UserModel user = null;
        Cursor cursor = null;
        
        try {
            String selection = DbHelper.COL_USER_ID + " = ? AND " + 
                             DbHelper.COL_USER_IS_ACTIVE + " = 1";
            String[] selectionArgs = {String.valueOf(userId)};
            
            cursor = database.query(DbHelper.DB_TABLE_USER, null, selection, 
                                  selectionArgs, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                user = mapCursorToUser(cursor);
                Log.d(TAG, "User found by ID: " + userId);
            } else {
                Log.w(TAG, "User not found by ID: " + userId);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting user by ID", e);
        } finally {
            if (cursor != null) {
            cursor.close();
            }
            }
        
        return user;
    }

    // Update user
    public boolean updateUser(UserModel user) {
        try {
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_USER_USERNAME, user.getUsername());
            values.put(DbHelper.COL_USER_EMAIL, user.getEmail());
            values.put(DbHelper.COL_USER_PHONE, user.getPhone());
            values.put(DbHelper.COL_USER_FIRST_NAME, user.getFirstName());
            values.put(DbHelper.COL_USER_LAST_NAME, user.getLastName());
            values.put(DbHelper.COL_USER_FULL_NAME, user.getFullName());
            values.put(DbHelper.COL_USER_CURRENCY, user.getCurrency());
            values.put(DbHelper.COL_USER_LANGUAGE, user.getLanguage());
            values.put(DbHelper.COL_USER_NOTIFICATIONS_ENABLED, user.isNotificationsEnabled() ? 1 : 0);
            values.put(DbHelper.COL_USER_BUDGET_ALERTS_ENABLED, user.isBudgetAlertsEnabled() ? 1 : 0);
            values.put(DbHelper.COL_USER_TOTAL_EXPENSES, user.getTotalExpenses());
            values.put(DbHelper.COL_USER_MONTHLY_EXPENSES, user.getMonthlyExpenses());
            values.put(DbHelper.COL_USER_EXPENSE_COUNT, user.getExpenseCount());
            values.put(DbHelper.COL_UPDATED_AT, DbHelper.getCurrentTimestamp());
            
            String whereClause = DbHelper.COL_USER_ID + " = ?";
            String[] whereArgs = {String.valueOf(user.getId())};
            
            int rowsAffected = database.update(DbHelper.DB_TABLE_USER, values, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "User updated successfully: " + user.getUsername());
                return true;
            } else {
                Log.w(TAG, "No rows affected when updating user: " + user.getUsername());
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating user", e);
            return false;
        }
    }

    // Check if username exists
    public boolean isUsernameExists(String username) {
        Cursor cursor = null;
        try {
            String selection = DbHelper.COL_USER_USERNAME + " = ?";
            String[] selectionArgs = {username};
            
            cursor = database.query(DbHelper.DB_TABLE_USER, new String[]{DbHelper.COL_USER_ID}, 
                                  selection, selectionArgs, null, null, null);
            
            boolean exists = cursor != null && cursor.getCount() > 0;
            Log.d(TAG, "Username exists check for '" + username + "': " + exists);
            return exists;
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking username existence", e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Check if email exists
    public boolean isEmailExists(String email) {
        Cursor cursor = null;
        try {
            String selection = DbHelper.COL_USER_EMAIL + " = ?";
            String[] selectionArgs = {email};
            
            cursor = database.query(DbHelper.DB_TABLE_USER, new String[]{DbHelper.COL_USER_ID}, 
                                  selection, selectionArgs, null, null, null);
            
            boolean exists = cursor != null && cursor.getCount() > 0;
            Log.d(TAG, "Email exists check for '" + email + "': " + exists);
            return exists;
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking email existence", e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Update last login date
    private void updateLastLoginDate(int userId) {
        try {
            ContentValues values = new ContentValues();
            values.put(DbHelper.COL_USER_LAST_LOGIN_AT, DbHelper.getCurrentTimestamp());
            values.put(DbHelper.COL_UPDATED_AT, DbHelper.getCurrentTimestamp());
            
            String whereClause = DbHelper.COL_USER_ID + " = ?";
            String[] whereArgs = {String.valueOf(userId)};
            
            int rowsAffected = database.update(DbHelper.DB_TABLE_USER, values, whereClause, whereArgs);
            
            if (rowsAffected > 0) {
                Log.d(TAG, "Last login date updated for user ID: " + userId);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating last login date", e);
        }
    }

    // Helper method to map cursor to UserModel
    @SuppressLint("Range")
    private UserModel mapCursorToUser(Cursor cursor) {
        UserModel user = new UserModel();
        
        user.setId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_ID)));
        user.setUsername(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_USERNAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_EMAIL)));
        user.setPhone(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_PHONE)));
        user.setFirstName(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_FIRST_NAME)));
        user.setLastName(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_LAST_NAME)));
        user.setFullName(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_FULL_NAME)));
        user.setRole(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_ROLE)));
        user.setCurrency(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_CURRENCY)));
        user.setLanguage(cursor.getString(cursor.getColumnIndex(DbHelper.COL_USER_LANGUAGE)));
        user.setNotificationsEnabled(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_NOTIFICATIONS_ENABLED)) == 1);
        user.setBudgetAlertsEnabled(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_BUDGET_ALERTS_ENABLED)) == 1);
        user.setActive(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_IS_ACTIVE)) == 1);
        user.setTotalExpenses(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_USER_TOTAL_EXPENSES)));
        user.setMonthlyExpenses(cursor.getDouble(cursor.getColumnIndex(DbHelper.COL_USER_MONTHLY_EXPENSES)));
        user.setExpenseCount(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_EXPENSE_COUNT)));
        user.setEmailVerified(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_IS_EMAIL_VERIFIED)) == 1);
        user.setPhoneVerified(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_USER_IS_PHONE_VERIFIED)) == 1);
        
        // Handle timestamps
        long createdAtLong = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_CREATED_AT));
        long updatedAtLong = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_UPDATED_AT));
        
        user.setCreatedAt(new Date(createdAtLong));
        user.setUpdatedAt(new Date(updatedAtLong));
        
        // Handle optional last login timestamp
        int lastLoginIndex = cursor.getColumnIndex(DbHelper.COL_USER_LAST_LOGIN_AT);
        if (lastLoginIndex != -1 && !cursor.isNull(lastLoginIndex)) {
            user.setLastLoginAt(new Date(cursor.getLong(lastLoginIndex)));
        }
        
        return user;
    }

    // Password hashing
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            
            // Add salt for better security
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // Convert to hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : salt) {
                sb.append(String.format("%02x", b));
            }
            sb.append(":");
            for (byte b : hashedPassword) {
                sb.append(String.format("%02x", b));
            }
            
            return sb.toString();
            
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            return password; // Fallback to plain text (not recommended for production)
        }
    }

    // Password verification
    private boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            if (hashedPassword == null || !hashedPassword.contains(":")) {
                // Legacy plain text password or invalid format
                return plainPassword.equals(hashedPassword);
            }
            
            String[] parts = hashedPassword.split(":");
            if (parts.length != 2) {
                return false;
            }
            
            // Extract salt
            byte[] salt = new byte[16];
            String saltHex = parts[0];
            for (int i = 0; i < salt.length; i++) {
                salt[i] = (byte) Integer.parseInt(saltHex.substring(i * 2, i * 2 + 2), 16);
            }
            
            // Hash the plain password with the same salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPlainPassword = md.digest(plainPassword.getBytes());
            
            // Convert to hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedPlainPassword) {
                sb.append(String.format("%02x", b));
            }
            
            return parts[1].equals(sb.toString());
            
        } catch (Exception e) {
            Log.e(TAG, "Error verifying password", e);
            return false;
        }
    }

    // Get all users (for admin purposes)
    public List<UserModel> getAllUsers() {
        List<UserModel> users = new ArrayList<>();
        Cursor cursor = null;
        
        try {
            String orderBy = DbHelper.COL_CREATED_AT + " DESC";
            cursor = database.query(DbHelper.DB_TABLE_USER, null, null, null, null, null, orderBy);
            
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    users.add(mapCursorToUser(cursor));
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "Retrieved " + users.size() + " users");
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting all users", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        
        return users;
    }
}
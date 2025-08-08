package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * ✅ SETTINGS HELPER
 * Helper class for settings-specific preferences
 */
public class SettingsHelper {
    private static final String PREF_NAME = "SettingsPrefs";
    private static final String KEY_BACKUP_ENABLED = "backup_enabled";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_FEEDBACK_PREFIX = "feedback_";
    
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    
    public SettingsHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }
    
    // ✅ Backup and Sync Settings
    public void setBackupEnabled(boolean enabled) {
        editor.putBoolean(KEY_BACKUP_ENABLED, enabled);
        editor.apply();
    }
    
    public boolean isBackupEnabled() {
        return sharedPreferences.getBoolean(KEY_BACKUP_ENABLED, true);
    }
    
    // ✅ Currency Settings
    public void setCurrency(String currency) {
        editor.putString(KEY_CURRENCY, currency);
        editor.apply();
    }
    
    public String getCurrency() {
        return sharedPreferences.getString(KEY_CURRENCY, "VND");
    }
    
    // ✅ Feedback Management
    public void saveFeedback(String key, String feedbackData) {
        editor.putString(KEY_FEEDBACK_PREFIX + key, feedbackData);
        editor.apply();
    }
    
    public String getFeedback(String key) {
        return sharedPreferences.getString(KEY_FEEDBACK_PREFIX + key, null);
    }
    
    public void removeFeedback(String key) {
        editor.remove(KEY_FEEDBACK_PREFIX + key);
        editor.apply();
    }
}
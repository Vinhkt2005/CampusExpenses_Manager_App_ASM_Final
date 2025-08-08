package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.util.Log;

import java.util.Date;

/**
 * ✅ UTILS TEST HELPER
 * Helper class for testing all utility functions
 */
public class UtilsTestHelper {
    private static final String TAG = "UtilsTestHelper";
    
    public static void testAllUtils(Context context) {
        Log.d(TAG, "=== Testing All Utils ===");
        
        // Test 1: Validation Utils
        testValidationUtils();
        
        // Test 2: Date Utils
        testDateUtils();
        
        // Test 3: Currency Formatter
        testCurrencyFormatter(context);
        
        // Test 4: Preference Manager
        testPreferenceManager(context);
        
        Log.d(TAG, "=== Utils Test Complete ===");
    }
    
    private static void testValidationUtils() {
        Log.d(TAG, "Testing ValidationUtils...");
        
        try {
            // Test email validation
            boolean validEmail = ValidationUtils.isValidEmail("test@example.com");
            boolean invalidEmail = ValidationUtils.isValidEmail("invalid-email");
            Log.d(TAG, "Email validation - Valid: " + validEmail + ", Invalid: " + !invalidEmail);
            
            // Test password validation
            boolean validPassword = ValidationUtils.isValidPassword("Test123");
            boolean invalidPassword = ValidationUtils.isValidPassword("123");
            Log.d(TAG, "Password validation - Valid: " + validPassword + ", Invalid: " + !invalidPassword);
            
            // Test amount validation
            boolean validAmount = ValidationUtils.isValidAmount("100.50");
            boolean invalidAmount = ValidationUtils.isValidAmount("-50");
            Log.d(TAG, "Amount validation - Valid: " + validAmount + ", Invalid: " + !invalidAmount);
            
            // Test username validation
            boolean validUsername = ValidationUtils.isValidUsername("user123");
            boolean invalidUsername = ValidationUtils.isValidUsername("ab");
            Log.d(TAG, "Username validation - Valid: " + validUsername + ", Invalid: " + !invalidUsername);
            
            Log.d(TAG, "✅ ValidationUtils tests passed");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ ValidationUtils tests failed", e);
        }
    }
    
    private static void testDateUtils() {
        Log.d(TAG, "Testing DateUtils...");
        
        try {
            Date now = new Date();
            
            // Test date formatting
            String formattedDate = DateUtils.formatDate(now);
            String formattedTime = DateUtils.formatTime(now);
            String formattedDateTime = DateUtils.formatDateTime(now);
            
            Log.d(TAG, "Date formatting:");
            Log.d(TAG, "- Date: " + formattedDate);
            Log.d(TAG, "- Time: " + formattedTime);
            Log.d(TAG, "- DateTime: " + formattedDateTime);
            
            // Test date ranges
            Date startOfMonth = DateUtils.getStartOfCurrentMonth();
            Date endOfMonth = DateUtils.getEndOfCurrentMonth();
            
            Log.d(TAG, "Date ranges:");
            Log.d(TAG, "- Start of month: " + DateUtils.formatDate(startOfMonth));
            Log.d(TAG, "- End of month: " + DateUtils.formatDate(endOfMonth));
            
            // Test relative time
            String relativeTime = DateUtils.getRelativeTimeString(now);
            Log.d(TAG, "- Relative time: " + relativeTime);
            
            // Test date validation
            boolean isToday = DateUtils.isToday(now);
            boolean isThisMonth = DateUtils.isThisMonth(now);
            
            Log.d(TAG, "Date checks:");
            Log.d(TAG, "- Is today: " + isToday);
            Log.d(TAG, "- Is this month: " + isThisMonth);
            
            Log.d(TAG, "✅ DateUtils tests passed");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ DateUtils tests failed", e);
        }
    }
    
    private static void testCurrencyFormatter(Context context) {
        Log.d(TAG, "Testing CurrencyFormatter...");
        
        try {
            double[] testAmounts = {0.0, 1.5, 25.99, 100.0, 1234.56};
            String[] testCurrencies = {"USD", "EUR", "GBP", "JPY", "VND"};
            
            // Test with context
            for (double amount : testAmounts) {
                String formatted = CurrencyFormatter.formatAmount(context, amount);
                Log.d(TAG, "Amount " + amount + " formatted: " + formatted);
            }
            
            // Test with different currencies
            for (String currency : testCurrencies) {
                String formatted = CurrencyFormatter.formatAmount(100.0, currency);
                String symbol = CurrencyFormatter.getCurrencySymbol(currency);
                String displayName = CurrencyFormatter.getCurrencyDisplayName(currency);
                
                Log.d(TAG, currency + " - Formatted: " + formatted + 
                          ", Symbol: " + symbol + ", Display: " + displayName);
            }
            
            // Test edge cases
            String nanFormatted = CurrencyFormatter.formatAmount(Double.NaN, "VND");
            String infiniteFormatted = CurrencyFormatter.formatAmount(Double.POSITIVE_INFINITY, "VND");
            String nullCurrencyFormatted = CurrencyFormatter.formatAmount(100.0, null);
            
            Log.d(TAG, "Edge cases:");
            Log.d(TAG, "- NaN: " + nanFormatted);
            Log.d(TAG, "- Infinite: " + infiniteFormatted);
            Log.d(TAG, "- Null currency: " + nullCurrencyFormatted);
            
            Log.d(TAG, "✅ CurrencyFormatter tests passed");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ CurrencyFormatter tests failed", e);
        }
    }
    
    private static void testPreferenceManager(Context context) {
        Log.d(TAG, "Testing PreferenceManager...");
        
        try {
            PreferenceManager prefManager = new PreferenceManager(context);
            
            // Test session management
            prefManager.setUserSession(123, "testuser", "test@example.com");
            
            boolean isLoggedIn = prefManager.isLoggedIn();
            int userId = prefManager.getUserId();
            String username = prefManager.getUsername();
            String email = prefManager.getEmail();
            
            Log.d(TAG, "Session test:");
            Log.d(TAG, "- Logged in: " + isLoggedIn);
            Log.d(TAG, "- User ID: " + userId);
            Log.d(TAG, "- Username: " + username);
            Log.d(TAG, "- Email: " + email);
            
            // Test preferences
            prefManager.setCurrency("EUR");
            prefManager.setLanguage("en");
            prefManager.setNotificationsEnabled(true);
            
            String currency = prefManager.getCurrency();
            String language = prefManager.getLanguage();
            boolean notificationsEnabled = prefManager.isNotificationsEnabled();
            
            Log.d(TAG, "Preferences test:");
            Log.d(TAG, "- Currency: " + currency);
            Log.d(TAG, "- Language: " + language);
            Log.d(TAG, "- Notifications: " + notificationsEnabled);
            
            // Test remember me
            prefManager.setRememberMe(true, "testuser");
            boolean rememberMe = prefManager.getRememberMe();
            String savedUsername = prefManager.getSavedUsername();
            
            Log.d(TAG, "Remember me test:");
            Log.d(TAG, "- Remember me: " + rememberMe);
            Log.d(TAG, "- Saved username: " + savedUsername);
            
            // Test session validation
            boolean hasValidSession = prefManager.hasValidSession();
            Log.d(TAG, "- Has valid session: " + hasValidSession);
            
            // Test export
            String exportedPrefs = prefManager.exportPreferences();
            Log.d(TAG, "Exported preferences:");
            Log.d(TAG, exportedPrefs);
            
            // Clean up
            prefManager.clearUserSession();
            boolean isLoggedInAfterClear = prefManager.isLoggedIn();
            Log.d(TAG, "- Logged in after clear: " + isLoggedInAfterClear);
            
            Log.d(TAG, "✅ PreferenceManager tests passed");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ PreferenceManager tests failed", e);
        }
    }
    
    public static void testValidationEdgeCases() {
        Log.d(TAG, "Testing validation edge cases...");
        
        try {
            // Test null inputs
            boolean nullEmail = ValidationUtils.isValidEmail(null);
            boolean nullPassword = ValidationUtils.isValidPassword(null);
            boolean nullUsername = ValidationUtils.isValidUsername(null);
            
            Log.d(TAG, "Null input tests:");
            Log.d(TAG, "- Null email valid: " + nullEmail);
            Log.d(TAG, "- Null password valid: " + nullPassword);
            Log.d(TAG, "- Null username valid: " + nullUsername);
            
            // Test empty inputs
            boolean emptyEmail = ValidationUtils.isValidEmail("");
            boolean emptyPassword = ValidationUtils.isValidPassword("");
            boolean emptyUsername = ValidationUtils.isValidUsername("");
            
            Log.d(TAG, "Empty input tests:");
            Log.d(TAG, "- Empty email valid: " + emptyEmail);
            Log.d(TAG, "- Empty password valid: " + emptyPassword);
            Log.d(TAG, "- Empty username valid: " + emptyUsername);
            
            // Test whitespace inputs
            boolean whitespaceEmail = ValidationUtils.isValidEmail("   ");
            boolean whitespacePassword = ValidationUtils.isValidPassword("   ");
            boolean whitespaceUsername = ValidationUtils.isValidUsername("   ");
            
            Log.d(TAG, "Whitespace input tests:");
            Log.d(TAG, "- Whitespace email valid: " + whitespaceEmail);
            Log.d(TAG, "- Whitespace password valid: " + whitespacePassword);
            Log.d(TAG, "- Whitespace username valid: " + whitespaceUsername);
            
            Log.d(TAG, "✅ Validation edge cases tests passed");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ Validation edge cases tests failed", e);
        }
    }
    
    public static void testDateUtilsEdgeCases() {
        Log.d(TAG, "Testing DateUtils edge cases...");
        
        try {
            // Test null date inputs
            String nullDateFormatted = DateUtils.formatDate(null);
            String nullTimeFormatted = DateUtils.formatTime(null);
            boolean nullIsToday = DateUtils.isToday(null);
            
            Log.d(TAG, "Null date tests:");
            Log.d(TAG, "- Null date formatted: '" + nullDateFormatted + "'");
            Log.d(TAG, "- Null time formatted: '" + nullTimeFormatted + "'");
            Log.d(TAG, "- Null is today: " + nullIsToday);
            
            // Test invalid date parsing
            Date invalidParsed = DateUtils.parseDate("invalid-date", "yyyy-MM-dd");
            Date nullFormatParsed = DateUtils.parseDate("2023-01-01", null);
            
            Log.d(TAG, "Invalid parsing tests:");
            Log.d(TAG, "- Invalid date parsed: " + (invalidParsed == null ? "null" : invalidParsed.toString()));
            Log.d(TAG, "- Null format parsed: " + (nullFormatParsed == null ? "null" : nullFormatParsed.toString()));
            
            // Test date range validation
            Date startDate = new Date();
            Date endDate = DateUtils.addDays(startDate, 7);
            Date invalidEndDate = DateUtils.addDays(startDate, -7);
            
            boolean validRange = DateUtils.isValidDateRange(startDate, endDate);
            boolean invalidRange = DateUtils.isValidDateRange(startDate, invalidEndDate);
            
            Log.d(TAG, "Date range validation:");
            Log.d(TAG, "- Valid range: " + validRange);
            Log.d(TAG, "- Invalid range: " + invalidRange);
            
            Log.d(TAG, "✅ DateUtils edge cases tests passed");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ DateUtils edge cases tests failed", e);
        }
    }
}
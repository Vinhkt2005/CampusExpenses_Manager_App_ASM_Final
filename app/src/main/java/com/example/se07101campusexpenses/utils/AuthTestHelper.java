package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;

/**
 * ✅ AUTH TEST HELPER
 * Helper class for testing authentication functionality
 */
public class AuthTestHelper {
    private static final String TAG = "AuthTestHelper";
    
    public static void testAuthenticationFlow(Context context) {
        Log.d(TAG, "=== Testing Authentication Flow ===");
        
        // Test 1: Validation functions
        testValidationFunctions();
        
        // Test 2: User registration
        testUserRegistration(context);
        
        // Test 3: User login
        testUserLogin(context);
        
        // Test 4: Session management
        testSessionManagement(context);
        
        Log.d(TAG, "=== Authentication Test Complete ===");
    }
    
    private static void testValidationFunctions() {
        Log.d(TAG, "Testing validation functions...");
        
        // Test email validation
        String[] testEmails = {"test@example.com", "invalid-email", "user@domain.co.uk", ""};
        for (String email : testEmails) {
            boolean isValid = ValidationUtils.isValidEmail(email);
            Log.d(TAG, "Email '" + email + "' is valid: " + isValid);
        }
        
        // Test username validation
        String[] testUsernames = {"user123", "ab", "user_name", "user@name", "verylongusernamethatexceedslimit"};
        for (String username : testUsernames) {
            boolean isValid = ValidationUtils.isValidUsername(username);
            Log.d(TAG, "Username '" + username + "' is valid: " + isValid);
        }
        
        // Test password validation
        String[] testPasswords = {"123456", "abc123", "password", "Pass123", "12345"};
        for (String password : testPasswords) {
            boolean isValid = ValidationUtils.isValidPassword(password);
            Log.d(TAG, "Password '" + password + "' is valid: " + isValid);
        }
        
        // Test phone validation
        String[] testPhones = {"1234567890", "123-456-7890", "+1-234-567-8900", "123", ""};
        for (String phone : testPhones) {
            boolean isValid = ValidationUtils.isValidPhone(phone);
            Log.d(TAG, "Phone '" + phone + "' is valid: " + isValid);
        }
        
        // Test name validation
        String[] testNames = {"John", "Mary-Jane", "O'Connor", "123", "A very long name that exceeds the maximum limit"};
        for (String name : testNames) {
            boolean isValid = ValidationUtils.isValidName(name);
            Log.d(TAG, "Name '" + name + "' is valid: " + isValid);
        }
    }
    
    private static void testUserRegistration(Context context) {
        Log.d(TAG, "Testing user registration...");
        
        UserRepository userRepository = new UserRepository(context);
        
        try {
            userRepository.open();
            
            // Test data
            String testUsername = "testuser_" + System.currentTimeMillis();
            String testEmail = "test_" + System.currentTimeMillis() + "@example.com";
            String testPassword = "Test123";
            String testPhone = "1234567890";
            String testFirstName = "Test";
            String testLastName = "User";
            
            Log.d(TAG, "Attempting to register user: " + testUsername);
            
            // Check if username exists (should be false for new user)
            boolean usernameExists = userRepository.isUsernameExists(testUsername);
            Log.d(TAG, "Username exists: " + usernameExists);
            
            // Check if email exists (should be false for new user)
            boolean emailExists = userRepository.isEmailExists(testEmail);
            Log.d(TAG, "Email exists: " + emailExists);
            
            if (!usernameExists && !emailExists) {
                // Register new user
                long result = userRepository.saveUserAccount(testUsername, testPassword, testEmail, testPhone, testFirstName, testLastName);
                Log.d(TAG, "Registration result: " + result);
                
                if (result > 0) {
                    Log.d(TAG, "✅ User registration successful");
                    
                    // Test login with new user
                    UserModel user = userRepository.getInfoUsername(testUsername, testPassword);
                    if (user != null && user.getId() > 0) {
                        Log.d(TAG, "✅ Login with new user successful");
                        Log.d(TAG, "User details: ID=" + user.getId() + ", Username=" + user.getUsername() + 
                              ", Email=" + user.getEmail() + ", FullName=" + user.getFullName());
                    } else {
                        Log.e(TAG, "❌ Login with new user failed");
                    }
                } else {
                    Log.e(TAG, "❌ User registration failed");
                }
            } else {
                Log.w(TAG, "User already exists, skipping registration test");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in user registration test", e);
        } finally {
            userRepository.close();
        }
    }
    
    private static void testUserLogin(Context context) {
        Log.d(TAG, "Testing user login...");
        
        UserRepository userRepository = new UserRepository(context);
        
        try {
            userRepository.open();
            
            // Test with invalid credentials
            UserModel invalidUser = userRepository.getInfoUsername("nonexistent", "wrongpassword");
            if (invalidUser == null) {
                Log.d(TAG, "✅ Invalid login correctly rejected");
            } else {
                Log.e(TAG, "❌ Invalid login incorrectly accepted");
            }
            
            // Test email login (if user exists)
            String testEmail = "test@example.com";
            UserModel emailUser = userRepository.getUserByEmail(testEmail);
            if (emailUser != null) {
                Log.d(TAG, "Found user by email: " + emailUser.getUsername());
                
                // Try to login with email (this should work if email login is implemented)
                UserModel loginResult = userRepository.getInfoUsername(emailUser.getUsername(), "somepassword");
                Log.d(TAG, "Email-based login test completed");
            } else {
                Log.d(TAG, "No user found with test email, skipping email login test");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in user login test", e);
        } finally {
            userRepository.close();
        }
    }
    
    private static void testSessionManagement(Context context) {
        Log.d(TAG, "Testing session management...");
        
        PreferenceManager preferenceManager = new PreferenceManager(context);
        
        // Test setting user session
        preferenceManager.setUserSession(123, "testuser", "test@example.com");
        
        // Test getting session data
        boolean isLoggedIn = preferenceManager.isLoggedIn();
        int userId = preferenceManager.getUserId();
        String username = preferenceManager.getUsername();
        String email = preferenceManager.getEmail();
        
        Log.d(TAG, "Session data - LoggedIn: " + isLoggedIn + ", UserID: " + userId + 
              ", Username: " + username + ", Email: " + email);
        
        if (isLoggedIn && userId == 123 && "testuser".equals(username) && "test@example.com".equals(email)) {
            Log.d(TAG, "✅ Session management working correctly");
        } else {
            Log.e(TAG, "❌ Session management has issues");
        }
        
        // Test remember me functionality
        preferenceManager.setRememberMe(true, "testuser");
        boolean rememberMe = preferenceManager.getRememberMe();
        String savedUsername = preferenceManager.getSavedUsername();
        
        Log.d(TAG, "Remember me - Enabled: " + rememberMe + ", Saved username: " + savedUsername);
        
        // Test clearing session
        preferenceManager.clearUserSession();
        boolean isLoggedInAfterClear = preferenceManager.isLoggedIn();
        Log.d(TAG, "Logged in after clear: " + isLoggedInAfterClear);
        
        if (!isLoggedInAfterClear) {
            Log.d(TAG, "✅ Session clearing working correctly");
        } else {
            Log.e(TAG, "❌ Session clearing failed");
        }
    }
    
    public static void logAuthDebugInfo(Context context, String username, String email) {
        Log.d(TAG, "=== Auth Debug Info ===");
        Log.d(TAG, "Username: " + username);
        Log.d(TAG, "Email: " + email);
        
        // Validate inputs
        Log.d(TAG, "Username valid: " + ValidationUtils.isValidUsername(username));
        Log.d(TAG, "Email valid: " + ValidationUtils.isValidEmail(email));
        
        // Check if user exists
        UserRepository userRepository = new UserRepository(context);
        try {
            userRepository.open();
            
            boolean usernameExists = userRepository.isUsernameExists(username);
            boolean emailExists = ValidationUtils.isValidEmail(email) ? userRepository.isEmailExists(email) : false;
            
            Log.d(TAG, "Username exists: " + usernameExists);
            Log.d(TAG, "Email exists: " + emailExists);
            
            if (emailExists) {
                UserModel user = userRepository.getUserByEmail(email);
                if (user != null) {
                    Log.d(TAG, "User found by email: " + user.getUsername() + " (ID: " + user.getId() + ")");
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in debug info", e);
        } finally {
            userRepository.close();
        }
        
        Log.d(TAG, "=== End Debug Info ===");
    }
}
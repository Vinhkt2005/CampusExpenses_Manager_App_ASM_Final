package com.example.se07101campusexpenses;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.PasswordUtils;

/**
 * ✅ AUTH TEST ACTIVITY
 * Test activity để kiểm tra registration và login flow
 */
public class AuthTestActivity extends AppCompatActivity {
    
    private static final String TAG = "AuthTestActivity";
    
    private TextView tvResults;
    private Button btnTestRegistration, btnTestLogin, btnTestPasswordStrength, btnClearResults;
    
    private UserRepository userRepository;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Create simple layout programmatically
        createLayout();
        
        userRepository = new UserRepository(this);
        
        setupClickListeners();
    }
    
    private void createLayout() {
        // Create vertical layout
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        
        // Title
        TextView title = new TextView(this);
        title.setText("🔐 Auth Security Test");
        title.setTextSize(20);
        title.setTextColor(getResources().getColor(android.R.color.black, null));
        title.setPadding(0, 0, 0, 32);
        layout.addView(title);
        
        // Test buttons
        btnTestRegistration = new Button(this);
        btnTestRegistration.setText("Test Registration");
        layout.addView(btnTestRegistration);
        
        btnTestLogin = new Button(this);
        btnTestLogin.setText("Test Login");
        layout.addView(btnTestLogin);
        
        btnTestPasswordStrength = new Button(this);
        btnTestPasswordStrength.setText("Test Password Strength");
        layout.addView(btnTestPasswordStrength);
        
        btnClearResults = new Button(this);
        btnClearResults.setText("Clear Results");
        layout.addView(btnClearResults);
        
        // Results text view
        tvResults = new TextView(this);
        tvResults.setText("Ready to test...\n");
        tvResults.setTextSize(12);
        tvResults.setTextColor(getResources().getColor(android.R.color.black, null));
        tvResults.setPadding(0, 32, 0, 0);
        tvResults.setBackgroundColor(getResources().getColor(android.R.color.white, null));
        layout.addView(tvResults);
        
        setContentView(layout);
    }
    
    private void setupClickListeners() {
        btnTestRegistration.setOnClickListener(v -> testRegistration());
        btnTestLogin.setOnClickListener(v -> testLogin());
        btnTestPasswordStrength.setOnClickListener(v -> testPasswordStrength());
        btnClearResults.setOnClickListener(v -> {
            tvResults.setText("Results cleared.\n");
        });
    }
    
    private void testRegistration() {
        appendResult("🧪 Testing Registration...\n");
        
        new Thread(() -> {
            try {
                userRepository.open();
                
                // Test data
                String username = "testuser_" + System.currentTimeMillis();
                String email = "test" + System.currentTimeMillis() + "@example.com";
                String password = "TestPass123!";
                
                appendResult("📝 Creating user: " + username + "\n");
                appendResult("📧 Email: " + email + "\n");
                appendResult("🔒 Password: " + password + "\n");
                
                // Test password strength
                int strength = PasswordUtils.getPasswordStrength(password);
                String strengthDesc = PasswordUtils.getPasswordStrengthDescription(strength);
                appendResult("💪 Password Strength: " + strength + "% (" + strengthDesc + ")\n");
                
                // Hash password
                String hashedPassword = PasswordUtils.hashPasswordWithSalt(password);
                appendResult("🔐 Hashed Password: " + hashedPassword.substring(0, 20) + "...\n");
                
                // Save user
                long result = userRepository.saveUserAccount(username, hashedPassword, email, "1234567890", "Test", "User");
                
                if (result > 0) {
                    appendResult("✅ Registration successful! User ID: " + result + "\n");
                } else {
                    appendResult("❌ Registration failed!\n");
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Registration test error", e);
                appendResult("❌ Registration error: " + e.getMessage() + "\n");
            } finally {
                userRepository.close();
            }
            
            appendResult("📋 Registration test completed.\n\n");
        }).start();
    }
    
    private void testLogin() {
        appendResult("🧪 Testing Login...\n");
        
        new Thread(() -> {
            try {
                userRepository.open();
                
                // Find a test user
                String testUsername = findTestUser();
                if (testUsername == null) {
                    appendResult("❌ No test user found. Run registration test first.\n\n");
                    return;
                }
                
                String password = "TestPass123!";
                
                appendResult("👤 Attempting login: " + testUsername + "\n");
                appendResult("🔒 Password: " + password + "\n");
                
                // Test login
                UserModel user = userRepository.getInfoUsername(testUsername, password);
                
                if (user != null && user.getId() > 0) {
                    appendResult("✅ Login successful!\n");
                    appendResult("📋 User ID: " + user.getId() + "\n");
                    appendResult("📧 Email: " + user.getEmail() + "\n");
                    appendResult("👤 Full Name: " + user.getFullName() + "\n");
                } else {
                    appendResult("❌ Login failed!\n");
                    
                    // Test password verification directly
                    UserModel userByUsername = getUserByUsername(testUsername);
                    if (userByUsername != null) {
                        String storedHash = userByUsername.getPassword();
                        boolean verified = PasswordUtils.verifyPassword(password, storedHash);
                        appendResult("🔍 Direct password verification: " + (verified ? "✅ PASS" : "❌ FAIL") + "\n");
                        appendResult("🔐 Stored hash format: " + (storedHash.contains(":") ? "Hashed" : "Plain text") + "\n");
                    }
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Login test error", e);
                appendResult("❌ Login error: " + e.getMessage() + "\n");
            } finally {
                userRepository.close();
            }
            
            appendResult("📋 Login test completed.\n\n");
        }).start();
    }
    
    private void testPasswordStrength() {
        appendResult("🧪 Testing Password Strength...\n");
        
        String[] testPasswords = {
            "123456",           // Very weak
            "password",         // Very weak (common)
            "Password1",        // Medium
            "MySecure123!",     // Strong
            "VeryStr0ng@Pass!"  // Very strong
        };
        
        for (String password : testPasswords) {
            int strength = PasswordUtils.getPasswordStrength(password);
            String description = PasswordUtils.getPasswordStrengthDescription(strength);
            boolean isCommon = PasswordUtils.isCommonWeakPassword(password);
            boolean meetsRequirements = PasswordUtils.meetsSecurityRequirements(password);
            
            appendResult("🔒 \"" + password + "\"\n");
            appendResult("   💪 Strength: " + strength + "% (" + description + ")\n");
            appendResult("   ⚠️ Common: " + (isCommon ? "Yes" : "No") + "\n");
            appendResult("   ✅ Meets Requirements: " + (meetsRequirements ? "Yes" : "No") + "\n\n");
        }
        
        appendResult("📋 Password strength test completed.\n\n");
    }
    
    private String findTestUser() {
        // Use a simple approach - try common test usernames
        String[] testUsernames = {
            "testuser_" + (System.currentTimeMillis() / 1000 - 1),
            "testuser_" + (System.currentTimeMillis() / 1000 - 2),
            "testuser_" + (System.currentTimeMillis() / 1000 - 3)
        };
        
        try {
            userRepository.open();
            for (String username : testUsernames) {
                if (userRepository.isUsernameExists(username)) {
                    return username;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error finding test user", e);
        } finally {
            userRepository.close();
        }
        
        return null;
    }
    
    private UserModel getUserByUsername(String username) {
        try {
            userRepository.open();
            
            // Use existing method to get user by username
            UserModel user = userRepository.getInfoUsername(username, "dummy");
            if (user == null) {
                // If that fails, we need to get user without password verification
                // This is a limitation - we'll just return null for now
                appendResult("⚠️ Cannot get user details without password verification\n");
            }
            
            return user;
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting user by username", e);
        } finally {
            userRepository.close();
        }
        
        return null;
    }
    
    private void appendResult(String text) {
        runOnUiThread(() -> {
            tvResults.append(text);
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userRepository != null) {
            userRepository.close();
        }
    }
}

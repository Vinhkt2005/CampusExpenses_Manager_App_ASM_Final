package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.example.se07101campusexpenses.utils.AuthTestHelper;
import com.example.se07101campusexpenses.utils.PasswordUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {
    
    private static final String TAG = "RegisterActivity";
    
    private TextInputEditText edtFullName, edtUserName, edtEmail, edtPhone, edtPassword, edtConfirmPassword;
    private Button btnSignUp;
    private TextView tvLoginAccount;
    
    // Password strength indicator components
    private LinearLayout layoutPasswordStrength;
    private TextView tvPasswordStrength;
    private ProgressBar progressPasswordStrength;
    private TextView tvPasswordRequirements;
    
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        initializeViews();
        setupClickListeners();
        
        userRepository = new UserRepository(this);
    }

    private void initializeViews() {
        edtFullName = findViewById(R.id.edtFullName);
        edtUserName = findViewById(R.id.edtUserName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        
        btnSignUp = findViewById(R.id.btnSignUp);
        tvLoginAccount = findViewById(R.id.tvLoginAccount);
        
        // Password strength indicator components
        layoutPasswordStrength = findViewById(R.id.layoutPasswordStrength);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        progressPasswordStrength = findViewById(R.id.progressPasswordStrength);
        tvPasswordRequirements = findViewById(R.id.tvPasswordRequirements);
        
        // Verify critical views are found
        if (edtUserName == null || edtEmail == null || edtPassword == null || 
            edtConfirmPassword == null || btnSignUp == null || tvLoginAccount == null) {
            throw new RuntimeException("Failed to initialize critical views - check layout file");
        }
    }



    private void setupClickListeners() {
        if (btnSignUp != null) {
            btnSignUp.setOnClickListener(v -> performRegistration());
        }
        
        if (tvLoginAccount != null) {
            tvLoginAccount.setOnClickListener(v -> {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            });
        }
        
        // Clear errors when user starts typing
        setupErrorClearListeners();
        
        // Setup password strength indicator
        setupPasswordStrengthIndicator();
    }

    private void setupErrorClearListeners() {
        if (edtFullName != null) {
            edtFullName.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) clearFieldError(edtFullName);
            });
        }
        
        if (edtUserName != null) {
            edtUserName.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) clearFieldError(edtUserName);
            });
        }
        
        if (edtEmail != null) {
            edtEmail.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) clearFieldError(edtEmail);
            });
        }
        
        if (edtPhone != null) {
            edtPhone.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) clearFieldError(edtPhone);
            });
        }
        
        if (edtPassword != null) {
            edtPassword.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) clearFieldError(edtPassword);
            });
        }
        
        if (edtConfirmPassword != null) {
            edtConfirmPassword.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) clearFieldError(edtConfirmPassword);
            });
        }
    }
    
    private void clearFieldError(TextInputEditText editText) {
        if (editText != null && editText.getParent() != null && editText.getParent().getParent() instanceof TextInputLayout) {
            ((TextInputLayout) editText.getParent().getParent()).setError(null);
        }
    }
    
    /**
     * ✅ Setup password strength indicator with real-time feedback
     */
    private void setupPasswordStrengthIndicator() {
        if (edtPassword == null || layoutPasswordStrength == null) return;
        
        // Set password requirements text
        if (tvPasswordRequirements != null) {
            tvPasswordRequirements.setText(PasswordUtils.getPasswordRequirements());
        }
        
        edtPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not needed
            }
            
            @Override
            public void afterTextChanged(Editable s) {
                updatePasswordStrength(s.toString());
            }
        });
        
        // Show/hide indicator based on focus
        edtPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                layoutPasswordStrength.setVisibility(View.VISIBLE);
                updatePasswordStrength(edtPassword.getText().toString());
            } else {
                // Keep visible if password is not empty
                String password = edtPassword.getText().toString();
                if (password.isEmpty()) {
                    layoutPasswordStrength.setVisibility(View.GONE);
                }
            }
            
            // Clear error when focused
            clearFieldError(edtPassword);
        });
    }
    
    /**
     * ✅ Update password strength indicator
     */
    private void updatePasswordStrength(String password) {
        if (tvPasswordStrength == null || progressPasswordStrength == null) return;
        
        if (password.isEmpty()) {
            layoutPasswordStrength.setVisibility(View.GONE);
            return;
        }
        
        layoutPasswordStrength.setVisibility(View.VISIBLE);
        
        // Calculate strength
        int strength = PasswordUtils.getPasswordStrength(password);
        String description = PasswordUtils.getPasswordStrengthDescription(strength);
        int colorRes = PasswordUtils.getPasswordStrengthColor(strength);
        
        // Update UI
        tvPasswordStrength.setText(description);
        tvPasswordStrength.setTextColor(getResources().getColor(colorRes, null));
        progressPasswordStrength.setProgress(strength);
        progressPasswordStrength.setProgressTintList(
            android.content.res.ColorStateList.valueOf(getResources().getColor(colorRes, null))
        );
        
        // Show additional feedback for weak passwords
        if (strength < 60 && tvPasswordRequirements != null) {
            tvPasswordRequirements.setVisibility(View.VISIBLE);
            
            // Check for common weak passwords
            if (PasswordUtils.isCommonWeakPassword(password)) {
                tvPasswordRequirements.setText("⚠️ This is a common password. Please choose something more unique.\n\n" + 
                                             PasswordUtils.getPasswordRequirements());
                tvPasswordRequirements.setTextColor(getResources().getColor(android.R.color.holo_red_dark, null));
            } else {
                tvPasswordRequirements.setText(PasswordUtils.getPasswordRequirements());
                tvPasswordRequirements.setTextColor(getResources().getColor(R.color.text_secondary, null));
            }
        } else {
            if (tvPasswordRequirements != null) {
                tvPasswordRequirements.setVisibility(View.GONE);
            }
        }
    }

    private void performRegistration() {
        // Get input values with null checks
        String fullName = edtFullName != null ? edtFullName.getText().toString().trim() : "";
        String username = edtUserName != null ? edtUserName.getText().toString().trim() : "";
        String email = edtEmail != null ? edtEmail.getText().toString().trim() : "";
        String phone = edtPhone != null ? edtPhone.getText().toString().trim() : "";
        String password = edtPassword != null ? edtPassword.getText().toString().trim() : "";
        String confirmPassword = edtConfirmPassword != null ? edtConfirmPassword.getText().toString().trim() : "";
        
        // Split full name into first and last name
        final String firstName;
        final String lastName;
        if (!fullName.isEmpty()) {
            String[] nameParts = fullName.split("\\s+", 2);
            firstName = nameParts[0];
            if (nameParts.length > 1) {
                lastName = nameParts[1];
            } else {
                lastName = "";
            }
        } else {
            firstName = "";
            lastName = "";
        }

        Log.d(TAG, "Attempting registration for username: " + username + ", email: " + email);
        
        // Debug auth info
        AuthTestHelper.logAuthDebugInfo(this, username, email);

        // Clear previous errors
        clearErrors();

        // Validate inputs
        if (!validateInputs(fullName, username, email, phone, password, confirmPassword)) {
            return;
        }

        // Show loading
        showLoading(true);

        // Perform registration in background thread
        new Thread(() -> {
            try {
                userRepository.open();
                
                // Check if username already exists
                if (userRepository.isUsernameExists(username)) {
                    Log.d(TAG, "Username already exists: " + username);
                    runOnUiThread(() -> {
                        showLoading(false);
                        setFieldError(edtUserName, "Username already exists");
                    });
                    return;
                }
                
                // Check if email already exists
                if (userRepository.isEmailExists(email)) {
                    Log.d(TAG, "Email already exists: " + email);
                    runOnUiThread(() -> {
                        showLoading(false);
                        setFieldError(edtEmail, "Email already registered");
                    });
                    return;
                }
                
                // Create new user
                UserModel newUser = new UserModel();
                newUser.setFirstName(firstName);
                newUser.setLastName(lastName);
                newUser.setUsername(username);
                newUser.setEmail(email);
                newUser.setPhone(phone);
                
                // ✅ Hash password before storing
                String hashedPassword = PasswordUtils.hashPasswordWithSalt(password);
                newUser.setPassword(hashedPassword);
                
                // Save user to database with first and last name (using hashed password)
                long result = userRepository.saveUserAccount(username, hashedPassword, email, phone, firstName, lastName);
                
                Log.d(TAG, "Registration result: " + result);
                
                runOnUiThread(() -> {
                    showLoading(false);
                    handleRegistrationResult(result, username);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Registration error", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Registration failed. Please try again.");
                });
            } finally {
                userRepository.close();
            }
        }).start();
    }

    private boolean validateInputs(String fullName, String username, String email, 
                                 String phone, String password, String confirmPassword) {
        boolean isValid = true;

        // Validate full name (optional but if provided, must be valid)
        if (!fullName.isEmpty() && fullName.trim().length() < 2) {
            setFieldError(edtFullName, "Full name must be at least 2 characters");
            isValid = false;
        }

        // Validate username (required)
        if (TextUtils.isEmpty(username)) {
            setFieldError(edtUserName, "Username is required");
            isValid = false;
        } else if (!ValidationUtils.isValidUsername(username)) {
            setFieldError(edtUserName, "Username must be 3-20 characters, alphanumeric and underscore only");
            isValid = false;
        }

        // Validate email (required)
        if (TextUtils.isEmpty(email)) {
            setFieldError(edtEmail, "Email is required");
            isValid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            setFieldError(edtEmail, "Please enter a valid email address");
            isValid = false;
        }

        // Validate phone (optional - make it optional as per requirements)
        if (!phone.isEmpty() && !ValidationUtils.isValidPhone(phone)) {
            setFieldError(edtPhone, "Please enter a valid phone number");
            isValid = false;
        }

        // Validate password (required) - Use strong password validation
        if (TextUtils.isEmpty(password)) {
            setFieldError(edtPassword, "Password is required");
            isValid = false;
        } else if (!ValidationUtils.isValidPassword(password)) {
            // ⚠️ TEMPORARY: Use basic validation instead of strong password
            // TODO: Re-enable strong password validation after testing
            setFieldError(edtPassword, "Password must be at least 6 characters with letters and numbers");
            isValid = false;
        }

        // Validate confirm password (required)
        if (TextUtils.isEmpty(confirmPassword)) {
            setFieldError(edtConfirmPassword, "Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            setFieldError(edtConfirmPassword, "Passwords do not match");
            isValid = false;
        }

        return isValid;
    }
    
    private void setFieldError(TextInputEditText editText, String error) {
        if (editText != null && editText.getParent() != null && editText.getParent().getParent() instanceof TextInputLayout) {
            ((TextInputLayout) editText.getParent().getParent()).setError(error);
        }
    }

    private void clearErrors() {
        clearFieldError(edtFullName);
        clearFieldError(edtUserName);
        clearFieldError(edtEmail);
        clearFieldError(edtPhone);
        clearFieldError(edtPassword);
        clearFieldError(edtConfirmPassword);
    }

    private void handleRegistrationResult(long result, String username) {
        if (result > 0) {
            // Registration successful
            Log.d(TAG, "Registration successful for: " + username);
            showSuccess("Account created successfully! Welcome, " + username + "!");
            
            // Navigate to login screen
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("registered_username", username);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            
        } else {
            // Registration failed
            Log.d(TAG, "Registration failed for: " + username);
            showError("Registration failed. Please try again.");
        }
    }

    private void showLoading(boolean show) {
        if (btnSignUp != null) {
            if (show) {
                btnSignUp.setEnabled(false);
                btnSignUp.setText("Creating Account...");
            } else {
                btnSignUp.setEnabled(true);
                btnSignUp.setText("Create Account");
            }
        }
    }

    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userRepository != null) {
            userRepository.close();
        }
    }


}
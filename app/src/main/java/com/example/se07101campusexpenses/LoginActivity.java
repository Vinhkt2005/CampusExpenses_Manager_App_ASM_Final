package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.example.se07101campusexpenses.utils.AuthTestHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {
    
    private static final String TAG = "LoginActivity";
    
    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText edtUsername, edtPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private CheckBox cbRememberMe;
    private ProgressBar progressBar;
    
    private UserRepository userRepository;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        initializeRepositories();
        setupClickListeners();
        setupBackPressedCallback();
        loadSavedCredentials();
        
        // Debug code removed for production
    }

    private void initializeViews() {
        tilUsername = findViewById(R.id.til_username);
        tilPassword = findViewById(R.id.til_password);
        edtUsername = findViewById(R.id.edt_username);
        edtPassword = findViewById(R.id.edt_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        cbRememberMe = findViewById(R.id.cb_remember_me);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void initializeRepositories() {
        userRepository = new UserRepository(this);
        preferenceManager = new PreferenceManager(this);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> performLogin());
        
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ResetPasswordActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }
    
    private void setupBackPressedCallback() {
        // Handle back press to exit app
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Exit app when back is pressed on login screen
                finishAffinity();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void loadSavedCredentials() {
        if (preferenceManager != null && preferenceManager.getBoolean("remember_me", false)) {
            String savedUsername = preferenceManager.getString("saved_username", "");
            if (!savedUsername.isEmpty() && edtUsername != null) {
                edtUsername.setText(savedUsername);
                if (cbRememberMe != null) {
                    cbRememberMe.setChecked(true);
                }
            }
        }
        
        // Check if coming from registration
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("registered_username")) {
            String registeredUsername = intent.getStringExtra("registered_username");
            if (registeredUsername != null && edtUsername != null) {
                edtUsername.setText(registeredUsername);
                if (edtPassword != null) {
                    edtPassword.requestFocus();
                }
            }
        }
    }

    private void performLogin() {
        if (edtUsername == null || edtPassword == null) {
            showError("Login form not properly initialized");
            return;
        }
        
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        Log.d(TAG, "Attempting login for: " + username);
        
        // Debug code removed for production

        // Clear previous errors
        if (tilUsername != null) {
            tilUsername.setError(null);
        }
        if (tilPassword != null) {
            tilPassword.setError(null);
        }

        // Validate inputs
        if (!validateInputs(username, password)) {
            return;
        }

        // Show loading
        showLoading(true);

        // Perform login in background thread
        new Thread(() -> {
            try {
                if (userRepository != null) {
                    userRepository.open();
                }
                UserModel user = null;
                
                // Try login with username first
                if (userRepository != null) {
                    user = userRepository.getInfoUsername(username, password);
                    Log.d(TAG, "Username login result: " + (user != null ? user.getId() : "null"));
                    
                    // If username login fails and input looks like email, try email login
                    if ((user == null || user.getId() <= 0) && ValidationUtils.isValidEmail(username)) {
                        Log.d(TAG, "Trying email login for: " + username);
                        // Get user by email first
                        UserModel emailUser = userRepository.getUserByEmail(username);
                        if (emailUser != null) {
                            Log.d(TAG, "Found user by email, trying authentication with username: " + emailUser.getUsername());
                            // Try to authenticate with email as username
                            user = userRepository.getInfoUsername(emailUser.getUsername(), password);
                        }
                    }
                }
                
                final UserModel finalUser = user;
                runOnUiThread(() -> {
                    showLoading(false);
                    handleLoginResult(finalUser, username);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Login error", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError(getString(R.string.login_failed));
                });
            } finally {
                if (userRepository != null) {
                    userRepository.close();
                }
            }
        }).start();
    }

    private boolean validateInputs(String username, String password) {
        boolean isValid = true;

        // Validate username or email
        if (TextUtils.isEmpty(username)) {
            if (tilUsername != null) {
                tilUsername.setError(getString(R.string.username_email_required));
            }
            isValid = false;
        } else {
            // Check if it's a valid username OR a valid email
            boolean isValidUsername = ValidationUtils.isValidUsername(username);
            boolean isValidEmail = ValidationUtils.isValidEmail(username);
            
            if (!isValidUsername && !isValidEmail) {
                if (tilUsername != null) {
                    tilUsername.setError(getString(R.string.invalid_username_email));
                }
                isValid = false;
            }
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            if (tilPassword != null) {
                tilPassword.setError(getString(R.string.password_required));
            }
            isValid = false;
        } else if (password.length() < 6) {
            if (tilPassword != null) {
                tilPassword.setError(getString(R.string.password_min_length));
            }
            isValid = false;
        }

        return isValid;
    }

    private void handleLoginResult(UserModel user, String username) {
        if (user != null && user.getId() > 0) {
            // Login successful
            Log.d(TAG, "Login successful for user: " + user.getUsername());
            saveUserSession(user);
            saveCredentialsIfNeeded(username);
            
            // Get display name for welcome message
            String displayName = user.getFullName();
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = user.getUsername();
            }
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = "User";
            }
            
            showSuccess(getString(R.string.welcome_back, displayName));
            
            // Navigate to main screen
            Intent intent = new Intent(LoginActivity.this, MenuActivity.class);
            intent.putExtra("user_id", user.getId());
            intent.putExtra("username", user.getUsername());
            startActivity(intent);
            finish();
            
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            
        } else {
            // Login failed
            Log.d(TAG, "Login failed for: " + username);
            showError(getString(R.string.invalid_credentials));
            
            // Clear password field
            if (edtPassword != null) {
                edtPassword.setText("");
                edtPassword.requestFocus();
            }
        }
    }

    private void saveUserSession(UserModel user) {
        if (preferenceManager != null && user != null) {
            preferenceManager.setUserSession(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
            
            // Also save full name if available
            if (user.getFullName() != null && !user.getFullName().isEmpty()) {
                preferenceManager.putString("user_full_name", user.getFullName());
            }
        }
    }

    private void saveCredentialsIfNeeded(String username) {
        if (cbRememberMe != null && preferenceManager != null) {
            if (cbRememberMe.isChecked()) {
                preferenceManager.putBoolean("remember_me", true);
                preferenceManager.putString("saved_username", username);
            } else {
                preferenceManager.putBoolean("remember_me", false);
                preferenceManager.remove("saved_username");
            }
        }
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        
        if (btnLogin != null) {
            btnLogin.setEnabled(!show);
            btnLogin.setText(getString(show ? R.string.logging_in : R.string.login));
        }
    }

    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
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
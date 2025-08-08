package com.example.se07101campusexpenses;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * ✅ RESET PASSWORD ACTIVITY
 * Activity to reset user password
 */
public class ResetPasswordActivity extends AppCompatActivity {
    private static final String TAG = "ResetPasswordActivity";
    
    // UI Components
    private Toolbar toolbar;
    private TextInputLayout tilCurrentPassword, tilNewPassword, tilConfirmPassword;
    private TextInputEditText edtCurrentPassword, edtNewPassword, edtConfirmPassword;
    private Button btnResetPassword;
    private ProgressBar progressBar;
    
    // Data Components
    private UserRepository userRepository;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);
        
        initializeViews();
        initializeData();
        setupToolbar();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        
        tilCurrentPassword = findViewById(R.id.tilCurrentPassword);
        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        
        edtCurrentPassword = findViewById(R.id.edtCurrentPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        
        btnResetPassword = findViewById(R.id.btnResetPassword);
        progressBar = findViewById(R.id.progressBar);
        
        // Verify critical views are found
        if (tilCurrentPassword == null || tilNewPassword == null || tilConfirmPassword == null ||
            edtCurrentPassword == null || edtNewPassword == null || edtConfirmPassword == null ||
            btnResetPassword == null) {
            throw new RuntimeException("Failed to initialize critical views - check layout file");
        }
    }

    private void initializeData() {
        userRepository = new UserRepository(this);
        
        // Get user ID from intent or preferences
        userId = getIntent().getIntExtra("user_id", -1);
        if (userId <= 0) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.reset_password));
        }
    }

    private void setupClickListeners() {
        if (btnResetPassword != null) {
            btnResetPassword.setOnClickListener(v -> resetPassword());
        }
        
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }
        
        // Clear errors when user starts typing
        if (edtCurrentPassword != null && tilCurrentPassword != null) {
            edtCurrentPassword.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) tilCurrentPassword.setError(null);
            });
        }
        
        if (edtNewPassword != null && tilNewPassword != null) {
            edtNewPassword.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) tilNewPassword.setError(null);
            });
        }
        
        if (edtConfirmPassword != null && tilConfirmPassword != null) {
            edtConfirmPassword.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) tilConfirmPassword.setError(null);
            });
        }
    }

    private void resetPassword() {
        if (!validateInputs()) {
            return;
        }
        
        showLoading(true);
        
        String currentPassword = edtCurrentPassword.getText() != null ? 
            edtCurrentPassword.getText().toString().trim() : "";
        String newPassword = edtNewPassword.getText() != null ? 
            edtNewPassword.getText().toString().trim() : "";
        
        new Thread(() -> {
            try {
                userRepository.open();
                
                // Get user and verify current password
                com.example.se07101campusexpenses.database.UserModel user = userRepository.getUserById(userId);
                if (user == null) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showError(getString(R.string.error_user_not_found));
                    });
                    return;
                }
                
                // Verify current password
                boolean isCurrentPasswordValid = user.getPassword().equals(currentPassword);
                
                if (!isCurrentPasswordValid) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        tilCurrentPassword.setError(getString(R.string.error_current_password_incorrect));
                    });
                    return;
                }
                
                // Update password
                user.setPassword(newPassword);
                boolean updateResult = userRepository.updateUser(user);
                boolean success = updateResult;
                
                runOnUiThread(() -> {
                    showLoading(false);
                    if (success) {
                        showSuccess(getString(R.string.success_password_updated));
                        finish();
                    } else {
                        showError(getString(R.string.error_password_update_failed));
                    }
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error resetting password", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError(getString(R.string.error_password_update_exception));
                });
            } finally {
                userRepository.close();
            }
        }).start();
    }

    private boolean validateInputs() {
        boolean isValid = true;
        
        // Clear previous errors
        clearErrors();
        
        String currentPassword = edtCurrentPassword.getText() != null ? 
            edtCurrentPassword.getText().toString().trim() : "";
        String newPassword = edtNewPassword.getText() != null ? 
            edtNewPassword.getText().toString().trim() : "";
        String confirmPassword = edtConfirmPassword.getText() != null ? 
            edtConfirmPassword.getText().toString().trim() : "";
        
        // Validate current password
        if (TextUtils.isEmpty(currentPassword)) {
            tilCurrentPassword.setError(getString(R.string.error_current_password_required));
            isValid = false;
        }
        
        // Validate new password
        if (!ValidationUtils.isValidPassword(newPassword)) {
            tilNewPassword.setError(getString(R.string.error_invalid_password));
            isValid = false;
        }
        
        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_confirm_password_required));
            isValid = false;
        } else if (!newPassword.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            isValid = false;
        }
        
        // Check if new password is different from current
        if (currentPassword.equals(newPassword)) {
            tilNewPassword.setError(getString(R.string.error_new_password_same_as_current));
            isValid = false;
        }
        
        return isValid;
    }

    private void clearErrors() {
        if (tilCurrentPassword != null) tilCurrentPassword.setError(null);
        if (tilNewPassword != null) tilNewPassword.setError(null);
        if (tilConfirmPassword != null) tilConfirmPassword.setError(null);
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (btnResetPassword != null) {
            btnResetPassword.setEnabled(!show);
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userRepository != null) {
            userRepository.close();
        }
    }
}
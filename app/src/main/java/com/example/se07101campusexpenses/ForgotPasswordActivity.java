package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.card.MaterialCardView;

/**
 * ✅ FORGOT PASSWORD ACTIVITY
 * Activity để khôi phục mật khẩu qua email
 */
public class ForgotPasswordActivity extends AppCompatActivity {
    private static final String TAG = "ForgotPasswordActivity";
    
    // UI Components
    private TextInputEditText edtEmail;
    private Button btnResetPassword;
    private TextView tvBackToLogin;
    private MaterialCardView cardSuccessMessage;
    
    // Data Components
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        
        initializeViews();
        initializeData();
        setupClickListeners();
    }

    private void initializeViews() {
        edtEmail = findViewById(R.id.edtEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        cardSuccessMessage = findViewById(R.id.cardSuccessMessage);
    }

    private void initializeData() {
        userRepository = new UserRepository(this);
    }

    private void setupClickListeners() {
        btnResetPassword.setOnClickListener(v -> sendResetLink());
        tvBackToLogin.setOnClickListener(v -> navigateToLogin());
    }

    private void sendResetLink() {
        if (!validateInputs()) {
            return;
        }
        
        showLoading(true);
        
        String email = edtEmail.getText().toString().trim();
        
        new Thread(() -> {
            try {
                userRepository.open();
                
                // Check if email exists
                boolean emailExists = userRepository.isEmailExists(email);
                
                if (!emailExists) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        showError("No account found with this email address");
                    });
                    return;
                }
                
                // In a real app, you would send an email with reset link
                // For demo purposes, we'll just show success message
                runOnUiThread(() -> {
                    showLoading(false);
                    showSuccess("Password reset link has been sent to your email");
                    
                    // Navigate back to login after a delay
                    edtEmail.postDelayed(() -> navigateToLogin(), 2000);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error sending reset link", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("An error occurred while sending reset link");
                });
            } finally {
                userRepository.close();
            }
        }).start();
    }

    private boolean validateInputs() {
        String email = edtEmail.getText().toString().trim();
        
        // Validate email
        if (TextUtils.isEmpty(email)) {
            showError("Please enter your email address");
            return false;
        }
        
        if (!ValidationUtils.isValidEmail(email)) {
            showError("Please enter a valid email address");
            return false;
        }
        
        return true;
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        btnResetPassword.setEnabled(!show);
        btnResetPassword.setText(show ? "Sending..." : "Send Reset Link");
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        cardSuccessMessage.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userRepository != null) {
            userRepository.close();
        }
    }
}
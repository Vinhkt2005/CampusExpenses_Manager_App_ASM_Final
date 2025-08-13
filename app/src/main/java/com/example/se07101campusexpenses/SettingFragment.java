package com.example.se07101campusexpenses;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.se07101campusexpenses.database.DbHelper;
import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.SettingsHelper;
import com.example.se07101campusexpenses.utils.PasswordHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class SettingFragment extends Fragment {

    // UI Components
    private TextView tvUserName, tvUserEmail;
    private LinearLayout layoutChangePassword, layoutHelp, layoutAbout;
    private LinearLayout layoutFeedback, layoutPrivacyPolicy;
    private MaterialSwitch switchBackupSync;
    private MaterialButton btnLogout;
    private android.widget.ImageButton btnEditProfile;
    
    // Data
    private PreferenceManager preferenceManager;
    private UserRepository userRepository;
    private SettingsHelper settingsHelper;
    private PasswordHelper passwordHelper;
    private UserModel currentUser;
    private DbHelper dbHelper; // Add DbHelper instance

    public SettingFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_setting, container, false);
        
        initializeViews(view);
        initializeData();
        loadUserProfile();
        setupEventListeners();
        
        return view;
    }
    
    private void initializeViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        // tvSelectedCurrency = view.findViewById(R.id.tvSelectedCurrency); // Removed - currency feature not implemented
        
        layoutChangePassword = view.findViewById(R.id.layoutChangePassword);
        layoutHelp = view.findViewById(R.id.layoutHelp);
        layoutAbout = view.findViewById(R.id.layoutAbout);
        layoutFeedback = view.findViewById(R.id.layoutFeedback);
        layoutPrivacyPolicy = view.findViewById(R.id.layoutPrivacyPolicy);
        // layoutCurrency = view.findViewById(R.id.layoutCurrency); // Removed - currency feature not implemented
        
        switchBackupSync = view.findViewById(R.id.switchBackupSync);
        // switchNotifications = view.findViewById(R.id.switchNotifications); // Removed - notifications feature not implemented
        btnLogout = view.findViewById(R.id.btnLogout);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
    }
    
    private void initializeData() {
        preferenceManager = new PreferenceManager(getContext());
        userRepository = new UserRepository(getContext());
        settingsHelper = new SettingsHelper(getContext());
        dbHelper = new DbHelper(getContext()); // Use single DbHelper instance
        passwordHelper = new PasswordHelper(dbHelper);
        
        // Load current user
        int userId = preferenceManager.getUserId();
        android.util.Log.d("SettingFragment", "Loading user data for ID: " + userId);
        
        if (userId > 0) {
            try {
                userRepository.open();
                currentUser = userRepository.getUserById(userId);
                android.util.Log.d("SettingFragment", "User loaded: " + (currentUser != null ? currentUser.getUsername() : "null"));
            } catch (Exception e) {
                android.util.Log.e("SettingFragment", "Error loading user data", e);
                currentUser = null;
            } finally {
                userRepository.close();
            }
        } else {
            android.util.Log.e("SettingFragment", "Invalid user ID: " + userId);
        }
    }
    
    private void loadUserProfile() {
        if (currentUser != null) {
            // ✅ Display user's real name from database
            String displayName = currentUser.getFullName();
            if (displayName == null || displayName.trim().isEmpty()) {
                // Fallback to firstName + lastName
                String firstName = currentUser.getFirstName();
                String lastName = currentUser.getLastName();
                if (firstName != null && lastName != null) {
                    displayName = firstName + " " + lastName;
                } else if (firstName != null) {
                    displayName = firstName;
                } else {
                    // Final fallback to username
                    displayName = currentUser.getUsername();
                }
            }
            
            tvUserName.setText(displayName);
            
            // ✅ Display user's real email from database
            String email = currentUser.getEmail();
            tvUserEmail.setText(email != null ? email : "No email provided");
        } else {
            tvUserName.setText("Student Name");
            tvUserEmail.setText("student@university.edu");
        }
        
        // Load preferences
        // String currency = settingsHelper.getCurrency();
        // tvSelectedCurrency.setText(currency != null ? currency : "USD ($)"); // Removed - currency feature not implemented
        
        switchBackupSync.setChecked(settingsHelper.isBackupEnabled());
        // switchNotifications.setChecked(preferenceManager.isNotificationsEnabled()); // Removed - notifications feature not implemented
    }
    
    private void setupEventListeners() {
        // Edit Profile - Navigate to ProfileActivity
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ProfileActivity.class);
            startActivity(intent);
        });
        
        // Change Password - Coming Soon
        layoutChangePassword.setOnClickListener(v -> {
            Toast.makeText(getContext(), "🔧 Change Password - Coming Soon!", Toast.LENGTH_LONG).show();
        });
        
        // Currency Selection
        // layoutCurrency.setOnClickListener(v -> showCurrencySelectionDialog()); // Removed - currency feature not implemented
        
        // Send Feedback - Coming Soon
        layoutFeedback.setOnClickListener(v -> {
            Toast.makeText(getContext(), "📝 Send Feedback - Coming Soon!", Toast.LENGTH_LONG).show();
        });
        
        // Privacy Policy
        layoutPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicyDialog());
        
        // Help & FAQ
        layoutHelp.setOnClickListener(v -> showHelpDialog());
        
        // About
        layoutAbout.setOnClickListener(v -> showAboutDialog());
        
        // Switches
        switchBackupSync.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Show "Coming Soon" message for Backup & Sync
            Toast.makeText(getContext(), "🔧 Backup & Sync - Coming Soon!", Toast.LENGTH_LONG).show();
            // Reset switch to previous state since feature is not implemented
            buttonView.setChecked(!isChecked);
        });
        
        // switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
        //     preferenceManager.setNotificationsEnabled(isChecked);
        //     Toast.makeText(getContext(), 
        //         isChecked ? "Notifications enabled" : "Notifications disabled", 
        //         Toast.LENGTH_SHORT).show();
        // }); // Removed - notifications feature not implemented
        
        // Logout
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        
        // Debug: Long press on logout button to test password change
        btnLogout.setOnLongClickListener(v -> {
            testPasswordChangeLogic();
            return true;
        });
    }
    
    // ✅ FEATURE: Change Password Dialog with Password Strength
    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_change_password, null);
        
        TextInputEditText edtCurrentPassword = dialogView.findViewById(R.id.edtCurrentPassword);
        TextInputEditText edtNewPassword = dialogView.findViewById(R.id.edtNewPassword);
        TextInputEditText edtConfirmPassword = dialogView.findViewById(R.id.edtConfirmPassword);
        
        // Password strength components
        LinearLayout layoutPasswordStrength = dialogView.findViewById(R.id.layoutPasswordStrength);
        TextView tvPasswordStrength = dialogView.findViewById(R.id.tvPasswordStrength);
        ProgressBar progressPasswordStrength = dialogView.findViewById(R.id.progressPasswordStrength);
        TextView tvPasswordRequirements = dialogView.findViewById(R.id.tvPasswordRequirements);
        
        // Setup password strength indicator
        setupPasswordStrengthIndicator(edtNewPassword, layoutPasswordStrength, tvPasswordStrength, 
                                     progressPasswordStrength, tvPasswordRequirements);
        
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Change", (dialog, which) -> {
                String currentPassword = edtCurrentPassword.getText().toString().trim();
                String newPassword = edtNewPassword.getText().toString().trim();
                String confirmPassword = edtConfirmPassword.getText().toString().trim();
                
                if (validatePasswordChange(currentPassword, newPassword, confirmPassword)) {
                    changePassword(currentPassword, newPassword);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    /**
     * ✅ Setup password strength indicator with real-time feedback
     */
    private void setupPasswordStrengthIndicator(TextInputEditText edtPassword, LinearLayout layoutPasswordStrength,
                                              TextView tvPasswordStrength, ProgressBar progressPasswordStrength,
                                              TextView tvPasswordRequirements) {
        if (edtPassword == null || layoutPasswordStrength == null) return;
        
        edtPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updatePasswordStrength(s.toString(), layoutPasswordStrength, tvPasswordStrength, 
                                     progressPasswordStrength, tvPasswordRequirements);
            }
        });
        
        // Show strength indicator when password field gets focus
        edtPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && !edtPassword.getText().toString().isEmpty()) {
                layoutPasswordStrength.setVisibility(View.VISIBLE);
                updatePasswordStrength(edtPassword.getText().toString(), layoutPasswordStrength, tvPasswordStrength, 
                                     progressPasswordStrength, tvPasswordRequirements);
            } else if (!hasFocus && edtPassword.getText().toString().isEmpty()) {
                layoutPasswordStrength.setVisibility(View.GONE);
            }
        });
    }
    
    /**
     * ✅ Update password strength indicator
     */
    private void updatePasswordStrength(String password, LinearLayout layoutPasswordStrength,
                                      TextView tvPasswordStrength, ProgressBar progressPasswordStrength,
                                      TextView tvPasswordRequirements) {
        if (tvPasswordStrength == null || progressPasswordStrength == null) return;
        
        if (password.isEmpty()) {
            layoutPasswordStrength.setVisibility(View.GONE);
            return;
        }
        
        layoutPasswordStrength.setVisibility(View.VISIBLE);
        
        // Calculate password strength
        int strength = com.example.se07101campusexpenses.utils.PasswordUtils.getPasswordStrength(password);
        String description = com.example.se07101campusexpenses.utils.PasswordUtils.getPasswordStrengthDescription(strength);
        int colorRes = com.example.se07101campusexpenses.utils.PasswordUtils.getPasswordStrengthColor(strength);
        
        // Update UI
        tvPasswordStrength.setText(description);
        tvPasswordStrength.setTextColor(getResources().getColor(colorRes, null));
        progressPasswordStrength.setProgress(strength);
        progressPasswordStrength.setProgressTintList(
            android.content.res.ColorStateList.valueOf(getResources().getColor(colorRes, null)));
        
        // Show requirements for weak passwords
        if (strength < 60 && tvPasswordRequirements != null) {
            tvPasswordRequirements.setVisibility(View.VISIBLE);
        } else if (tvPasswordRequirements != null) {
            tvPasswordRequirements.setVisibility(View.GONE);
        }
    }
    
    private boolean validatePasswordChange(String currentPassword, String newPassword, String confirmPassword) {
        if (TextUtils.isEmpty(currentPassword)) {
            Toast.makeText(getContext(), "Please enter current password", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (TextUtils.isEmpty(newPassword)) {
            Toast.makeText(getContext(), "Please enter new password", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Enhanced password validation with strength check
        int passwordStrength = com.example.se07101campusexpenses.utils.PasswordUtils.getPasswordStrength(newPassword);
        if (passwordStrength < 40) {
            Toast.makeText(getContext(), "Password is too weak. Please choose a stronger password.", Toast.LENGTH_LONG).show();
            return false;
        }
        
        if (newPassword.length() < 8) {
            Toast.makeText(getContext(), "New password must be at least 8 characters", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Check if new password is same as current password
        if (newPassword.equals(currentPassword)) {
            Toast.makeText(getContext(), "New password must be different from current password", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    private void changePassword(String currentPassword, String newPassword) {
        try {
            if (currentUser == null) {
                android.util.Log.e("SettingFragment", "Current user is null");
                Toast.makeText(getContext(), "User session expired. Please login again.", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (passwordHelper == null) {
                android.util.Log.e("SettingFragment", "PasswordHelper is null");
                Toast.makeText(getContext(), "Password helper not initialized", Toast.LENGTH_SHORT).show();
                return;
            }
            
            android.util.Log.d("SettingFragment", "=== STARTING PASSWORD CHANGE ===");
            android.util.Log.d("SettingFragment", "User ID: " + currentUser.getId());
            android.util.Log.d("SettingFragment", "Username: " + currentUser.getUsername());
            android.util.Log.d("SettingFragment", "Current password length: " + currentPassword.length());
            android.util.Log.d("SettingFragment", "New password length: " + newPassword.length());
            
            // Show loading indicator
            Toast.makeText(getContext(), "Changing password...", Toast.LENGTH_SHORT).show();
            
                // Verify current password
            android.util.Log.d("SettingFragment", "Step 1: Verifying current password...");
            boolean isCurrentPasswordCorrect = passwordHelper.verifyUserPassword(currentUser.getId(), currentPassword);
            android.util.Log.d("SettingFragment", "Current password verification result: " + isCurrentPasswordCorrect);
            
            if (!isCurrentPasswordCorrect) {
                android.util.Log.e("SettingFragment", "Current password verification failed");
                    Toast.makeText(getContext(), "Current password is incorrect", Toast.LENGTH_SHORT).show();
                    return;
                }
            
            android.util.Log.d("SettingFragment", "Step 2: Current password verified successfully");
                
                // Update password
            android.util.Log.d("SettingFragment", "Step 3: Updating password in database...");
                boolean success = passwordHelper.updateUserPassword(currentUser.getId(), newPassword);
            android.util.Log.d("SettingFragment", "Password update result: " + success);
            
                if (success) {
                android.util.Log.d("SettingFragment", "Step 4: Password updated successfully in database");
                Toast.makeText(getContext(), "✅ Password changed successfully!", Toast.LENGTH_LONG).show();
                
                // Verify the change by trying to login with new password
                android.util.Log.d("SettingFragment", "Step 5: Verifying password change...");
                boolean verificationSuccess = passwordHelper.verifyUserPassword(currentUser.getId(), newPassword);
                android.util.Log.d("SettingFragment", "Password change verification result: " + verificationSuccess);
                
                if (verificationSuccess) {
                    android.util.Log.d("SettingFragment", "Step 6: Password change verified successfully");
                    Toast.makeText(getContext(), "✅ Password changed and verified successfully!", Toast.LENGTH_LONG).show();
                } else {
                    android.util.Log.e("SettingFragment", "Step 6: Password change verification failed");
                    Toast.makeText(getContext(), "⚠️ Password changed but verification failed. Please try logging in again.", Toast.LENGTH_LONG).show();
                }
                
                // Optional: Log out user to re-login with new password
                // performLogout();
            } else {
                android.util.Log.e("SettingFragment", "Step 4: Failed to update password in database");
                Toast.makeText(getContext(), "❌ Failed to change password. Please try again.", Toast.LENGTH_SHORT).show();
            }
            
        } catch (Exception e) {
            android.util.Log.e("SettingFragment", "Error changing password", e);
            Toast.makeText(getContext(), "Error changing password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    // ✅ FEATURE: Currency Selection Dialog
    // private void showCurrencySelectionDialog() {
    //     String[] currencies = {"USD ($)", "EUR (€)", "GBP (£)", "JPY (¥)", "VND (₫)"};
    //     String[] currencyCodes = {"USD", "EUR", "GBP", "JPY", "VND"};
    //     
    //     int currentSelection = 0;
    //     String currentCurrency = settingsHelper.getCurrency();
    //     for (int i = 0; i < currencyCodes.length; i++) {
    //         if (currencyCodes[i].equals(currentCurrency)) {
    //             currentSelection = i;
    //                 break;
    //             }
    //         }
    //         
    //         new MaterialAlertDialogBuilder(getContext())
    //             .setTitle("Select Currency")
    //             .setSingleChoiceItems(currencies, currentSelection, (dialog, which) -> {
    //                 settingsHelper.setCurrency(currencyCodes[which]);
    //                 tvSelectedCurrency.setText(currencies[which]);
    //                 Toast.makeText(getContext(), "Currency updated to " + currencies[which], Toast.LENGTH_SHORT).show();
    //                 dialog.dismiss();
    //             })
    //             .setNegativeButton("Cancel", null)
    //             .show();
    // } // Removed - currency feature not implemented
    
    // ✅ FEATURE: Send Feedback Dialog
    private void showFeedbackDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_feedback, null);
        
        TextInputEditText edtFeedbackSubject = dialogView.findViewById(R.id.edtFeedbackSubject);
        TextInputEditText edtFeedbackMessage = dialogView.findViewById(R.id.edtFeedbackMessage);
        
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Send Feedback")
            .setView(dialogView)
            .setPositiveButton("Send", (dialog, which) -> {
                String subject = edtFeedbackSubject.getText().toString().trim();
                String message = edtFeedbackMessage.getText().toString().trim();
                
                if (validateFeedback(subject, message)) {
                    sendFeedback(subject, message);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private boolean validateFeedback(String subject, String message) {
        if (TextUtils.isEmpty(subject)) {
            Toast.makeText(getContext(), "Please enter feedback subject", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (TextUtils.isEmpty(message)) {
            Toast.makeText(getContext(), "Please enter feedback message", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (message.length() < 10) {
            Toast.makeText(getContext(), "Feedback message must be at least 10 characters", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    private void sendFeedback(String subject, String message) {
        try {
            // Create email intent
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:support@campusexpense.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "[CampusExpense Feedback] " + subject);
            
            StringBuilder emailBody = new StringBuilder();
            emailBody.append("Subject: ").append(subject).append("\n\n");
            emailBody.append("Message:\n").append(message).append("\n\n");
            emailBody.append("---\n");
            emailBody.append("App Version: 1.0.0\n");
            emailBody.append("Device: ").append(android.os.Build.MODEL).append("\n");
            emailBody.append("Android Version: ").append(android.os.Build.VERSION.RELEASE).append("\n");
            if (currentUser != null) {
                emailBody.append("User: ").append(currentUser.getEmail()).append("\n");
            }
            
            emailIntent.putExtra(Intent.EXTRA_TEXT, emailBody.toString());
            
            if (emailIntent.resolveActivity(getContext().getPackageManager()) != null) {
                startActivity(Intent.createChooser(emailIntent, "Send Feedback"));
            } else {
                // Fallback: show success message and save feedback locally
                saveFeedbackLocally(subject, message);
                Toast.makeText(getContext(), "Feedback saved. Thank you for your input!", Toast.LENGTH_LONG).show();
            }
            
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error sending feedback: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void saveFeedbackLocally(String subject, String message) {
        // Save feedback to preferences for later sync
        String timestamp = String.valueOf(System.currentTimeMillis());
        String feedbackKey = timestamp;
        String feedbackData = subject + "|" + message + "|" + timestamp;
        settingsHelper.saveFeedback(feedbackKey, feedbackData);
    }
    
    // ✅ FEATURE: Privacy Policy Dialog
    private void showPrivacyPolicyDialog() {
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Privacy Policy & Terms")
            .setMessage(getPrivacyPolicyText())
            .setPositiveButton("I Understand", null)
            .setNeutralButton("View Online", (dialog, which) -> {
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, 
                        Uri.parse("https://campusexpense.com/privacy"));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Unable to open browser", Toast.LENGTH_SHORT).show();
                }
            })
            .show();
    }
    
    private String getPrivacyPolicyText() {
        return "CampusExpense Privacy Policy\n\n" +
               "1. Data Collection\n" +
               "We collect only the data necessary to provide our expense tracking services.\n\n" +
               "2. Data Usage\n" +
               "Your data is used solely for app functionality and is never shared with third parties.\n\n" +
               "3. Data Security\n" +
               "All data is stored securely on your device and encrypted during transmission.\n\n" +
               "4. User Rights\n" +
               "You have full control over your data and can delete it at any time.\n\n" +
               "5. Contact\n" +
               "For questions, contact us at privacy@campusexpense.com\n\n" +
               "Last updated: " + new java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault()).format(new java.util.Date());
    }
    
         // ✅ FEATURE: Help Dialog
     private void showHelpDialog() {
         new MaterialAlertDialogBuilder(getContext())
             .setTitle("Help & FAQ")
             .setMessage(getHelpText())
             .setPositiveButton("Got it", null)
             .show();
     }
    
    private String getHelpText() {
        return "Frequently Asked Questions\n\n" +
               "Q: How do I add an expense?\n" +
               "A: Go to the Expenses tab and tap the '+' button.\n\n" +
               "Q: How do I set up a budget?\n" +
               "A: Go to the Budgets tab and tap 'Create Budget'.\n\n" +
               "Q: Can I export my data?\n" +
               "A: Yes, go to Reports and use the export feature.\n\n" +
               "Q: How do I backup my data?\n" +
               "A: Enable 'Backup & Sync' in Settings.\n\n" +
               "Q: Is my data secure?\n" +
               "A: Yes, all data is encrypted and stored locally on your device.\n\n" +
               "Need more help? Contact our support team using the feedback feature.";
    }
    
    // ✅ FEATURE: About Dialog
    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("About CampusExpense")
            .setMessage(getAboutText())
            .setPositiveButton("Close", null)
            .show();
    }
    
    private String getAboutText() {
        return "CampusExpense v1.0.0\n\n" +
               "A comprehensive expense tracking app designed specifically for students.\n\n" +
               "Features:\n" +
               "• Track daily expenses\n" +
               "• Set and monitor budgets\n" +
               "• Generate detailed reports\n" +
               "• Recurring expense management\n" +
               "• Category-based organization\n\n" +
               "Developed by: SE07101 Team\n" +
               "Course: Mobile Application Development\n\n" +
               "© 2024 CampusExpense. All rights reserved.";
    }
    
    // ✅ FEATURE: Logout Confirmation
    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout? Any unsaved changes will be lost.")
            .setPositiveButton("Logout", (dialog, which) -> {
                performLogout();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void performLogout() {
        try {
            // Clear user session
            preferenceManager.clearUserSession();
            
            // Navigate to login screen
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            
            if (getActivity() != null) {
                getActivity().finish();
            }
            
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error during logout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * ✅ Test method to debug password change functionality
     */
    private void testPasswordChangeLogic() {
        if (currentUser == null) {
            Toast.makeText(getContext(), "No user logged in", Toast.LENGTH_SHORT).show();
            return;
        }
        
        android.util.Log.d("SettingFragment", "=== TESTING PASSWORD CHANGE LOGIC ===");
        android.util.Log.d("SettingFragment", "Current User ID: " + currentUser.getId());
        android.util.Log.d("SettingFragment", "Current User Username: " + currentUser.getUsername());
        
        // Test password hashing
        String testPassword = "test123";
        String hashedPassword = passwordHelper.hashPassword(testPassword);
        android.util.Log.d("SettingFragment", "Test password: " + testPassword);
        android.util.Log.d("SettingFragment", "Hashed password: " + hashedPassword);
        
        // Test password verification
        boolean verifyResult = passwordHelper.verifyUserPassword(currentUser.getId(), testPassword);
        android.util.Log.d("SettingFragment", "Password verification result: " + verifyResult);
        
        Toast.makeText(getContext(), "Password test completed. Check logs.", Toast.LENGTH_SHORT).show();
    }
}
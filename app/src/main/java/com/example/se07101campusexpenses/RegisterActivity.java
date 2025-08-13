package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.os.Handler;
import android.os.Looper;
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

/**
 * 📝 REGISTER ACTIVITY
 * 
 * Màn hình đăng ký tài khoản mới. Xử lý việc tạo tài khoản user với validation đầy đủ.
 * 
 * Chức năng chính:
 * - Form đăng ký với các trường bắt buộc và tùy chọn
 * - Real-time validation cho tất cả input fields
 * - Password strength indicator với visual feedback
 * - Username availability check (real-time)
 * - Email và phone number validation
 * - Password hashing với SHA-256
 * - Chuyển hướng về LoginActivity sau khi đăng ký thành công
 * 
 * Flow hoạt động:
 * 1. User điền thông tin vào form
 * 2. Real-time validation và feedback
 * 3. Kiểm tra username availability
 * 4. Validate password strength
 * 5. Hash password và lưu vào database
 * 6. Chuyển về LoginActivity với username đã đăng ký
 * 
 * Security features:
 * - Password hashing với salt
 * - Input sanitization
 * - SQL injection prevention
 * - Duplicate username/email prevention
 */
public class RegisterActivity extends AppCompatActivity {
    
    private static final String TAG = "RegisterActivity";
    
    // 🔧 UI Components - Các thành phần giao diện
    private TextInputEditText edtFullName, edtUserName, edtEmail, edtPhone, edtPassword, edtConfirmPassword;
    private Button btnSignUp;                    // Nút đăng ký
    private TextView tvLoginAccount;             // Link chuyển về trang đăng nhập
    
    // 🔐 Password strength indicator components - Các thành phần hiển thị độ mạnh mật khẩu
    private LinearLayout layoutPasswordStrength;     // Container cho password strength UI
    private TextView tvPasswordStrength;             // Text hiển thị độ mạnh (Weak/Medium/Strong)
    private ProgressBar progressPasswordStrength;    // Progress bar hiển thị độ mạnh
    private TextView tvPasswordRequirements;         // Text hiển thị yêu cầu password
    
    // 🗄️ Data Components - Các thành phần dữ liệu
    private UserRepository userRepository;           // Repository để tương tác với database
    private Handler usernameCheckHandler = new Handler(Looper.getMainLooper());  // Handler cho username check
    private Runnable usernameCheckRunnable;          // Runnable để delay username check

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        // 🚀 Khởi tạo các thành phần
        initializeViews();           // Tìm và gán các view từ layout
        setupClickListeners();       // Thiết lập các event listeners
        
        // 🗄️ Khởi tạo database repository
        userRepository = new UserRepository(this);
    }

    /**
     * 🔍 Khởi tạo các view components từ layout
     * Tìm và gán các view elements vào các biến instance
     * Thực hiện validation để đảm bảo tất cả critical views đều được tìm thấy
     */
    private void initializeViews() {
        // 📝 Input fields - Các trường nhập liệu
        edtFullName = findViewById(R.id.edtFullName);           // Họ và tên
        edtUserName = findViewById(R.id.edtUserName);           // Tên đăng nhập
        edtEmail = findViewById(R.id.edtEmail);                 // Email
        edtPhone = findViewById(R.id.edtPhone);                 // Số điện thoại
        edtPassword = findViewById(R.id.edtPassword);           // Mật khẩu
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword); // Xác nhận mật khẩu
        
        // 🎯 Action buttons và links
        btnSignUp = findViewById(R.id.btnSignUp);               // Nút đăng ký
        tvLoginAccount = findViewById(R.id.tvLoginAccount);     // Link về trang đăng nhập
        
        // 🔐 Password strength indicator components - Các thành phần hiển thị độ mạnh mật khẩu
        layoutPasswordStrength = findViewById(R.id.layoutPasswordStrength);     // Container chính
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);             // Text hiển thị
        progressPasswordStrength = findViewById(R.id.progressPasswordStrength); // Progress bar
        tvPasswordRequirements = findViewById(R.id.tvPasswordRequirements);     // Yêu cầu password
        
        // ✅ Verify critical views are found - Kiểm tra các view quan trọng
        if (edtUserName == null || edtEmail == null || edtPassword == null || 
            edtConfirmPassword == null || btnSignUp == null || tvLoginAccount == null) {
            throw new RuntimeException("Failed to initialize critical views - check layout file");
        }
        
        // 🔤 Setup input filter for full name to prevent numbers - Thiết lập filter cho tên
        setupFullNameInputFilter();
        
        // 📱 Setup input filter for phone to limit to 10 digits - Thiết lập filter cho số điện thoại
        setupPhoneInputFilter();
    }
    
    /**
     * 🔤 Thiết lập input filter cho trường họ tên để ngăn chặn số
     * 
     * Chức năng:
     * - Chỉ cho phép chữ cái, khoảng trắng, dấu gạch ngang và dấu nháy đơn
     * - Tự động loại bỏ các ký tự số và ký tự đặc biệt khác
     * - Đảm bảo tên chỉ chứa các ký tự hợp lệ
     */
    private void setupFullNameInputFilter() {
        if (edtFullName == null) return;
        
        InputFilter[] filters = new InputFilter[1];
        filters[0] = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, 
                                     android.text.Spanned dest, int dstart, int dend) {
                // Allow only letters, spaces, hyphens, and apostrophes
                for (int i = start; i < end; i++) {
                    char c = source.charAt(i);
                    if (!Character.isLetter(c) && c != ' ' && c != '-' && c != '\'') {
                        return ""; // Reject the character
                    }
                }
                return null; // Accept the input
            }
        };
        
        edtFullName.setFilters(filters);
    }

    /**
     * 📱 Thiết lập input filter cho trường số điện thoại để giới hạn 10 số và chỉ cho phép nhập số
     * 
     * Chức năng:
     * - Chỉ cho phép các ký tự số (0-9)
     * - Giới hạn độ dài tối đa là 10 ký tự
     * - Tự động loại bỏ các ký tự khác
     */
    private void setupPhoneInputFilter() {
        if (edtPhone == null) return;

        InputFilter[] filters = new InputFilter[2];
        
        // Filter 1: Only allow digits
        filters[0] = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, 
                                     android.text.Spanned dest, int dstart, int dend) {
                // Allow only digits (0-9)
                for (int i = start; i < end; i++) {
                    char c = source.charAt(i);
                    if (!Character.isDigit(c)) {
                        return ""; // Reject the character
                    }
                }
                return null; // Accept the input
            }
        };
        
        // Filter 2: Limit length to 10 characters
        filters[1] = new InputFilter.LengthFilter(10);
        
        edtPhone.setFilters(filters);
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
        
        // Setup real-time validation for full name
        setupFullNameValidation();
        
        // Setup real-time validation for username
        setupUsernameValidation();
        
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
     * ✅ Setup real-time validation for full name input
     */
    private void setupFullNameValidation() {
        if (edtFullName == null) return;
        
        edtFullName.addTextChangedListener(new TextWatcher() {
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
                String fullName = s.toString().trim();
                
                // Clear error if field is empty (optional field)
                if (fullName.isEmpty()) {
                    clearFieldError(edtFullName);
                    return;
                }
                
                // Validate in real-time
                if (!ValidationUtils.isValidName(fullName)) {
                    setFieldError(edtFullName, "Full name must contain only letters, spaces, hyphens, and apostrophes");
                } else {
                    clearFieldError(edtFullName);
                }
            }
        });
    }
    
    /**
     * ✅ Setup real-time validation for username input
     */
    private void setupUsernameValidation() {
        if (edtUserName == null) return;
        
        edtUserName.addTextChangedListener(new TextWatcher() {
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
                String username = s.toString().trim();
                
                // Clear error if field is empty
                if (username.isEmpty()) {
                    clearFieldError(edtUserName);
                    return;
                }
                
                // Validate format first
                if (!ValidationUtils.isValidUsername(username)) {
                    setFieldError(edtUserName, "Username must be 3-20 characters, alphanumeric and underscore only");
                    return;
                }
                
                // Only check if username is at least 3 characters
                if (username.length() >= 3) {
                    // Show checking status
                    setFieldError(edtUserName, "Checking username availability...");
                    
                    // Check for duplicate username in background
                    checkUsernameAvailability(username);
                } else {
                    clearFieldError(edtUserName);
                }
            }
        });
    }
    
    /**
     * ✅ Check username availability in background thread with delay
     */
    private void checkUsernameAvailability(String username) {
        if (userRepository == null) return;
        
        // Cancel previous check
        if (usernameCheckRunnable != null) {
            usernameCheckHandler.removeCallbacks(usernameCheckRunnable);
        }
        
        // Create new check with delay
        usernameCheckRunnable = new Runnable() {
            @Override
            public void run() {
                performUsernameCheck(username);
            }
        };
        
        // Delay check by 500ms to avoid too many database calls
        usernameCheckHandler.postDelayed(usernameCheckRunnable, 500);
    }
    
    /**
     * ✅ Perform actual username availability check
     */
    private void performUsernameCheck(String username) {
        new Thread(() -> {
            try {
                userRepository.open();
                boolean exists = userRepository.isUsernameExists(username);
                
                runOnUiThread(() -> {
                    if (exists) {
                        setFieldError(edtUserName, "Username already exists");
                    } else {
                        // Show success message briefly
                        setFieldError(edtUserName, "✓ Username available");
                        // Clear error after 2 seconds
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            clearFieldError(edtUserName);
                        }, 2000);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error checking username availability", e);
            } finally {
                userRepository.close();
            }
        }).start();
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
        if (!fullName.isEmpty()) {
            if (!ValidationUtils.isValidName(fullName)) {
                setFieldError(edtFullName, "Full name must contain only letters, spaces, hyphens, and apostrophes");
                isValid = false;
            }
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
            setFieldError(edtPhone, "Phone number must be exactly 10 digits");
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
        
        // Clean up username check handler
        if (usernameCheckHandler != null && usernameCheckRunnable != null) {
            usernameCheckHandler.removeCallbacks(usernameCheckRunnable);
        }
        
        if (userRepository != null) {
            userRepository.close();
        }
    }


}
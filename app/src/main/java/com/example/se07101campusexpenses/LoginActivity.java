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

/**
 * 🔐 LOGIN ACTIVITY
 * 
 * Màn hình đăng nhập chính của ứng dụng. Xử lý việc xác thực user và quản lý session.
 * 
 * Chức năng chính:
 * - Đăng nhập bằng username/email và password
 * - Hỗ trợ "Remember Me" để lưu thông tin đăng nhập
 * - Validation real-time cho input fields
 * - Xử lý đăng nhập trong background thread
 * - Chuyển hướng đến RegisterActivity nếu chưa có tài khoản
 * - Lưu session user vào SharedPreferences
 * 
 * Flow hoạt động:
 * 1. User nhập username/email và password
 * 2. Validate input fields
 * 3. Hiển thị loading và thực hiện authentication trong background
 * 4. Kiểm tra credentials trong database
 * 5. Lưu session nếu thành công và chuyển đến MenuActivity
 * 6. Hiển thị lỗi nếu thất bại
 */
public class LoginActivity extends AppCompatActivity {
    
    private static final String TAG = "LoginActivity";
    
    // 🔧 UI Components - Các thành phần giao diện
    private TextInputLayout tilUsername, tilPassword;        // Layout containers cho input fields
    private TextInputEditText edtUsername, edtPassword;      // Input fields cho username và password
    private Button btnLogin;                                  // Nút đăng nhập
    private TextView tvRegister;                             // Link chuyển đến trang đăng ký
    private CheckBox cbRememberMe;                           // Checkbox "Remember Me"
    private ProgressBar progressBar;                         // Progress bar hiển thị khi đang đăng nhập
    
    // 🗄️ Data Components - Các thành phần dữ liệu
    private UserRepository userRepository;                   // Repository để tương tác với database
    private PreferenceManager preferenceManager;             // Manager để lưu trữ session và preferences

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 🚀 Khởi tạo các thành phần
        initializeViews();           // Tìm và gán các view từ layout
        initializeRepositories();    // Khởi tạo database repositories
        setupClickListeners();       // Thiết lập các event listeners
        setupBackPressedCallback();  // Xử lý nút back
        loadSavedCredentials();      // Tải thông tin đăng nhập đã lưu (nếu có)
        
        // Debug code removed for production
    }

    /**
     * 🔍 Khởi tạo các view components từ layout
     * Tìm và gán các view elements vào các biến instance
     */
    private void initializeViews() {
        tilUsername = findViewById(R.id.til_username);           // TextInputLayout cho username
        tilPassword = findViewById(R.id.til_password);           // TextInputLayout cho password
        edtUsername = findViewById(R.id.edt_username);           // EditText cho username
        edtPassword = findViewById(R.id.edt_password);           // EditText cho password
        btnLogin = findViewById(R.id.btn_login);                 // Button đăng nhập
        tvRegister = findViewById(R.id.tv_register);             // TextView link đăng ký
        // tvForgotPassword = findViewById(R.id.tv_forgot_password); // Removed - forgot password feature removed
        cbRememberMe = findViewById(R.id.cb_remember_me);        // CheckBox "Remember Me"
        progressBar = findViewById(R.id.progress_bar);           // ProgressBar loading
    }

    /**
     * 🗄️ Khởi tạo các repository và manager
     * Tạo instances của UserRepository và PreferenceManager để xử lý dữ liệu
     */
    private void initializeRepositories() {
        userRepository = new UserRepository(this);              // Repository để tương tác với user table
        preferenceManager = new PreferenceManager(this);        // Manager để lưu trữ session
    }

    /**
     * 🎯 Thiết lập các click listeners cho các button và link
     * Xử lý các sự kiện click từ user
     */
    private void setupClickListeners() {
        // 🔐 Nút đăng nhập - gọi method performLogin()
        btnLogin.setOnClickListener(v -> performLogin());
        
        // 📝 Link đăng ký - chuyển đến RegisterActivity
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        
        // 🔑 Link quên mật khẩu (đã bị remove)
        // tvForgotPassword.setOnClickListener(v -> {
        //     Intent intent = new Intent(LoginActivity.this, ResetPasswordActivity.class);
        //     startActivity(intent);
        //     overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        // }); // Removed - forgot password feature removed
    }
    
    /**
     * ⬅️ Xử lý nút back
     * Khi user nhấn back ở màn hình login, sẽ thoát khỏi app
     */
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

    /**
     * 💾 Tải thông tin đăng nhập đã lưu trước đó
     * 
     * Chức năng:
     * 1. Kiểm tra xem user có chọn "Remember Me" không
     * 2. Nếu có, tự động điền username vào field
     * 3. Kiểm tra xem có phải đang từ RegisterActivity chuyển về không
     * 4. Nếu có, điền username đã đăng ký và focus vào password field
     */
    private void loadSavedCredentials() {
        // 🔄 Kiểm tra "Remember Me" và tải username đã lưu
        if (preferenceManager != null && preferenceManager.getBoolean("remember_me", false)) {
            String savedUsername = preferenceManager.getString("saved_username", "");
            if (!savedUsername.isEmpty() && edtUsername != null) {
                edtUsername.setText(savedUsername);              // Điền username đã lưu
                if (cbRememberMe != null) {
                    cbRememberMe.setChecked(true);              // Check "Remember Me"
                }
            }
        }
        
        // 📝 Kiểm tra xem có phải đang từ RegisterActivity chuyển về không
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("registered_username")) {
            String registeredUsername = intent.getStringExtra("registered_username");
            if (registeredUsername != null && edtUsername != null) {
                edtUsername.setText(registeredUsername);         // Điền username vừa đăng ký
                if (edtPassword != null) {
                    edtPassword.requestFocus();                 // Focus vào password field
                }
            }
        }
    }

    /**
     * 🔐 Thực hiện quá trình đăng nhập
     * 
     * Flow xử lý:
     * 1. Lấy và validate input từ user
     * 2. Hiển thị loading state
     * 3. Thực hiện authentication trong background thread
     * 4. Thử đăng nhập bằng username trước
     * 5. Nếu thất bại và input giống email, thử đăng nhập bằng email
     * 6. Xử lý kết quả và chuyển hướng
     */
    private void performLogin() {
        // 🔍 Kiểm tra xem form có được khởi tạo đúng không
        if (edtUsername == null || edtPassword == null) {
            showError("Login form not properly initialized");
            return;
        }
        
        // 📝 Lấy input từ user và trim whitespace
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        Log.d(TAG, "Attempting login for: " + username);
        
        // Debug code removed for production

        // 🧹 Xóa các lỗi validation trước đó
        if (tilUsername != null) {
            tilUsername.setError(null);
        }
        if (tilPassword != null) {
            tilPassword.setError(null);
        }

        // ✅ Validate input trước khi xử lý
        if (!validateInputs(username, password)) {
            return;
        }

        // ⏳ Hiển thị loading state
        showLoading(true);

        // 🔄 Thực hiện đăng nhập trong background thread để không block UI
        new Thread(() -> {
            try {
                // 🔓 Mở kết nối database
                if (userRepository != null) {
                    userRepository.open();
                }
                UserModel user = null;
                
                // 🔍 Thử đăng nhập bằng username trước
                if (userRepository != null) {
                    user = userRepository.getInfoUsername(username, password);
                    Log.d(TAG, "Username login result: " + (user != null ? user.getId() : "null"));
                    
                    // 🔄 Nếu đăng nhập bằng username thất bại và input giống email, thử đăng nhập bằng email
                    if ((user == null || user.getId() <= 0) && ValidationUtils.isValidEmail(username)) {
                        Log.d(TAG, "Trying email login for: " + username);
                        // Tìm user theo email trước
                        UserModel emailUser = userRepository.getUserByEmail(username);
                        if (emailUser != null) {
                            Log.d(TAG, "Found user by email, trying authentication with username: " + emailUser.getUsername());
                            // Thử authenticate với username của user đó
                            user = userRepository.getInfoUsername(emailUser.getUsername(), password);
                        }
                    }
                }
                
                // 🎯 Xử lý kết quả trên UI thread
                final UserModel finalUser = user;
                runOnUiThread(() -> {
                    showLoading(false);
                    handleLoginResult(finalUser, username);
                });
                
            } catch (Exception e) {
                // ❌ Xử lý lỗi
                Log.e(TAG, "Login error", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError(getString(R.string.login_failed));
                });
            } finally {
                // 🔒 Đóng kết nối database
                if (userRepository != null) {
                    userRepository.close();
                }
            }
        }).start();
    }

    /**
     * ✅ Validate input fields trước khi xử lý đăng nhập
     * 
     * Kiểm tra:
     * 1. Username/email không được rỗng
     * 2. Username phải hợp lệ hoặc email phải đúng format
     * 3. Password không được rỗng và có độ dài tối thiểu
     * 
     * @param username Username hoặc email từ user
     * @param password Password từ user
     * @return true nếu tất cả input hợp lệ, false nếu có lỗi
     */
    private boolean validateInputs(String username, String password) {
        boolean isValid = true;

        // 🔍 Validate username hoặc email
        if (TextUtils.isEmpty(username)) {
            if (tilUsername != null) {
                tilUsername.setError(getString(R.string.username_email_required));
            }
            isValid = false;
        } else {
            // Kiểm tra xem input có phải là username hợp lệ HOẶC email hợp lệ không
            boolean isValidUsername = ValidationUtils.isValidUsername(username);
            boolean isValidEmail = ValidationUtils.isValidEmail(username);
            
            if (!isValidUsername && !isValidEmail) {
                if (tilUsername != null) {
                    tilUsername.setError(getString(R.string.invalid_username_email));
                }
                isValid = false;
            }
        }

        // 🔐 Validate password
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

    /**
     * 🎯 Xử lý kết quả đăng nhập
     * 
     * Nếu đăng nhập thành công:
     * 1. Lưu session user
     * 2. Lưu credentials nếu user chọn "Remember Me"
     * 3. Hiển thị thông báo chào mừng
     * 4. Chuyển đến MenuActivity
     * 
     * Nếu đăng nhập thất bại:
     * 1. Hiển thị thông báo lỗi
     * 2. Xóa password field và focus vào đó
     * 
     * @param user UserModel object nếu đăng nhập thành công, null nếu thất bại
     * @param username Username mà user đã nhập
     */
    private void handleLoginResult(UserModel user, String username) {
        if (user != null && user.getId() > 0) {
            // ✅ Đăng nhập thành công
            Log.d(TAG, "Login successful for user: " + user.getUsername());
            saveUserSession(user);                    // Lưu session user
            saveCredentialsIfNeeded(username);        // Lưu credentials nếu cần
            
            // 👤 Lấy tên hiển thị cho thông báo chào mừng
            String displayName = user.getFullName();
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = user.getUsername();
            }
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = "User";
            }
            
            // 🎉 Hiển thị thông báo chào mừng
            showSuccess(getString(R.string.welcome_back, displayName));
            
            // 🚀 Chuyển đến màn hình chính
            Intent intent = new Intent(LoginActivity.this, MenuActivity.class);
            intent.putExtra("user_id", user.getId());
            intent.putExtra("username", user.getUsername());
            startActivity(intent);
            finish();
            
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            
        } else {
            // ❌ Đăng nhập thất bại
            Log.d(TAG, "Login failed for: " + username);
            showError(getString(R.string.invalid_credentials));
            
            // 🧹 Xóa password field và focus vào đó
            if (edtPassword != null) {
                edtPassword.setText("");
                edtPassword.requestFocus();
            }
        }
    }

    /**
     * 💾 Lưu session user vào SharedPreferences
     * 
     * Lưu trữ:
     * - User ID
     * - Username
     * - Email
     * - Full name (nếu có)
     * 
     * @param user UserModel object chứa thông tin user
     */
    private void saveUserSession(UserModel user) {
        if (preferenceManager != null && user != null) {
            // 🔐 Lưu thông tin session cơ bản
            preferenceManager.setUserSession(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
            
            // 👤 Lưu full name nếu có
            if (user.getFullName() != null && !user.getFullName().isEmpty()) {
                preferenceManager.putString("user_full_name", user.getFullName());
            }
        }
    }

    /**
     * 💾 Lưu credentials nếu user chọn "Remember Me"
     * 
     * Nếu user check "Remember Me":
     * - Lưu trạng thái remember_me = true
     * - Lưu username để tự động điền lần sau
     * 
     * Nếu user không check:
     * - Xóa trạng thái remember_me
     * - Xóa username đã lưu
     * 
     * @param username Username để lưu (nếu user chọn Remember Me)
     */
    private void saveCredentialsIfNeeded(String username) {
        if (cbRememberMe != null && preferenceManager != null) {
            if (cbRememberMe.isChecked()) {
                // 💾 Lưu thông tin đăng nhập
                preferenceManager.putBoolean("remember_me", true);
                preferenceManager.putString("saved_username", username);
            } else {
                // 🗑️ Xóa thông tin đăng nhập đã lưu
                preferenceManager.putBoolean("remember_me", false);
                preferenceManager.remove("saved_username");
            }
        }
    }

    /**
     * ⏳ Hiển thị/ẩn loading state
     * 
     * Khi show = true:
     * - Hiển thị progress bar
     * - Disable nút login
     * - Thay đổi text nút thành "Logging in..."
     * 
     * Khi show = false:
     * - Ẩn progress bar
     * - Enable nút login
     * - Thay đổi text nút thành "Login"
     * 
     * @param show true để hiển thị loading, false để ẩn
     */
    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        
        if (btnLogin != null) {
            btnLogin.setEnabled(!show);
            btnLogin.setText(getString(show ? R.string.logging_in : R.string.login));
        }
    }

    /**
     * ✅ Hiển thị thông báo thành công
     * 
     * @param message Message cần hiển thị
     */
    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * ❌ Hiển thị thông báo lỗi
     * 
     * @param message Message lỗi cần hiển thị
     */
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 🔒 Đóng kết nối database khi activity bị destroy
        if (userRepository != null) {
            userRepository.close();
        }
    }


}
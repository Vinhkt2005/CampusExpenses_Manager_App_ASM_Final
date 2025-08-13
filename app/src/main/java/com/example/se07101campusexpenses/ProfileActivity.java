package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.example.se07101campusexpenses.utils.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * 👤 PROFILE ACTIVITY
 * 
 * Màn hình hiển thị và quản lý thông tin profile của user. Hiển thị đầy đủ thông tin cá nhân,
 * thống kê chi tiêu, thông tin học tập và các tùy chọn cài đặt tài khoản.
 * 
 * Chức năng chính:
 * - Hiển thị thông tin cá nhân đầy đủ (tên, email, phone, ngày sinh, giới tính)
 * - Thống kê chi tiêu và budget (tổng chi tiêu, số giao dịch, budget hiện tại)
 * - Thông tin học tập (trường, ngành, năm học, campus)
 * - Trạng thái tài khoản (ngày tạo, lần đăng nhập cuối)
 * - Các tùy chọn cài đặt (chỉnh sửa profile, đổi mật khẩu, cài đặt riêng tư)
 * - Xác thực email và phone (verified status)
 * 
 * Data sources:
 * - UserModel: Thông tin cơ bản và profile
 * - ExpenseRepository: Thống kê chi tiêu
 * - BudgetRepository: Thống kê budget
 * - PreferenceManager: Session và preferences
 * 
 * UI Sections:
 * 1. Profile Header: Avatar, tên, username, thông tin sinh viên
 * 2. Quick Stats: Tổng chi tiêu, số giao dịch, ngày tham gia
 * 3. Personal Info: Email, phone, ngày sinh, giới tính
 * 4. Academic Info: Trường, ngành, năm học, campus
 * 5. Account Status: Ngày tạo tài khoản, lần đăng nhập cuối
 * 6. Settings: Các tùy chọn cài đặt tài khoản
 */
public class ProfileActivity extends AppCompatActivity {
    
    private static final String TAG = "ProfileActivity";
    
    // 🔧 UI Components - Profile Header - Các thành phần header profile
    private ImageView ivProfileAvatar;           // Avatar của user
    private TextView tvProfileName;              // Tên đầy đủ
    private TextView tvProfileUsername;          // Username
    private TextView tvProfileStudentInfo;       // Thông tin sinh viên (nếu có)
    
    // 📊 UI Components - Quick Stats - Các thành phần thống kê nhanh
    private TextView tvTotalExpenses;            // Tổng chi tiêu
    private TextView tvTotalBudgets;             // Tổng budget
    private TextView tvMemberSince;              // Ngày tham gia
    
    // 👤 UI Components - Personal Information - Thông tin cá nhân
    private TextView tvProfileEmail;             // Email
    private TextView tvProfilePhone;             // Số điện thoại
    private TextView tvProfileDateOfBirth;       // Ngày sinh
    private TextView tvProfileGender;            // Giới tính
    private ImageView ivEmailVerified;           // Icon xác thực email
    private ImageView ivPhoneVerified;           // Icon xác thực phone
    
    // 🎓 UI Components - Academic Information - Thông tin học tập
    private TextView tvProfileUniversity;        // Trường đại học
    private TextView tvProfileMajor;             // Ngành học
    private TextView tvProfileYearOfStudy;       // Năm học
    private TextView tvProfileCampus;            // Campus
    
    // 🔐 UI Components - Account Status - Trạng thái tài khoản
    private TextView tvAccountCreated;           // Ngày tạo tài khoản
    private TextView tvLastLogin;                // Lần đăng nhập cuối
    
    // ⚙️ UI Components - Settings - Các tùy chọn cài đặt
    private LinearLayout layoutEditProfile;      // Chỉnh sửa profile
    private LinearLayout layoutChangePassword;   // Đổi mật khẩu
    private LinearLayout layoutPrivacySettings;  // Cài đặt riêng tư
    
    // 🗄️ Data Components - Các thành phần dữ liệu
    private UserRepository userRepository;       // Repository cho user data
    private ExpenseRepository expenseRepository; // Repository cho expense data
    private BudgetRepository budgetRepository;   // Repository cho budget data
    private PreferenceManager preferenceManager; // Manager cho session và preferences
    
    // 👤 User session - Thông tin session user
    private int userId = -1;                     // ID của user hiện tại
    private UserModel currentUser;               // UserModel object của user hiện tại

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        
        // 🚀 Khởi tạo các thành phần
        initViews();                 // Tìm và gán các view từ layout
        setupToolbar();              // Thiết lập toolbar
        setupBackPressedCallback();  // Xử lý nút back
        initData();                  // Khởi tạo repositories và lấy user ID
        setupClickListeners();       // Thiết lập các event listeners
        loadUserProfile();           // Tải và hiển thị thông tin profile
    }

    /**
     * 🔍 Khởi tạo các view components từ layout
     * Tìm và gán tất cả các view elements vào các biến instance
     * Được tổ chức theo từng section để dễ quản lý
     */
    private void initViews() {
        // 👤 Profile Header - Header chính của profile
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfileStudentInfo = findViewById(R.id.tvProfileStudentInfo);
        
        // 📊 Quick Stats - Thống kê nhanh
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvTotalBudgets = findViewById(R.id.tvTotalBudgets);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        
        // 👤 Personal Information - Thông tin cá nhân
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfilePhone = findViewById(R.id.tvProfilePhone);
        tvProfileDateOfBirth = findViewById(R.id.tvProfileDateOfBirth);
        tvProfileGender = findViewById(R.id.tvProfileGender);
        ivEmailVerified = findViewById(R.id.ivEmailVerified);
        ivPhoneVerified = findViewById(R.id.ivPhoneVerified);
        
        // 🎓 Academic Information - Thông tin học tập
        tvProfileUniversity = findViewById(R.id.tvProfileUniversity);
        tvProfileMajor = findViewById(R.id.tvProfileMajor);
        tvProfileYearOfStudy = findViewById(R.id.tvProfileYearOfStudy);
        tvProfileCampus = findViewById(R.id.tvProfileCampus);
        
        // 🔐 Account Status - Trạng thái tài khoản
        tvAccountCreated = findViewById(R.id.tvAccountCreated);
        tvLastLogin = findViewById(R.id.tvLastLogin);
        
        // ⚙️ Settings - Các tùy chọn cài đặt
        layoutEditProfile = findViewById(R.id.layoutEditProfile);
        layoutChangePassword = findViewById(R.id.layoutChangePassword);
        layoutPrivacySettings = findViewById(R.id.layoutPrivacySettings);
        
        // Verify critical views are found
        if (tvProfileName == null || tvProfileEmail == null) {
            Log.w(TAG, "Some critical views not found - check layout file");
        }
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Profile");
            }
        }
    }
    
    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void initData() {
        try {
            preferenceManager = new PreferenceManager(this);
            userId = preferenceManager.getUserId();
            
            Log.d(TAG, "Current user ID: " + userId);
            
            if (userId <= 0) {
                Log.e(TAG, "Invalid user ID: " + userId);
                showError("Please login again");
                finish();
                return;
            }
            
            // Initialize repositories
            userRepository = new UserRepository(this);
            expenseRepository = new ExpenseRepository(this);
            budgetRepository = new BudgetRepository(this);
            
        } catch (Exception e) {
            Log.e(TAG, "Error initializing repositories", e);
            showError("Error initializing profile");
        }
    }

    private void setupClickListeners() {
        // Edit Profile
        if (layoutEditProfile != null) {
            layoutEditProfile.setOnClickListener(v -> {
                // TODO: Open EditProfileActivity
                Toast.makeText(this, "Edit Profile - Coming Soon", Toast.LENGTH_SHORT).show();
            });
        }
        
        // Change Password
        if (layoutChangePassword != null) {
            layoutChangePassword.setOnClickListener(v -> {
                // TODO: Open ChangePasswordActivity or Dialog
                Toast.makeText(this, "Change Password - Coming Soon", Toast.LENGTH_SHORT).show();
            });
        }
        
        // Privacy Settings
        if (layoutPrivacySettings != null) {
            layoutPrivacySettings.setOnClickListener(v -> {
                // TODO: Open PrivacySettingsActivity
                Toast.makeText(this, "Privacy Settings - Coming Soon", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void loadUserProfile() {
        if (userRepository == null) {
            Log.e(TAG, "UserRepository is null");
            showError("Error loading profile");
            return;
        }
        
        try {
            userRepository.open();
            
            // ✅ Load user data from database
            currentUser = userRepository.getUserById(userId);
            
            if (currentUser == null) {
                Log.e(TAG, "User not found for ID: " + userId);
                showError("User profile not found");
                finish();
                return;
            }
            
            Log.d(TAG, "User profile loaded: " + currentUser.getUsername());
            
            // Update UI with user data
            updateProfileHeader();
            updatePersonalInformation();
            updateAcademicInformation();
            updateAccountStatus();
            loadUserStatistics();
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading user profile", e);
            showError("Error loading profile data");
        } finally {
            if (userRepository != null) {
                userRepository.close();
            }
        }
    }
    
    private void updateProfileHeader() {
        if (currentUser == null) return;
        
        try {
            // Profile Name
            String displayName = currentUser.getFullName();
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = currentUser.getFirstName() + " " + currentUser.getLastName();
            }
            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = currentUser.getUsername();
            }
            
            if (tvProfileName != null) {
                tvProfileName.setText(displayName);
            }
            
            // Username
            if (tvProfileUsername != null) {
                tvProfileUsername.setText("@" + currentUser.getUsername());
            }
            
            // Student Info
            if (tvProfileStudentInfo != null) {
                StringBuilder studentInfo = new StringBuilder();
                
                if (currentUser.getStudentId() != null && !currentUser.getStudentId().isEmpty()) {
                    studentInfo.append("Student ID: ").append(currentUser.getStudentId());
                }
                
                if (currentUser.getUniversity() != null && !currentUser.getUniversity().isEmpty()) {
                    if (studentInfo.length() > 0) {
                        studentInfo.append(" • ");
                    }
                    studentInfo.append(currentUser.getUniversity());
                }
                
                if (studentInfo.length() == 0) {
                    studentInfo.append("Student Profile");
                }
                
                tvProfileStudentInfo.setText(studentInfo.toString());
            }
            
            // TODO: Load avatar from avatarPath if available
            // For now, keep default avatar
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating profile header", e);
        }
    }
    
    private void updatePersonalInformation() {
        if (currentUser == null) return;
        
        try {
            // Email
            if (tvProfileEmail != null) {
                String email = currentUser.getEmail();
                tvProfileEmail.setText(email != null ? email : "Not provided");
            }
            
            // Email verification status
            if (ivEmailVerified != null) {
                ivEmailVerified.setVisibility(currentUser.isEmailVerified() ? View.VISIBLE : View.GONE);
            }
            
            // Phone
            if (tvProfilePhone != null) {
                String phone = currentUser.getPhone();
                tvProfilePhone.setText(phone != null ? phone : "Not provided");
            }
            
            // Phone verification status
            if (ivPhoneVerified != null) {
                ivPhoneVerified.setVisibility(currentUser.isPhoneVerified() ? View.VISIBLE : View.GONE);
            }
            
            // Date of Birth
            if (tvProfileDateOfBirth != null) {
                Date dateOfBirth = currentUser.getDateOfBirth();
                if (dateOfBirth != null) {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
                    tvProfileDateOfBirth.setText(dateFormat.format(dateOfBirth));
                } else {
                    tvProfileDateOfBirth.setText("Not provided");
                }
            }
            
            // Gender
            if (tvProfileGender != null) {
                String gender = currentUser.getGender();
                tvProfileGender.setText(gender != null ? gender : "Not specified");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating personal information", e);
        }
    }
    
    private void updateAcademicInformation() {
        if (currentUser == null) return;
        
        try {
            // University
            if (tvProfileUniversity != null) {
                String university = currentUser.getUniversity();
                tvProfileUniversity.setText(university != null ? university : "Not provided");
            }
            
            // Major
            if (tvProfileMajor != null) {
                String major = currentUser.getMajor();
                tvProfileMajor.setText(major != null ? major : "Not provided");
            }
            
            // Year of Study
            if (tvProfileYearOfStudy != null) {
                int yearOfStudy = currentUser.getYearOfStudy();
                if (yearOfStudy > 0) {
                    String yearText = getYearOfStudyText(yearOfStudy);
                    tvProfileYearOfStudy.setText(yearText);
                } else {
                    tvProfileYearOfStudy.setText("Not provided");
                }
            }
            
            // Campus
            if (tvProfileCampus != null) {
                String campus = currentUser.getCampus();
                tvProfileCampus.setText(campus != null ? campus : "Not provided");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating academic information", e);
        }
    }
    
    private void updateAccountStatus() {
        if (currentUser == null) return;
        
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
            SimpleDateFormat dateTimeFormat = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
            
            // Account Created
            if (tvAccountCreated != null) {
                Date createdAt = currentUser.getCreatedAt();
                if (createdAt != null) {
                    tvAccountCreated.setText(dateFormat.format(createdAt));
                } else {
                    tvAccountCreated.setText("Unknown");
                }
            }
            
            // Last Login
            if (tvLastLogin != null) {
                Date lastLoginAt = currentUser.getLastLoginAt();
                if (lastLoginAt != null) {
                    // Check if it's today
                    Calendar today = Calendar.getInstance();
                    Calendar loginDate = Calendar.getInstance();
                    loginDate.setTime(lastLoginAt);
                    
                    if (today.get(Calendar.YEAR) == loginDate.get(Calendar.YEAR) &&
                        today.get(Calendar.DAY_OF_YEAR) == loginDate.get(Calendar.DAY_OF_YEAR)) {
                        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                        tvLastLogin.setText("Today at " + timeFormat.format(lastLoginAt));
                    } else {
                        tvLastLogin.setText(dateTimeFormat.format(lastLoginAt));
                    }
                } else {
                    tvLastLogin.setText("Unknown");
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating account status", e);
        }
    }
    
    private void loadUserStatistics() {
        try {
            // ✅ Load user-specific statistics
            
            // Total Expenses
            if (tvTotalExpenses != null && expenseRepository != null) {
                try {
                    double totalExpenses = expenseRepository.getTotalExpensesByUserId(userId);
                    tvTotalExpenses.setText(formatCompactAmount(totalExpenses));
                } catch (Exception e) {
                    Log.w(TAG, "Error loading total expenses", e);
                    tvTotalExpenses.setText("0");
                }
            }
            
            // Total Active Budgets
            if (tvTotalBudgets != null && budgetRepository != null) {
                try {
                    int activeBudgets = budgetRepository.getActiveBudgets(userId).size();
                    tvTotalBudgets.setText(String.valueOf(activeBudgets));
                } catch (Exception e) {
                    Log.w(TAG, "Error loading active budgets", e);
                    tvTotalBudgets.setText("0");
                }
            }
            
            // Member Since
            if (tvMemberSince != null && currentUser != null) {
                Date createdAt = currentUser.getCreatedAt();
                if (createdAt != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(createdAt);
                    int year = calendar.get(Calendar.YEAR);
                    tvMemberSince.setText(String.valueOf(year));
                } else {
                    tvMemberSince.setText("2024");
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading user statistics", e);
        }
    }
    
    /**
     * ✅ Format amount in compact form
     */
    private String formatCompactAmount(double amount) {
        if (amount >= 1_000_000_000) {
            return String.format("%.1fB", amount / 1_000_000_000);
        } else if (amount >= 1_000_000) {
            return String.format("%.1fM", amount / 1_000_000);
        } else if (amount >= 1_000) {
            return String.format("%.0fK", amount / 1_000);
        } else {
            return String.format("%.0f", amount);
        }
    }
    
    /**
     * ✅ Convert year number to readable text
     */
    private String getYearOfStudyText(int year) {
        switch (year) {
            case 1: return "1st Year";
            case 2: return "2nd Year";
            case 3: return "3rd Year";
            case 4: return "4th Year";
            case 5: return "5th Year";
            case 6: return "6th Year";
            default: return year + "th Year";
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userRepository != null) {
            userRepository.close();
        }
    }
}

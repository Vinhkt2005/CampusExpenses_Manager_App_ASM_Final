package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 💾 PREFERENCE MANAGER
 * 
 * Utility class để quản lý session user và các preferences của ứng dụng.
 * Sử dụng SharedPreferences để lưu trữ dữ liệu locally trên thiết bị.
 * 
 * Chức năng chính:
 * 
 * 🔐 User Session Management (Quản lý session user):
 * - Lưu trữ thông tin user đã đăng nhập (ID, username, email)
 * - Kiểm tra trạng thái đăng nhập
 * - Xóa session khi logout
 * - Lưu full name của user
 * 
 * 💾 Remember Me Functionality (Chức năng "Nhớ tôi"):
 * - Lưu trạng thái "Remember Me"
 * - Lưu username để tự động điền
 * - Xóa thông tin khi user không chọn "Remember Me"
 * 
 * ⚙️ User Preferences (Tùy chọn cá nhân):
 * - Currency: Đơn vị tiền tệ (VND, USD, EUR...)
 * - Language: Ngôn ngữ (vi, en...)
 * - Notifications: Bật/tắt thông báo
 * - Budget alerts: Bật/tắt cảnh báo budget
 * 
 * 📱 App Settings (Cài đặt ứng dụng):
 * - Onboarding: Đã xem onboarding chưa
 * - Monthly income: Thu nhập hàng tháng
 * - Budget reset: Cài đặt reset budget
 * - Last budget month: Tháng budget cuối
 * 
 * 🔒 Security Features (Tính năng bảo mật):
 * - Session validation
 * - Secure storage với MODE_PRIVATE
 * - Automatic cleanup khi logout
 * 
 * Data persistence:
 * - Sử dụng SharedPreferences với MODE_PRIVATE
 * - File name: "CampusExpensesPrefs"
 * - Tự động persist data giữa các app sessions
 * - Data được lưu trong app's private storage
 * 
 * Usage examples:
 * ```java
 * // Khởi tạo
 * PreferenceManager pm = new PreferenceManager(context);
 * 
 * // Lưu session
 * pm.setUserSession(userId, username, email);
 * 
 * // Kiểm tra đăng nhập
 * if (pm.isLoggedIn()) {
 *     int userId = pm.getUserId();
 * }
 * 
 * // Lưu preferences
 * pm.setCurrency("VND");
 * pm.setLanguage("vi");
 * 
 * // Xóa session khi logout
 * pm.clearUserSession();
 * ```
 */
public class PreferenceManager {
    private static final String PREF_NAME = "CampusExpensesPrefs";
    
    // 🔑 Key constants - Các key cho SharedPreferences
    // Sử dụng constants từ Constants class để tránh hardcode
    private static final String KEY_USER_ID = Constants.PREF_USER_ID;                    // User ID
    private static final String KEY_USERNAME = Constants.PREF_USERNAME;                  // Username
    private static final String KEY_EMAIL = Constants.PREF_EMAIL;                        // Email
    private static final String KEY_IS_LOGGED_IN = Constants.PREF_IS_LOGGED_IN;          // Trạng thái đăng nhập
    private static final String KEY_REMEMBER_ME = Constants.PREF_REMEMBER_ME;            // Remember Me
    private static final String KEY_SAVED_USERNAME = Constants.PREF_SAVED_USERNAME;      // Username đã lưu
    private static final String KEY_CURRENCY = Constants.PREF_CURRENCY;                  // Đơn vị tiền tệ
    private static final String KEY_LANGUAGE = Constants.PREF_LANGUAGE;                  // Ngôn ngữ
    private static final String KEY_NOTIFICATIONS_ENABLED = Constants.PREF_NOTIFICATIONS_ENABLED;  // Thông báo
    private static final String KEY_BUDGET_ALERTS_ENABLED = Constants.PREF_BUDGET_ALERTS_ENABLED;  // Cảnh báo budget
    private static final String KEY_HAS_SEEN_ONBOARDING = Constants.PREF_HAS_SEEN_ONBOARDING;      // Đã xem onboarding
    private static final String KEY_MONTHLY_INCOME = Constants.PREF_MONTHLY_INCOME;              // Thu nhập hàng tháng
    private static final String KEY_LAST_BUDGET_MONTH = Constants.PREF_LAST_BUDGET_MONTH;        // Tháng budget cuối
    private static final String KEY_BUDGET_RESET_ENABLED = Constants.PREF_BUDGET_RESET_ENABLED;  // Reset budget

    // 🗄️ SharedPreferences components - Các thành phần SharedPreferences
    private SharedPreferences sharedPreferences;    // SharedPreferences instance
    private SharedPreferences.Editor editor;        // Editor để thay đổi data

    /**
     * 🚀 Constructor - Khởi tạo PreferenceManager
     * 
     * Tạo SharedPreferences instance với:
     * - File name: "CampusExpensesPrefs"
     * - Mode: MODE_PRIVATE (chỉ app có thể truy cập)
     * 
     * @param context Application context
     * @throws IllegalArgumentException nếu context là null
     */
    public PreferenceManager(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    /**
     * 🔐 Lưu session user vào SharedPreferences
     * 
     * Lưu trữ:
     * - User ID (int)
     * - Username (String)
     * - Email (String)
     * - Trạng thái đăng nhập = true
     * 
     * Validation:
     * - User ID phải > 0
     * - Username không được null hoặc empty
     * - Email không được null hoặc empty
     * 
     * @param userId ID của user (phải > 0)
     * @param username Tên đăng nhập (không được null/empty)
     * @param email Email address (không được null/empty)
     * @throws IllegalArgumentException nếu parameters không hợp lệ
     */
    public void setUserSession(int userId, String username, String email) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        // 💾 Lưu thông tin session
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username.trim());
        editor.putString(KEY_EMAIL, email.trim());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();  // Apply ngay lập tức
    }

    /**
     * 🗑️ Xóa session user khỏi SharedPreferences
     * 
     * Xóa:
     * - User ID
     * - Username
     * - Email
     * - Set trạng thái đăng nhập = false
     * 
     * Được gọi khi:
     * - User logout
     * - Session expired
     * - Clear app data
     */
    public void clearUserSession() {
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USERNAME);
        editor.remove(KEY_EMAIL);
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }

    /**
     * ✅ Kiểm tra xem user có đang đăng nhập không
     * 
     * @return true nếu user đã đăng nhập, false nếu chưa
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * 👤 Lấy User ID của user hiện tại
     * 
     * @return User ID nếu đã đăng nhập, 0 nếu chưa đăng nhập
     */
    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, 0);
    }

    /**
     * 👤 Lấy username của user hiện tại
     * 
     * @return Username nếu đã đăng nhập, empty string nếu chưa
     */
    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    /**
     * 📧 Lấy email của user hiện tại
     * 
     * @return Email nếu đã đăng nhập, empty string nếu chưa
     */
    public String getEmail() {
        return sharedPreferences.getString(KEY_EMAIL, "");
    }

    /**
     * 💾 Thiết lập chức năng "Remember Me"
     * 
     * Nếu remember = true:
     * - Lưu trạng thái remember_me = true
     * - Lưu username để tự động điền lần sau
     * 
     * Nếu remember = false:
     * - Set remember_me = false
     * - Xóa username đã lưu
     * 
     * @param remember true để lưu thông tin, false để xóa
     * @param username Username để lưu (chỉ khi remember = true)
     */
    public void setRememberMe(boolean remember, String username) {
        editor.putBoolean(KEY_REMEMBER_ME, remember);
        if (remember && username != null && !username.trim().isEmpty()) {
            editor.putString(KEY_SAVED_USERNAME, username.trim());
        } else {
            editor.remove(KEY_SAVED_USERNAME);
        }
        editor.apply();
    }

    /**
     * 💾 Kiểm tra trạng thái "Remember Me"
     * 
     * @return true nếu user đã chọn "Remember Me", false nếu chưa
     */
    public boolean getRememberMe() {
        return sharedPreferences.getBoolean(KEY_REMEMBER_ME, false);
    }

    /**
     * 💾 Lấy username đã lưu từ "Remember Me"
     * 
     * @return Username đã lưu, empty string nếu chưa lưu
     */
    public String getSavedUsername() {
        return sharedPreferences.getString(KEY_SAVED_USERNAME, "");
    }

    // App Preferences
    public void setCurrency(String currency) {
        if (currency != null && !currency.trim().isEmpty()) {
            editor.putString(KEY_CURRENCY, currency.trim().toUpperCase());
        } else {
            editor.putString(KEY_CURRENCY, "VND");
        }
        editor.apply();
    }

    public String getCurrency() {
        return sharedPreferences.getString(KEY_CURRENCY, Constants.DEFAULT_CURRENCY);
    }

    public void setLanguage(String language) {
        if (language != null && !language.trim().isEmpty()) {
            editor.putString(KEY_LANGUAGE, language.trim().toLowerCase());
        } else {
            editor.putString(KEY_LANGUAGE, "en");
        }
        editor.apply();
    }

    public String getLanguage() {
        return sharedPreferences.getString(KEY_LANGUAGE, Constants.DEFAULT_LANGUAGE);
    }

    public void setNotificationsEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled);
        editor.apply();
    }

    public boolean isNotificationsEnabled() {
        return sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setBudgetAlertsEnabled(boolean enabled) {
        editor.putBoolean(KEY_BUDGET_ALERTS_ENABLED, enabled);
        editor.apply();
    }

    public boolean isBudgetAlertsEnabled() {
        return sharedPreferences.getBoolean(KEY_BUDGET_ALERTS_ENABLED, true);
    }

    // Generic methods with validation
    public void putString(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }
        editor.putString(key, value);
        editor.apply();
    }

    public String getString(String key, String defaultValue) {
        if (key == null || key.trim().isEmpty()) {
            return defaultValue;
        }
        return sharedPreferences.getString(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }
        editor.putBoolean(key, value);
        editor.apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        if (key == null || key.trim().isEmpty()) {
            return defaultValue;
        }
        return sharedPreferences.getBoolean(key, defaultValue);
    }

    public void putInt(String key, int value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }
        editor.putInt(key, value);
        editor.apply();
    }

    public int getInt(String key, int defaultValue) {
        if (key == null || key.trim().isEmpty()) {
            return defaultValue;
        }
        return sharedPreferences.getInt(key, defaultValue);
    }

    public void putFloat(String key, float value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }
        editor.putFloat(key, value);
        editor.apply();
    }

    public float getFloat(String key, float defaultValue) {
        if (key == null || key.trim().isEmpty()) {
            return defaultValue;
        }
        return sharedPreferences.getFloat(key, defaultValue);
    }

    public void putLong(String key, long value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null or empty");
        }
        editor.putLong(key, value);
        editor.apply();
    }

    public long getLong(String key, long defaultValue) {
        if (key == null || key.trim().isEmpty()) {
            return defaultValue;
        }
        return sharedPreferences.getLong(key, defaultValue);
    }

    public void remove(String key) {
        if (key != null && !key.trim().isEmpty()) {
            editor.remove(key);
            editor.apply();
        }
    }

    public boolean contains(String key) {
        if (key == null || key.trim().isEmpty()) {
            return false;
        }
        return sharedPreferences.contains(key);
    }

    public void clear() {
        editor.clear();
        editor.apply();
    }

    // Utility methods
    public boolean hasValidSession() {
        return isLoggedIn() && getUserId() > 0 && 
               !getUsername().isEmpty() && !getEmail().isEmpty();
    }

    public void updateLastActivity() {
        putLong("last_activity", System.currentTimeMillis());
    }

    public long getLastActivity() {
        return getLong("last_activity", 0);
    }

    public boolean isSessionExpired(long timeoutMillis) {
        long lastActivity = getLastActivity();
        if (lastActivity == 0) return false;
        
        return (System.currentTimeMillis() - lastActivity) > timeoutMillis;
    }

    // Onboarding Management
    public boolean hasSeenOnboarding() {
        return getBoolean(KEY_HAS_SEEN_ONBOARDING, false);
    }
    
    public void setHasSeenOnboarding(boolean hasSeen) {
        putBoolean(KEY_HAS_SEEN_ONBOARDING, hasSeen);
    }
    
    public void markOnboardingComplete() {
        setHasSeenOnboarding(true);
    }
    
    // ✅ Monthly Income Management
    public double getMonthlyIncome() {
        return Double.longBitsToDouble(sharedPreferences.getLong(KEY_MONTHLY_INCOME, 
            Double.doubleToLongBits(5000000.0))); // Default 5 triệu VND
    }
    
    public void setMonthlyIncome(double income) {
        editor.putLong(KEY_MONTHLY_INCOME, Double.doubleToLongBits(income));
        editor.apply();
    }
    
    // ✅ Monthly Budget Reset Management
    public String getLastBudgetMonth() {
        return sharedPreferences.getString(KEY_LAST_BUDGET_MONTH, "");
    }
    
    public void setLastBudgetMonth(String monthYear) {
        editor.putString(KEY_LAST_BUDGET_MONTH, monthYear);
        editor.apply();
    }
    
    public boolean isBudgetResetEnabled() {
        return sharedPreferences.getBoolean(KEY_BUDGET_RESET_ENABLED, true); // Default enabled
    }
    
    public void setBudgetResetEnabled(boolean enabled) {
        editor.putBoolean(KEY_BUDGET_RESET_ENABLED, enabled);
        editor.apply();
    }
    
    public String getCurrentMonthYear() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        return String.format("%04d-%02d", 
            calendar.get(java.util.Calendar.YEAR), 
            calendar.get(java.util.Calendar.MONTH) + 1);
    }
    
    public boolean isNewMonth() {
        String currentMonth = getCurrentMonthYear();
        String lastMonth = getLastBudgetMonth();
        return !currentMonth.equals(lastMonth);
    }

    // Backup preferences to string (for export)
    public String exportPreferences() {
        StringBuilder sb = new StringBuilder();
        sb.append("user_id=").append(getUserId()).append("\n");
        sb.append("username=").append(getUsername()).append("\n");
        sb.append("email=").append(getEmail()).append("\n");
        sb.append("currency=").append(getCurrency()).append("\n");
        sb.append("language=").append(getLanguage()).append("\n");
        sb.append("notifications_enabled=").append(isNotificationsEnabled()).append("\n");
        sb.append("budget_alerts_enabled=").append(isBudgetAlertsEnabled()).append("\n");
        sb.append("has_seen_onboarding=").append(hasSeenOnboarding()).append("\n");
        sb.append("monthly_income=").append(getMonthlyIncome()).append("\n");
        return sb.toString();
    }
}
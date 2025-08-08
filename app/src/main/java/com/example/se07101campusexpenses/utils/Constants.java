package com.example.se07101campusexpenses.utils;

/**
 * ✅ CONSTANTS CLASS
 * Centralized constants to avoid magic numbers and hardcoded values
 * 
 * This class contains all the constants used throughout the application
 * to improve maintainability and reduce errors from hardcoded values.
 */
public final class Constants {
    
    // Private constructor to prevent instantiation
    private Constants() {
        throw new AssertionError("Constants class should not be instantiated");
    }
    
    // ========== CURRENCY CONSTANTS ==========
    public static final String DEFAULT_CURRENCY = "VND";
    public static final String CURRENCY_USD = "USD";
    public static final String CURRENCY_EUR = "EUR";
    public static final String CURRENCY_JPY = "JPY";
    
    // ========== LANGUAGE CONSTANTS ==========
    public static final String DEFAULT_LANGUAGE = "vi";
    public static final String LANGUAGE_ENGLISH = "en";
    public static final String LANGUAGE_VIETNAMESE = "vi";
    
    // ========== BUDGET CONSTANTS ==========
    public static final int DEFAULT_ALERT_THRESHOLD = 80;
    public static final int MIN_ALERT_THRESHOLD = 0;
    public static final int MAX_ALERT_THRESHOLD = 100;
    public static final int DEFAULT_PRIORITY = 3;
    public static final int MIN_PRIORITY = 1;
    public static final int MAX_PRIORITY = 5;
    
    // Budget Status
    public static final String BUDGET_STATUS_ACTIVE = "ACTIVE";
    public static final String BUDGET_STATUS_PAUSED = "PAUSED";
    public static final String BUDGET_STATUS_COMPLETED = "COMPLETED";
    public static final String BUDGET_STATUS_EXCEEDED = "EXCEEDED";
    
    // Budget Period
    public static final String BUDGET_PERIOD_DAILY = "DAILY";
    public static final String BUDGET_PERIOD_WEEKLY = "WEEKLY";
    public static final String BUDGET_PERIOD_MONTHLY = "MONTHLY";
    public static final String BUDGET_PERIOD_YEARLY = "YEARLY";
    public static final String DEFAULT_BUDGET_PERIOD = BUDGET_PERIOD_MONTHLY;
    
    // ========== EXPENSE CONSTANTS ==========
    public static final double MAX_EXPENSE_AMOUNT = 999999999.99;
    public static final double MIN_EXPENSE_AMOUNT = 0.01;
    
    // Expense Status
    public static final String EXPENSE_STATUS_PENDING = "PENDING";
    public static final String EXPENSE_STATUS_CONFIRMED = "CONFIRMED";
    public static final String EXPENSE_STATUS_CANCELLED = "CANCELLED";
    public static final String EXPENSE_STATUS_REFUNDED = "REFUNDED";
    public static final String DEFAULT_EXPENSE_STATUS = EXPENSE_STATUS_CONFIRMED;
    
    // Payment Methods
    public static final String PAYMENT_METHOD_CASH = "CASH";
    public static final String PAYMENT_METHOD_CARD = "CARD";
    public static final String PAYMENT_METHOD_BANK_TRANSFER = "BANK_TRANSFER";
    public static final String PAYMENT_METHOD_DIGITAL_WALLET = "DIGITAL_WALLET";
    
    // Recurring Types
    public static final String RECURRING_TYPE_DAILY = "DAILY";
    public static final String RECURRING_TYPE_WEEKLY = "WEEKLY";
    public static final String RECURRING_TYPE_MONTHLY = "MONTHLY";
    public static final String RECURRING_TYPE_YEARLY = "YEARLY";
    
    // ========== CATEGORY CONSTANTS ==========
    public static final String CATEGORY_TYPE_INCOME = "INCOME";
    public static final String CATEGORY_TYPE_EXPENSE = "EXPENSE";
    public static final String CATEGORY_TYPE_BOTH = "BOTH";
    public static final String DEFAULT_CATEGORY_TYPE = CATEGORY_TYPE_EXPENSE;
    
    // ========== NOTIFICATION CONSTANTS ==========
    // Notification Types
    public static final String NOTIFICATION_TYPE_BUDGET_ALERT = "BUDGET_ALERT";
    public static final String NOTIFICATION_TYPE_EXPENSE_REMINDER = "EXPENSE_REMINDER";
    public static final String NOTIFICATION_TYPE_SYSTEM = "SYSTEM";
    public static final String NOTIFICATION_TYPE_PROMOTION = "PROMOTION";
    
    // Notification Priority
    public static final String NOTIFICATION_PRIORITY_LOW = "LOW";
    public static final String NOTIFICATION_PRIORITY_MEDIUM = "MEDIUM";
    public static final String NOTIFICATION_PRIORITY_HIGH = "HIGH";
    public static final String NOTIFICATION_PRIORITY_URGENT = "URGENT";
    public static final String DEFAULT_NOTIFICATION_PRIORITY = NOTIFICATION_PRIORITY_MEDIUM;
    
    // Notification Actions
    public static final String NOTIFICATION_ACTION_OPEN_BUDGET = "OPEN_BUDGET";
    public static final String NOTIFICATION_ACTION_OPEN_EXPENSE = "OPEN_EXPENSE";
    public static final String NOTIFICATION_ACTION_OPEN_SETTINGS = "OPEN_SETTINGS";
    public static final String NOTIFICATION_ACTION_NONE = "NONE";
    public static final String DEFAULT_NOTIFICATION_ACTION = NOTIFICATION_ACTION_NONE;
    
    // ========== USER CONSTANTS ==========
    public static final int USER_ROLE_STUDENT = 0;
    public static final int USER_ROLE_ADMIN = 1;
    public static final int DEFAULT_USER_ROLE = USER_ROLE_STUDENT;
    
    // ========== VALIDATION CONSTANTS ==========
    // Text Length Limits
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_STRONG_PASSWORD_LENGTH = 8;
    public static final int MIN_NAME_LENGTH = 1;
    public static final int MAX_NAME_LENGTH = 50;
    public static final int MIN_BUDGET_NAME_LENGTH = 2;
    public static final int MAX_BUDGET_NAME_LENGTH = 100;
    public static final int MIN_CATEGORY_NAME_LENGTH = 2;
    public static final int MAX_CATEGORY_NAME_LENGTH = 50;
    public static final int MIN_EXPENSE_TITLE_LENGTH = 1;
    public static final int MAX_EXPENSE_TITLE_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 500;
    
    // Phone Number
    public static final int MIN_PHONE_LENGTH = 10;
    public static final int MAX_PHONE_LENGTH = 15;
    
    // ========== DATABASE CONSTANTS ==========
    public static final String DATABASE_NAME = "campus_expenses.db";
    public static final int DATABASE_VERSION = 4;
    
    // ========== UI CONSTANTS ==========
    // Animation Duration
    public static final int SPLASH_DURATION = 3000; // 3 seconds
    public static final int SHORT_ANIMATION_DURATION = 300;
    public static final int MEDIUM_ANIMATION_DURATION = 500;
    public static final int LONG_ANIMATION_DURATION = 1000;
    
    // List Limits
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_RECENT_EXPENSES = 10;
    public static final int MAX_SEARCH_RESULTS = 100;
    
    // ========== DATE FORMAT CONSTANTS ==========
    public static final String DATE_FORMAT_DISPLAY = "MMM dd, yyyy";
    public static final String DATE_FORMAT_SHORT = "MM/dd/yyyy";
    public static final String DATE_FORMAT_FULL = "EEEE, MMMM dd, yyyy";
    public static final String TIME_FORMAT_12H = "hh:mm a";
    public static final String TIME_FORMAT_24H = "HH:mm";
    public static final String DATETIME_FORMAT = "MMM dd, yyyy hh:mm a";
    public static final String DATABASE_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    // ========== SECURITY CONSTANTS ==========
    public static final String HASH_ALGORITHM = "SHA-256";
    public static final int SALT_LENGTH = 16;
    public static final int SESSION_TIMEOUT_HOURS = 24;
    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final int LOCKOUT_DURATION_MINUTES = 15;
    
    // ========== PREFERENCE KEYS ==========
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USERNAME = "username";
    public static final String PREF_EMAIL = "email";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    public static final String PREF_REMEMBER_ME = "remember_me";
    public static final String PREF_SAVED_USERNAME = "saved_username";
    public static final String PREF_CURRENCY = "currency";
    public static final String PREF_LANGUAGE = "language";
    public static final String PREF_NOTIFICATIONS_ENABLED = "notifications_enabled";
    public static final String PREF_BUDGET_ALERTS_ENABLED = "budget_alerts_enabled";
    public static final String PREF_HAS_SEEN_ONBOARDING = "has_seen_onboarding";
    public static final String PREF_MONTHLY_INCOME = "monthly_income";
    public static final String PREF_LAST_ACTIVITY = "last_activity";
    public static final String PREF_LAST_BUDGET_MONTH = "last_budget_month";
    public static final String PREF_BUDGET_RESET_ENABLED = "budget_reset_enabled";
    
    // ========== ERROR MESSAGES ==========
    public static final String ERROR_NETWORK_UNAVAILABLE = "Network is not available";
    public static final String ERROR_DATABASE_CONNECTION = "Database connection failed";
    public static final String ERROR_INVALID_CREDENTIALS = "Invalid username or password";
    public static final String ERROR_USER_NOT_FOUND = "User not found";
    public static final String ERROR_EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String ERROR_USERNAME_ALREADY_EXISTS = "Username already exists";
    public static final String ERROR_INVALID_EMAIL = "Invalid email format";
    public static final String ERROR_WEAK_PASSWORD = "Password is too weak";
    public static final String ERROR_PASSWORDS_DONT_MATCH = "Passwords don't match";
    public static final String ERROR_REQUIRED_FIELD = "This field is required";
    public static final String ERROR_INVALID_AMOUNT = "Invalid amount";
    public static final String ERROR_AMOUNT_TOO_LARGE = "Amount exceeds maximum limit";
    public static final String ERROR_BUDGET_EXCEEDED = "Budget limit exceeded";
    public static final String ERROR_CATEGORY_NOT_FOUND = "Category not found";
    public static final String ERROR_BUDGET_NOT_FOUND = "Budget not found";
    public static final String ERROR_EXPENSE_NOT_FOUND = "Expense not found";
    
    // ========== SUCCESS MESSAGES ==========
    public static final String SUCCESS_LOGIN = "Login successful";
    public static final String SUCCESS_REGISTRATION = "Registration successful";
    public static final String SUCCESS_PASSWORD_CHANGED = "Password changed successfully";
    public static final String SUCCESS_EXPENSE_ADDED = "Expense added successfully";
    public static final String SUCCESS_EXPENSE_UPDATED = "Expense updated successfully";
    public static final String SUCCESS_EXPENSE_DELETED = "Expense deleted successfully";
    public static final String SUCCESS_BUDGET_CREATED = "Budget created successfully";
    public static final String SUCCESS_BUDGET_UPDATED = "Budget updated successfully";
    public static final String SUCCESS_BUDGET_DELETED = "Budget deleted successfully";
    public static final String SUCCESS_CATEGORY_CREATED = "Category created successfully";
    public static final String SUCCESS_SETTINGS_SAVED = "Settings saved successfully";
    
    // ========== REGEX PATTERNS ==========
    public static final String REGEX_USERNAME = "^[a-zA-Z0-9_]+$";
    public static final String REGEX_NAME = "^[a-zA-Z\\s\\-']+$";
    public static final String REGEX_PHONE = "^[\\d\\s\\-\\+\\(\\)]+$";
    public static final String REGEX_HEX_COLOR = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$";
    public static final String REGEX_CURRENCY_CODE = "^[A-Z]{3}$";
    public static final String REGEX_LANGUAGE_CODE = "^[a-z]{2}$";
    
    // ========== DEFAULT COLORS ==========
    public static final String COLOR_PRIMARY = "#2196F3";
    public static final String COLOR_SUCCESS = "#4CAF50";
    public static final String COLOR_WARNING = "#FF9800";
    public static final String COLOR_ERROR = "#F44336";
    public static final String COLOR_INFO = "#2196F3";
    public static final String COLOR_GRAY = "#9E9E9E";
    
    // Category Colors
    public static final String COLOR_FOOD = "#FF5722";
    public static final String COLOR_TRANSPORT = "#2196F3";
    public static final String COLOR_EDUCATION = "#4CAF50";
    public static final String COLOR_ENTERTAINMENT = "#9C27B0";
    public static final String COLOR_HEALTH = "#FF9800";
    public static final String COLOR_SHOPPING = "#E91E63";
    public static final String COLOR_BILLS = "#795548";
    public static final String COLOR_OTHER = "#9E9E9E";
}

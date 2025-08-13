package com.example.se07101campusexpenses.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

public class DbHelper extends SQLiteOpenHelper {
    private static final String TAG = "DbHelper";
    private static final String DB_NAME = "campus_expenses.db";
    private static final int DB_VERSION = 5; // Increased version for recurring rules

    // Common columns
    protected static final String COL_CREATED_AT = "_created_at";
    protected static final String COL_UPDATED_AT = "_updated_at";

    // User table
    protected static final String DB_TABLE_USER = "user";
    protected static final String COL_USER_ID = "_id";
    protected static final String COL_USER_USERNAME = "_username";
    protected static final String COL_USER_PASSWORD = "_password";
    protected static final String COL_USER_EMAIL = "_email";
    protected static final String COL_USER_PHONE = "_phone";
    protected static final String COL_USER_ROLE = "_role";
    protected static final String COL_USER_FIRST_NAME = "_first_name";
    protected static final String COL_USER_LAST_NAME = "_last_name";
    protected static final String COL_USER_FULL_NAME = "_full_name";
    protected static final String COL_USER_AVATAR_PATH = "_avatar_path";
    protected static final String COL_USER_CURRENCY = "_currency";
    protected static final String COL_USER_LANGUAGE = "_language";
    protected static final String COL_USER_NOTIFICATIONS_ENABLED = "_notifications_enabled";
    protected static final String COL_USER_BUDGET_ALERTS_ENABLED = "_budget_alerts_enabled";
    protected static final String COL_USER_IS_ACTIVE = "_is_active";
    protected static final String COL_USER_TOTAL_EXPENSES = "_total_expenses";
    protected static final String COL_USER_MONTHLY_EXPENSES = "_monthly_expenses";
    protected static final String COL_USER_EXPENSE_COUNT = "_expense_count";
    protected static final String COL_USER_IS_EMAIL_VERIFIED = "_is_email_verified";
    protected static final String COL_USER_IS_PHONE_VERIFIED = "_is_phone_verified";
    protected static final String COL_USER_LAST_LOGIN_AT = "_last_login_at";

    // Budget table
    protected static final String DB_TABLE_BUDGET = "budget";
    protected static final String COL_BUDGET_ID = "id";
    protected static final String COL_BUDGET_NAME = "budget_name";
    protected static final String COL_BUDGET_AMOUNT = "budget_amount";
    protected static final String COL_BUDGET_DESCRIPTION = "_description";
    protected static final String COL_BUDGET_CATEGORY_ID = "_category_id";
    protected static final String COL_BUDGET_USER_ID = "_user_id";
    protected static final String COL_BUDGET_PERIOD = "_period";
    protected static final String COL_BUDGET_START_DATE = "_start_date";
    protected static final String COL_BUDGET_END_DATE = "_end_date";
    protected static final String COL_BUDGET_IS_ACTIVE = "_is_active";
    protected static final String COL_BUDGET_SPENT_AMOUNT = "_spent_amount";
    protected static final String COL_BUDGET_REMAINING_AMOUNT = "_remaining_amount";
    protected static final String COL_BUDGET_ALERT_THRESHOLD = "_alert_threshold";
    protected static final String COL_BUDGET_ALERTS_ENABLED = "_alerts_enabled";
    protected static final String COL_BUDGET_STATUS = "_status";
    protected static final String COL_BUDGET_COLOR = "_color";
    protected static final String COL_BUDGET_PRIORITY = "_priority";

    // Category table
    protected static final String DB_TABLE_CATEGORY = "category";
    protected static final String COL_CATEGORY_ID = "id";
    protected static final String COL_CATEGORY_NAME = "name";
    protected static final String COL_CATEGORY_DESCRIPTION = "description";
    protected static final String COL_CATEGORY_ICON_NAME = "icon_name";
    protected static final String COL_CATEGORY_COLOR = "color";
    protected static final String COL_CATEGORY_USER_ID = "user_id";
    protected static final String COL_CATEGORY_IS_SYSTEM = "is_system_category";
    protected static final String COL_CATEGORY_IS_ACTIVE = "is_active";
    protected static final String COL_CATEGORY_TYPE = "type";
    protected static final String COL_CATEGORY_EXPENSE_COUNT = "expense_count";
    protected static final String COL_CATEGORY_TOTAL_SPENT = "total_spent";

    // Expense table
    protected static final String DB_TABLE_EXPENSE = "expense";
    protected static final String COL_EXPENSE_ID = "id";
    protected static final String COL_EXPENSE_TITLE = "title";
    protected static final String COL_EXPENSE_DESCRIPTION = "description";
    protected static final String COL_EXPENSE_AMOUNT = "amount";
    protected static final String COL_EXPENSE_CATEGORY_ID = "category_id";
    protected static final String COL_EXPENSE_BUDGET_ID = "budget_id";
    protected static final String COL_EXPENSE_USER_ID = "user_id";
    protected static final String COL_EXPENSE_TRANSACTION_DATE = "transaction_date";
    protected static final String COL_EXPENSE_PAYMENT_METHOD = "payment_method";
    protected static final String COL_EXPENSE_LOCATION = "location";
    protected static final String COL_EXPENSE_VENDOR = "vendor";
    protected static final String COL_EXPENSE_RECEIPT_PATH = "receipt_path";
    protected static final String COL_EXPENSE_IS_RECURRING = "is_recurring";
    protected static final String COL_EXPENSE_RECURRING_TYPE = "recurring_type";
    protected static final String COL_EXPENSE_STATUS = "status";
    protected static final String COL_EXPENSE_TAGS = "tags";
    protected static final String COL_EXPENSE_NOTES = "notes";
    protected static final String COL_EXPENSE_IS_ESSENTIAL = "is_essential";

    // Notification table
    protected static final String DB_TABLE_NOTIFICATION = "notification";
    protected static final String COL_NOTIFICATION_ID = "id";
    protected static final String COL_NOTIFICATION_USER_ID = "user_id";
    protected static final String COL_NOTIFICATION_TITLE = "title";
    protected static final String COL_NOTIFICATION_MESSAGE = "message";
    protected static final String COL_NOTIFICATION_TYPE = "type";
    protected static final String COL_NOTIFICATION_PRIORITY = "priority";
    protected static final String COL_NOTIFICATION_ACTION_TYPE = "action_type";
    protected static final String COL_NOTIFICATION_RELATED_ID = "related_id";
    protected static final String COL_NOTIFICATION_IS_READ = "is_read";
    protected static final String COL_NOTIFICATION_IS_ARCHIVED = "is_archived";
    protected static final String COL_NOTIFICATION_IS_DELETED = "is_deleted";
    protected static final String COL_NOTIFICATION_READ_AT = "read_at";
    protected static final String COL_NOTIFICATION_ARCHIVED_AT = "archived_at";

    // Budget History table
    protected static final String DB_TABLE_BUDGET_HISTORY = "budget_history";
    protected static final String COL_BUDGET_HISTORY_ID = "id";
    protected static final String COL_BUDGET_HISTORY_BUDGET_ID = "budget_id";
    protected static final String COL_BUDGET_HISTORY_USER_ID = "user_id";
    protected static final String COL_BUDGET_HISTORY_CHANGE_TYPE = "change_type";
    protected static final String COL_BUDGET_HISTORY_DESCRIPTION = "description";
    protected static final String COL_BUDGET_HISTORY_OLD_AMOUNT = "old_amount";
    protected static final String COL_BUDGET_HISTORY_NEW_AMOUNT = "new_amount";

    // Recurring Rules table
    protected static final String DB_TABLE_RECURRING_RULES = "recurring_rules";
    protected static final String COL_RECURRING_RULE_ID = "id";
    protected static final String COL_RECURRING_RULE_TITLE = "title";
    protected static final String COL_RECURRING_RULE_DESCRIPTION = "description";
    protected static final String COL_RECURRING_RULE_AMOUNT = "amount";
    protected static final String COL_RECURRING_RULE_CATEGORY_ID = "category_id";
    protected static final String COL_RECURRING_RULE_USER_ID = "user_id";
    protected static final String COL_RECURRING_RULE_FREQUENCY = "frequency";
    protected static final String COL_RECURRING_RULE_INTERVAL = "interval";
    protected static final String COL_RECURRING_RULE_START_DATE = "start_date";
    protected static final String COL_RECURRING_RULE_END_DATE = "end_date";
    protected static final String COL_RECURRING_RULE_IS_ACTIVE = "is_active";
    protected static final String COL_RECURRING_RULE_LAST_GENERATED = "last_generated";
    protected static final String COL_RECURRING_RULE_NEXT_GENERATION = "next_generation";
    protected static final String COL_RECURRING_RULE_TOTAL_GENERATED = "total_generated";
    protected static final String COL_RECURRING_RULE_NOTIFICATION_ENABLED = "notification_enabled";
    protected static final String COL_RECURRING_RULE_NOTIFICATION_DAYS_BEFORE = "notification_days_before";

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating database tables...");
        
        try {
            // Create User table
            String createUserTable = "CREATE TABLE " + DB_TABLE_USER + " (" +
                    COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, " +
                    COL_USER_PASSWORD + " TEXT NOT NULL, " +
                    COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                    COL_USER_PHONE + " TEXT, " +
                    COL_USER_ROLE + " INTEGER DEFAULT 0, " +
                    COL_USER_FIRST_NAME + " TEXT, " +
                    COL_USER_LAST_NAME + " TEXT, " +
                    COL_USER_FULL_NAME + " TEXT, " +
                    COL_USER_AVATAR_PATH + " TEXT, " +
                    COL_USER_CURRENCY + " TEXT DEFAULT 'VND', " +
                    COL_USER_LANGUAGE + " TEXT DEFAULT 'vi', " +
                    COL_USER_NOTIFICATIONS_ENABLED + " INTEGER DEFAULT 1, " +
                    COL_USER_BUDGET_ALERTS_ENABLED + " INTEGER DEFAULT 1, " +
                    COL_USER_IS_ACTIVE + " INTEGER DEFAULT 1, " +
                    COL_USER_TOTAL_EXPENSES + " REAL DEFAULT 0.0, " +
                    COL_USER_MONTHLY_EXPENSES + " REAL DEFAULT 0.0, " +
                    COL_USER_EXPENSE_COUNT + " INTEGER DEFAULT 0, " +
                    COL_USER_IS_EMAIL_VERIFIED + " INTEGER DEFAULT 0, " +
                    COL_USER_IS_PHONE_VERIFIED + " INTEGER DEFAULT 0, " +
                    COL_USER_LAST_LOGIN_AT + " INTEGER, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL" +
                    ")";
            db.execSQL(createUserTable);
            Log.d(TAG, "User table created successfully");
            
            // Create Category table
            String createCategoryTable = "CREATE TABLE " + DB_TABLE_CATEGORY + " (" +
                    COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CATEGORY_NAME + " TEXT NOT NULL, " +
                    COL_CATEGORY_DESCRIPTION + " TEXT, " +
                    COL_CATEGORY_ICON_NAME + " TEXT, " +
                    COL_CATEGORY_COLOR + " TEXT, " +
                    COL_CATEGORY_USER_ID + " INTEGER DEFAULT 0, " +
                    COL_CATEGORY_IS_SYSTEM + " INTEGER DEFAULT 0, " +
                    COL_CATEGORY_IS_ACTIVE + " INTEGER DEFAULT 1, " +
                    COL_CATEGORY_TYPE + " TEXT DEFAULT 'EXPENSE', " +
                    COL_CATEGORY_EXPENSE_COUNT + " INTEGER DEFAULT 0, " +
                    COL_CATEGORY_TOTAL_SPENT + " REAL DEFAULT 0.0, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL" +
                    ")";
            db.execSQL(createCategoryTable);
            Log.d(TAG, "Category table created successfully");
            
            // Create Budget table
            String createBudgetTable = "CREATE TABLE " + DB_TABLE_BUDGET + " (" +
                    COL_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_BUDGET_NAME + " TEXT NOT NULL, " +
                    COL_BUDGET_AMOUNT + " REAL NOT NULL, " +
                    COL_BUDGET_DESCRIPTION + " TEXT, " +
                    COL_BUDGET_CATEGORY_ID + " INTEGER, " +
                    COL_BUDGET_USER_ID + " INTEGER NOT NULL, " +
                    COL_BUDGET_PERIOD + " TEXT DEFAULT 'MONTHLY', " +
                    COL_BUDGET_START_DATE + " INTEGER, " +
                    COL_BUDGET_END_DATE + " INTEGER, " +
                    COL_BUDGET_IS_ACTIVE + " INTEGER DEFAULT 1, " +
                    COL_BUDGET_SPENT_AMOUNT + " REAL DEFAULT 0.0, " +
                    COL_BUDGET_REMAINING_AMOUNT + " REAL DEFAULT 0.0, " +
                    COL_BUDGET_ALERT_THRESHOLD + " INTEGER DEFAULT 80, " +
                    COL_BUDGET_ALERTS_ENABLED + " INTEGER DEFAULT 1, " +
                    COL_BUDGET_STATUS + " TEXT DEFAULT 'ACTIVE', " +
                    COL_BUDGET_COLOR + " TEXT, " +
                    COL_BUDGET_PRIORITY + " INTEGER DEFAULT 3, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_BUDGET_USER_ID + ") REFERENCES " + DB_TABLE_USER + "(" + COL_USER_ID + "), " +
                    "FOREIGN KEY(" + COL_BUDGET_CATEGORY_ID + ") REFERENCES " + DB_TABLE_CATEGORY + "(" + COL_CATEGORY_ID + ")" +
                    ")";
            db.execSQL(createBudgetTable);
            Log.d(TAG, "Budget table created successfully");
            
            // Create Expense table
            String createExpenseTable = "CREATE TABLE " + DB_TABLE_EXPENSE + " (" +
                    COL_EXPENSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_EXPENSE_TITLE + " TEXT NOT NULL, " +
                    COL_EXPENSE_DESCRIPTION + " TEXT, " +
                    COL_EXPENSE_AMOUNT + " REAL NOT NULL, " +
                    COL_EXPENSE_CATEGORY_ID + " INTEGER, " +
                    COL_EXPENSE_BUDGET_ID + " INTEGER, " +
                    COL_EXPENSE_USER_ID + " INTEGER NOT NULL, " +
                    COL_EXPENSE_TRANSACTION_DATE + " INTEGER, " +
                    COL_EXPENSE_PAYMENT_METHOD + " TEXT, " +
                    COL_EXPENSE_LOCATION + " TEXT, " +
                    COL_EXPENSE_VENDOR + " TEXT, " +
                    COL_EXPENSE_RECEIPT_PATH + " TEXT, " +
                    COL_EXPENSE_IS_RECURRING + " INTEGER DEFAULT 0, " +
                    COL_EXPENSE_RECURRING_TYPE + " TEXT, " +
                    COL_EXPENSE_STATUS + " TEXT DEFAULT 'CONFIRMED', " +
                    COL_EXPENSE_TAGS + " TEXT, " +
                    COL_EXPENSE_NOTES + " TEXT, " +
                    COL_EXPENSE_IS_ESSENTIAL + " INTEGER DEFAULT 0, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_EXPENSE_USER_ID + ") REFERENCES " + DB_TABLE_USER + "(" + COL_USER_ID + "), " +
                    "FOREIGN KEY(" + COL_EXPENSE_CATEGORY_ID + ") REFERENCES " + DB_TABLE_CATEGORY + "(" + COL_CATEGORY_ID + "), " +
                    "FOREIGN KEY(" + COL_EXPENSE_BUDGET_ID + ") REFERENCES " + DB_TABLE_BUDGET + "(" + COL_BUDGET_ID + ")" +
                    ")";
            db.execSQL(createExpenseTable);
            Log.d(TAG, "Expense table created successfully");
            
            // Create Notification table
            String createNotificationTable = "CREATE TABLE " + DB_TABLE_NOTIFICATION + " (" +
                    COL_NOTIFICATION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NOTIFICATION_USER_ID + " INTEGER NOT NULL, " +
                    COL_NOTIFICATION_TITLE + " TEXT NOT NULL, " +
                    COL_NOTIFICATION_MESSAGE + " TEXT NOT NULL, " +
                    COL_NOTIFICATION_TYPE + " TEXT NOT NULL, " +
                    COL_NOTIFICATION_PRIORITY + " TEXT DEFAULT 'MEDIUM', " +
                    COL_NOTIFICATION_ACTION_TYPE + " TEXT DEFAULT 'NONE', " +
                    COL_NOTIFICATION_RELATED_ID + " INTEGER DEFAULT 0, " +
                    COL_NOTIFICATION_IS_READ + " INTEGER DEFAULT 0, " +
                    COL_NOTIFICATION_IS_ARCHIVED + " INTEGER DEFAULT 0, " +
                    COL_NOTIFICATION_IS_DELETED + " INTEGER DEFAULT 0, " +
                    COL_NOTIFICATION_READ_AT + " INTEGER, " +
                    COL_NOTIFICATION_ARCHIVED_AT + " INTEGER, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_NOTIFICATION_USER_ID + ") REFERENCES " + DB_TABLE_USER + "(" + COL_USER_ID + ")" +
                    ")";
            db.execSQL(createNotificationTable);
            Log.d(TAG, "Notification table created successfully");

            // Create Budget History table
            String createBudgetHistoryTable = "CREATE TABLE " + DB_TABLE_BUDGET_HISTORY + " (" +
                    COL_BUDGET_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_BUDGET_HISTORY_BUDGET_ID + " INTEGER NOT NULL, " +
                    COL_BUDGET_HISTORY_USER_ID + " INTEGER NOT NULL, " +
                    COL_BUDGET_HISTORY_CHANGE_TYPE + " TEXT NOT NULL, " +
                    COL_BUDGET_HISTORY_DESCRIPTION + " TEXT, " +
                    COL_BUDGET_HISTORY_OLD_AMOUNT + " REAL DEFAULT 0.0, " +
                    COL_BUDGET_HISTORY_NEW_AMOUNT + " REAL DEFAULT 0.0, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_BUDGET_HISTORY_BUDGET_ID + ") REFERENCES " + DB_TABLE_BUDGET + "(" + COL_BUDGET_ID + "), " +
                    "FOREIGN KEY(" + COL_BUDGET_HISTORY_USER_ID + ") REFERENCES " + DB_TABLE_USER + "(" + COL_USER_ID + ")" +
                    ")";
            db.execSQL(createBudgetHistoryTable);
            Log.d(TAG, "Budget History table created successfully");

            // Create Recurring Rules table
            String createRecurringRulesTable = "CREATE TABLE " + DB_TABLE_RECURRING_RULES + " (" +
                    COL_RECURRING_RULE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_RECURRING_RULE_TITLE + " TEXT NOT NULL, " +
                    COL_RECURRING_RULE_DESCRIPTION + " TEXT, " +
                    COL_RECURRING_RULE_AMOUNT + " REAL NOT NULL, " +
                    COL_RECURRING_RULE_CATEGORY_ID + " INTEGER, " +
                    COL_RECURRING_RULE_USER_ID + " INTEGER NOT NULL, " +
                    COL_RECURRING_RULE_FREQUENCY + " TEXT NOT NULL, " +
                    COL_RECURRING_RULE_INTERVAL + " INTEGER DEFAULT 1, " +
                    COL_RECURRING_RULE_START_DATE + " INTEGER NOT NULL, " +
                    COL_RECURRING_RULE_END_DATE + " INTEGER, " +
                    COL_RECURRING_RULE_IS_ACTIVE + " INTEGER DEFAULT 1, " +
                    COL_RECURRING_RULE_LAST_GENERATED + " INTEGER, " +
                    COL_RECURRING_RULE_NEXT_GENERATION + " INTEGER, " +
                    COL_RECURRING_RULE_TOTAL_GENERATED + " INTEGER DEFAULT 0, " +
                    COL_RECURRING_RULE_NOTIFICATION_ENABLED + " INTEGER DEFAULT 1, " +
                    COL_RECURRING_RULE_NOTIFICATION_DAYS_BEFORE + " INTEGER DEFAULT 1, " +
                    COL_CREATED_AT + " INTEGER NOT NULL, " +
                    COL_UPDATED_AT + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_RECURRING_RULE_USER_ID + ") REFERENCES " + DB_TABLE_USER + "(" + COL_USER_ID + "), " +
                    "FOREIGN KEY(" + COL_RECURRING_RULE_CATEGORY_ID + ") REFERENCES " + DB_TABLE_CATEGORY + "(" + COL_CATEGORY_ID + ")" +
                    ")";
            db.execSQL(createRecurringRulesTable);
            Log.d(TAG, "Recurring Rules table created successfully");

            // Insert default categories
            insertDefaultCategories(db);
            
            Log.d(TAG, "Database created successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "Error creating database", e);
            throw e;
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        
        try {
            // Drop existing tables
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_RECURRING_RULES);
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_BUDGET_HISTORY);
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_NOTIFICATION);
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_EXPENSE);
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_BUDGET);
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_CATEGORY);
            db.execSQL("DROP TABLE IF EXISTS " + DB_TABLE_USER);

            // Recreate tables
            onCreate(db);
            
            Log.d(TAG, "Database upgraded successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "Error upgrading database", e);
            throw e;
        }
    }

    private void insertDefaultCategories(SQLiteDatabase db) {
        Log.d(TAG, "Inserting default categories...");
        
        try {
            long timestamp = getCurrentTimestamp();
            
            // System categories
            String[] categories = {
                "('Food & Dining', 'Meals, restaurants, groceries', 'restaurant_24dp', '#FF5722', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Transportation', 'Bus, taxi, fuel, parking', 'directions_car_24dp', '#2196F3', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Education', 'Books, supplies, tuition', 'school_24dp', '#4CAF50', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Entertainment', 'Movies, games, hobbies', 'movie_24dp', '#9C27B0', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Health & Fitness', 'Medical, gym, sports', 'fitness_center_24dp', '#FF9800', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Shopping', 'Clothes, electronics, misc', 'shopping_cart_24dp', '#E91E63', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Bills & Utilities', 'Rent, electricity, internet', 'receipt_24dp', '#795548', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")",
                "('Other', 'Miscellaneous expenses', 'more_horiz_24dp', '#9E9E9E', 0, 1, 1, 'EXPENSE', 0, 0.0, " + timestamp + ", " + timestamp + ")"
            };
            
            for (String category : categories) {
                String sql = "INSERT INTO " + DB_TABLE_CATEGORY + " (" +
                        COL_CATEGORY_NAME + ", " +
                        COL_CATEGORY_DESCRIPTION + ", " +
                        COL_CATEGORY_ICON_NAME + ", " +
                        COL_CATEGORY_COLOR + ", " +
                        COL_CATEGORY_USER_ID + ", " +
                        COL_CATEGORY_IS_SYSTEM + ", " +
                        COL_CATEGORY_IS_ACTIVE + ", " +
                        COL_CATEGORY_TYPE + ", " +
                        COL_CATEGORY_EXPENSE_COUNT + ", " +
                        COL_CATEGORY_TOTAL_SPENT + ", " +
                        COL_CREATED_AT + ", " +
                        COL_UPDATED_AT + ") VALUES " + category;
                
                db.execSQL(sql);
            }
            
            Log.d(TAG, "Default categories inserted successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "Error inserting default categories", e);
        }
    }

    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }
}
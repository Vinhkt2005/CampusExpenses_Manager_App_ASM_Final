package com.example.se07101campusexpenses;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.se07101campusexpenses.database.*;
import com.example.se07101campusexpenses.managers.ExpenseManager;
// RecurringExpenseManager import removed
import com.example.se07101campusexpenses.utils.DateUtils;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.example.se07101campusexpenses.utils.CurrencyTextWatcher;
import com.example.se07101campusexpenses.utils.BudgetAlertManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import android.widget.GridLayout;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ✅ EXPENSE ADD ACTIVITY
 * Activity để thêm mới hoặc chỉnh sửa chi tiêu
 */
public class ExpenseAddActivity extends AppCompatActivity {
    
    private static final String TAG = "ExpenseAddActivity";
    
    // UI Components
    private Toolbar toolbar;
    private TextInputLayout tilAmount, tilDescription;
    private TextInputEditText edtAmount, edtDescription, edtDate, edtTime;
    private AutoCompleteTextView spinnerCategory;
    private GridLayout gridQuickCategories;
    // Recurring expense UI components removed
    private Button btnSave, btnCancel;
    private ProgressBar progressBar;
    
    // Data Components
    private ExpenseManager expenseManager;
    private ExpenseRepository expenseRepository;
    private CategoryRepository categoryRepository;
    private BudgetRepository budgetRepository;
    private PreferenceManager preferenceManager;
    // RecurringExpenseManager removed
    
    // Data Variables
    private List<CategoryModel> categories;
    private List<BudgetModel> budgets;
    private Date selectedDate;
    private Date selectedTime;
    // selectedEndDate removed
    private int userId;
    private ExpenseModel editingExpense; // For edit mode
    private CategoryModel selectedCategory;
    
    // Currency formatting
    private CurrencyTextWatcher currencyTextWatcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);
        
        initializeViews();
        initializeData();
        setupToolbar();
        setupDropdowns();
        setupClickListeners();
        
        // Check if editing existing expense
        checkEditMode();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        
        tilAmount = findViewById(R.id.tilAmount);
        tilDescription = findViewById(R.id.tilDescription);
        
        edtAmount = findViewById(R.id.edtAmount);
        edtDescription = findViewById(R.id.edtDescription);
        edtDate = findViewById(R.id.edtDate);
        edtTime = findViewById(R.id.edtTime);
        
        spinnerCategory = findViewById(R.id.spinnerCategory);
        gridQuickCategories = findViewById(R.id.gridQuickCategories);
        
        // Recurring expense components removed
        
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        progressBar = findViewById(R.id.progressBar);
    }

    private void initializeData() {
        preferenceManager = new PreferenceManager(this);
        userId = preferenceManager.getUserId();
        
        if (userId <= 0) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // FIXED: Use singleton pattern
        expenseManager = ExpenseManager.getInstance(this);
        expenseRepository = new ExpenseRepository(this);
        categoryRepository = new CategoryRepository(this);
        budgetRepository = new BudgetRepository(this);
        preferenceManager = new PreferenceManager(this);
        // RecurringExpenseManager initialization removed
        
        categories = new ArrayList<>();
        budgets = new ArrayList<>();
        
        // Set default date and time
        Calendar calendar = Calendar.getInstance();
        selectedDate = calendar.getTime();
        selectedTime = calendar.getTime();
        
        edtDate.setText(DateUtils.formatDate(selectedDate));
        edtTime.setText(DateUtils.formatTime(selectedTime));
        
        Log.d(TAG, "ExpenseAddActivity initialized for user: " + userId);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Add Expense");
        }
    }

    private void setupDropdowns() {
        loadCategories();
        loadBudgets();
    }
    
    private void loadCategories() {
        new Thread(() -> {
            try {
                // CategoryRepository doesn't have open() method
                // ✅ Get categories for current user only
                categories = categoryRepository.getActiveCategoriesByUserId(userId);
                
                runOnUiThread(() -> {
                    setupCategoryDropdown();
                    setupQuickCategoryGrid();
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading categories", e);
                runOnUiThread(() -> showError("Failed to load categories"));
            }
        }).start();
    }
    
    private void setupCategoryDropdown() {
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("Select Category");
        
        for (CategoryModel category : categories) {
            categoryNames.add(category.getName());
        }
        
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_dropdown_item_1line, categoryNames);
        spinnerCategory.setAdapter(categoryAdapter);
        spinnerCategory.setText("Select Category", false);
        
        // Set selection listener
        spinnerCategory.setOnItemClickListener((parent, view, position, id) -> {
            if (position > 0) { // Skip "Select Category" option
                selectedCategory = categories.get(position - 1);
                Log.d(TAG, "Selected category: " + selectedCategory.getName());
            } else {
                selectedCategory = null;
            }
        });
    }
    
    private void setupQuickCategoryGrid() {
        if (gridQuickCategories == null) return;
        
        gridQuickCategories.removeAllViews();
        
        // Category data: {name, icon, color, categoryId}
        // Database categories: 1=Food&Dining, 2=Transportation, 3=Education, 4=Entertainment, 5=Health&Fitness, 6=Shopping, 7=Bills&Utilities, 8=Other
        String[][] categoryData = {
            {"Ăn uống", "restaurant_24dp", "error", "1"},           // Food & Dining
            {"Giao thông", "directions_bus_24dp", "primary", "2"}, // Transportation
            {"Giáo dục", "school_24dp", "warning", "3"},           // Education
            {"Giải trí", "movie_24dp", "success", "4"},            // Entertainment
            {"Y tế", "medical_services_24dp", "success", "5"},     // Health & Fitness
            {"Mua sắm", "shopping_cart_24dp", "primary", "6"},     // Shopping
            {"Quần áo", "checkroom_24dp", "warning", "6"},         // Shopping (clothes)
            {"Tiền điện", "bolt_24dp", "error", "7"},              // Bills & Utilities
            {"Tiền nước", "water_drop_24dp", "primary", "7"},      // Bills & Utilities
            {"Phí liên lạc", "phone_24dp", "success", "7"},        // Bills & Utilities
            {"Tiền nhà", "home_24dp", "warning", "7"},             // Bills & Utilities
            {"Khác", "more_horiz_24dp", "text_secondary", "8"}     // Other
        };
        
        for (String[] data : categoryData) {
            MaterialCardView card = (MaterialCardView) getLayoutInflater()
                .inflate(R.layout.item_category_quick, gridQuickCategories, false);
            
            // Set category data
            android.widget.ImageView icon = card.findViewById(R.id.ivCategoryIcon);
            android.widget.TextView name = card.findViewById(R.id.tvCategoryName);
            
            name.setText(data[0]);
            
            // Set icon
            int iconRes = getResources().getIdentifier(data[1], "drawable", getPackageName());
            if (iconRes != 0) {
                icon.setImageResource(iconRes);
            } else {
                // Fallback to default icon
                icon.setImageResource(R.drawable.category_24dp);
            }
            
            // Set icon color based on category
            int colorRes = getColorForCategory(data[2]);
            icon.setColorFilter(getResources().getColor(colorRes, null));
            
            // Set click listener
            card.setOnClickListener(v -> {
                // Clear other selections
                clearCategorySelections();
                
                // Select this card
                card.setStrokeColor(getResources().getColor(R.color.primary, null));
                card.setStrokeWidth(4);
                
                // Find matching category by ID
                int categoryId = Integer.parseInt(data[3]);
                CategoryModel foundCategory = null;
                
                for (CategoryModel category : categories) {
                    if (category.getId() == categoryId) {
                        foundCategory = category;
                        break;
                    }
                }
                
                if (foundCategory != null) {
                    selectedCategory = foundCategory;
                    spinnerCategory.setText(foundCategory.getName(), false);
                    Log.d(TAG, "✅ Quick Category '" + data[0] + "' → Database Category '" + foundCategory.getName() + "' (ID: " + foundCategory.getId() + ")");
                } else {
                    // Fallback: try name-based matching
                    for (CategoryModel category : categories) {
                        String categoryName = category.getName().toLowerCase();
                        String quickName = data[0].toLowerCase();
                        
                        // Smart matching for utilities
                        if ((quickName.contains("điện") || quickName.contains("nước") || quickName.contains("liên lạc") || quickName.contains("nhà")) 
                            && categoryName.contains("bills")) {
                            selectedCategory = category;
                            spinnerCategory.setText(category.getName(), false);
                            Log.d(TAG, "🔄 Fallback: '" + data[0] + "' → '" + category.getName() + "' (Bills)");
                            break;
                        }
                        // Other fallback matching
                        else if (categoryName.contains(quickName) || quickName.contains(categoryName.replace("&", "").replace(" ", ""))) {
                            selectedCategory = category;
                            spinnerCategory.setText(category.getName(), false);
                            Log.d(TAG, "🔄 Fallback: '" + data[0] + "' → '" + category.getName() + "'");
                            break;
                        }
                    }
                    
                    if (selectedCategory == null) {
                        Log.w(TAG, "❌ No category found for '" + data[0] + "' with ID " + categoryId);
                    }
                }
            });
            
            gridQuickCategories.addView(card);
        }
    }
    
    private void clearCategorySelections() {
        if (gridQuickCategories == null) return;
        
        for (int i = 0; i < gridQuickCategories.getChildCount(); i++) {
            MaterialCardView card = (MaterialCardView) gridQuickCategories.getChildAt(i);
            card.setStrokeColor(getResources().getColor(android.R.color.transparent, null));
            card.setStrokeWidth(2);
        }
    }
    
    private int getColorForCategory(String colorName) {
        switch (colorName) {
            case "error": return R.color.error;
            case "primary": return R.color.primary;
            case "warning": return R.color.warning;
            case "success": return R.color.success;
            case "text_secondary": return R.color.text_secondary;
            default: return R.color.primary;
        }
    }
    
    private void loadBudgets() {
        new Thread(() -> {
            try {
                budgetRepository.open();
                budgets = budgetRepository.getActiveBudgets(userId);
                
                Log.d(TAG, "Loaded " + budgets.size() + " active budgets");
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading budgets", e);
            } finally {
                budgetRepository.close();
            }
        }).start();
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveExpense());
        btnCancel.setOnClickListener(v -> cancelExpense());
        
        edtDate.setOnClickListener(v -> showDatePicker());
        edtTime.setOnClickListener(v -> showTimePicker());
        
        // Add currency formatting to amount field
        currencyTextWatcher = new CurrencyTextWatcher(edtAmount);
        edtAmount.addTextChangedListener(currencyTextWatcher);
        
        // Clear errors when user starts typing
        edtAmount.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) tilAmount.setError(null);
        });
        
        edtDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) tilDescription.setError(null);
        });
        
        // Recurring expense logic removed
    }
    
    // All recurring expense methods removed

    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent.hasExtra("expense_id")) {
            int expenseId = intent.getIntExtra("expense_id", -1);
            if (expenseId > 0) {
                loadExpenseForEdit(expenseId);
                getSupportActionBar().setTitle("Edit Expense");
            }
        }
    }

    private void loadExpenseForEdit(int expenseId) {
        showLoading(true);
        
        new Thread(() -> {
            try {
                editingExpense = expenseRepository.getExpenseById(expenseId);
                
                runOnUiThread(() -> {
                    showLoading(false);
                    if (editingExpense != null) {
                        populateFieldsForEdit();
                    } else {
                        showError("Expense not found");
                        finish();
                    }
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading expense for edit", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Failed to load expense");
                    finish();
                });
            }
        }).start();
    }

    private void populateFieldsForEdit() {
        if (editingExpense == null) return;
        
        // Set amount without triggering CurrencyTextWatcher
        edtAmount.removeTextChangedListener(currencyTextWatcher);
        edtAmount.setText(CurrencyTextWatcher.formatNumber((long) editingExpense.getAmount()));
        edtAmount.addTextChangedListener(currencyTextWatcher);
        edtDescription.setText(editingExpense.getDescription());
        
        selectedDate = editingExpense.getTransactionDate();
        selectedTime = editingExpense.getTransactionDate();
        
        edtDate.setText(DateUtils.formatDate(selectedDate));
        edtTime.setText(DateUtils.formatTime(selectedTime));
        
                    // Recurring expense removed
        
        // Set category after categories are loaded
        for (CategoryModel category : categories) {
            if (category.getId() == editingExpense.getCategoryId()) {
                selectedCategory = category;
                spinnerCategory.setText(category.getName(), false);
                break;
            }
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDate != null) {
            calendar.setTime(selectedDate);
        }
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth);
                selectedDate = selectedCalendar.getTime();
                edtDate.setText(DateUtils.formatDate(selectedDate));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }
    
    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedTime != null) {
            calendar.setTime(selectedTime);
        }
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            this,
            (view, hourOfDay, minute) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedCalendar.set(Calendar.MINUTE, minute);
                selectedTime = selectedCalendar.getTime();
                edtTime.setText(DateUtils.formatTime(selectedTime));
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true // 24-hour format
        );
        
        timePickerDialog.show();
    }

    private void saveExpense() {
        if (!validateInputs()) {
            return;
        }
        
        // ✅ Check budget before saving expense
        checkBudgetBeforeSaving();
    }
    
    /**
     * ✅ Check if expense exceeds remaining budget before saving
     */
    private void checkBudgetBeforeSaving() {
        showLoading(true);
        
        new Thread(() -> {
            try {
                ExpenseModel expense = createExpenseFromInputs();
                double expenseAmount = expense.getAmount();
                
                // Calculate remaining budget
                double totalBudgets = calculateTotalBudgets();
                double totalSpent = calculateTotalSpent();
                double remainingBudget = totalBudgets - totalSpent;
                
                // If editing expense, add back the original amount to remaining budget
                if (editingExpense != null) {
                    remainingBudget += editingExpense.getAmount();
                }
                
                Log.d(TAG, "Budget Check - Total: " + totalBudgets + ", Spent: " + totalSpent + 
                      ", Remaining: " + remainingBudget + ", New Expense: " + expenseAmount);
                
                // Create final variables for lambda
                final double finalExpenseAmount = expenseAmount;
                final double finalRemainingBudget = remainingBudget;
                final ExpenseModel finalExpense = expense;
                
                runOnUiThread(() -> {
                    showLoading(false);
                    
                    if (finalExpenseAmount > finalRemainingBudget && finalRemainingBudget > 0) {
                        // Show budget warning dialog
                        showBudgetWarningDialog(finalExpenseAmount, finalRemainingBudget, finalExpense);
                    } else {
                        // Proceed with saving
                        proceedWithSaving(finalExpense);
                    }
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error checking budget", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("Error checking budget. Proceeding with save...");
                    // Proceed anyway if budget check fails
                    ExpenseModel expense = createExpenseFromInputs();
                    proceedWithSaving(expense);
                });
            }
        }).start();
    }
    
    /**
     * ✅ Show budget warning dialog with Continue/Cancel options
     */
    private void showBudgetWarningDialog(double expenseAmount, double remainingBudget, ExpenseModel expense) {
        double overAmount = expenseAmount - remainingBudget;
        
        String title = "⚠️ Budget Warning";
        String message = String.format(
            "This expense (₫%s) exceeds your remaining budget by ₫%s.\n\n" +
            "• Remaining Budget: ₫%s\n" +
            "• This Expense: ₫%s\n" +
            "• Over Budget: ₫%s\n\n" +
            "Do you want to continue?",
            CurrencyTextWatcher.formatNumber((long) expenseAmount),
            CurrencyTextWatcher.formatNumber((long) overAmount),
            CurrencyTextWatcher.formatNumber((long) remainingBudget),
            CurrencyTextWatcher.formatNumber((long) expenseAmount),
            CurrencyTextWatcher.formatNumber((long) overAmount)
        );
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setIcon(R.drawable.warning_24dp)
            .setPositiveButton("Continue Anyway", (dialog, which) -> {
                Log.d(TAG, "User chose to continue despite budget warning");
                proceedWithSaving(expense);
            })
            .setNegativeButton("Cancel", (dialog, which) -> {
                Log.d(TAG, "User cancelled due to budget warning");
                // Do nothing, stay on the form
            })
            .setCancelable(false)
            .show();
    }
    
    /**
     * ✅ Calculate total budgets for current user
     */
    private double calculateTotalBudgets() {
        double total = 0;
        try {
            budgetRepository.open();
            List<BudgetModel> userBudgets = budgetRepository.getActiveBudgets(userId);
            for (BudgetModel budget : userBudgets) {
                total += budget.getBudgetAmount();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calculating total budgets", e);
        } finally {
            budgetRepository.close();
        }
        return total;
    }
    
    /**
     * ✅ Calculate total spent for current user
     */
    private double calculateTotalSpent() {
        double total = 0;
        try {
            // ✅ Get expenses for current user only - more efficient
            List<ExpenseModel> userExpenses = expenseRepository.getExpensesByUserId(userId);
            for (ExpenseModel expense : userExpenses) {
                total += expense.getAmount();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calculating total spent", e);
        }
        return total;
    }
    
    /**
     * ✅ Proceed with saving expense (original save logic)
     */
    private void proceedWithSaving(ExpenseModel expense) {
        showLoading(true);
        
        new Thread(() -> {
            try {
                long result;
                
                if (editingExpense != null) {
                    // Update existing expense
                    expense.setId(editingExpense.getId());
                    boolean success = expenseManager.updateExpense(editingExpense, expense);
                    result = success ? 1 : -1;
                } else {
                    // Add new expense
                    result = expenseManager.addExpense(expense);
                    
                    // Recurring expense creation removed
                }
                
                runOnUiThread(() -> {
                    showLoading(false);
                    if (result > 0) {
                        String message = editingExpense != null ? 
                            "Expense updated successfully!" : "Expense added successfully!";
                        
                        // Recurring rule message removed
                        
                        showSuccess(message);
                        
                        // ✅ Check budget alerts after saving expense
                        checkBudgetAlerts();
                        
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        showError("Failed to save expense. Please try again.");
                    }
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error saving expense", e);
                runOnUiThread(() -> {
                    showLoading(false);
                    showError("An error occurred while saving expense.");
                });
            }
        }).start();
    }
    
    // All recurring rule methods removed

    private boolean validateInputs() {
        boolean isValid = true;
        
        // Clear previous errors
        clearErrors();
        
        String amountStr = edtAmount.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        
        // Validate amount
        if (TextUtils.isEmpty(amountStr)) {
            tilAmount.setError("Please enter an amount");
            isValid = false;
        } else {
            try {
                long numericValue = CurrencyTextWatcher.getNumericValue(amountStr);
                if (numericValue <= 0) {
                tilAmount.setError("Amount must be greater than 0");
                    isValid = false;
                }
            } catch (Exception e) {
                tilAmount.setError("Please enter a valid amount");
                isValid = false;
            }
        }
        
        // Validate description
        if (TextUtils.isEmpty(description)) {
            tilDescription.setError("Please enter a description");
            isValid = false;
        } else if (description.length() < 3) {
            tilDescription.setError("Description must be at least 3 characters");
            isValid = false;
        }
        
        // Validate category
        if (selectedCategory == null) {
            showError("Please select a category");
            isValid = false;
        }
        
        // Validate date
        if (selectedDate == null) {
            showError("Please select a date");
            isValid = false;
        }
        
        return isValid;
    }

    private void clearErrors() {
        tilAmount.setError(null);
        tilDescription.setError(null);
    }

    private ExpenseModel createExpenseFromInputs() {
        ExpenseModel expense = new ExpenseModel();
        
        expense.setTitle(edtDescription.getText().toString().trim());
        
        // Get numeric value from formatted amount
        String amountStr = edtAmount.getText().toString().trim();
        long numericValue = CurrencyTextWatcher.getNumericValue(amountStr);
        expense.setAmount((double) numericValue);
        
        expense.setDescription(edtDescription.getText().toString().trim());
        
        // Combine date and time
        Calendar dateCalendar = Calendar.getInstance();
        dateCalendar.setTime(selectedDate);
        
        Calendar timeCalendar = Calendar.getInstance();
        timeCalendar.setTime(selectedTime);
        
        dateCalendar.set(Calendar.HOUR_OF_DAY, timeCalendar.get(Calendar.HOUR_OF_DAY));
        dateCalendar.set(Calendar.MINUTE, timeCalendar.get(Calendar.MINUTE));
        dateCalendar.set(Calendar.SECOND, 0);
        dateCalendar.set(Calendar.MILLISECOND, 0);
        
        expense.setTransactionDate(dateCalendar.getTime());
        // Essential expense removed - always set to false
        expense.setEssential(false);
        // expense.setRecurring(false); // Always false now - method removed
        expense.setUserId(userId);
        
        // Set category
        if (selectedCategory != null) {
            expense.setCategoryId(selectedCategory.getId());
        }
        
        // Set default payment method
        expense.setPaymentMethod("Cash"); // Default payment method
        
        return expense;
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        btnSave.setEnabled(!show);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_expense_add, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (itemId == R.id.action_clear) {
            clearForm();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }
    
    private void cancelExpense() {
        Log.d(TAG, "Cancel button clicked");
        
        // Check if user has made any changes
        if (hasUnsavedChanges()) {
            // Show confirmation dialog
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Discard Changes?")
                .setMessage("You have unsaved changes. Are you sure you want to discard them?")
                .setPositiveButton("Discard", (dialog, which) -> {
                    setResult(RESULT_CANCELED);
                    finish();
                })
                .setNegativeButton("Keep Editing", null)
                .show();
        } else {
            // No changes, just close
            setResult(RESULT_CANCELED);
            finish();
        }
    }
    
    private boolean hasUnsavedChanges() {
        // Check if any fields have been modified
        String amount = edtAmount.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        
        return !amount.isEmpty() || 
               !description.isEmpty() || 
               selectedCategory != null ||
               false ||
               false; // Recurring expense removed
    }
    
    private void clearForm() {
        edtAmount.setText("");
        edtDescription.setText("");
        spinnerCategory.setText("Select Category", false);
        selectedCategory = null;
        // Recurring expense removed
        
        // Recurring expense fields removed
        
        // Clear category selections
        clearCategorySelections();
        
        // Reset to current date/time
        Calendar calendar = Calendar.getInstance();
        selectedDate = calendar.getTime();
        selectedTime = calendar.getTime();
        edtDate.setText(DateUtils.formatDate(selectedDate));
        edtTime.setText(DateUtils.formatDate(selectedTime));
        
        clearErrors();
    }

    @Override
    public void onBackPressed() {
        // Use same logic as cancel button
        cancelExpense();
    }
    
    /**
     * ✅ Check budget alerts after adding/updating expense
     */
    private void checkBudgetAlerts() {
        new Thread(() -> {
            try {
                BudgetAlertManager alertManager = new BudgetAlertManager(this);
                alertManager.checkAllBudgets();
                Log.d(TAG, "Budget alerts checked successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error checking budget alerts", e);
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // CategoryRepository doesn't have close() method
        // if (categoryRepository != null) {
        //     categoryRepository.close();
        // }
        if (budgetRepository != null) {
            budgetRepository.close();
        }
        if (expenseManager != null) {
            expenseManager.closeConnections();
        }
    }
}
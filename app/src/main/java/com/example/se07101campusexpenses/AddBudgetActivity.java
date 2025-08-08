package com.example.se07101campusexpenses;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.database.BudgetCategoryModel;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.example.se07101campusexpenses.utils.CurrencyTextWatcher;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.card.MaterialCardView;

import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * ✅ ADD BUDGET ACTIVITY
 * Activity để thêm mới budget với date & time picker
 */
public class AddBudgetActivity extends AppCompatActivity {
    
    private static final String TAG = "AddBudgetActivity";
    
    // UI Components
    private Toolbar toolbar;
    private TextInputLayout tilBudgetName, tilBudgetAmount, tilDescription;
    private TextInputLayout tilBudgetDate, tilBudgetTime;
    private TextInputEditText edtBudgetName, edtBudgetAmount, edtDescription;
    private TextInputEditText edtBudgetDate, edtBudgetTime;
    private Button btnSave, btnCancel;
    private ProgressBar progressBar;
    
    // Category Cards
    private MaterialCardView cardSalary, cardAllowance, cardBonus, cardSideIncome;
    private MaterialCardView cardInvestment, cardTemporary, cardOther;
    
    // Data Components
    private BudgetRepository budgetRepository;
    private PreferenceManager preferenceManager;
    private int userId;
    private int selectedCategoryId = BudgetCategoryModel.CATEGORY_SALARY; // Default to salary
    private MaterialCardView selectedCategoryCard;
    
    // Date & Time
    private Date selectedDate;
    private Date selectedTime;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_budget);
        
        initializeViews();
        initializeData();
        setupToolbar();
        setupClickListeners();
        setupDefaultDateTime();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        
        tilBudgetName = findViewById(R.id.tilBudgetName);
        tilBudgetAmount = findViewById(R.id.tilBudgetAmount);
        tilDescription = findViewById(R.id.tilDescription);
        tilBudgetDate = findViewById(R.id.tilBudgetDate);
        tilBudgetTime = findViewById(R.id.tilBudgetTime);
        
        edtBudgetName = findViewById(R.id.edtBudgetName);
        edtBudgetAmount = findViewById(R.id.edtBudgetAmount);
        edtDescription = findViewById(R.id.edtDescription);
        edtBudgetDate = findViewById(R.id.edtBudgetDate);
        edtBudgetTime = findViewById(R.id.edtBudgetTime);
        
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        progressBar = findViewById(R.id.progressBar);
        
        // Initialize category cards
        cardSalary = findViewById(R.id.cardSalary);
        cardAllowance = findViewById(R.id.cardAllowance);
        cardBonus = findViewById(R.id.cardBonus);
        cardSideIncome = findViewById(R.id.cardSideIncome);
        cardInvestment = findViewById(R.id.cardInvestment);
        cardTemporary = findViewById(R.id.cardTemporary);
        cardOther = findViewById(R.id.cardOther);
        
        // Set default selection
        selectedCategoryCard = cardSalary;
        updateCategorySelection();
    }

    private void initializeData() {
        preferenceManager = new PreferenceManager(this);
        userId = preferenceManager.getUserId();
        
        if (userId <= 0) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        budgetRepository = new BudgetRepository(this);
        Log.d(TAG, "AddBudgetActivity initialized for user: " + userId);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Budget");
        }
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveBudget());
        btnCancel.setOnClickListener(v -> cancelBudget());
        
        // Add currency formatting to budget amount field
        edtBudgetAmount.addTextChangedListener(new CurrencyTextWatcher(edtBudgetAmount));
        
        // Clear errors when user starts typing
        edtBudgetName.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) tilBudgetName.setError(null);
        });
        
        edtBudgetAmount.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) tilBudgetAmount.setError(null);
        });
        
        edtDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) tilDescription.setError(null);
        });
        
        // Setup category click listeners
        cardSalary.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_SALARY, cardSalary));
        cardAllowance.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_ALLOWANCE, cardAllowance));
        cardBonus.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_BONUS, cardBonus));
        cardSideIncome.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_SIDE_INCOME, cardSideIncome));
        cardInvestment.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_INVESTMENT, cardInvestment));
        cardTemporary.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_TEMPORARY, cardTemporary));
        cardOther.setOnClickListener(v -> selectCategory(BudgetCategoryModel.CATEGORY_OTHER, cardOther));
        
        // Setup date & time click listeners
        edtBudgetDate.setOnClickListener(v -> showDatePicker());
        edtBudgetTime.setOnClickListener(v -> showTimePicker());
    }
    
    private void setupDefaultDateTime() {
        Calendar calendar = Calendar.getInstance();
        selectedDate = calendar.getTime();
        selectedTime = calendar.getTime();
        
        edtBudgetDate.setText(dateFormat.format(selectedDate));
        edtBudgetTime.setText(timeFormat.format(selectedTime));
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDate != null) {
            calendar.setTime(selectedDate);
        }
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                selectedDate = calendar.getTime();
                edtBudgetDate.setText(dateFormat.format(selectedDate));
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
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                selectedTime = calendar.getTime();
                edtBudgetTime.setText(timeFormat.format(selectedTime));
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true // 24-hour format
        );
        
        timePickerDialog.show();
    }



    private boolean validateInputs() {
        boolean isValid = true;
        
        // Clear previous errors
        clearErrors();
        
        // Validate budget name
        String name = edtBudgetName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            tilBudgetName.setError("Budget name is required");
            isValid = false;
        }
        
        // Validate budget amount
        String amountStr = edtBudgetAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            tilBudgetAmount.setError("Budget amount is required");
            isValid = false;
        } else {
            try {
                long numericValue = CurrencyTextWatcher.getNumericValue(amountStr);
                if (numericValue <= 0) {
                    tilBudgetAmount.setError("Budget amount must be greater than 0");
                    isValid = false;
                }
            } catch (Exception e) {
                tilBudgetAmount.setError("Invalid amount format");
                isValid = false;
            }
        }
        
        // Validate date
        if (selectedDate == null) {
            tilBudgetDate.setError("Date is required");
            isValid = false;
        }
        
        // Validate time
        if (selectedTime == null) {
            tilBudgetTime.setError("Time is required");
            isValid = false;
        }
        
        return isValid;
    }
    
    private void clearErrors() {
        tilBudgetName.setError(null);
        tilBudgetAmount.setError(null);
        tilDescription.setError(null);
        tilBudgetDate.setError(null);
        tilBudgetTime.setError(null);
    }

    private void cancelBudget() {
        if (hasUnsavedChanges()) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Discard Changes?")
                .setMessage("You have unsaved changes. Are you sure you want to discard them?")
                .setPositiveButton("Discard", (dialog, which) -> finish())
                .setNegativeButton("Cancel", null)
                .show();
        } else {
            finish();
        }
    }
    
    private boolean hasUnsavedChanges() {
        String name = edtBudgetName.getText().toString().trim();
        String amount = edtBudgetAmount.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        
        return !name.isEmpty() || !amount.isEmpty() || !description.isEmpty();
    }

    private void selectCategory(int categoryId, MaterialCardView card) {
        selectedCategoryId = categoryId;
        selectedCategoryCard = card;
        updateCategorySelection();
        
        // Update budget name with category name
        BudgetCategoryModel category = BudgetCategoryModel.getCategoryById(categoryId);
        String currentName = edtBudgetName.getText().toString().trim();
        
        // Auto-fill if empty OR if current name is a default category name
        if (currentName.isEmpty() || isDefaultCategoryName(currentName)) {
            edtBudgetName.setText(category.getName());
        }
    }
    
    private boolean isDefaultCategoryName(String name) {
        BudgetCategoryModel[] categories = BudgetCategoryModel.getDefaultCategories();
        for (BudgetCategoryModel category : categories) {
            if (category.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
    
    private void updateCategorySelection() {
        // Reset all cards
        resetCategoryCard(cardSalary);
        resetCategoryCard(cardAllowance);
        resetCategoryCard(cardBonus);
        resetCategoryCard(cardSideIncome);
        resetCategoryCard(cardInvestment);
        resetCategoryCard(cardTemporary);
        resetCategoryCard(cardOther);
        
        // Highlight selected card
        if (selectedCategoryCard != null) {
            selectedCategoryCard.setStrokeColor(getResources().getColor(R.color.primary, null));
            selectedCategoryCard.setStrokeWidth(4);
            selectedCategoryCard.setCardElevation(8f);
        }
    }
    
    private void resetCategoryCard(MaterialCardView card) {
        if (card != null) {
            card.setStrokeColor(getResources().getColor(android.R.color.transparent, null));
            card.setStrokeWidth(2);
            card.setCardElevation(2f);
        }
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        }
        
        // Disable buttons during loading
        if (btnSave != null) btnSave.setEnabled(!show);
        if (btnCancel != null) btnCancel.setEnabled(!show);
    }

    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * ✅ Save budget with current user ID
     */
    private void saveBudget() {
        if (!validateInputs()) {
            return;
        }
        
        showLoading(true);
        
        try {
            String name = edtBudgetName.getText().toString().trim();
            String amountStr = edtBudgetAmount.getText().toString().trim()
                .replaceAll("[^\\d]", ""); // Remove currency formatting
            String description = edtDescription.getText().toString().trim();
            
            int amount = Integer.parseInt(amountStr);
            
            // ✅ Use the new method with user ID
            long result = budgetRepository.addNewBudget(name, amount, description, userId);
            
            if (result > 0) {
                Log.d(TAG, "Budget saved successfully with ID: " + result + " for user: " + userId);
                showSuccess("Budget created successfully!");
                finish();
            } else {
                showError("Failed to create budget. Please try again.");
            }
            
        } catch (NumberFormatException e) {
            Log.e(TAG, "Invalid amount format", e);
            showError("Invalid amount format");
        } catch (Exception e) {
            Log.e(TAG, "Error saving budget", e);
            showError("Error creating budget: " + e.getMessage());
        } finally {
            showLoading(false);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            cancelBudget();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
package com.example.se07101campusexpenses;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.database.CategoryRepository;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecurringExpenseActivity extends AppCompatActivity {
    
    // UI Components
    private MaterialToolbar toolbar;
    private TextInputEditText edtAmount, edtDescription, edtStartDate, edtEndDate, edtDayOfMonth;
    private AutoCompleteTextView spinnerCategory, spinnerFrequency;
    private MaterialSwitch switchReminder;
    private MaterialButton btnSave, btnCancel;
    private android.widget.TextView tvPreview;
    
    // Data
    private ExpenseRepository expenseRepository;
    private CategoryRepository categoryRepository;
    private PreferenceManager preferenceManager;
    private List<CategoryModel> categories;
    private int userId;
    private int selectedCategoryId = 1;
    private String selectedFrequency = "MONTHLY";
    private Date startDate, endDate;
    private SimpleDateFormat dateFormat;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recurring_expense);
        
        initializeViews();
        initializeData();
        setupToolbar();
        setupCategorySpinner();
        setupFrequencySpinner();
        setupDatePickers();
        setupEventListeners();
        updatePreview();
    }
    
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        edtAmount = findViewById(R.id.edtAmount);
        edtDescription = findViewById(R.id.edtDescription);
        edtStartDate = findViewById(R.id.edtStartDate);
        edtEndDate = findViewById(R.id.edtEndDate);
        edtDayOfMonth = findViewById(R.id.edtDayOfMonth);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        switchReminder = findViewById(R.id.switchReminder);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvPreview = findViewById(R.id.tvPreview);
    }
    
    private void initializeData() {
        expenseRepository = new ExpenseRepository(this);
        categoryRepository = new CategoryRepository(this);
        preferenceManager = new PreferenceManager(this);
        
        // ✅ Get current user ID
        userId = preferenceManager.getUserId();
        if (userId <= 0) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        
        // Set default dates
        startDate = new Date();
        edtStartDate.setText(dateFormat.format(startDate));
        
        // Set default day of month to today
        Calendar cal = Calendar.getInstance();
        edtDayOfMonth.setText(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupCategorySpinner() {
        try {
            // ✅ Get categories for current user only
            categories = categoryRepository.getCategoriesByUserId(userId);
            
            if (categories == null || categories.isEmpty()) {
                createDefaultCategories();
                categories = categoryRepository.getCategoriesByUserId(userId);
            }
            
            List<String> categoryNames = new ArrayList<>();
            for (CategoryModel category : categories) {
                categoryNames.add(category.getName());
            }
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, categoryNames);
            spinnerCategory.setAdapter(adapter);
            
            if (!categories.isEmpty()) {
                spinnerCategory.setText(categories.get(0).getName(), false);
                selectedCategoryId = categories.get(0).getId();
            }
            
            spinnerCategory.setOnItemClickListener((parent, view, position, id) -> {
                selectedCategoryId = categories.get(position).getId();
                updatePreview();
            });
            
        } catch (Exception e) {
            Toast.makeText(this, "Error loading categories: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            selectedCategoryId = 1;
        }
    }
    
    private void setupFrequencySpinner() {
        String[] frequencies = {"Daily", "Weekly", "Monthly", "Yearly"};
        String[] frequencyValues = {"DAILY", "WEEKLY", "MONTHLY", "YEARLY"};
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, frequencies);
        spinnerFrequency.setAdapter(adapter);
        
        // Set default to Monthly
        spinnerFrequency.setText("Monthly", false);
        selectedFrequency = "MONTHLY";
        
        spinnerFrequency.setOnItemClickListener((parent, view, position, id) -> {
            selectedFrequency = frequencyValues[position];
            updateFrequencyUI();
            updatePreview();
        });
    }
    
    private void updateFrequencyUI() {
        // Show/hide day of month field based on frequency
        View layoutDayOfMonth = findViewById(R.id.layoutDayOfMonth);
        if ("MONTHLY".equals(selectedFrequency)) {
            layoutDayOfMonth.setVisibility(View.VISIBLE);
        } else {
            layoutDayOfMonth.setVisibility(View.GONE);
        }
    }
    
    private void setupDatePickers() {
        edtStartDate.setOnClickListener(v -> showDatePicker(true));
        edtEndDate.setOnClickListener(v -> showDatePicker(false));
    }
    
    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        if (isStartDate && startDate != null) {
            calendar.setTime(startDate);
        } else if (!isStartDate && endDate != null) {
            calendar.setTime(endDate);
        }
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth);
                Date selectedDate = selectedCalendar.getTime();
                
                if (isStartDate) {
                    startDate = selectedDate;
                    edtStartDate.setText(dateFormat.format(startDate));
                    
                    // Update day of month if monthly frequency
                    if ("MONTHLY".equals(selectedFrequency)) {
                        edtDayOfMonth.setText(String.valueOf(dayOfMonth));
                    }
                } else {
                    endDate = selectedDate;
                    edtEndDate.setText(dateFormat.format(endDate));
                }
                
                updatePreview();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set minimum date to today for start date
        if (isStartDate) {
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        } else if (startDate != null) {
            // End date should be after start date
            datePickerDialog.getDatePicker().setMinDate(startDate.getTime());
        }
        
        datePickerDialog.show();
    }
    
    private void setupEventListeners() {
        btnSave.setOnClickListener(v -> saveRecurringExpense());
        btnCancel.setOnClickListener(v -> finish());
        
        // Update preview when text changes
        edtAmount.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updatePreview();
            }
        });
        
        edtDescription.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updatePreview();
            }
        });
        
        edtDayOfMonth.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updatePreview();
            }
        });
        
        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> updatePreview());
    }
    
    private void updatePreview() {
        try {
            String amountText = edtAmount.getText().toString().trim();
            String description = edtDescription.getText().toString().trim();
            
            StringBuilder preview = new StringBuilder();
            
            if (!TextUtils.isEmpty(amountText)) {
                try {
                    double amount = Double.parseDouble(amountText);
                    preview.append(String.format("$%.2f", amount));
                } catch (NumberFormatException e) {
                    preview.append("$0.00");
                }
            } else {
                preview.append("$0.00");
            }
            
            if (!TextUtils.isEmpty(description)) {
                preview.append(" for ").append(description);
            }
            
            preview.append(" will occur ");
            
            switch (selectedFrequency.toLowerCase()) {
                case "daily":
                    preview.append("daily");
                    break;
                case "weekly":
                    preview.append("weekly");
                    break;
                case "monthly":
                    preview.append("monthly");
                    String dayOfMonthText = edtDayOfMonth.getText().toString().trim();
                    if (!TextUtils.isEmpty(dayOfMonthText)) {
                        try {
                            int day = Integer.parseInt(dayOfMonthText);
                            preview.append(" on day ").append(day);
                        } catch (NumberFormatException ignored) {}
                    }
                    break;
                case "yearly":
                    preview.append("yearly");
                    break;
            }
            
            if (startDate != null) {
                preview.append(" starting from ").append(dateFormat.format(startDate));
            }
            
            if (endDate != null) {
                preview.append(" until ").append(dateFormat.format(endDate));
            }
            
            if (switchReminder.isChecked()) {
                preview.append(". You will be reminded 1 day before each occurrence.");
            }
            
            tvPreview.setText(preview.toString());
            
        } catch (Exception e) {
            tvPreview.setText("Preview will appear here as you fill in the details.");
        }
    }
    
    private void saveRecurringExpense() {
        try {
            // Validate input
            String amountText = edtAmount.getText().toString().trim();
            String description = edtDescription.getText().toString().trim();
            
            if (TextUtils.isEmpty(amountText)) {
                edtAmount.setError("Please enter amount");
                edtAmount.requestFocus();
                return;
            }
            
            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                edtAmount.setError("Please enter a valid amount");
                edtAmount.requestFocus();
                return;
            }
            
            if (amount <= 0) {
                edtAmount.setError("Amount must be greater than 0");
                edtAmount.requestFocus();
                return;
            }
            
            if (TextUtils.isEmpty(description)) {
                edtDescription.setError("Please enter description");
                edtDescription.requestFocus();
                return;
            }
            
            if (startDate == null) {
                Toast.makeText(this, "Please select start date", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Validate day of month for monthly frequency
            int dayOfMonth = 1;
            if ("MONTHLY".equals(selectedFrequency)) {
                String dayOfMonthText = edtDayOfMonth.getText().toString().trim();
                if (!TextUtils.isEmpty(dayOfMonthText)) {
                    try {
                        dayOfMonth = Integer.parseInt(dayOfMonthText);
                        if (dayOfMonth < 1 || dayOfMonth > 31) {
                            edtDayOfMonth.setError("Day must be between 1 and 31");
                            edtDayOfMonth.requestFocus();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        edtDayOfMonth.setError("Please enter a valid day");
                        edtDayOfMonth.requestFocus();
                        return;
                    }
                }
            }
            
            // Create expense model
            ExpenseModel expense = new ExpenseModel();
            expense.setTitle(description);
            expense.setDescription(description);
            expense.setAmount(amount);
            expense.setCategoryId(selectedCategoryId);
            expense.setUserId(1); // Default user ID
            expense.setTransactionDate(startDate);
            
            // Set recurring properties
            expense.setRecurring(true);
            expense.setRecurringType(selectedFrequency);
            expense.setRecurringStartDate(startDate);
            expense.setRecurringEndDate(endDate);
            expense.setDayOfMonth(dayOfMonth);
            expense.setReminderEnabled(switchReminder.isChecked());
            expense.setStatus("PENDING"); // Recurring expenses start as pending
            
            // Save to database
            long result = expenseRepository.addExpense(expense);
            
            if (result > 0) {
                Toast.makeText(this, "Recurring expense saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save recurring expense", Toast.LENGTH_SHORT).show();
            }
            
        } catch (Exception e) {
            Toast.makeText(this, "Error saving expense: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void createDefaultCategories() {
        try {
            CategoryModel food = new CategoryModel();
            food.setName("Food & Dining");
            food.setDescription("Meals, restaurants, groceries");
            food.setIconName("restaurant");
            food.setColor("#FF5722");
            food.setType("EXPENSE");
            categoryRepository.addCategory(food);
            
            CategoryModel transport = new CategoryModel();
            transport.setName("Transportation");
            transport.setDescription("Gas, public transport, taxi");
            transport.setIconName("directions_car");
            transport.setColor("#2196F3");
            transport.setType("EXPENSE");
            categoryRepository.addCategory(transport);
            
            CategoryModel utilities = new CategoryModel();
            utilities.setName("Utilities");
            utilities.setDescription("Electricity, water, internet");
            utilities.setIconName("home");
            utilities.setColor("#4CAF50");
            utilities.setType("EXPENSE");
            categoryRepository.addCategory(utilities);
            
            CategoryModel subscription = new CategoryModel();
            subscription.setName("Subscriptions");
            subscription.setDescription("Netflix, Spotify, gym membership");
            subscription.setIconName("subscriptions");
            subscription.setColor("#9C27B0");
            subscription.setType("EXPENSE");
            categoryRepository.addCategory(subscription);
            
        } catch (Exception e) {
            // Ignore errors in default category creation
        }
    }
}
package com.example.se07101campusexpenses;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.ValidationUtils;
import com.example.se07101campusexpenses.utils.CurrencyTextWatcher;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * ✅ EDIT BUDGET ACTIVITY
 * Activity để chỉnh sửa budget
 */
public class EditBudgetActivity extends AppCompatActivity {
    
    private static final String TAG = "EditBudgetActivity";
    
    // UI Components
    private Toolbar toolbar;
    private TextInputLayout tilBudgetName, tilBudgetAmount, tilDescription;
    private TextInputEditText edtBudgetName, edtBudgetAmount, edtDescription;
    private TextView tvCurrentSpent, tvCurrentRemaining;
    private Button btnSave, btnCancel;
    private ProgressBar progressBar;
    
    // Data Components
    private BudgetRepository budgetRepository;
    private PreferenceManager preferenceManager;
    private BudgetModel currentBudget;
    private int budgetId;
    private int userId;
    private double currentSpentAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_budget);
        
        initializeViews();
        initializeData();
        setupToolbar();
        setupClickListeners();
        loadBudgetData();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        
        tilBudgetName = findViewById(R.id.tilBudgetName);
        tilBudgetAmount = findViewById(R.id.tilBudgetAmount);
        tilDescription = findViewById(R.id.tilDescription);
        
        edtBudgetName = findViewById(R.id.edtBudgetName);
        edtBudgetAmount = findViewById(R.id.edtBudgetAmount);
        edtDescription = findViewById(R.id.edtDescription);
        
        tvCurrentSpent = findViewById(R.id.tvCurrentSpent);
        tvCurrentRemaining = findViewById(R.id.tvCurrentRemaining);
        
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
        
        budgetRepository = new BudgetRepository(this);
        
        // Get budget ID from intent
        budgetId = getIntent().getIntExtra("budget_id", -1);
        if (budgetId <= 0) {
            Toast.makeText(this, "Invalid budget ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        Log.d(TAG, "EditBudgetActivity initialized for budget ID: " + budgetId);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupClickListeners() {
        // Add currency text watcher
        edtBudgetAmount.addTextChangedListener(new CurrencyTextWatcher(edtBudgetAmount));
        
        btnSave.setOnClickListener(v -> saveBudget());
        
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void loadBudgetData() {
        new Thread(() -> {
            try {
                // Load budget from database
                currentBudget = budgetRepository.getBudgetById(budgetId);
                
                if (currentBudget == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Budget not found", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                    return;
                }
                
                // Load current spent amount
                currentSpentAmount = budgetRepository.getSpentAmountForBudget(budgetId, userId);
                
                runOnUiThread(() -> populateFields());
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading budget data", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading budget: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();
    }

    private void populateFields() {
        if (currentBudget == null) return;
        
        // Populate form fields
        edtBudgetName.setText(currentBudget.getBudgetName());
        edtBudgetAmount.setText(String.valueOf((long) currentBudget.getBudgetAmount()));
        edtDescription.setText(currentBudget.getDescription());
        
        // Update spending info
        updateSpendingInfo();
    }

    private void updateSpendingInfo() {
        if (currentBudget == null) return;
        
        double remainingAmount = currentBudget.getBudgetAmount() - currentSpentAmount;
        
        tvCurrentSpent.setText(CurrencyFormatter.formatAmountCompact(this, currentSpentAmount));
        tvCurrentRemaining.setText(CurrencyFormatter.formatAmountCompact(this, remainingAmount));
        
        // Set color based on remaining amount
        if (remainingAmount < 0) {
            tvCurrentRemaining.setTextColor(getResources().getColor(R.color.error, null));
        } else if (remainingAmount < currentBudget.getBudgetAmount() * 0.2) {
            tvCurrentRemaining.setTextColor(getResources().getColor(R.color.warning, null));
        } else {
            tvCurrentRemaining.setTextColor(getResources().getColor(R.color.success, null));
        }
    }

    private void saveBudget() {
        if (!validateInput()) {
            return;
        }
        
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnSave.setEnabled(false);
        
        new Thread(() -> {
            try {
                // Get input values
                String budgetName = edtBudgetName.getText().toString().trim();
                String amountStr = edtBudgetAmount.getText().toString().trim();
                String description = edtDescription.getText().toString().trim();
                
                // Parse amount
                double budgetAmount = ValidationUtils.parseAmount(amountStr);
                
                // Update budget model
                currentBudget.setBudgetName(budgetName);
                currentBudget.setBudgetAmount(budgetAmount);
                currentBudget.setDescription(description);
                
                // Update remaining amount
                currentBudget.setRemainingAmount(budgetAmount - currentSpentAmount);
                
                // Save to database
                boolean success = budgetRepository.updateBudget(currentBudget);
                
                runOnUiThread(() -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    
                    if (success) {
                        Toast.makeText(this, "Budget updated successfully", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to update budget", Toast.LENGTH_SHORT).show();
                    }
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error saving budget", e);
                runOnUiThread(() -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private boolean validateInput() {
        boolean isValid = true;
        
        // Validate budget name
        String budgetName = edtBudgetName.getText().toString().trim();
        if (TextUtils.isEmpty(budgetName)) {
            tilBudgetName.setError("Budget name is required");
            isValid = false;
        } else {
            tilBudgetName.setError(null);
        }
        
        // Validate budget amount
        String amountStr = edtBudgetAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            tilBudgetAmount.setError("Budget amount is required");
            isValid = false;
        } else {
            try {
                double amount = ValidationUtils.parseAmount(amountStr);
                if (amount <= 0) {
                    tilBudgetAmount.setError("Amount must be greater than 0");
                    isValid = false;
                } else if (amount > 999999999) {
                    tilBudgetAmount.setError("Amount is too large");
                    isValid = false;
                } else {
                    tilBudgetAmount.setError(null);
                }
            } catch (NumberFormatException e) {
                tilBudgetAmount.setError("Invalid amount format");
                isValid = false;
            }
        }
        
        return isValid;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            setResult(RESULT_CANCELED);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (budgetRepository != null) {
            budgetRepository.close();
        }
    }
}

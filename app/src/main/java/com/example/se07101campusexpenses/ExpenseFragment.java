package com.example.se07101campusexpenses;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.widget.SearchView;

import com.example.se07101campusexpenses.adapter.ExpenseAdapter;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.managers.ExpenseManager;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * ✅ EXPENSE FRAGMENT - Quản lý danh sách chi tiêu
 * Hiển thị, lọc, sắp xếp và quản lý tất cả chi tiêu của người dùng
 */
public class ExpenseFragment extends Fragment implements ExpenseAdapter.OnExpenseActionListener, MenuActivity.RefreshableFragment {
    private static final String TAG = "ExpenseFragment";
    
    // Activity Result Launchers
    private ActivityResultLauncher<Intent> addExpenseLauncher;
    private ActivityResultLauncher<Intent> editExpenseLauncher;

    // UI Components
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView rvExpenses;
    private ProgressBar progressBar;
    private TextView tvEmptyState, tvTotalAmount, tvExpenseCount;
    private ChipGroup chipGroupFilters;
    private Chip chipAll, chipToday; // Added chipToday
    private FloatingActionButton fabAddExpense;

    // Data Components
    private ExpenseAdapter expenseAdapter;
    private ExpenseManager expenseManager;
    private ExpenseRepository expenseRepository;
    private PreferenceManager preferenceManager;

    // Data Variables
    private List<ExpenseModel> allExpenses = new ArrayList<>();
    private List<ExpenseModel> filteredExpenses = new ArrayList<>();
    private int userId;
    private String currentFilter = "TODAY"; // Changed default from "ALL" to "TODAY"
    private double totalAmount = 0.0;

    public ExpenseFragment() {
        // Required empty public constructor
    }

    public static ExpenseFragment newInstance() {
        return new ExpenseFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        
        // Initialize data components
        preferenceManager = new PreferenceManager(getContext());
        userId = preferenceManager.getUserId();
        // FIXED: Use singleton pattern
        expenseManager = ExpenseManager.getInstance(getContext());
        expenseRepository = new ExpenseRepository(getContext());
        
        // Initialize Activity Result Launchers
        initializeActivityResultLaunchers();
        
        Log.d(TAG, "ExpenseFragment created for user: " + userId);
    }
    
    private void initializeActivityResultLaunchers() {
        // Add Expense Launcher
        addExpenseLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    showSuccess("Expense added successfully");
                    refreshExpenses();
                }
            }
        );
        
        // Edit Expense Launcher
        editExpenseLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    showSuccess("Expense updated successfully");
                    refreshExpenses();
                }
            }
        );
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expense, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initializeViews(view);
        setupRecyclerView();
        setupSwipeRefresh();
        setupFilters();
        setupClickListeners();
        
        loadExpenses();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning from add/edit expense
        refreshExpenses();
    }

    private void initializeViews(View view) {
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        rvExpenses = view.findViewById(R.id.rvExpenses);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        tvTotalAmount = view.findViewById(R.id.tvTotalAmount);
        tvExpenseCount = view.findViewById(R.id.tvExpenseCount);
        chipGroupFilters = view.findViewById(R.id.chipGroupFilters);
        chipAll = view.findViewById(R.id.chipAll);
        chipToday = view.findViewById(R.id.chipToday); // Added findViewById for chipToday
        fabAddExpense = view.findViewById(R.id.fabAddExpense);
    }

    private void setupRecyclerView() {
        expenseAdapter = new ExpenseAdapter(getContext(), filteredExpenses, this);
        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        rvExpenses.setAdapter(expenseAdapter);
        rvExpenses.setHasFixedSize(true);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::refreshExpenses);
        swipeRefreshLayout.setColorSchemeResources(
            R.color.primary,
            R.color.secondary,
            R.color.accent
        );
    }

    private void setupFilters() {
        // Set default filter to TODAY instead of ALL
        chipToday.setChecked(true); // Changed from chipAll.setChecked(true)
        
        chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipAll) {
                currentFilter = "ALL";
            } else if (checkedId == R.id.chipToday) {
                currentFilter = "TODAY";
            } else if (checkedId == R.id.chipWeek) {
                currentFilter = "WEEK";
            } else if (checkedId == R.id.chipMonth) {
                currentFilter = "MONTH";
            } else if (checkedId == R.id.chipYear) {
                currentFilter = "YEAR";
            }
            
            applyFilter();
        });
    }

    private void setupClickListeners() {
        fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), ExpenseAddActivity.class);
            addExpenseLauncher.launch(intent);
        });
    }

    private void loadExpenses() {
        showLoading(true);
        
        new Thread(() -> {
            try {
                allExpenses = expenseManager.getAllExpenses(userId);
                
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showLoading(false);
                        applyFilter();
                        updateSummary();
                        updateEmptyState();
                    });
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading expenses", e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showLoading(false);
                        showError("Failed to load expenses");
                    });
                }
            }
        }).start();
    }

    private void refreshExpenses() {
        new Thread(() -> {
            try {
                allExpenses = expenseManager.getAllExpenses(userId);
                
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefreshLayout.setRefreshing(false);
                        applyFilter();
                        updateSummary();
                        updateEmptyState();
                    });
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error refreshing expenses", e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        swipeRefreshLayout.setRefreshing(false);
                        showError("Failed to refresh expenses");
                    });
                }
            }
        }).start();
    }

    private void applyFilter() {
        filteredExpenses.clear();
        
        Calendar calendar = Calendar.getInstance();
        Date now = new Date();
        
        switch (currentFilter) {
            case "ALL":
                filteredExpenses.addAll(allExpenses);
                break;
                
            case "TODAY":
                calendar.setTime(now);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                Date startOfDay = calendar.getTime();
                
                calendar.add(Calendar.DAY_OF_MONTH, 1);
                Date endOfDay = calendar.getTime();
                
                for (ExpenseModel expense : allExpenses) {
                    Date expenseDate = expense.getTransactionDate();
                    if (expenseDate != null && expenseDate.after(startOfDay) && expenseDate.before(endOfDay)) {
                        filteredExpenses.add(expense);
                    }
                }
                break;
                
            case "WEEK":
                calendar.setTime(now);
                calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                Date startOfWeek = calendar.getTime();
                
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
                Date endOfWeek = calendar.getTime();
                
                for (ExpenseModel expense : allExpenses) {
                    Date expenseDate = expense.getTransactionDate();
                    if (expenseDate != null && expenseDate.after(startOfWeek) && expenseDate.before(endOfWeek)) {
                        filteredExpenses.add(expense);
                    }
                }
                break;
                
            case "MONTH":
                calendar.setTime(now);
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                Date startOfMonth = calendar.getTime();
                
                calendar.add(Calendar.MONTH, 1);
                Date endOfMonth = calendar.getTime();
                
                for (ExpenseModel expense : allExpenses) {
                    Date expenseDate = expense.getTransactionDate();
                    if (expenseDate != null && expenseDate.after(startOfMonth) && expenseDate.before(endOfMonth)) {
                        filteredExpenses.add(expense);
                    }
                }
                break;
                
            case "YEAR":
                calendar.setTime(now);
                calendar.set(Calendar.DAY_OF_YEAR, 1);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                Date startOfYear = calendar.getTime();
                
                calendar.add(Calendar.YEAR, 1);
                Date endOfYear = calendar.getTime();
                
                for (ExpenseModel expense : allExpenses) {
                    Date expenseDate = expense.getTransactionDate();
                    if (expenseDate != null && expenseDate.after(startOfYear) && expenseDate.before(endOfYear)) {
                        filteredExpenses.add(expense);
                    }
                }
                break;
                
            case "RECURRING":
                // Recurring filter removed - no expenses will match
                break;
        }
        
        // Sort by date (newest first)
        filteredExpenses.sort((e1, e2) -> {
            if (e1.getTransactionDate() == null && e2.getTransactionDate() == null) return 0;
            if (e1.getTransactionDate() == null) return 1;
            if (e2.getTransactionDate() == null) return -1;
            return e2.getTransactionDate().compareTo(e1.getTransactionDate());
        });
        
        expenseAdapter.updateExpenses(filteredExpenses);
        updateSummary();
        updateEmptyState();
        
        Log.d(TAG, "Filter applied: " + currentFilter + ", showing " + filteredExpenses.size() + " expenses");
    }

    private void updateSummary() {
        totalAmount = 0.0;
        for (ExpenseModel expense : filteredExpenses) {
            if (expense != null) {
                totalAmount += expense.getAmount();
            }
        }
        
        if (tvTotalAmount != null) {
            // Use compact format for better display
            tvTotalAmount.setText(formatCompactAmount(totalAmount));
        }
        
        if (tvExpenseCount != null) {
            String countText = filteredExpenses.size() == 1 ? 
                filteredExpenses.size() + " expense" : 
                filteredExpenses.size() + " expenses";
            tvExpenseCount.setText(countText);
        }
    }
    
    /**
     * ✅ Format amount in compact form (1.2M, 500K, etc.) - No currency symbol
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

    private void updateEmptyState() {
        if (filteredExpenses.isEmpty()) {
            if (rvExpenses != null) {
                rvExpenses.setVisibility(View.GONE);
            }
            if (tvEmptyState != null) {
                tvEmptyState.setVisibility(View.VISIBLE);
                
                String emptyMessage;
                switch (currentFilter) {
                    case "TODAY":
                        emptyMessage = "No expenses today\nTap + to add your first expense";
                        break;
                    case "WEEK":
                        emptyMessage = "No expenses this week\nTap + to add your first expense";
                        break;
                    case "MONTH":
                        emptyMessage = "No expenses this month\nTap + to add your first expense";
                        break;
                    case "YEAR":
                        emptyMessage = "No expenses this year\nTap + to add your first expense";
                        break;
                    case "RECURRING":
                        emptyMessage = "Recurring expenses feature removed";
                        break;
                    default:
                        emptyMessage = "No expenses yet\nTap + to add your first expense";
                        break;
                }
                tvEmptyState.setText(emptyMessage);
            }
        } else {
            if (rvExpenses != null) {
                rvExpenses.setVisibility(View.VISIBLE);
            }
            if (tvEmptyState != null) {
                tvEmptyState.setVisibility(View.GONE);
            }
        }
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccess(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    // ExpenseAdapter.OnExpenseActionListener implementation
    @Override
    public void onExpenseClick(ExpenseModel expense) {
        // TODO: Navigate to expense details activity
        Toast.makeText(getContext(), "Expense: " + expense.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onExpenseEdit(ExpenseModel expense) {
        Intent intent = new Intent(getContext(), ExpenseAddActivity.class);
        intent.putExtra("expense_id", expense.getId());
        editExpenseLauncher.launch(intent);
    }

    @Override
    public void onExpenseDelete(ExpenseModel expense) {
        new AlertDialog.Builder(getContext())
            .setTitle("Delete Expense")
            .setMessage("Are you sure you want to delete \"" + expense.getTitle() + "\"?")
            .setPositiveButton("Delete", (dialog, which) -> deleteExpense(expense))
            .setNegativeButton("Cancel", null)
            .show();
    }



    private void deleteExpense(ExpenseModel expense) {
        new Thread(() -> {
            try {
                boolean success = expenseManager.deleteExpense(expense);
                
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (success) {
                            showSuccess("Expense deleted successfully");
                            refreshExpenses();
                        } else {
                            showError("Failed to delete expense");
                        }
                    });
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error deleting expense", e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> showError("Failed to delete expense"));
                }
            }
        }).start();
    }

    // MenuActivity.RefreshableFragment implementation
    @Override
    public void refreshData() {
        refreshExpenses();
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_expense_fragment, menu);
        
        // Setup search functionality
        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint("Search expenses...");
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        performSearch(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        if (newText.isEmpty()) {
                            applyFilter(); // Reset to current filter
                        } else {
                            performSearch(newText);
                        }
                        return true;
                    }
                });
            }
        }
        
        super.onCreateOptionsMenu(menu, inflater);
    }
    
    private void performSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            applyFilter();
            return;
        }
        
        String searchQuery = query.toLowerCase().trim();
        filteredExpenses.clear();
        
        // Check if query is a month search (e.g., "august", "8", "08")
        if (isMonthSearch(searchQuery)) {
            searchByMonth(searchQuery);
        } else {
            // Regular text search
            searchByText(searchQuery);
        }
        
        if (expenseAdapter != null) {
            expenseAdapter.updateExpenses(filteredExpenses);
        }
        updateSummary();
        updateEmptyState();
        
        Log.d(TAG, "Search performed: " + query + ", found " + filteredExpenses.size() + " results");
    }
    
    /**
     * Check if the search query is for month search
     */
    private boolean isMonthSearch(String query) {
        // Check for month patterns
        String[] monthPatterns = {
            "month", "january", "february", "march", "april", "may", "june",
            "july", "august", "september", "october", "november", "december",
            "jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"
        };
        
        for (String pattern : monthPatterns) {
            if (query.contains(pattern)) {
                return true;
            }
        }
        
        // Check for month numbers (1-12 or 01-12)
        if (query.matches(".*\\b(0?[1-9]|1[0-2])\\b.*")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Search expenses by month
     */
    private void searchByMonth(String query) {
        try {
            int targetMonth = extractMonthFromQuery(query);
            int targetYear = Calendar.getInstance().get(Calendar.YEAR); // Default to current year
            
            if (targetMonth > 0) {
                // Get date range for target month
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.YEAR, targetYear);
                calendar.set(Calendar.MONTH, targetMonth - 1); // Calendar.MONTH is 0-based
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                Date monthStart = calendar.getTime();
                
                calendar.add(Calendar.MONTH, 1);
                calendar.add(Calendar.DAY_OF_MONTH, -1);
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 59);
                calendar.set(Calendar.SECOND, 59);
                Date monthEnd = calendar.getTime();
                
                // Filter expenses by date range
                for (ExpenseModel expense : allExpenses) {
                    if (expense != null && expense.getTransactionDate() != null) {
                        Date expenseDate = expense.getTransactionDate();
                        if (expenseDate.after(monthStart) && expenseDate.before(monthEnd)) {
                            filteredExpenses.add(expense);
                        }
                    }
                }
                
                Log.d(TAG, "Month search: " + targetMonth + "/" + targetYear + 
                      " - Found " + filteredExpenses.size() + " expenses");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in month search", e);
            // Fallback to text search if month search fails
            searchByText(query);
        }
    }
    
    /**
     * Extract month number from search query
     */
    private int extractMonthFromQuery(String query) {
        // English month names
        if (query.contains("january") || query.contains("jan")) return 1;
        if (query.contains("february") || query.contains("feb")) return 2;
        if (query.contains("march") || query.contains("mar")) return 3;
        if (query.contains("april") || query.contains("apr")) return 4;
        if (query.contains("may")) return 5;
        if (query.contains("june") || query.contains("jun")) return 6;
        if (query.contains("july") || query.contains("jul")) return 7;
        if (query.contains("august") || query.contains("aug")) return 8;
        if (query.contains("september") || query.contains("sep")) return 9;
        if (query.contains("october") || query.contains("oct")) return 10;
        if (query.contains("november") || query.contains("nov")) return 11;
        if (query.contains("december") || query.contains("dec")) return 12;
        
        // Extract month number (1-12 or 01-12)
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b(0?[1-9]|1[0-2])\\b");
        java.util.regex.Matcher matcher = pattern.matcher(query);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group());
        }
        
        return -1;
    }
    
    /**
     * Regular text search (original search logic)
     */
    private void searchByText(String searchQuery) {
        for (ExpenseModel expense : allExpenses) {
            if (expense != null) {
                boolean matches = false;
                
                // Check title
                if (expense.getTitle() != null && 
                    expense.getTitle().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                // Check description
                if (!matches && expense.getDescription() != null && 
                    expense.getDescription().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                // Check payment method
                if (!matches && expense.getPaymentMethod() != null && 
                    expense.getPaymentMethod().toLowerCase().contains(searchQuery)) {
                    matches = true;
                }
                
                if (matches) {
                    filteredExpenses.add(expense);
                }
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_sort) {
            showSortDialog();
            return true;
        } else if (itemId == R.id.action_filter) {
            showFilterDialog();
            return true;
        // FIXED: Commented out missing action_export resource
        // } else if (itemId == R.id.action_export) {
        //     exportExpenses();
        //     return true;
        } else if (itemId == R.id.action_search) {
            // Search is handled by SearchView automatically
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }
    
    private void showSortDialog() {
        // Placeholder for sort dialog
        Toast.makeText(getContext(), "Sort options coming soon", Toast.LENGTH_SHORT).show();
    }
    
    private void showFilterDialog() {
        // Placeholder for filter dialog
        Toast.makeText(getContext(), "Advanced filters coming soon", Toast.LENGTH_SHORT).show();
    }
    
    private void exportExpenses() {
        // Placeholder for export functionality
        Toast.makeText(getContext(), "Export feature coming soon", Toast.LENGTH_SHORT).show();
    }



    @Override
    public void onDestroy() {
        super.onDestroy();
        // ExpenseRepository manages its own connections per method call
        // ExpenseManager properly handles connection cleanup
        if (expenseManager != null) {
            expenseManager.closeConnections();
        }
    }
}
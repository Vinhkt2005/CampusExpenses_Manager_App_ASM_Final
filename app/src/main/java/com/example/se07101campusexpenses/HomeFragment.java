package com.example.se07101campusexpenses;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.adapter.RecentExpenseAdapter;
import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.database.CategoryRepository;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.database.UserModel;
import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.example.se07101campusexpenses.utils.DashboardTestHelper;
import com.example.se07101campusexpenses.utils.BudgetAlertDebugger;
import com.example.se07101campusexpenses.managers.BudgetResetManager;
// RecurringExpenseManager import removed
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ✅ DASHBOARD CHÍNH - HomeFragment
 * Hiển thị tổng quan tài chính của người dùng
 */
public class HomeFragment extends Fragment implements MenuActivity.RefreshableFragment {
    private static final String TAG = "HomeFragment";

    // UI Components
    private TextView tvWelcome, tvUserName;
    private TextView tvTotalBudget, tvTotalSpent, tvBalance, tvBudgetProgress;
    private ProgressBar progressBudget;
    private MaterialCardView cardAddExpense, cardSetBudget, cardViewReports, cardSettings;
    private TextView tvViewAll;
    private RecyclerView rvRecentExpenses;
    private PieChart pieChart;

    // Data Components
    private PreferenceManager preferenceManager;
    private UserRepository userRepository;
    private BudgetRepository budgetRepository;
    private ExpenseRepository expenseRepository;
    private BudgetResetManager budgetResetManager;
    // RecurringExpenseManager removed
    private RecentExpenseAdapter expenseAdapter;

    // Data Variables
    private UserModel currentUser;
    private double totalMonthlyBudget = 0.0;
    private double totalMonthlySpent = 0.0;
    private double monthlyBalance = 0.0;
    private double totalBudgetAmount = 0.0;
    private double totalBudgetRemaining = 0.0;
    private List<ExpenseModel> recentExpenses = new ArrayList<>();
    private List<BudgetModel> activeBudgets = new ArrayList<>();

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize repositories and preferences
        preferenceManager = new PreferenceManager(getContext());
        userRepository = new UserRepository(getContext());
        budgetRepository = new BudgetRepository(getContext());
        expenseRepository = new ExpenseRepository(getContext());
        budgetResetManager = new BudgetResetManager(getContext());
        // RecurringExpenseManager initialization removed
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initializeViews(view);
        setupRecyclerView();
        setupClickListeners();
        loadUserData();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recurring expense generation removed
        // Refresh data when returning to dashboard
        refreshData();
    }

    private void initializeViews(View view) {
        // Welcome section
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvUserName = view.findViewById(R.id.tvUserName);
        
        // Monthly overview
        tvTotalBudget = view.findViewById(R.id.tvTotalIncome);
        tvTotalSpent = view.findViewById(R.id.tvTotalSpent);
        tvBalance = view.findViewById(R.id.tvBalance);
        tvBudgetProgress = view.findViewById(R.id.tvBudgetProgress);
        progressBudget = view.findViewById(R.id.progressBudget);
        
        // Quick actions - Navigation cards
        cardAddExpense = view.findViewById(R.id.cardAddExpense);
        cardSetBudget = view.findViewById(R.id.cardSetBudget);
        cardViewReports = view.findViewById(R.id.cardViewReports);
        cardSettings = view.findViewById(R.id.cardSettings);
        
        // Recent expenses
        tvViewAll = view.findViewById(R.id.tvViewAll);
        rvRecentExpenses = view.findViewById(R.id.rvRecentExpenses);
        
        // Chart (if exists in layout)
        pieChart = view.findViewById(R.id.pieChart);
    }

    private void setupRecyclerView() {
        expenseAdapter = new RecentExpenseAdapter(recentExpenses, this::navigateToExpenseDetails);
        
        rvRecentExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRecentExpenses.setAdapter(expenseAdapter);
        rvRecentExpenses.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        // Add Expense card click
        if (cardAddExpense != null) {
            cardAddExpense.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), ExpenseAddActivity.class);
                startActivity(intent);
            });
        }

        // Set Budget card click
        if (cardSetBudget != null) {
            cardSetBudget.setOnClickListener(v -> {
                // Switch to Budgets tab where user can manage budgets
                if (getActivity() instanceof MenuActivity) {
                    ((MenuActivity) getActivity()).switchToBudgetsTab();
                }
            });
        }
        
        // View Reports card click
        if (cardViewReports != null) {
            cardViewReports.setOnClickListener(v -> {
                // Navigate to ReportsActivity
                Intent intent = new Intent(getContext(), ReportsActivity.class);
                startActivity(intent);
            });
        }
        
        // Settings card click
        if (cardSettings != null) {
            cardSettings.setOnClickListener(v -> {
                // Switch to Settings tab
                if (getActivity() instanceof MenuActivity) {
                    ((MenuActivity) getActivity()).switchToSettingsTab();
                }
            });
            
            // ✅ DEBUG: Long click to test budget alerts
            cardSettings.setOnLongClickListener(v -> {
                debugBudgetAlerts();
                return true;
            });
        }

        // View All expenses click
        if (tvViewAll != null) {
            tvViewAll.setOnClickListener(v -> {
                // Switch to Expenses tab
                if (getActivity() instanceof MenuActivity) {
                    ((MenuActivity) getActivity()).switchToExpensesTab();
                }
            });
        }
    }

    private void loadUserData() {
        // Get current user from preferences
        int userId = preferenceManager.getUserId();
        if (userId > 0) {
            new Thread(() -> {
                try {
                    userRepository.open();
                    currentUser = userRepository.getUserById(userId);
                    
                    if (currentUser != null && getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            updateWelcomeSection();
                            refreshDashboardData();
                            
                            // Debug: Test dashboard functionality
                            DashboardTestHelper.testDashboardData(getContext(), currentUser.getId());
                        });
                    } else if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Log.w(TAG, "User not found, redirecting to login");
                            redirectToLogin();
                        });
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error loading user data", e);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> 
                            showError("Failed to load user data"));
                    }
                } finally {
                    userRepository.close();
                }
            }).start();
        } else {
            // No user logged in, redirect to login
            redirectToLogin();
        }
    }

    private void updateWelcomeSection() {
        if (currentUser != null) {
            String welcomeText = getWelcomeMessage();
            if (tvWelcome != null) {
                tvWelcome.setText(welcomeText);
            }
            
            String displayName = getDisplayName();
            if (tvUserName != null) {
                tvUserName.setText(displayName);
            }
        }
    }
    
    private String getDisplayName() {
        if (currentUser == null) return "User";
        
        // Try to get full name first
        if (currentUser.getFullName() != null && !currentUser.getFullName().trim().isEmpty()) {
            return currentUser.getFullName();
        }
        
        // Try first name + last name
        String firstName = currentUser.getFirstName();
        String lastName = currentUser.getLastName();
        if (firstName != null && !firstName.trim().isEmpty()) {
            if (lastName != null && !lastName.trim().isEmpty()) {
                return firstName + " " + lastName;
            }
            return firstName;
        }
        
        // Fallback to username
        if (currentUser.getUsername() != null && !currentUser.getUsername().trim().isEmpty()) {
            return currentUser.getUsername();
        }
        
        return "User";
    }

    private String getWelcomeMessage() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        
        if (hour < 12) {
            return "Good Morning!";
        } else if (hour < 17) {
            return "Good Afternoon!";
        } else {
            return "Good Evening!";
        }
    }

    private void refreshDashboardData() {
        if (currentUser == null) {
            Log.w(TAG, "Cannot refresh dashboard data: currentUser is null");
            return;
        }
        
        new Thread(() -> {
            try {
                // Check and reset budgets if new month
                if (currentUser != null && budgetResetManager != null) {
                    boolean wasNewMonth = preferenceManager.isNewMonth();
                    budgetResetManager.checkAndResetBudgets(currentUser.getId());
                    
                    // Show notification if budgets were reset
                    if (wasNewMonth && getActivity() != null && !getActivity().isFinishing()) {
                        getActivity().runOnUiThread(() -> showBudgetResetNotification());
                    }
                }
                
                // Load all dashboard data
                loadMonthlyBudgets();
                loadMonthlyExpenses();
                loadActiveBudgets();
                loadRecentExpenses();
                
                if (getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> {
                        updateMonthlyOverview();
                        updateRecentExpenses();
                        updateChart();
                    });
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error refreshing dashboard data", e);
                if (getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> 
                        showError("Failed to refresh data"));
                }
            }
        }).start();
    }
    
    private void loadMonthlyBudgets() {
        try {
            // Get current month's budgets
            Calendar calendar = Calendar.getInstance();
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
            
            // Get all budgets for current user
            List<BudgetModel> allBudgets = budgetRepository.getAllBudgets(currentUser.getId());
            totalMonthlyBudget = 0.0;
            
            if (allBudgets != null) {
                for (BudgetModel budget : allBudgets) {
                    if (budget != null && 
                        budget.getUserId() == currentUser.getId() && 
                        budget.isActive() &&
                        isCurrentMonthBudget(budget, monthStart, monthEnd)) {
                        totalMonthlyBudget += budget.getBudgetAmount();
                    }
                }
            }
            
            Log.d(TAG, "Monthly budget loaded: " + CurrencyFormatter.formatAmountCompact(getContext(), totalMonthlyBudget));
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading monthly budgets", e);
            totalMonthlyBudget = 0.0;
        }
    }
    
    private boolean isCurrentMonthBudget(BudgetModel budget, Date monthStart, Date monthEnd) {
        // Check if budget is for current month
        Date budgetStart = budget.getStartDate();
        Date budgetEnd = budget.getEndDate();
        
        if (budgetStart == null || budgetEnd == null) {
            // If no specific dates, assume it's a monthly budget for current month
            return "MONTHLY".equals(budget.getPeriod());
        }
        
        // Check if budget period overlaps with current month
        return !(budgetEnd.before(monthStart) || budgetStart.after(monthEnd));
    }

    private void loadMonthlyExpenses() {
                    try {
                // ExpenseRepository doesn't have open() method
                
                // Get current month expenses
                Calendar calendar = Calendar.getInstance();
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
                
                // ✅ Get expenses for current user and date range - more efficient
                List<ExpenseModel> monthlyExpenses = expenseRepository.getExpensesByUserIdAndDateRange(
                    currentUser.getId(), monthStart, monthEnd);
                
                totalMonthlySpent = 0.0;
                for (ExpenseModel expense : monthlyExpenses) {
                    if (expense != null) {
                        totalMonthlySpent += expense.getAmount();
                    }
                }
                
                Log.d(TAG, "Monthly expenses loaded: $" + totalMonthlySpent);
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading monthly expenses", e);
            }
    }

    private void loadActiveBudgets() {
        try {
            budgetRepository.open();
            activeBudgets = budgetRepository.getActiveBudgets(currentUser.getId());
            
            totalBudgetAmount = 0.0;
            double totalSpent = 0.0;
            
            for (BudgetModel budget : activeBudgets) {
                if (budget != null) {
                    totalBudgetAmount += budget.getBudgetAmount();
                    totalSpent += budget.getSpentAmount();
                }
            }
            
            totalBudgetRemaining = totalBudgetAmount - totalSpent;
            
            Log.d(TAG, "Active budgets loaded: " + activeBudgets.size() + 
                      ", Total: $" + totalBudgetAmount + 
                      ", Remaining: $" + totalBudgetRemaining);
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading active budgets", e);
        } finally {
            budgetRepository.close();
        }
    }

    private void loadRecentExpenses() {
        try {
            // ExpenseRepository doesn't have open() method
            List<ExpenseModel> expenses = expenseRepository.getRecentExpenses(5);
            
            if (expenses != null) {
                recentExpenses.clear();
                // Filter by current user
                for (ExpenseModel expense : expenses) {
                    if (expense != null && expense.getUserId() == currentUser.getId()) {
                        recentExpenses.add(expense);
                    }
                }
            } else {
                recentExpenses.clear();
            }
            
            Log.d(TAG, "Recent expenses loaded: " + recentExpenses.size());
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading recent expenses", e);
            if (recentExpenses == null) {
                recentExpenses = new ArrayList<>();
            }
        }
    }

    private void updateMonthlyOverview() {
        // Calculate monthly balance (Budget - Expenses)
        monthlyBalance = totalMonthlyBudget - totalMonthlySpent;
        
        // Update total budget
        if (tvTotalBudget != null) {
            tvTotalBudget.setText(CurrencyFormatter.formatAmountCompact(getContext(), totalMonthlyBudget));
        }
        
        // Update total spent
        if (tvTotalSpent != null) {
            tvTotalSpent.setText(CurrencyFormatter.formatAmountCompact(getContext(), totalMonthlySpent));
        }
        
        // Update balance with appropriate color
        if (tvBalance != null) {
            tvBalance.setText(CurrencyFormatter.formatAmountCompact(getContext(), monthlyBalance));
            
            // Set color based on balance
            if (monthlyBalance > 0) {
                tvBalance.setTextColor(getResources().getColor(R.color.success, null));
            } else if (monthlyBalance < 0) {
                tvBalance.setTextColor(getResources().getColor(R.color.error, null));
            } else {
                tvBalance.setTextColor(getResources().getColor(R.color.text_primary, null));
            }
        }
        
        // Update progress bar and text (based on budget vs expenses)
        if (progressBudget != null && totalMonthlyBudget > 0) {
            int progress = (int) ((totalMonthlySpent / totalMonthlyBudget) * 100);
            progressBudget.setProgress(Math.min(progress, 100));
            
            // Update progress text
            if (tvBudgetProgress != null) {
                tvBudgetProgress.setText(String.format("%d%% used", progress));
            }
            
            // Change color based on spending percentage of budget
            if (progress >= 100) {
                progressBudget.setProgressTintList(
                    getResources().getColorStateList(R.color.error, null));
            } else if (progress >= 80) {
                progressBudget.setProgressTintList(
                    getResources().getColorStateList(R.color.warning, null));
            } else {
                progressBudget.setProgressTintList(
                    getResources().getColorStateList(R.color.primary, null));
            }
        } else {
            if (progressBudget != null) {
                progressBudget.setProgress(0);
            }
            if (tvBudgetProgress != null) {
                if (totalMonthlyBudget == 0) {
                    tvBudgetProgress.setText("No budget set");
                } else {
                    tvBudgetProgress.setText("0% used");
                }
            }
        }
        
        Log.d(TAG, "Monthly overview updated - Budget: " + 
              CurrencyFormatter.formatAmountCompact(getContext(), totalMonthlyBudget) + 
              ", Spent: " + CurrencyFormatter.formatAmountCompact(getContext(), totalMonthlySpent) + 
              ", Balance: " + CurrencyFormatter.formatAmountCompact(getContext(), monthlyBalance));
    }

    private void updateRecentExpenses() {
        if (expenseAdapter != null && recentExpenses != null) {
            expenseAdapter.updateExpenses(recentExpenses);
        }
    }

    private void updateChart() {
        if (pieChart == null) return;
        
        new Thread(() -> {
            try {
                // Get spending data by categories from current month expenses
                Map<String, Double> categorySpending = getCategorySpendingData();
                
                getActivity().runOnUiThread(() -> {
                    updatePieChart(categorySpending);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading chart data", e);
                getActivity().runOnUiThread(() -> {
                    pieChart.clear();
                    pieChart.setNoDataText("Error loading spending data");
                    pieChart.invalidate();
                });
            }
        }).start();
    }
    
    private Map<String, Double> getCategorySpendingData() {
        Map<String, Double> categorySpending = new HashMap<>();
        
        try {
            // Use ALL monthly expenses instead of just recent ones
            List<ExpenseModel> monthlyExpenses = getMonthlyExpenses();
            
            if (monthlyExpenses != null && !monthlyExpenses.isEmpty()) {
                Log.d(TAG, "Using " + monthlyExpenses.size() + " monthly expenses for chart");
                
                // Load all categories once for efficiency
                Map<Integer, String> categoryCache = loadCategoryCache();
                
                // Group by category
                for (ExpenseModel expense : monthlyExpenses) {
                    String categoryName = getCategoryNameForExpense(expense, categoryCache);
                    
                    double currentAmount = categorySpending.getOrDefault(categoryName, 0.0);
                    categorySpending.put(categoryName, currentAmount + expense.getAmount());
                }
                
                Log.d(TAG, "Chart categories: " + categorySpending.keySet());
            } else {
                Log.d(TAG, "No monthly expenses available for chart");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting category spending data", e);
        }
        
        return categorySpending;
    }
    
    private List<ExpenseModel> getMonthlyExpenses() {
        List<ExpenseModel> monthlyExpenses = new ArrayList<>();
        
        try {
            // Get current month date range
            Calendar calendar = Calendar.getInstance();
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
            
            // Get all expenses and filter by date and user
            List<ExpenseModel> allExpenses = expenseRepository.getAllExpenses();
            
            for (ExpenseModel expense : allExpenses) {
                if (expense != null && 
                    expense.getUserId() == currentUser.getId() && 
                    expense.getTransactionDate() != null &&
                    expense.getTransactionDate().compareTo(monthStart) >= 0 &&
                    expense.getTransactionDate().compareTo(monthEnd) <= 0) {
                    monthlyExpenses.add(expense);
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting monthly expenses", e);
        }
        
        return monthlyExpenses;
    }
    
    private Map<Integer, String> loadCategoryCache() {
        Map<Integer, String> categoryCache = new HashMap<>();
        
        try {
            CategoryRepository categoryRepository = new CategoryRepository(getContext());
            
            // Try to load actual categories from database
            try {
                // ✅ Get categories for current user only
                List<CategoryModel> categories = categoryRepository.getActiveCategoriesByUserId(currentUser.getId());
                for (CategoryModel category : categories) {
                    if (category != null && category.getName() != null) {
                        categoryCache.put(category.getId(), category.getName());
                    }
                }
                Log.d(TAG, "Loaded " + categoryCache.size() + " categories from database");
            } catch (Exception e) {
                Log.w(TAG, "Could not load categories from database, using defaults", e);
            }
            
            // Add default categories if database is empty or failed
            if (categoryCache.isEmpty()) {
                categoryCache.put(1, "Food & Dining");
                categoryCache.put(2, "Transportation");
                categoryCache.put(3, "Education");
                categoryCache.put(4, "Entertainment");
                categoryCache.put(5, "Healthcare");
                categoryCache.put(6, "Shopping");
                categoryCache.put(7, "Other");
                Log.d(TAG, "Using default categories");
            }
            
            // Log the mapping for debugging
            Log.d(TAG, "Category cache loaded:");
            for (Map.Entry<Integer, String> entry : categoryCache.entrySet()) {
                Log.d(TAG, "  CategoryId " + entry.getKey() + " → " + entry.getValue());
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading category cache", e);
            // Fallback to basic categories
            categoryCache.put(1, "Food");
            categoryCache.put(2, "Transport");
            categoryCache.put(3, "Education");
            categoryCache.put(4, "Entertainment");
            categoryCache.put(5, "Healthcare");
            categoryCache.put(6, "Shopping");
            categoryCache.put(7, "Other");
        }
        
        return categoryCache;
    }
    
    private String getCategoryNameForExpense(ExpenseModel expense, Map<Integer, String> categoryCache) {
        // Get actual category name from categoryId using cache
        if (expense.getCategoryId() > 0 && categoryCache.containsKey(expense.getCategoryId())) {
            String categoryName = categoryCache.get(expense.getCategoryId());
            if (categoryName != null && !categoryName.trim().isEmpty()) {
                return categoryName;
            }
        }
        
        // Fallback to title-based mapping if no category found
        if (expense.getTitle() != null && !expense.getTitle().trim().isEmpty()) {
            String title = expense.getTitle().toLowerCase();
            
            // Simple category mapping based on common keywords
            if (title.contains("food") || title.contains("restaurant") || title.contains("eat")) {
                return "Food & Dining";
            } else if (title.contains("transport") || title.contains("bus") || title.contains("taxi")) {
                return "Transportation";
            } else if (title.contains("shop") || title.contains("buy") || title.contains("purchase")) {
                return "Shopping";
            } else if (title.contains("study") || title.contains("book") || title.contains("school")) {
                return "Education";
            } else if (title.contains("health") || title.contains("medical") || title.contains("doctor")) {
                return "Healthcare";
            } else if (title.contains("entertainment") || title.contains("movie") || title.contains("game")) {
                return "Entertainment";
            }
        }
        
        return "Other";
    }
    
    private void updatePieChart(Map<String, Double> categorySpending) {
        try {
            List<PieEntry> entries = new ArrayList<>();
            List<Integer> colors = new ArrayList<>();
            
            // Predefined colors for categories
            int[] chartColors = {
                Color.parseColor("#FF6B6B"), // Red
                Color.parseColor("#4ECDC4"), // Teal
                Color.parseColor("#45B7D1"), // Blue
                Color.parseColor("#96CEB4"), // Green
                Color.parseColor("#FFEAA7"), // Yellow
                Color.parseColor("#DDA0DD"), // Plum
                Color.parseColor("#98D8C8"), // Mint
                Color.parseColor("#F7DC6F"), // Light Yellow
                Color.parseColor("#BB8FCE"), // Light Purple
                Color.parseColor("#85C1E9")  // Light Blue
            };
            
            // Calculate total spent and total budget
            double totalSpent = categorySpending.values().stream().mapToDouble(Double::doubleValue).sum();
            double totalBudget = totalBudgetAmount > 0 ? totalBudgetAmount : totalSpent; // Use total budget if available
            
            Log.d(TAG, String.format("Chart calculation: TotalSpent=%.2f, TotalBudget=%.2f", totalSpent, totalBudget));
            
            // Add spending categories as percentage of total budget
            int colorIndex = 0;
            for (Map.Entry<String, Double> entry : categorySpending.entrySet()) {
                if (entry.getValue() > 0) {
                    // Calculate percentage of total budget (not just spent amount)
                    double percentage = (entry.getValue() / totalBudget) * 100;
                    
                    // Shorten category names for better display
                    String displayName = shortenCategoryName(entry.getKey());
                    
                    entries.add(new PieEntry(entry.getValue().floatValue(), 
                        displayName + String.format(" (%.1f%%)", percentage)));
                    colors.add(chartColors[colorIndex % chartColors.length]);
                    colorIndex++;
                    
                    Log.d(TAG, String.format("  %s: %.2f (%.1f%% of budget)", 
                        entry.getKey(), entry.getValue(), percentage));
                }
            }
            
            // Add "Remaining Budget" slice if there's budget left
            if (totalBudget > totalSpent) {
                double remaining = totalBudget - totalSpent;
                double remainingPercentage = (remaining / totalBudget) * 100;
                entries.add(new PieEntry((float) remaining, 
                    String.format("Remaining Budget (%.1f%%)", remainingPercentage)));
                colors.add(Color.parseColor("#E8E8E8")); // Light gray for remaining
                
                Log.d(TAG, String.format("  Remaining Budget: %.2f (%.1f%% of budget)", 
                    remaining, remainingPercentage));
            }
            
            if (!entries.isEmpty()) {
                PieDataSet dataSet = new PieDataSet(entries, "Budget Usage");
                dataSet.setColors(colors);
                dataSet.setValueTextSize(10f);
                dataSet.setValueTextColor(Color.WHITE);
                dataSet.setValueFormatter(new PercentFormatter(pieChart));
                dataSet.setSliceSpace(2f);
                dataSet.setSelectionShift(8f);
                
                PieData data = new PieData(dataSet);
                pieChart.setData(data);
                pieChart.setUsePercentValues(true);
                pieChart.getDescription().setEnabled(false);
                pieChart.setDrawHoleEnabled(true);
                pieChart.setHoleRadius(35f);
                pieChart.setTransparentCircleRadius(40f);
                pieChart.setHoleColor(Color.TRANSPARENT);
                
                // Enhanced center text showing budget usage
                double usagePercentage = (totalSpent / totalBudget) * 100;
                String centerText = String.format("Spending Overview\n%.1f%% Used\n%s", 
                    usagePercentage,
                    formatCompactAmount(totalSpent));
                
                pieChart.setCenterText(centerText);
                pieChart.setCenterTextSize(12f);
                pieChart.setCenterTextColor(getResources().getColor(R.color.text_primary, null));
                
                // Enhanced Legend
                pieChart.getLegend().setEnabled(true);
                pieChart.getLegend().setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
                pieChart.getLegend().setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
                pieChart.getLegend().setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
                pieChart.getLegend().setDrawInside(false);
                pieChart.getLegend().setWordWrapEnabled(true);
                pieChart.getLegend().setTextSize(8f);
                pieChart.getLegend().setMaxSizePercent(0.8f);
                pieChart.getLegend().setFormSize(8f);
                pieChart.getLegend().setXEntrySpace(4f);
                pieChart.getLegend().setYEntrySpace(2f);
                
                pieChart.animateY(1000);
                pieChart.invalidate();
                
                Log.d(TAG, String.format("Pie chart updated: %.1f%% budget used (%s/%s)", 
                    usagePercentage, 
                    CurrencyFormatter.formatAmount(getContext(), totalSpent),
                    CurrencyFormatter.formatAmount(getContext(), totalBudget)));
            } else {
                // Clear chart if no data
                pieChart.clear();
                pieChart.setNoDataText("No spending data available\nAdd some expenses to see the chart");
                pieChart.setNoDataTextColor(getResources().getColor(R.color.text_secondary, null));
                pieChart.invalidate();
                Log.d(TAG, "No spending data for chart");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating pie chart", e);
        }
    }

    private void navigateToExpenseDetails(ExpenseModel expense) {
        // TODO: Implement expense details activity
        Toast.makeText(getContext(), "Expense: " + expense.getTitle(), Toast.LENGTH_SHORT).show();
    }

    private void redirectToLogin() {
        if (getActivity() != null) {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            getActivity().finish();
        }
    }

    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
    
    private void showBudgetResetNotification() {
        if (getContext() == null) return;
        
        try {
            // Show toast notification
            Toast.makeText(getContext(), 
                getString(R.string.budget_reset_message), 
                Toast.LENGTH_LONG).show();
            
            // Log for debugging
            Log.i(TAG, "Budget reset notification shown to user");
            
            // TODO: Could add a more prominent notification like AlertDialog or Snackbar
            // if needed for better user experience
            
        } catch (Exception e) {
            Log.e(TAG, "Error showing budget reset notification", e);
        }
    }

    // Public method for MenuActivity to refresh data
    @Override
    public void refreshData() {
        refreshDashboardData();
    }
    
    /**
     * Helper method to shorten category names for better chart display
     */
    private String shortenCategoryName(String categoryName) {
        if (categoryName == null) return "Other";
        
        // Map long category names to shorter versions
        switch (categoryName.toLowerCase()) {
            case "food & dining":
            case "food and dining":
                return "Food";
            case "transportation":
                return "Transport";
            case "entertainment":
                return "Fun";
            case "healthcare":
                return "Health";
            case "education":
                return "Education";
            case "shopping":
                return "Shopping";
            default:
                // Truncate if too long
                if (categoryName.length() > 8) {
                    return categoryName.substring(0, 6) + "..";
                }
                return categoryName;
        }
    }
    
    // Recurring expense generation method removed
    
    /**
     * Helper method to format amounts in compact form
     */
    private String formatCompactAmount(double amount) {
        if (amount >= 1000000) {
            return String.format("%.1fM", amount / 1000000);
        } else if (amount >= 1000) {
            return String.format("%.0fK", amount / 1000);
        } else {
            return String.format("%.0f", amount);
        }
    }

    /**
     * ✅ DEBUG: Test budget alerts and chart data
     */
    private void debugBudgetAlerts() {
        Toast.makeText(getContext(), "🔍 Debugging Budget Alerts & Chart...", Toast.LENGTH_SHORT).show();
        
        new Thread(() -> {
            try {
                // Debug budget alerts
                BudgetAlertDebugger.debugBudgetAlerts(getContext());
                
                // Debug chart data
                debugChartData();
                
                // Send test notification
                BudgetAlertDebugger.sendTestNotification(getContext());
                
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "✅ Debug completed! Check logs.", Toast.LENGTH_LONG).show();
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error in debug", e);
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "❌ Debug failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
    
    private void debugChartData() {
        Log.d(TAG, "=== CHART DATA DEBUG ===");
        
        if (recentExpenses != null && !recentExpenses.isEmpty()) {
            Log.d(TAG, "Recent expenses count: " + recentExpenses.size());
            
            for (int i = 0; i < Math.min(recentExpenses.size(), 5); i++) {
                ExpenseModel expense = recentExpenses.get(i);
                Log.d(TAG, String.format("Expense %d: Title='%s', Amount=%.2f, CategoryId=%d", 
                    i + 1, expense.getTitle(), expense.getAmount(), expense.getCategoryId()));
            }
            
            // Test category mapping
            Map<String, Double> categorySpending = getCategorySpendingData();
            Log.d(TAG, "Category spending breakdown:");
            for (Map.Entry<String, Double> entry : categorySpending.entrySet()) {
                Log.d(TAG, String.format("  %s: %.2f", entry.getKey(), entry.getValue()));
            }
        } else {
            Log.d(TAG, "No recent expenses found for chart");
        }
        
        Log.d(TAG, "=== CHART DATA DEBUG END ===");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Repositories manage their own connections per method call
        // No need to manually close connections
    }
}
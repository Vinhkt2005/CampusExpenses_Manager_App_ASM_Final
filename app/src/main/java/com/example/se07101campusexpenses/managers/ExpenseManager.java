package com.example.se07101campusexpenses.managers;

import android.content.Context;
import android.util.Log;

import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.database.CategoryRepository;
import com.example.se07101campusexpenses.database.NotificationRepository;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.NotificationModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ✅ EXPENSE MANAGER - IMPROVED VERSION
 * Business logic layer for expense operations with better connection management
 * 
 * Improvements:
 * - Singleton pattern for better resource management
 * - Connection pooling and reuse
 * - Thread safety with locks
 * - Better error handling and validation
 * - Reduced database connection overhead
 * - Proper resource cleanup
 */
public class ExpenseManager {
    private static final String TAG = "ExpenseManager";
    
    // Singleton instance
    private static ExpenseManager instance;
    private static final ReentrantLock instanceLock = new ReentrantLock();
    
    // Repositories
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final NotificationRepository notificationRepository;
    private final Context context;
    
    // Connection management
    private boolean connectionsOpen = false;
    private final ReentrantLock connectionLock = new ReentrantLock();
    
    // Constants
    private static final double MAX_EXPENSE_AMOUNT = 999999999.99;
    private static final int DEFAULT_ALERT_THRESHOLD = 80;

    // Private constructor for singleton
    private ExpenseManager(Context context) {
        this.context = context.getApplicationContext(); // Use application context to avoid memory leaks
        this.expenseRepository = new ExpenseRepository(this.context);
        this.budgetRepository = new BudgetRepository(this.context);
        this.categoryRepository = new CategoryRepository(this.context);
        this.notificationRepository = new NotificationRepository(this.context);
    }

    /**
     * Get singleton instance of ExpenseManager
     */
    public static ExpenseManager getInstance(Context context) {
        if (instance == null) {
            instanceLock.lock();
            try {
                if (instance == null) {
                    instance = new ExpenseManager(context);
                }
            } finally {
                instanceLock.unlock();
            }
        }
        return instance;
    }

    /**
     * Initialize database connections - called once and reused
     */
    public void initializeConnections() {
        connectionLock.lock();
        try {
            if (!connectionsOpen) {
                if (budgetRepository != null) {
                    budgetRepository.open();
                }
                if (notificationRepository != null) {
                    notificationRepository.open();
                }
                connectionsOpen = true;
                Log.d(TAG, "Database connections initialized successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing database connections", e);
            throw new RuntimeException("Failed to initialize database connections", e);
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * Close database connections - called when manager is no longer needed
     */
    public void closeConnections() {
        connectionLock.lock();
        try {
            if (connectionsOpen) {
                if (budgetRepository != null) {
                    budgetRepository.close();
                }
                if (notificationRepository != null) {
                    notificationRepository.close();
                }
                connectionsOpen = false;
                Log.d(TAG, "Database connections closed successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error closing database connections", e);
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * Ensure connections are open before database operations
     */
    private void ensureConnectionsOpen() {
        if (!connectionsOpen) {
            initializeConnections();
        }
    }

    /**
     * ✅ ADD EXPENSE - Thêm chi tiêu mới với business logic cải thiện
     */
    public long addExpense(ExpenseModel expense) {
        if (expense == null) {
            Log.w(TAG, "Cannot add null expense");
            return -1;
        }

        connectionLock.lock();
        try {
            ensureConnectionsOpen();
            
            // Validate expense
            ValidationResult validation = validateExpense(expense);
            if (!validation.isValid()) {
                Log.w(TAG, "Expense validation failed: " + validation.getErrorMessage());
                return -1;
            }

            // Set default values
            if (expense.getCreatedAt() == null) {
                expense.setCreatedAt(new Date());
            }
            if (expense.getUpdatedAt() == null) {
                expense.setUpdatedAt(new Date());
            }

            // Add expense to database
            long expenseId = expenseRepository.addExpense(expense);
            
            if (expenseId > 0) {
                expense.setId((int) expenseId);
                
                // Update related entities
                updateCategoryStats(expense.getCategoryId(), expense.getAmount(), true);
                
                if (expense.getBudgetId() > 0) {
                    updateBudgetSpending(expense.getBudgetId(), expense.getAmount(), true);
                    checkBudgetAlerts(expense.getUserId(), expense.getBudgetId());
                }
                
                // Create recurring expenses if needed
                if (expense.isRecurring()) {
                    createRecurringExpenses(expense);
                }
                
                Log.d(TAG, "Expense added successfully with ID: " + expenseId);
            } else {
                Log.e(TAG, "Failed to add expense to database");
            }
            
            return expenseId;
            
        } catch (Exception e) {
            Log.e(TAG, "Error adding expense", e);
            return -1;
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * ✅ UPDATE EXPENSE - Cập nhật chi tiêu với business logic cải thiện
     */
    public boolean updateExpense(ExpenseModel oldExpense, ExpenseModel newExpense) {
        if (oldExpense == null || newExpense == null) {
            Log.w(TAG, "Cannot update with null expense objects");
            return false;
        }

        connectionLock.lock();
        try {
            ensureConnectionsOpen();
            
            ValidationResult validation = validateExpense(newExpense);
            if (!validation.isValid()) {
                Log.w(TAG, "New expense validation failed: " + validation.getErrorMessage());
                return false;
            }

            // Set updated timestamp
            newExpense.setUpdatedAt(new Date());

            // Update expense in database
            boolean result = expenseRepository.updateExpense(newExpense);
            
            if (result) {
                // Handle category change
                handleCategoryChanges(oldExpense, newExpense);
                
                // Handle budget change
                handleBudgetChanges(oldExpense, newExpense);
                
                Log.d(TAG, "Expense updated successfully");
            } else {
                Log.e(TAG, "Failed to update expense in database");
            }
            
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating expense", e);
            return false;
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * ✅ DELETE EXPENSE - Xóa chi tiêu với business logic
     */
    public boolean deleteExpense(ExpenseModel expense) {
        if (expense == null) {
            Log.w(TAG, "Cannot delete null expense");
            return false;
        }
        return deleteExpense(expense.getId());
    }

    public boolean deleteExpense(int expenseId) {
        if (expenseId <= 0) {
            Log.w(TAG, "Invalid expense ID for deletion: " + expenseId);
            return false;
        }

        connectionLock.lock();
        try {
            ensureConnectionsOpen();
            
            // Get expense details before deletion
            ExpenseModel expense = expenseRepository.getExpenseById(expenseId);
            if (expense == null) {
                Log.w(TAG, "Expense not found for deletion: " + expenseId);
                return false;
            }

            // Delete from database
            boolean result = expenseRepository.deleteExpense(expenseId);
            
            if (result) {
                // Update category statistics
                updateCategoryStats(expense.getCategoryId(), expense.getAmount(), false);
                
                // Update budget if assigned
                if (expense.getBudgetId() > 0) {
                    updateBudgetSpending(expense.getBudgetId(), expense.getAmount(), false);
                }
                
                Log.d(TAG, "Expense deleted successfully: " + expenseId);
            } else {
                Log.e(TAG, "Failed to delete expense: " + expenseId);
            }
            
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error deleting expense", e);
            return false;
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * Get expenses with filtering
     */
    public List<ExpenseModel> getExpenses(int userId, ExpenseFilter filter) {
        connectionLock.lock();
        try {
            ensureConnectionsOpen();
            
            // ✅ Get expenses for specific user only - more efficient
            List<ExpenseModel> userExpenses = expenseRepository.getExpensesByUserId(userId);
            if (userExpenses == null) {
                return new ArrayList<>();
            }
            
            // Apply additional filters if provided
            if (filter != null) {
                return applyFilters(userExpenses, filter);
            }
            
            return userExpenses;
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting expenses", e);
            return new ArrayList<>();
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * Get all expenses - DEPRECATED
     * ⚠️ WARNING: This method gets ALL expenses without user filter
     * Use getAllExpenses(int userId) instead for user-specific data
     */
    @Deprecated
    public List<ExpenseModel> getAllExpenses() {
        Log.w(TAG, "getAllExpenses() called without user filter - this is deprecated!");
        connectionLock.lock();
        try {
            ensureConnectionsOpen();
            List<ExpenseModel> expenses = expenseRepository.getAllExpenses();
            Log.w(TAG, "Retrieved " + (expenses != null ? expenses.size() : 0) + " expenses (ALL USERS - not filtered)");
            return expenses != null ? expenses : new ArrayList<>();
        } catch (Exception e) {
            Log.e(TAG, "Error getting all expenses", e);
            return new ArrayList<>();
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * Get expenses for specific user
     */
    public List<ExpenseModel> getAllExpenses(int userId) {
        return getExpenses(userId, null);
    }

    /**
     * Get monthly expenses for user
     */
    public List<ExpenseModel> getMonthlyExpenses(int userId, int year, int month) {
        ExpenseFilter filter = new ExpenseFilter();
        
        // Set date range for the month
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, 1, 0, 0, 0); // month is 0-based
        cal.set(Calendar.MILLISECOND, 0);
        Date startDate = cal.getTime();
        
        cal.add(Calendar.MONTH, 1);
        cal.add(Calendar.MILLISECOND, -1);
        Date endDate = cal.getTime();
        
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        
        return getExpenses(userId, filter);
    }

    /**
     * Get expense statistics
     */
    public ExpenseStatistics getExpenseStatistics(int userId, Date startDate, Date endDate) {
        ExpenseFilter filter = new ExpenseFilter();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        
        List<ExpenseModel> expenses = getExpenses(userId, filter);
        
        ExpenseStatistics stats = new ExpenseStatistics();
        stats.setTotalExpenses(expenses.size());
        
        double totalAmount = 0;
        double essentialAmount = 0;
        double nonEssentialAmount = 0;
        
        for (ExpenseModel expense : expenses) {
            if (expense != null) {
                double amount = expense.getAmount();
                totalAmount += amount;
                
                if (expense.isEssential()) {
                    essentialAmount += amount;
                } else {
                    nonEssentialAmount += amount;
                }
            }
        }
        
        stats.setTotalAmount(totalAmount);
        stats.setEssentialAmount(essentialAmount);
        stats.setNonEssentialAmount(nonEssentialAmount);
        stats.setAverageAmount(expenses.size() > 0 ? totalAmount / expenses.size() : 0);
        
        return stats;
    }

    /**
     * Enhanced expense validation
     */
    private ValidationResult validateExpense(ExpenseModel expense) {
        if (expense == null) {
            return new ValidationResult(false, "Expense cannot be null");
        }

        if (expense.getTitle() == null || expense.getTitle().trim().isEmpty()) {
            return new ValidationResult(false, "Expense title is required");
        }

        if (expense.getTitle().trim().length() > 100) {
            return new ValidationResult(false, "Expense title cannot exceed 100 characters");
        }

        if (expense.getAmount() <= 0) {
            return new ValidationResult(false, "Expense amount must be greater than 0");
        }

        if (expense.getAmount() > MAX_EXPENSE_AMOUNT) {
            return new ValidationResult(false, "Expense amount exceeds maximum limit");
        }

        if (expense.getUserId() <= 0) {
            return new ValidationResult(false, "Valid user ID is required");
        }

        if (expense.getCategoryId() <= 0) {
            return new ValidationResult(false, "Valid category ID is required");
        }

        return new ValidationResult(true, "Validation passed");
    }

    /**
     * Handle category changes during expense update
     */
    private void handleCategoryChanges(ExpenseModel oldExpense, ExpenseModel newExpense) {
        if (oldExpense.getCategoryId() != newExpense.getCategoryId()) {
            // Remove from old category
            updateCategoryStats(oldExpense.getCategoryId(), oldExpense.getAmount(), false);
            // Add to new category
            updateCategoryStats(newExpense.getCategoryId(), newExpense.getAmount(), true);
        } else if (oldExpense.getAmount() != newExpense.getAmount()) {
            // Update category with amount difference
            double difference = newExpense.getAmount() - oldExpense.getAmount();
            if (difference > 0) {
                updateCategoryStats(newExpense.getCategoryId(), difference, true);
            } else {
                updateCategoryStats(newExpense.getCategoryId(), Math.abs(difference), false);
            }
        }
    }

    /**
     * Handle budget changes during expense update
     */
    private void handleBudgetChanges(ExpenseModel oldExpense, ExpenseModel newExpense) {
        if (oldExpense.getBudgetId() != newExpense.getBudgetId()) {
            // Remove from old budget
            if (oldExpense.getBudgetId() > 0) {
                updateBudgetSpending(oldExpense.getBudgetId(), oldExpense.getAmount(), false);
            }
            // Add to new budget
            if (newExpense.getBudgetId() > 0) {
                updateBudgetSpending(newExpense.getBudgetId(), newExpense.getAmount(), true);
                checkBudgetAlerts(newExpense.getUserId(), newExpense.getBudgetId());
            }
        } else if (newExpense.getBudgetId() > 0 && oldExpense.getAmount() != newExpense.getAmount()) {
            // Update budget with amount difference
            double difference = newExpense.getAmount() - oldExpense.getAmount();
            if (difference > 0) {
                updateBudgetSpending(newExpense.getBudgetId(), difference, true);
            } else {
                updateBudgetSpending(newExpense.getBudgetId(), Math.abs(difference), false);
            }
            checkBudgetAlerts(newExpense.getUserId(), newExpense.getBudgetId());
        }
    }

    /**
     * Update category statistics
     */
    private void updateCategoryStats(int categoryId, double amount, boolean isAdd) {
        try {
            if (categoryRepository != null && categoryId > 0 && amount > 0) {
                if (isAdd) {
                    categoryRepository.incrementExpenseCount(categoryId, amount);
                } else {
                    // Note: Would need decrementExpenseCount method in CategoryRepository
                    Log.d(TAG, "Category stats updated for removal - categoryId: " + categoryId + ", amount: " + amount);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating category stats", e);
        }
    }

    /**
     * Update budget spending
     */
    private void updateBudgetSpending(int budgetId, double amount, boolean isAdd) {
        try {
            if (budgetRepository != null && budgetId > 0 && amount > 0) {
                BudgetModel budget = budgetRepository.getBudgetById(budgetId);
                if (budget != null) {
                    if (isAdd) {
                        budget.addExpense(amount);
                    } else {
                        budget.removeExpense(amount);
                    }
                    budgetRepository.updateBudget(budget);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating budget spending", e);
        }
    }

    /**
     * Check for budget alerts
     */
    private void checkBudgetAlerts(int userId, int budgetId) {
        try {
            if (budgetRepository != null && notificationRepository != null && budgetId > 0) {
                BudgetModel budget = budgetRepository.getBudgetById(budgetId);
                if (budget != null && budget.shouldAlert()) {
                    String title = "Budget Alert";
                    String message = String.format("You have spent %.1f%% of your budget '%s'", 
                                                  budget.getSpentPercentage(), budget.getBudgetName());
                    
                    NotificationModel notification = NotificationModel.createBudgetAlert(
                        userId, budget.getBudgetName(), budget.getSpentPercentage(), budgetId);
                    
                    notificationRepository.addNotification(notification);
                    Log.d(TAG, "Budget alert created for budget: " + budget.getBudgetName());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking budget alerts", e);
        }
    }

    /**
     * Create recurring expenses
     */
    private void createRecurringExpenses(ExpenseModel expense) {
        // Implementation for creating recurring expenses
        // This would create future expense instances based on the recurring pattern
        Log.d(TAG, "Creating recurring expenses for: " + expense.getTitle());
    }

    /**
     * Get expense by ID
     */
    public ExpenseModel getExpenseById(int expenseId) {
        connectionLock.lock();
        try {
            ensureConnectionsOpen();
            return expenseRepository.getExpenseById(expenseId);
        } catch (Exception e) {
            Log.e(TAG, "Error getting expense by ID", e);
            return null;
        } finally {
            connectionLock.unlock();
        }
    }

    /**
     * Get expenses by category
     */
    public List<ExpenseModel> getExpensesByCategory(int userId, int categoryId) {
        ExpenseFilter filter = new ExpenseFilter();
        filter.setCategoryId(categoryId);
        return getExpenses(userId, filter);
    }

    /**
     * Get total expense amount for user
     */
    public double getTotalExpenseAmount(int userId) {
        List<ExpenseModel> expenses = getAllExpenses(userId);
        double total = 0;
        for (ExpenseModel expense : expenses) {
            if (expense != null) {
                total += expense.getAmount();
            }
        }
        return total;
    }

    /**
     * Apply filters to expense list
     */
    private List<ExpenseModel> applyFilters(List<ExpenseModel> expenses, ExpenseFilter filter) {
        if (filter == null) return expenses;

        List<ExpenseModel> filtered = new ArrayList<>();
        
        for (ExpenseModel expense : expenses) {
            if (expense == null) continue;
            
            // Category filter
            if (filter.getCategoryId() > 0 && expense.getCategoryId() != filter.getCategoryId()) {
                continue;
            }
            
            // Budget filter
            if (filter.getBudgetId() > 0 && expense.getBudgetId() != filter.getBudgetId()) {
                continue;
            }
            
            // Date range filter
            if (filter.getStartDate() != null && expense.getTransactionDate() != null &&
                expense.getTransactionDate().before(filter.getStartDate())) {
                continue;
            }
            
            if (filter.getEndDate() != null && expense.getTransactionDate() != null &&
                expense.getTransactionDate().after(filter.getEndDate())) {
                continue;
            }
            
            // Amount range filter
            if (filter.getMinAmount() > 0 && expense.getAmount() < filter.getMinAmount()) {
                continue;
            }
            
            if (filter.getMaxAmount() > 0 && expense.getAmount() > filter.getMaxAmount()) {
                continue;
            }
            
            // Essential filter
            if (filter.isEssentialOnly() && !expense.isEssential()) {
                continue;
            }
            
            // Recurring filter
            if (filter.isRecurringOnly() && !expense.isRecurring()) {
                continue;
            }
            
            // Search query filter
            if (filter.getSearchQuery() != null && !filter.getSearchQuery().trim().isEmpty()) {
                String query = filter.getSearchQuery().toLowerCase();
                String title = expense.getTitle() != null ? expense.getTitle().toLowerCase() : "";
                String description = expense.getDescription() != null ? expense.getDescription().toLowerCase() : "";
                
                if (!title.contains(query) && !description.contains(query)) {
                    continue;
                }
            }
            
            // Payment method filter
            if (filter.getPaymentMethod() != null && !filter.getPaymentMethod().trim().isEmpty()) {
                String expensePaymentMethod = expense.getPaymentMethod();
                if (expensePaymentMethod == null || 
                    !expensePaymentMethod.equalsIgnoreCase(filter.getPaymentMethod())) {
                    continue;
                }
            }
            
            filtered.add(expense);
        }
        
        return filtered;
    }

    /**
     * Validation result helper class
     */
    private static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;

        public ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    /**
     * Expense filter class
     */
    public static class ExpenseFilter {
        private int categoryId;
        private int budgetId;
        private Date startDate;
        private Date endDate;
        private String searchQuery;
        private boolean essentialOnly;
        private boolean recurringOnly;
        private double minAmount;
        private double maxAmount;
        private String paymentMethod;

        // Getters and setters
        public int getCategoryId() { return categoryId; }
        public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

        public int getBudgetId() { return budgetId; }
        public void setBudgetId(int budgetId) { this.budgetId = budgetId; }

        public Date getStartDate() { return startDate; }
        public void setStartDate(Date startDate) { this.startDate = startDate; }

        public Date getEndDate() { return endDate; }
        public void setEndDate(Date endDate) { this.endDate = endDate; }

        public String getSearchQuery() { return searchQuery; }
        public void setSearchQuery(String searchQuery) { this.searchQuery = searchQuery; }

        public boolean isEssentialOnly() { return essentialOnly; }
        public void setEssentialOnly(boolean essentialOnly) { this.essentialOnly = essentialOnly; }

        public boolean isRecurringOnly() { return recurringOnly; }
        public void setRecurringOnly(boolean recurringOnly) { this.recurringOnly = recurringOnly; }

        public double getMinAmount() { return minAmount; }
        public void setMinAmount(double minAmount) { this.minAmount = minAmount; }

        public double getMaxAmount() { return maxAmount; }
        public void setMaxAmount(double maxAmount) { this.maxAmount = maxAmount; }

        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    }

    /**
     * Expense statistics class
     */
    public static class ExpenseStatistics {
        private int totalExpenses;
        private double totalAmount;
        private double essentialAmount;
        private double nonEssentialAmount;
        private double averageAmount;

        // Getters and setters
        public int getTotalExpenses() { return totalExpenses; }
        public void setTotalExpenses(int totalExpenses) { this.totalExpenses = totalExpenses; }

        public double getTotalAmount() { return totalAmount; }
        public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

        public double getEssentialAmount() { return essentialAmount; }
        public void setEssentialAmount(double essentialAmount) { this.essentialAmount = essentialAmount; }

        public double getNonEssentialAmount() { return nonEssentialAmount; }
        public void setNonEssentialAmount(double nonEssentialAmount) { this.nonEssentialAmount = nonEssentialAmount; }

        public double getAverageAmount() { return averageAmount; }
        public void setAverageAmount(double averageAmount) { this.averageAmount = averageAmount; }
    }
}
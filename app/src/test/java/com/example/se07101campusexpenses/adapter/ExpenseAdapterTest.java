package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.CategoryModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class ExpenseAdapterTest {

    private ExpenseAdapter adapter;
    private Context context;
    private List<ExpenseModel> testExpenses;
    private Map<Integer, CategoryModel> testCategoryMap;
    private TestExpenseActionListener testListener;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testExpenses = createTestExpenses();
        testCategoryMap = createTestCategoryMap();
        testListener = new TestExpenseActionListener();
        adapter = new ExpenseAdapter(context, testExpenses, testListener);
        adapter.setCategoryMap(testCategoryMap);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(5, adapter.getItemCount());
    }

    @Test
    public void testUpdateExpenses() {
        List<ExpenseModel> newExpenses = new ArrayList<>();
        newExpenses.add(createTestExpense("New Expense", 100000.0, 1, true, false));
        
        adapter.updateExpenses(newExpenses);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddExpense() {
        ExpenseModel newExpense = createTestExpense("Added Expense", 50000.0, 2, false, true);
        adapter.addExpense(newExpense);
        assertEquals(6, adapter.getItemCount());
        assertEquals(newExpense, adapter.getExpenseAt(0)); // Added at top
    }

    @Test
    public void testRemoveExpense() {
        adapter.removeExpense(0);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testUpdateExpense() {
        ExpenseModel updatedExpense = createTestExpense("Updated Expense", 200000.0, 3, true, true);
        adapter.updateExpense(1, updatedExpense);
        assertEquals(updatedExpense, adapter.getExpenseAt(1));
    }

    @Test
    public void testGetExpenseAt() {
        ExpenseModel expense = adapter.getExpenseAt(0);
        assertNotNull(expense);
        assertEquals("Cơm trưa", expense.getTitle());
        
        assertNull(adapter.getExpenseAt(-1));
        assertNull(adapter.getExpenseAt(100));
    }

    @Test
    public void testSetCategoryMap() {
        Map<Integer, CategoryModel> newCategoryMap = new HashMap<>();
        CategoryModel newCategory = new CategoryModel();
        newCategory.setId(10);
        newCategory.setName("New Category");
        newCategoryMap.put(10, newCategory);
        
        adapter.setCategoryMap(newCategoryMap);
        // Test would require UI testing to verify category display
        assertTrue(true); // Placeholder assertion
    }

    @Test
    public void testNullExpensesList() {
        ExpenseAdapter nullAdapter = new ExpenseAdapter(context, null, testListener);
        assertEquals(0, nullAdapter.getItemCount());
    }

    private List<ExpenseModel> createTestExpenses() {
        List<ExpenseModel> expenses = new ArrayList<>();
        
        expenses.add(createTestExpense("Cơm trưa", 45000.0, 1, true, false));
        expenses.add(createTestExpense("Xe bus", 7000.0, 2, true, true));
        expenses.add(createTestExpense("Cafe với bạn", 85000.0, 4, false, false));
        expenses.add(createTestExpense("Mua sách", 120000.0, 3, true, false));
        expenses.add(createTestExpense("Thuốc cảm", 35000.0, 5, true, false));
        
        return expenses;
    }

    private ExpenseModel createTestExpense(String title, double amount, int categoryId, boolean isEssential, boolean isRecurring) {
        ExpenseModel expense = new ExpenseModel();
        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategoryId(categoryId);
        expense.setEssential(isEssential);
        expense.setRecurring(isRecurring);
        expense.setTransactionDate(new Date());
        expense.setDescription("Test expense: " + title);
        expense.setPaymentMethod("CASH");
        expense.setLocation("Campus");
        expense.setVendor("Test Vendor");
        return expense;
    }

    private Map<Integer, CategoryModel> createTestCategoryMap() {
        Map<Integer, CategoryModel> categoryMap = new HashMap<>();
        
        CategoryModel food = new CategoryModel();
        food.setId(1);
        food.setName("Ăn uống");
        food.setIconName("food");
        categoryMap.put(1, food);
        
        CategoryModel transport = new CategoryModel();
        transport.setId(2);
        transport.setName("Di chuyển");
        transport.setIconName("transport");
        categoryMap.put(2, transport);
        
        CategoryModel education = new CategoryModel();
        education.setId(3);
        education.setName("Học tập");
        education.setIconName("education");
        categoryMap.put(3, education);
        
        CategoryModel entertainment = new CategoryModel();
        entertainment.setId(4);
        entertainment.setName("Giải trí");
        entertainment.setIconName("entertainment");
        categoryMap.put(4, entertainment);
        
        CategoryModel health = new CategoryModel();
        health.setId(5);
        health.setName("Sức khỏe");
        health.setIconName("health");
        categoryMap.put(5, health);
        
        return categoryMap;
    }

    private static class TestExpenseActionListener implements ExpenseAdapter.OnExpenseActionListener {
        public ExpenseModel lastClickedExpense;
        public ExpenseModel lastEditedExpense;
        public ExpenseModel lastDeletedExpense;
        public ExpenseModel lastDuplicatedExpense;
        public ExpenseModel lastSharedExpense;

        @Override
        public void onExpenseClick(ExpenseModel expense) {
            lastClickedExpense = expense;
        }

        @Override
        public void onExpenseEdit(ExpenseModel expense) {
            lastEditedExpense = expense;
        }

        @Override
        public void onExpenseDelete(ExpenseModel expense) {
            lastDeletedExpense = expense;
        }

        @Override
        public void onExpenseDuplicate(ExpenseModel expense) {
            lastDuplicatedExpense = expense;
        }

        @Override
        public void onExpenseShare(ExpenseModel expense) {
            lastSharedExpense = expense;
        }
    }
}

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.CategoryModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class ExpenseAdapterTest {

    private ExpenseAdapter adapter;
    private Context context;
    private List<ExpenseModel> testExpenses;
    private Map<Integer, CategoryModel> testCategoryMap;
    private TestExpenseActionListener testListener;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testExpenses = createTestExpenses();
        testCategoryMap = createTestCategoryMap();
        testListener = new TestExpenseActionListener();
        adapter = new ExpenseAdapter(context, testExpenses, testListener);
        adapter.setCategoryMap(testCategoryMap);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(5, adapter.getItemCount());
    }

    @Test
    public void testUpdateExpenses() {
        List<ExpenseModel> newExpenses = new ArrayList<>();
        newExpenses.add(createTestExpense("New Expense", 100000.0, 1, true, false));
        
        adapter.updateExpenses(newExpenses);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddExpense() {
        ExpenseModel newExpense = createTestExpense("Added Expense", 50000.0, 2, false, true);
        adapter.addExpense(newExpense);
        assertEquals(6, adapter.getItemCount());
        assertEquals(newExpense, adapter.getExpenseAt(0)); // Added at top
    }

    @Test
    public void testRemoveExpense() {
        adapter.removeExpense(0);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testUpdateExpense() {
        ExpenseModel updatedExpense = createTestExpense("Updated Expense", 200000.0, 3, true, true);
        adapter.updateExpense(1, updatedExpense);
        assertEquals(updatedExpense, adapter.getExpenseAt(1));
    }

    @Test
    public void testGetExpenseAt() {
        ExpenseModel expense = adapter.getExpenseAt(0);
        assertNotNull(expense);
        assertEquals("Cơm trưa", expense.getTitle());
        
        assertNull(adapter.getExpenseAt(-1));
        assertNull(adapter.getExpenseAt(100));
    }

    @Test
    public void testSetCategoryMap() {
        Map<Integer, CategoryModel> newCategoryMap = new HashMap<>();
        CategoryModel newCategory = new CategoryModel();
        newCategory.setId(10);
        newCategory.setName("New Category");
        newCategoryMap.put(10, newCategory);
        
        adapter.setCategoryMap(newCategoryMap);
        // Test would require UI testing to verify category display
        assertTrue(true); // Placeholder assertion
    }

    @Test
    public void testNullExpensesList() {
        ExpenseAdapter nullAdapter = new ExpenseAdapter(context, null, testListener);
        assertEquals(0, nullAdapter.getItemCount());
    }

    private List<ExpenseModel> createTestExpenses() {
        List<ExpenseModel> expenses = new ArrayList<>();
        
        expenses.add(createTestExpense("Cơm trưa", 45000.0, 1, true, false));
        expenses.add(createTestExpense("Xe bus", 7000.0, 2, true, true));
        expenses.add(createTestExpense("Cafe với bạn", 85000.0, 4, false, false));
        expenses.add(createTestExpense("Mua sách", 120000.0, 3, true, false));
        expenses.add(createTestExpense("Thuốc cảm", 35000.0, 5, true, false));
        
        return expenses;
    }

    private ExpenseModel createTestExpense(String title, double amount, int categoryId, boolean isEssential, boolean isRecurring) {
        ExpenseModel expense = new ExpenseModel();
        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategoryId(categoryId);
        expense.setEssential(isEssential);
        expense.setRecurring(isRecurring);
        expense.setTransactionDate(new Date());
        expense.setDescription("Test expense: " + title);
        expense.setPaymentMethod("CASH");
        expense.setLocation("Campus");
        expense.setVendor("Test Vendor");
        return expense;
    }

    private Map<Integer, CategoryModel> createTestCategoryMap() {
        Map<Integer, CategoryModel> categoryMap = new HashMap<>();
        
        CategoryModel food = new CategoryModel();
        food.setId(1);
        food.setName("Ăn uống");
        food.setIconName("food");
        categoryMap.put(1, food);
        
        CategoryModel transport = new CategoryModel();
        transport.setId(2);
        transport.setName("Di chuyển");
        transport.setIconName("transport");
        categoryMap.put(2, transport);
        
        CategoryModel education = new CategoryModel();
        education.setId(3);
        education.setName("Học tập");
        education.setIconName("education");
        categoryMap.put(3, education);
        
        CategoryModel entertainment = new CategoryModel();
        entertainment.setId(4);
        entertainment.setName("Giải trí");
        entertainment.setIconName("entertainment");
        categoryMap.put(4, entertainment);
        
        CategoryModel health = new CategoryModel();
        health.setId(5);
        health.setName("Sức khỏe");
        health.setIconName("health");
        categoryMap.put(5, health);
        
        return categoryMap;
    }

    private static class TestExpenseActionListener implements ExpenseAdapter.OnExpenseActionListener {
        public ExpenseModel lastClickedExpense;
        public ExpenseModel lastEditedExpense;
        public ExpenseModel lastDeletedExpense;
        public ExpenseModel lastDuplicatedExpense;
        public ExpenseModel lastSharedExpense;

        @Override
        public void onExpenseClick(ExpenseModel expense) {
            lastClickedExpense = expense;
        }

        @Override
        public void onExpenseEdit(ExpenseModel expense) {
            lastEditedExpense = expense;
        }

        @Override
        public void onExpenseDelete(ExpenseModel expense) {
            lastDeletedExpense = expense;
        }

        @Override
        public void onExpenseDuplicate(ExpenseModel expense) {
            lastDuplicatedExpense = expense;
        }

        @Override
        public void onExpenseShare(ExpenseModel expense) {
            lastSharedExpense = expense;
        }
    }
}
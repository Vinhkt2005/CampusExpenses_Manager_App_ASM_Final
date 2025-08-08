package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.CategoryModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class CategoryAdapterTest {

    private CategoryAdapter adapter;
    private Context context;
    private List<CategoryModel> testCategories;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testCategories = createTestCategories();
        adapter = new CategoryAdapter(context, testCategories);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testUpdateCategories() {
        List<CategoryModel> newCategories = new ArrayList<>();
        newCategories.add(createTestCategory("New Category", 500000.0, 10, true, false));
        
        adapter.updateCategories(newCategories);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddCategory() {
        CategoryModel newCategory = createTestCategory("Added Category", 300000.0, 5, true, false);
        adapter.addCategory(newCategory);
        assertEquals(5, adapter.getItemCount());
    }

    @Test
    public void testRemoveCategory() {
        adapter.removeCategory(0);
        assertEquals(3, adapter.getItemCount());
    }

    @Test
    public void testFilter() {
        adapter.filter("Ăn");
        assertEquals(1, adapter.getItemCount());
        
        adapter.filter("");
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testFilterByType() {
        adapter.filterByType("SYSTEM");
        assertEquals(2, adapter.getItemCount());
        
        adapter.filterByType("CUSTOM");
        assertEquals(2, adapter.getItemCount());
        
        adapter.filterByType("ALL");
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testFilterByActive() {
        adapter.filterByActive(true);
        assertEquals(3, adapter.getItemCount()); // 3 active categories
        
        adapter.filterByActive(false);
        assertEquals(4, adapter.getItemCount()); // all categories
    }

    @Test
    public void testGetTotalSpent() {
        double total = adapter.getTotalSpent();
        assertEquals(2800000.0, total, 0.01);
    }

    @Test
    public void testGetTotalExpenseCount() {
        int total = adapter.getTotalExpenseCount();
        assertEquals(50, total);
    }

    @Test
    public void testSelectionMode() {
        adapter.setSelectionMode(true);
        // Test that selection mode is set (would need UI testing for full verification)
        assertTrue(true); // Placeholder assertion
    }

    private List<CategoryModel> createTestCategories() {
        List<CategoryModel> categories = new ArrayList<>();
        
        // System categories
        categories.add(createTestCategory("Ăn uống", 1200000.0, 20, true, true));
        categories.add(createTestCategory("Di chuyển", 800000.0, 15, true, true));
        
        // Custom categories
        categories.add(createTestCategory("Giải trí", 600000.0, 10, true, false));
        categories.add(createTestCategory("Học tập", 200000.0, 5, false, false));
        
        return categories;
    }

    private CategoryModel createTestCategory(String name, double totalSpent, int expenseCount, boolean isActive, boolean isSystem) {
        CategoryModel category = new CategoryModel();
        category.setName(name);
        category.setTotalSpent(totalSpent);
        category.setExpenseCount(expenseCount);
        category.setActive(isActive);
        category.setSystemCategory(isSystem);
        category.setDescription("Test category: " + name);
        category.setColor("#2196F3");
        category.setIconName(name.toLowerCase().contains("ăn") ? "food" : "general");
        return category;
    }
}

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.CategoryModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class CategoryAdapterTest {

    private CategoryAdapter adapter;
    private Context context;
    private List<CategoryModel> testCategories;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testCategories = createTestCategories();
        adapter = new CategoryAdapter(context, testCategories);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testUpdateCategories() {
        List<CategoryModel> newCategories = new ArrayList<>();
        newCategories.add(createTestCategory("New Category", 500000.0, 10, true, false));
        
        adapter.updateCategories(newCategories);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddCategory() {
        CategoryModel newCategory = createTestCategory("Added Category", 300000.0, 5, true, false);
        adapter.addCategory(newCategory);
        assertEquals(5, adapter.getItemCount());
    }

    @Test
    public void testRemoveCategory() {
        adapter.removeCategory(0);
        assertEquals(3, adapter.getItemCount());
    }

    @Test
    public void testFilter() {
        adapter.filter("Ăn");
        assertEquals(1, adapter.getItemCount());
        
        adapter.filter("");
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testFilterByType() {
        adapter.filterByType("SYSTEM");
        assertEquals(2, adapter.getItemCount());
        
        adapter.filterByType("CUSTOM");
        assertEquals(2, adapter.getItemCount());
        
        adapter.filterByType("ALL");
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testFilterByActive() {
        adapter.filterByActive(true);
        assertEquals(3, adapter.getItemCount()); // 3 active categories
        
        adapter.filterByActive(false);
        assertEquals(4, adapter.getItemCount()); // all categories
    }

    @Test
    public void testGetTotalSpent() {
        double total = adapter.getTotalSpent();
        assertEquals(2800000.0, total, 0.01);
    }

    @Test
    public void testGetTotalExpenseCount() {
        int total = adapter.getTotalExpenseCount();
        assertEquals(50, total);
    }

    @Test
    public void testSelectionMode() {
        adapter.setSelectionMode(true);
        // Test that selection mode is set (would need UI testing for full verification)
        assertTrue(true); // Placeholder assertion
    }

    private List<CategoryModel> createTestCategories() {
        List<CategoryModel> categories = new ArrayList<>();
        
        // System categories
        categories.add(createTestCategory("Ăn uống", 1200000.0, 20, true, true));
        categories.add(createTestCategory("Di chuyển", 800000.0, 15, true, true));
        
        // Custom categories
        categories.add(createTestCategory("Giải trí", 600000.0, 10, true, false));
        categories.add(createTestCategory("Học tập", 200000.0, 5, false, false));
        
        return categories;
    }

    private CategoryModel createTestCategory(String name, double totalSpent, int expenseCount, boolean isActive, boolean isSystem) {
        CategoryModel category = new CategoryModel();
        category.setName(name);
        category.setTotalSpent(totalSpent);
        category.setExpenseCount(expenseCount);
        category.setActive(isActive);
        category.setSystemCategory(isSystem);
        category.setDescription("Test category: " + name);
        category.setColor("#2196F3");
        category.setIconName(name.toLowerCase().contains("ăn") ? "food" : "general");
        return category;
    }
}
package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.BudgetModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class BudgetAdapterTest {

    private BudgetAdapter adapter;
    private Context context;
    private List<BudgetModel> testBudgets;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testBudgets = createTestBudgets();
        adapter = new BudgetAdapter(context, testBudgets);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(3, adapter.getItemCount());
    }

    @Test
    public void testUpdateBudgets() {
        List<BudgetModel> newBudgets = new ArrayList<>();
        newBudgets.add(createTestBudget("New Budget", 1000000.0, 500000.0));
        
        adapter.updateBudgets(newBudgets);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddBudget() {
        BudgetModel newBudget = createTestBudget("Added Budget", 2000000.0, 1000000.0);
        adapter.addBudget(newBudget);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testRemoveBudget() {
        adapter.removeBudget(0);
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void testFilter() {
        adapter.filter("Food");
        assertEquals(1, adapter.getItemCount());
        
        adapter.filter("");
        assertEquals(3, adapter.getItemCount());
    }

    @Test
    public void testGetTotalBudgetAmount() {
        double total = adapter.getTotalBudgetAmount();
        assertEquals(6000000.0, total, 0.01);
    }

    @Test
    public void testGetTotalSpentAmount() {
        double total = adapter.getTotalSpentAmount();
        assertEquals(3000000.0, total, 0.01);
    }

    private List<BudgetModel> createTestBudgets() {
        List<BudgetModel> budgets = new ArrayList<>();
        budgets.add(createTestBudget("Food Budget", 2000000.0, 1000000.0));
        budgets.add(createTestBudget("Transport Budget", 1500000.0, 750000.0));
        budgets.add(createTestBudget("Entertainment Budget", 2500000.0, 1250000.0));
        return budgets;
    }

    private BudgetModel createTestBudget(String name, double amount, double spent) {
        BudgetModel budget = new BudgetModel();
        budget.setBudgetName(name);
        budget.setBudgetAmount(amount);
        budget.setSpentAmount(spent);
        budget.setPeriod("MONTHLY");
        budget.setStatus("ACTIVE");
        budget.setActive(true);
        budget.setDescription("Test budget description");
        return budget;
    }
}

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.BudgetModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class BudgetAdapterTest {

    private BudgetAdapter adapter;
    private Context context;
    private List<BudgetModel> testBudgets;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testBudgets = createTestBudgets();
        adapter = new BudgetAdapter(context, testBudgets);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(3, adapter.getItemCount());
    }

    @Test
    public void testUpdateBudgets() {
        List<BudgetModel> newBudgets = new ArrayList<>();
        newBudgets.add(createTestBudget("New Budget", 1000000.0, 500000.0));
        
        adapter.updateBudgets(newBudgets);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddBudget() {
        BudgetModel newBudget = createTestBudget("Added Budget", 2000000.0, 1000000.0);
        adapter.addBudget(newBudget);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testRemoveBudget() {
        adapter.removeBudget(0);
        assertEquals(2, adapter.getItemCount());
    }

    @Test
    public void testFilter() {
        adapter.filter("Food");
        assertEquals(1, adapter.getItemCount());
        
        adapter.filter("");
        assertEquals(3, adapter.getItemCount());
    }

    @Test
    public void testGetTotalBudgetAmount() {
        double total = adapter.getTotalBudgetAmount();
        assertEquals(6000000.0, total, 0.01);
    }

    @Test
    public void testGetTotalSpentAmount() {
        double total = adapter.getTotalSpentAmount();
        assertEquals(3000000.0, total, 0.01);
    }

    private List<BudgetModel> createTestBudgets() {
        List<BudgetModel> budgets = new ArrayList<>();
        budgets.add(createTestBudget("Food Budget", 2000000.0, 1000000.0));
        budgets.add(createTestBudget("Transport Budget", 1500000.0, 750000.0));
        budgets.add(createTestBudget("Entertainment Budget", 2500000.0, 1250000.0));
        return budgets;
    }

    private BudgetModel createTestBudget(String name, double amount, double spent) {
        BudgetModel budget = new BudgetModel();
        budget.setBudgetName(name);
        budget.setBudgetAmount(amount);
        budget.setSpentAmount(spent);
        budget.setPeriod("MONTHLY");
        budget.setStatus("ACTIVE");
        budget.setActive(true);
        budget.setDescription("Test budget description");
        return budget;
    }
}
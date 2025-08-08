package com.example.se07101campusexpenses.examples;

import android.content.Context;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.adapter.ExpenseAdapter;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.CategoryModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Example class showing how to use ExpenseAdapter correctly
 */
public class ExpenseAdapterExample {

    public static void setupExpenseRecyclerView(Context context, RecyclerView recyclerView) {
        // Create sample data
        List<ExpenseModel> expenses = createSampleExpenses();
        Map<Integer, CategoryModel> categoryMap = createSampleCategoryMap();
        
        // Initialize adapter with listener
        ExpenseAdapter adapter = new ExpenseAdapter(context, expenses, new ExpenseAdapter.OnExpenseActionListener() {
            @Override
            public void onExpenseClick(ExpenseModel expense) {
                Toast.makeText(context, 
                    "Clicked: " + expense.getTitle() + 
                    "\nAmount: " + expense.getAmount() + " VND", 
                    Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onExpenseEdit(ExpenseModel expense) {
                Toast.makeText(context, 
                    "Edit: " + expense.getTitle(), 
                    Toast.LENGTH_SHORT).show();
                // Here you would open edit dialog/activity
            }

            @Override
            public void onExpenseDelete(ExpenseModel expense) {
                Toast.makeText(context, 
                    "Delete: " + expense.getTitle(), 
                    Toast.LENGTH_SHORT).show();
                // Here you would show confirmation dialog
            }


        });
        
        // Set category mapping
        adapter.setCategoryMap(categoryMap);
        
        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setAdapter(adapter);
    }

    public static void demonstrateDataOperations(ExpenseAdapter adapter) {
        // Add new expense
        ExpenseModel newExpense = createSampleExpense(
            "Mua đồ ăn vặt", 
            25000.0, 
            1, // Food category
            false, 
            false
        );
        adapter.addExpense(newExpense);
        
        // Update existing expense
        ExpenseModel updatedExpense = createSampleExpense(
            "Cơm trưa (updated)", 
            55000.0, 
            1, 
            true, 
            false
        );
        adapter.updateExpense(1, updatedExpense);
        
        // Remove expense
        adapter.removeExpense(0);
        
        // Update entire list
        List<ExpenseModel> newExpenses = createSampleExpenses();
        adapter.updateExpenses(newExpenses);
    }

    private static List<ExpenseModel> createSampleExpenses() {
        List<ExpenseModel> expenses = new ArrayList<>();
        
        // Today's expenses
        expenses.add(createSampleExpense("Cơm trưa", 45000.0, 1, true, false));
        expenses.add(createSampleExpense("Xe bus đi học", 7000.0, 2, true, true));
        expenses.add(createSampleExpense("Cafe với bạn", 85000.0, 4, false, false));
        expenses.add(createSampleExpense("Photocopy tài liệu", 15000.0, 3, true, false));
        expenses.add(createSampleExpense("Mua thuốc cảm", 35000.0, 5, true, false));
        
        // Yesterday's expenses
        expenses.add(createSampleExpense("Cơm tối", 50000.0, 1, true, false));
        expenses.add(createSampleExpense("Grab về nhà", 25000.0, 2, false, false));
        expenses.add(createSampleExpense("Mua sách tham khảo", 120000.0, 3, true, false));
        expenses.add(createSampleExpense("Xem phim", 75000.0, 4, false, false));
        expenses.add(createSampleExpense("Mua quần áo", 200000.0, 6, false, false));
        
        // This week's expenses
        expenses.add(createSampleExpense("Ăn sáng", 20000.0, 1, true, true));
        expenses.add(createSampleExpense("Xe bus", 7000.0, 2, true, true));
        expenses.add(createSampleExpense("Học phí", 2000000.0, 3, true, false));
        expenses.add(createSampleExpense("Karaoke", 150000.0, 4, false, false));
        expenses.add(createSampleExpense("Khám răng", 300000.0, 5, true, false));
        
        return expenses;
    }

    private static ExpenseModel createSampleExpense(String title, double amount, int categoryId, 
                                                   boolean isEssential, boolean isRecurring) {
        ExpenseModel expense = new ExpenseModel();
        expense.setTitle(title);
        expense.setAmount(amount);
        expense.setCategoryId(categoryId);
        expense.setEssential(isEssential);
        expense.setRecurring(isRecurring);
        expense.setTransactionDate(new Date());
        
        // Set additional details based on category
        switch (categoryId) {
            case 1: // Food
                expense.setDescription("Chi phí ăn uống hàng ngày");
                expense.setLocation("Căng tin trường");
                expense.setVendor("Cô Lan");
                expense.setPaymentMethod("CASH");
                break;
            case 2: // Transport
                expense.setDescription("Chi phí di chuyển");
                expense.setLocation("Trạm xe bus");
                expense.setVendor("Xe bus số 32");
                expense.setPaymentMethod("CASH");
                break;
            case 3: // Education
                expense.setDescription("Chi phí học tập");
                expense.setLocation("Nhà sách Fahasa");
                expense.setVendor("Fahasa");
                expense.setPaymentMethod("CARD");
                break;
            case 4: // Entertainment
                expense.setDescription("Chi phí giải trí");
                expense.setLocation("CGV Vincom");
                expense.setVendor("CGV Cinemas");
                expense.setPaymentMethod("DIGITAL_WALLET");
                break;
            case 5: // Health
                expense.setDescription("Chi phí sức khỏe");
                expense.setLocation("Phòng khám đa khoa");
                expense.setVendor("Bác sĩ Nguyễn");
                expense.setPaymentMethod("CASH");
                break;
            case 6: // Shopping
                expense.setDescription("Mua sắm cá nhân");
                expense.setLocation("Vincom Center");
                expense.setVendor("Uniqlo");
                expense.setPaymentMethod("CARD");
                break;
            default:
                expense.setDescription("Chi phí khác");
                expense.setLocation("Không xác định");
                expense.setVendor("Không xác định");
                expense.setPaymentMethod("CASH");
                break;
        }
        
        return expense;
    }

    private static Map<Integer, CategoryModel> createSampleCategoryMap() {
        Map<Integer, CategoryModel> categoryMap = new HashMap<>();
        
        // System Categories
        CategoryModel food = new CategoryModel();
        food.setId(1);
        food.setName("Ăn uống");
        food.setDescription("Chi phí ăn uống hàng ngày");
        food.setIconName("food");
        food.setColor("#FF5722");
        food.setSystemCategory(true);
        food.setActive(true);
        categoryMap.put(1, food);
        
        CategoryModel transport = new CategoryModel();
        transport.setId(2);
        transport.setName("Di chuyển");
        transport.setDescription("Xe bus, grab, xăng xe");
        transport.setIconName("transport");
        transport.setColor("#2196F3");
        transport.setSystemCategory(true);
        transport.setActive(true);
        categoryMap.put(2, transport);
        
        CategoryModel education = new CategoryModel();
        education.setId(3);
        education.setName("Học tập");
        education.setDescription("Sách vở, học phí, photocopy");
        education.setIconName("education");
        education.setColor("#4CAF50");
        education.setSystemCategory(true);
        education.setActive(true);
        categoryMap.put(3, education);
        
        CategoryModel entertainment = new CategoryModel();
        entertainment.setId(4);
        entertainment.setName("Giải trí");
        entertainment.setDescription("Phim ảnh, game, cafe");
        entertainment.setIconName("entertainment");
        entertainment.setColor("#9C27B0");
        entertainment.setSystemCategory(false);
        entertainment.setActive(true);
        categoryMap.put(4, entertainment);
        
        CategoryModel health = new CategoryModel();
        health.setId(5);
        health.setName("Sức khỏe");
        health.setDescription("Thuốc men, khám bệnh");
        health.setIconName("health");
        health.setColor("#FF9800");
        health.setSystemCategory(true);
        health.setActive(true);
        categoryMap.put(5, health);
        
        CategoryModel shopping = new CategoryModel();
        shopping.setId(6);
        shopping.setName("Mua sắm");
        shopping.setDescription("Quần áo, đồ dùng cá nhân");
        shopping.setIconName("shopping");
        shopping.setColor("#E91E63");
        shopping.setSystemCategory(false);
        shopping.setActive(true);
        categoryMap.put(6, shopping);
        
        return categoryMap;
    }

    public static void printExpenseStatistics(List<ExpenseModel> expenses) {
        System.out.println("=== Expense Statistics ===");
        System.out.println("Total expenses: " + expenses.size());
        
        double totalAmount = 0;
        int essentialCount = 0;
        int recurringCount = 0;
        
        for (ExpenseModel expense : expenses) {
            totalAmount += expense.getAmount();
            if (expense.isEssential()) essentialCount++;
            if (expense.isRecurring()) recurringCount++;
        }
        
        System.out.println("Total amount: " + String.format("%,.0f VND", totalAmount));
        System.out.println("Essential expenses: " + essentialCount);
        System.out.println("Recurring expenses: " + recurringCount);
        System.out.println("Average per expense: " + String.format("%,.0f VND", totalAmount / expenses.size()));
        
        System.out.println("\n=== Recent Expenses ===");
        for (int i = 0; i < Math.min(5, expenses.size()); i++) {
            ExpenseModel expense = expenses.get(i);
            System.out.println(String.format(
                "- %s: %,.0f VND [%s%s]",
                expense.getTitle(),
                expense.getAmount(),
                expense.isEssential() ? "Essential" : "Optional",
                expense.isRecurring() ? ", Recurring" : ""
            ));
        }
    }
}
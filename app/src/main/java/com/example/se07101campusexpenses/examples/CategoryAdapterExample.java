package com.example.se07101campusexpenses.examples;

import android.content.Context;
import android.widget.Toast;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.adapter.CategoryAdapter;
import com.example.se07101campusexpenses.database.CategoryModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Example class showing how to use CategoryAdapter correctly
 */
public class CategoryAdapterExample {

    public static void setupCategoryRecyclerView(Context context, RecyclerView recyclerView, boolean useGridLayout) {
        // Create sample data
        List<CategoryModel> categories = createSampleCategories();
        
        // Initialize adapter
        CategoryAdapter adapter = new CategoryAdapter(context, categories);
        
        // Set click listener
        adapter.setOnCategoryClickListener(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(CategoryModel category, int position) {
                Toast.makeText(context, 
                    "Clicked: " + category.getName() + 
                    "\nTotal spent: " + category.getTotalSpent() + " VND", 
                    Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCategoryEdit(CategoryModel category, int position) {
                if (!category.isSystemCategory()) {
                    Toast.makeText(context, 
                        "Edit: " + category.getName(), 
                        Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        // Setup RecyclerView layout
        if (useGridLayout) {
            recyclerView.setLayoutManager(new GridLayoutManager(context, 2));
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(context));
        }
        
        recyclerView.setAdapter(adapter);
    }

    public static void demonstrateFiltering(CategoryAdapter adapter) {
        // Filter by search query
        adapter.filter("ăn");
        
        // Filter by type
        adapter.filterByType("SYSTEM");
        
        // Filter by active status
        adapter.filterByActive(true);
        
        // Reset filter
        adapter.filter("");
        adapter.filterByType("ALL");
        adapter.filterByActive(false);
    }

    public static void demonstrateSelectionMode(CategoryAdapter adapter) {
        // Enable selection mode
        adapter.setSelectionMode(true);
        
        // Disable selection mode
        adapter.setSelectionMode(false);
    }

    private static List<CategoryModel> createSampleCategories() {
        List<CategoryModel> categories = new ArrayList<>();
        
        // System Categories (built-in)
        CategoryModel foodCategory = new CategoryModel();
        foodCategory.setName("Ăn uống");
        foodCategory.setDescription("Chi phí ăn uống hàng ngày");
        foodCategory.setTotalSpent(2500000.0); // 2.5 triệu VND
        foodCategory.setExpenseCount(45);
        foodCategory.setActive(true);
        foodCategory.setSystemCategory(true);
        foodCategory.setColor("#FF5722");
        foodCategory.setIconName("food"); // Uses ic_menu_gallery
        categories.add(foodCategory);
        
        CategoryModel transportCategory = new CategoryModel();
        transportCategory.setName("Di chuyển");
        transportCategory.setDescription("Xe bus, grab, xăng xe");
        transportCategory.setTotalSpent(1800000.0); // 1.8 triệu VND
        transportCategory.setExpenseCount(30);
        transportCategory.setActive(true);
        transportCategory.setSystemCategory(true);
        transportCategory.setColor("#2196F3");
        transportCategory.setIconName("transport");
        categories.add(transportCategory);
        
        CategoryModel educationCategory = new CategoryModel();
        educationCategory.setName("Học tập");
        educationCategory.setDescription("Sách vở, photocopy, học phí");
        educationCategory.setTotalSpent(1200000.0); // 1.2 triệu VND
        educationCategory.setExpenseCount(20);
        educationCategory.setActive(true);
        educationCategory.setSystemCategory(true);
        educationCategory.setColor("#4CAF50");
        educationCategory.setIconName("education");
        categories.add(educationCategory);
        
        CategoryModel healthCategory = new CategoryModel();
        healthCategory.setName("Sức khỏe");
        healthCategory.setDescription("Thuốc men, khám bệnh");
        healthCategory.setTotalSpent(800000.0); // 800k VND
        healthCategory.setExpenseCount(8);
        healthCategory.setActive(true);
        healthCategory.setSystemCategory(true);
        healthCategory.setColor("#FF9800");
        healthCategory.setIconName("health");
        categories.add(healthCategory);
        
        // Custom Categories (user-created)
        CategoryModel entertainmentCategory = new CategoryModel();
        entertainmentCategory.setName("Giải trí");
        entertainmentCategory.setDescription("Phim ảnh, game, cafe với bạn");
        entertainmentCategory.setTotalSpent(1500000.0); // 1.5 triệu VND
        entertainmentCategory.setExpenseCount(25);
        entertainmentCategory.setActive(true);
        entertainmentCategory.setSystemCategory(false);
        entertainmentCategory.setColor("#9C27B0");
        entertainmentCategory.setIconName("entertainment");
        categories.add(entertainmentCategory);
        
        CategoryModel shoppingCategory = new CategoryModel();
        shoppingCategory.setName("Mua sắm");
        shoppingCategory.setDescription("Quần áo, đồ dùng cá nhân");
        shoppingCategory.setTotalSpent(900000.0); // 900k VND
        shoppingCategory.setExpenseCount(12);
        shoppingCategory.setActive(true);
        shoppingCategory.setSystemCategory(false);
        shoppingCategory.setColor("#E91E63");
        shoppingCategory.setIconName("shopping");
        categories.add(shoppingCategory);
        
        CategoryModel giftCategory = new CategoryModel();
        giftCategory.setName("Quà tặng");
        giftCategory.setDescription("Quà sinh nhật, lễ tết");
        giftCategory.setTotalSpent(600000.0); // 600k VND
        giftCategory.setExpenseCount(6);
        giftCategory.setActive(true);
        giftCategory.setSystemCategory(false);
        giftCategory.setColor("#795548");
        giftCategory.setIconName("gifts");
        categories.add(giftCategory);
        
        // Inactive category
        CategoryModel oldCategory = new CategoryModel();
        oldCategory.setName("Cũ không dùng");
        oldCategory.setDescription("Category không còn sử dụng");
        oldCategory.setTotalSpent(100000.0); // 100k VND
        oldCategory.setExpenseCount(2);
        oldCategory.setActive(false);
        oldCategory.setSystemCategory(false);
        oldCategory.setColor("#9E9E9E");
        oldCategory.setIconName("general");
        categories.add(oldCategory);
        
        return categories;
    }

    public static void printCategoryStatistics(CategoryAdapter adapter) {
        System.out.println("=== Category Statistics ===");
        System.out.println("Total categories: " + adapter.getItemCount());
        System.out.println("Total spent: " + adapter.getTotalSpent() + " VND");
        System.out.println("Total expenses: " + adapter.getTotalExpenseCount());
        
        // Note: getFilteredCategories() method needs to be added to CategoryAdapter
        // For now, we'll use a placeholder implementation
        System.out.println("Category statistics printed to console");
    }
}
package com.example.se07101campusexpenses.examples;

import android.content.Context;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.adapter.BudgetListAdapter;
import com.example.se07101campusexpenses.database.BudgetModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Example class showing how to use BudgetAdapter correctly
 */
public class BudgetAdapterExample {

    public static void setupBudgetRecyclerView(Context context, RecyclerView recyclerView) {
        // Create sample data
        List<BudgetModel> budgets = createSampleBudgets();
        
        // Initialize adapter
        BudgetListAdapter adapter = new BudgetListAdapter(budgets, context);
        
        // Set click listener
        adapter.setOnBudgetClickListener(new BudgetListAdapter.OnBudgetClickListener() {
            @Override
            public void onBudgetClick(BudgetModel budget) {
                Toast.makeText(context, 
                    "Clicked: " + budget.getBudgetName(), 
                    Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditBudget(BudgetModel budget) {
                Toast.makeText(context, 
                    "Edit: " + budget.getBudgetName(), 
                    Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteBudget(BudgetModel budget) {
                Toast.makeText(context, 
                    "Delete: " + budget.getBudgetName(), 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setAdapter(adapter);
    }

    private static List<BudgetModel> createSampleBudgets() {
        List<BudgetModel> budgets = new ArrayList<>();
        
        // Budget 1: Food
        BudgetModel foodBudget = new BudgetModel();
        foodBudget.setBudgetName("Ăn uống");
        foodBudget.setBudgetAmount(2000000.0); // 2 triệu VND
        foodBudget.setSpentAmount(1200000.0);  // 1.2 triệu VND
        foodBudget.setPeriod("MONTHLY");
        foodBudget.setStatus("ACTIVE");
        foodBudget.setActive(true);
        foodBudget.setDescription("Ngân sách cho ăn uống hàng tháng");
        budgets.add(foodBudget);
        
        // Budget 2: Transport
        BudgetModel transportBudget = new BudgetModel();
        transportBudget.setBudgetName("Di chuyển");
        transportBudget.setBudgetAmount(1500000.0); // 1.5 triệu VND
        transportBudget.setSpentAmount(800000.0);   // 800k VND
        transportBudget.setPeriod("MONTHLY");
        transportBudget.setStatus("ACTIVE");
        transportBudget.setActive(true);
        transportBudget.setDescription("Chi phí xe bus, grab, xăng");
        budgets.add(transportBudget);
        
        // Budget 3: Entertainment
        BudgetModel entertainmentBudget = new BudgetModel();
        entertainmentBudget.setBudgetName("Giải trí");
        entertainmentBudget.setBudgetAmount(1000000.0); // 1 triệu VND
        entertainmentBudget.setSpentAmount(1100000.0);  // 1.1 triệu VND (over budget)
        entertainmentBudget.setPeriod("MONTHLY");
        entertainmentBudget.setStatus("EXCEEDED");
        entertainmentBudget.setActive(true);
        entertainmentBudget.setDescription("Phim ảnh, game, cafe");
        budgets.add(entertainmentBudget);
        
        // Budget 4: Study Materials
        BudgetModel studyBudget = new BudgetModel();
        studyBudget.setBudgetName("Học tập");
        studyBudget.setBudgetAmount(800000.0);  // 800k VND
        studyBudget.setSpentAmount(200000.0);   // 200k VND
        studyBudget.setPeriod("MONTHLY");
        studyBudget.setStatus("ACTIVE");
        studyBudget.setActive(true);
        studyBudget.setDescription("Sách vở, photocopy, in ấn");
        budgets.add(studyBudget);
        
        return budgets;
    }
}
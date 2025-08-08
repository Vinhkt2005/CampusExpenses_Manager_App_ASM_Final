package com.example.se07101campusexpenses;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import com.google.android.material.button.MaterialButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.adapter.CategoryBreakdownAdapter;
import com.example.se07101campusexpenses.database.ExpenseRepository;
import com.example.se07101campusexpenses.database.CategoryRepository;
import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.model.CategoryBreakdown;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

// Chart imports
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.components.Legend;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {
    
    private static final String TAG = "ReportsActivity";
    
    // UI Components
    private TextView tvTotalExpenses;
    private TextView tvTransactionCount;
    private ChipGroup chipGroupPeriod;
    private FrameLayout chartContainer;
    private LinearLayout noDataPlaceholder;

    private RecyclerView rvCategoryBreakdown;
    private MaterialButton btnExportPDF;
    private MaterialButton btnShareReport;
    private MaterialButton btnToggleChart;
    
    // Chart Components
    private PieChart pieChartReports;
    private BarChart barChartReports;
    
    // Data Components
    private ExpenseRepository expenseRepository;
    private CategoryRepository categoryRepository;
    private CategoryBreakdownAdapter categoryAdapter;
    private List<CategoryBreakdown> categoryBreakdowns;
    private PreferenceManager preferenceManager;
    
    // User session
    private int userId = -1;
    
    // Chart state
    private boolean showPieChart = true;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        
        initViews();
        setupToolbar();
        setupBackPressedCallback();
        initData();
        setupClickListeners();
        setupRecyclerView();
        loadReports();
    }

    private void initViews() {
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvTransactionCount = findViewById(R.id.tvTransactionCount);
        
        chipGroupPeriod = findViewById(R.id.chipGroupPeriod);
        chartContainer = findViewById(R.id.chartContainer);
        noDataPlaceholder = findViewById(R.id.noDataPlaceholder);

        // Chart components
        pieChartReports = findViewById(R.id.pieChartReports);
        barChartReports = findViewById(R.id.barChartReports);

        rvCategoryBreakdown = findViewById(R.id.rvCategoryBreakdown);
        
        btnExportPDF = findViewById(R.id.btnExportPDF);
        btnShareReport = findViewById(R.id.btnShareReport);
        btnToggleChart = findViewById(R.id.btnToggleChart);
        
        // Initialize data
        categoryBreakdowns = new ArrayList<>();
        
        // Verify critical views are found
        if (tvTotalExpenses == null || tvTransactionCount == null) {
            Log.w(TAG, "Some views not found - check layout file");
        }
    }
    
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
        setSupportActionBar(toolbar);
            
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(getString(R.string.menu_reports));
            }
        }
    }
    
    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }
    
    private void setupClickListeners() {
        // Export PDF button
        if (btnExportPDF != null) {
            btnExportPDF.setOnClickListener(v -> exportToPDF());
        }
        
        // Share Report button
        if (btnShareReport != null) {
            btnShareReport.setOnClickListener(v -> shareReport());
        }
        
        // Toggle Chart button
        if (btnToggleChart != null) {
            btnToggleChart.setOnClickListener(v -> toggleChart());
        }
        
        // Period selection chips
        if (chipGroupPeriod != null) {
            chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (!checkedIds.isEmpty()) {
                    loadReports(); // Reload data when period changes
                }
            });
        }
    }
    
    private void setupRecyclerView() {
        if (rvCategoryBreakdown != null) {
            categoryAdapter = new CategoryBreakdownAdapter(categoryBreakdowns);
            rvCategoryBreakdown.setLayoutManager(new LinearLayoutManager(this));
            rvCategoryBreakdown.setAdapter(categoryAdapter);
        }
    }

    private void initData() {
        try {
            expenseRepository = new ExpenseRepository(this);
            categoryRepository = new CategoryRepository(this);
            preferenceManager = new PreferenceManager(this);
            
            // ✅ Get current user ID
            userId = preferenceManager.getUserId();
            Log.d(TAG, "Current user ID: " + userId);
            
            if (userId <= 0) {
                Log.e(TAG, "Invalid user ID: " + userId);
                showError("Please login again");
                finish();
                return;
            }
            
            // Setup charts
            setupPieChart();
            setupBarChart();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing repositories", e);
            showError(getString(R.string.error_initialization));
        }
    }

    private void loadReports() {
        if (expenseRepository == null) {
            Log.e(TAG, "ExpenseRepository is null");
            showError(getString(R.string.error_initialization));
            return;
        }
        
        try {
            // ✅ Load total expenses for current user only
            double totalExpenses;
            int transactionCount = 0;
            
            try {
                totalExpenses = expenseRepository.getTotalExpensesByUserId(userId);
                List<ExpenseModel> userExpenses = expenseRepository.getExpensesByUserId(userId);
                transactionCount = userExpenses.size();
                
                Log.d(TAG, "User " + userId + " - Total: " + totalExpenses + ", Count: " + transactionCount);
            } catch (Exception e) {
                Log.e(TAG, "Error getting user expenses", e);
                // Fallback: calculate from user expenses
                List<ExpenseModel> expenses = expenseRepository.getExpensesByUserId(userId);
                totalExpenses = expenses.stream()
                    .mapToDouble(expense -> expense.getAmount())
                    .sum();
                transactionCount = expenses.size();
            }
            
            if (tvTotalExpenses != null) {
                tvTotalExpenses.setText(formatCompactAmount(totalExpenses));
            }

            // Set transaction count
            if (tvTransactionCount != null) {
                tvTransactionCount.setText(String.valueOf(transactionCount));
            }
            
            Log.d(TAG, "Reports loaded successfully - Total: " + 
                  CurrencyFormatter.formatAmount(this, totalExpenses));
            
            // Load category breakdown
            loadCategoryBreakdown();
            
            // Update charts
            updateCharts();
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading reports", e);
            showError(getString(R.string.error_load_reports));
        }
    }
    
    private void loadCategoryBreakdown() {
        try {
            // ✅ Get expenses for current user only
            List<ExpenseModel> expenses = expenseRepository.getExpensesByUserId(userId);
            Map<String, Double> categoryTotals = new HashMap<>();
            
            Log.d(TAG, "Loading category breakdown for user " + userId + " with " + expenses.size() + " expenses");
            
            // Calculate totals by category
            for (ExpenseModel expense : expenses) {
                String categoryName = "Other";
                
                // Get category name from categoryId
                if (expense.getCategoryId() > 0) {
                    try {
                        CategoryModel category = categoryRepository.getCategoryById(expense.getCategoryId());
                        if (category != null && category.getName() != null) {
                            categoryName = category.getName();
                        }
                    } catch (Exception e) {
                        Log.w(TAG, "Error getting category name for ID: " + expense.getCategoryId(), e);
                    }
                }
                
                categoryTotals.put(categoryName, 
                    categoryTotals.getOrDefault(categoryName, 0.0) + expense.getAmount());
            }
            
            // Convert to CategoryBreakdown list
            categoryBreakdowns.clear();
            double totalAmount = categoryTotals.values().stream().mapToDouble(Double::doubleValue).sum();
            
            for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                double percentage = totalAmount > 0 ? (entry.getValue() / totalAmount) * 100 : 0;
                categoryBreakdowns.add(new CategoryBreakdown(
                    entry.getKey(), 
                    entry.getValue(), 
                    percentage
                ));
            }
            
            // Sort by amount (descending)
            categoryBreakdowns.sort((a, b) -> Double.compare(b.getAmount(), a.getAmount()));
            
            // Update adapter
            if (categoryAdapter != null) {
                categoryAdapter.notifyDataSetChanged();
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading category breakdown", e);
        }
    }
    

    
    private void exportToPDF() {
        try {
            // Create a simple text report
            StringBuilder report = new StringBuilder();
            report.append("EXPENSE REPORT\n\n");
            report.append("Total Expenses: ").append(tvTotalExpenses.getText()).append("\n");
            report.append("Transactions: ").append(tvTransactionCount.getText()).append("\n\n");
            
            report.append("CATEGORY BREAKDOWN:\n");
            for (CategoryBreakdown breakdown : categoryBreakdowns) {
                report.append(String.format("%s: %s (%.1f%%)\n", 
                    breakdown.getCategoryName(),
                    CurrencyFormatter.formatAmount(this, breakdown.getAmount()),
                    breakdown.getPercentage()));
            }
            
            // For now, just share as text (you can implement actual PDF generation later)
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, report.toString());
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Expense Report");
            
            startActivity(Intent.createChooser(shareIntent, "Export Report"));
            
        } catch (Exception e) {
            Log.e(TAG, "Error exporting to PDF", e);
            showError("Failed to export report");
        }
    }
    
    private void shareReport() {
        try {
            StringBuilder report = new StringBuilder();
            report.append("📊 My Expense Report\n\n");
            report.append("💰 Total Expenses: ").append(tvTotalExpenses.getText()).append("\n");
            report.append("🔢 Transactions: ").append(tvTransactionCount.getText()).append("\n\n");
            
            if (!categoryBreakdowns.isEmpty()) {
                report.append("📈 Top Categories:\n");
                for (int i = 0; i < Math.min(3, categoryBreakdowns.size()); i++) {
                    CategoryBreakdown breakdown = categoryBreakdowns.get(i);
                    report.append(String.format("• %s: %s\n", 
                        breakdown.getCategoryName(),
                        CurrencyFormatter.formatAmount(this, breakdown.getAmount())));
                }
            }
            
            report.append("\n📱 Generated by Campus Expenses App");
            
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, report.toString());
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Expense Report");
            
            startActivity(Intent.createChooser(shareIntent, "Share Report"));
            
        } catch (Exception e) {
            Log.e(TAG, "Error sharing report", e);
            showError("Failed to share report");
        }
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * ✅ Format amount in compact form without currency symbol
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

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    /**
     * ✅ Toggle between Pie and Bar Chart
     */
    private void toggleChart() {
        showPieChart = !showPieChart;
        
        if (showPieChart) {
            pieChartReports.setVisibility(View.VISIBLE);
            barChartReports.setVisibility(View.GONE);
            btnToggleChart.setText("Bar Chart");
            btnToggleChart.setIcon(getDrawable(R.drawable.bar_chart_24dp));
        } else {
            pieChartReports.setVisibility(View.GONE);
            barChartReports.setVisibility(View.VISIBLE);
            btnToggleChart.setText("Pie Chart");
            btnToggleChart.setIcon(getDrawable(R.drawable.pie_chart_24dp));
        }
        
        updateCharts();
    }
    
    /**
     * ✅ Setup Pie Chart
     */
    private void setupPieChart() {
        if (pieChartReports == null) return;
        
        pieChartReports.getDescription().setEnabled(false);
        pieChartReports.setDrawHoleEnabled(true);
        pieChartReports.setHoleRadius(40f);
        pieChartReports.setTransparentCircleRadius(45f);
        pieChartReports.setHoleColor(Color.TRANSPARENT);
        
        // Center text
        pieChartReports.setCenterTextSize(12f);
        pieChartReports.setCenterTextColor(getResources().getColor(R.color.text_primary, null));
        
        // Legend
        Legend legend = pieChartReports.getLegend();
        legend.setEnabled(true);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setWordWrapEnabled(true);
        legend.setTextSize(10f);
        
        pieChartReports.setRotationEnabled(true);
        pieChartReports.setHighlightPerTapEnabled(true);
    }
    
    /**
     * ✅ Setup Bar Chart
     */
    private void setupBarChart() {
        if (barChartReports == null) return;
        
        barChartReports.getDescription().setEnabled(false);
        barChartReports.setDrawGridBackground(false);
        barChartReports.setDrawBarShadow(false);
        barChartReports.setHighlightFullBarEnabled(false);
        
        // X-axis
        barChartReports.getXAxis().setEnabled(true);
        barChartReports.getXAxis().setDrawGridLines(false);
        barChartReports.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        barChartReports.getXAxis().setTextSize(10f);
        
        // Y-axis
        barChartReports.getAxisLeft().setEnabled(true);
        barChartReports.getAxisLeft().setDrawGridLines(true);
        barChartReports.getAxisLeft().setTextSize(10f);
        barChartReports.getAxisRight().setEnabled(false);
        
        // Legend
        Legend barLegend = barChartReports.getLegend();
        barLegend.setEnabled(false);
        
        barChartReports.setTouchEnabled(true);
        barChartReports.setDragEnabled(false);
        barChartReports.setScaleEnabled(false);
    }
    
    /**
     * ✅ Update Charts with Category Data
     */
    private void updateCharts() {
        if (categoryBreakdowns == null || categoryBreakdowns.isEmpty()) {
            showNoDataPlaceholder();
            return;
        }
        
        hideNoDataPlaceholder();
        
        if (showPieChart) {
            updatePieChart();
        } else {
            updateBarChart();
        }
    }
    
    /**
     * ✅ Update Pie Chart
     */
    private void updatePieChart() {
        if (pieChartReports == null) return;
        
        // Clear previous data
        pieChartReports.clear();
        
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        
        // Enhanced colors matching bar chart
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
        
        double totalAmount = 0;
        for (CategoryBreakdown breakdown : categoryBreakdowns) {
            totalAmount += breakdown.getAmount();
        }
        
        int colorIndex = 0;
        for (CategoryBreakdown breakdown : categoryBreakdowns) {
            if (breakdown.getAmount() > 0) {
                // Truncate long category names for better display
                String categoryName = breakdown.getCategoryName();
                if (categoryName.length() > 12) {
                    categoryName = categoryName.substring(0, 10) + "..";
                }
                
                entries.add(new PieEntry((float) breakdown.getAmount(), categoryName));
                colors.add(chartColors[colorIndex % chartColors.length]);
                colorIndex++;
            }
        }
        
        if (!entries.isEmpty()) {
            PieDataSet dataSet = new PieDataSet(entries, "Expenses by Category");
            dataSet.setColors(colors);
            dataSet.setValueTextSize(11f);
            dataSet.setValueTextColor(Color.WHITE);
            dataSet.setValueFormatter(new PercentFormatter(pieChartReports));
            dataSet.setSliceSpace(2f);
            dataSet.setSelectionShift(8f);
            
            PieData data = new PieData(dataSet);
            pieChartReports.setData(data);
            pieChartReports.setUsePercentValues(true);
            
            // Center text
            pieChartReports.setCenterText("Total Expenses\n" + 
                formatCompactAmount(totalAmount));
            
            pieChartReports.animateY(1000);
            pieChartReports.invalidate();
        }
    }
    
    /**
     * ✅ Update Bar Chart
     */
    private void updateBarChart() {
        if (barChartReports == null) return;
        
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        
        // Clear previous data
        barChartReports.clear();
        
        int entryIndex = 0;
        for (int i = 0; i < categoryBreakdowns.size(); i++) {
            CategoryBreakdown breakdown = categoryBreakdowns.get(i);
            if (breakdown.getAmount() > 0) {
                entries.add(new BarEntry(entryIndex, (float) breakdown.getAmount()));
                
                // Truncate long category names for better display
                String categoryName = breakdown.getCategoryName();
                if (categoryName.length() > 10) {
                    categoryName = categoryName.substring(0, 8) + "..";
                }
                labels.add(categoryName);
                entryIndex++;
            }
        }
        
        if (!entries.isEmpty()) {
            BarDataSet dataSet = new BarDataSet(entries, "");
            
            // Enhanced colors
            List<Integer> colors = new ArrayList<>();
            int[] chartColors = {
                Color.parseColor("#FF6B6B"), // Red
                Color.parseColor("#4ECDC4"), // Teal
                Color.parseColor("#45B7D1"), // Blue
                Color.parseColor("#96CEB4"), // Green
                Color.parseColor("#FFEAA7"), // Yellow
                Color.parseColor("#DDA0DD"), // Plum
                Color.parseColor("#98D8C8"), // Mint
            };
            
            for (int i = 0; i < entries.size(); i++) {
                colors.add(chartColors[i % chartColors.length]);
            }
            
            dataSet.setColors(colors);
            dataSet.setValueTextSize(9f);
            dataSet.setValueTextColor(Color.BLACK);
            dataSet.setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    return formatCompactAmount(value);
                }
            });
            
            BarData data = new BarData(dataSet);
            data.setBarWidth(0.7f);
            
            barChartReports.setData(data);
            
            // Configure X-axis with proper labels
            barChartReports.getXAxis().setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    int index = Math.round(value);
                    if (index >= 0 && index < labels.size()) {
                        return labels.get(index);
                    }
                    return "";
                }
            });
            
            // Set X-axis properties
            barChartReports.getXAxis().setGranularity(1f);
            barChartReports.getXAxis().setGranularityEnabled(true);
            barChartReports.getXAxis().setLabelCount(labels.size());
            barChartReports.getXAxis().setAvoidFirstLastClipping(true);
            
            // Animate and refresh
            barChartReports.animateY(1000);
            barChartReports.invalidate();
            
            Log.d(TAG, "Bar chart updated with " + entries.size() + " entries");
        } else {
            Log.w(TAG, "No data available for bar chart");
            showNoDataPlaceholder();
        }
    }
    
    /**
     * ✅ Show No Data Placeholder
     */
    private void showNoDataPlaceholder() {
        if (noDataPlaceholder != null) {
            noDataPlaceholder.setVisibility(View.VISIBLE);
        }
        if (pieChartReports != null) {
            pieChartReports.setVisibility(View.GONE);
        }
        if (barChartReports != null) {
            barChartReports.setVisibility(View.GONE);
        }
    }
    
    /**
     * ✅ Hide No Data Placeholder
     */
    private void hideNoDataPlaceholder() {
        if (noDataPlaceholder != null) {
            noDataPlaceholder.setVisibility(View.GONE);
        }
        if (showPieChart && pieChartReports != null) {
            pieChartReports.setVisibility(View.VISIBLE);
        } else if (!showPieChart && barChartReports != null) {
            barChartReports.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // ExpenseRepository manages its own connections
    }
}
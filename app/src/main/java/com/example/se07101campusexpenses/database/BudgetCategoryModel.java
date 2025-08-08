package com.example.se07101campusexpenses.database;

/**
 * ✅ BUDGET CATEGORY MODEL
 * Model cho các danh mục budget (thu nhập)
 */
public class BudgetCategoryModel {
    
    // Category IDs
    public static final int CATEGORY_SALARY = 1;
    public static final int CATEGORY_ALLOWANCE = 2;
    public static final int CATEGORY_BONUS = 3;
    public static final int CATEGORY_SIDE_INCOME = 4;
    public static final int CATEGORY_INVESTMENT = 5;
    public static final int CATEGORY_TEMPORARY = 6;
    public static final int CATEGORY_OTHER = 7;
    
    private int id;
    private String name;
    private String iconName;
    private String color;
    private boolean isDefault;
    
    // Constructors
    public BudgetCategoryModel() {}
    
    public BudgetCategoryModel(int id, String name, String iconName, String color) {
        this.id = id;
        this.name = name;
        this.iconName = iconName;
        this.color = color;
        this.isDefault = true;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
    
    // Static method to get default categories
    public static BudgetCategoryModel[] getDefaultCategories() {
        return new BudgetCategoryModel[] {
            new BudgetCategoryModel(CATEGORY_SALARY, "Tiền lương", "payments_24dp", "#4CAF50"),
            new BudgetCategoryModel(CATEGORY_ALLOWANCE, "Tiền phụ cấp", "balance_wallet_24dp", "#2196F3"),
            new BudgetCategoryModel(CATEGORY_BONUS, "Tiền thưởng", "savings_24dp", "#FF5722"),
            new BudgetCategoryModel(CATEGORY_SIDE_INCOME, "Thu nhập phụ", "trending_up_24dp", "#9C27B0"),
            new BudgetCategoryModel(CATEGORY_INVESTMENT, "Đầu tư", "analytics_24dp", "#00BCD4"),
            new BudgetCategoryModel(CATEGORY_TEMPORARY, "Thu nhập tạm thời", "schedule_24dp", "#FF9800"),
            new BudgetCategoryModel(CATEGORY_OTHER, "Khác", "more_horiz_24dp", "#607D8B")
        };
    }
    
    // Get category by ID
    public static BudgetCategoryModel getCategoryById(int id) {
        for (BudgetCategoryModel category : getDefaultCategories()) {
            if (category.getId() == id) {
                return category;
            }
        }
        return getDefaultCategories()[6]; // Return "Other" as default
    }
    
    @Override
    public String toString() {
        return name;
    }
}

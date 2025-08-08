package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ✅ CATEGORY ADAPTER
 * Adapter cho RecyclerView hiển thị danh sách category với chức năng chọn nhiều
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> implements Filterable {
    private static final String TAG = "CategoryAdapter";
    
    private final Context context;
    private final List<CategoryModel> categories;
    private final List<CategoryModel> categoriesFiltered;
    private OnCategoryClickListener listener;
    private boolean isSelectionMode = false;
    private Set<Integer> selectedPositions = new HashSet<>();

    // Interface for click events
    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryModel category, int position);
        void onCategoryEdit(CategoryModel category, int position);
    }

    public CategoryAdapter(Context context, List<CategoryModel> categories) {
        this.context = context;
        this.categories = categories;
        this.categoriesFiltered = new ArrayList<>(categories);
    }

    public void setOnCategoryClickListener(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void setSelectionMode(boolean selectionMode) {
        this.isSelectionMode = selectionMode;
        if (!selectionMode) {
            selectedPositions.clear();
        }
        notifyDataSetChanged();
    }

    public List<CategoryModel> getSelectedCategories() {
        List<CategoryModel> selected = new ArrayList<>();
        for (Integer position : selectedPositions) {
            if (position < categoriesFiltered.size()) {
                selected.add(categoriesFiltered.get(position));
            }
        }
        return selected;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view, context, isSelectionMode);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryModel category = categoriesFiltered.get(position);
        holder.bind(category, position, listener, isSelectionMode, selectedPositions.contains(position));
    }

    @Override
    public int getItemCount() {
        return categoriesFiltered != null ? categoriesFiltered.size() : 0;
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String filterPattern = constraint.toString().toLowerCase().trim();
                List<CategoryModel> filteredList = new ArrayList<>();

                if (filterPattern.isEmpty()) {
                    filteredList.addAll(categories);
        } else {
            for (CategoryModel category : categories) {
                        if (category.getName().toLowerCase().contains(filterPattern) ||
                            category.getDescription().toLowerCase().contains(filterPattern)) {
                            filteredList.add(category);
                        }
                    }
                }

                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                categoriesFiltered.clear();
                categoriesFiltered.addAll((List<CategoryModel>) results.values);
        notifyDataSetChanged();
            }
        };
    }

    // ViewHolder class
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final Context context;
        private final boolean isSelectionMode;
        
        private CardView cardView;
        private ImageView ivIcon, ivSystemBadge, ivActiveBadge;
        private TextView tvName, tvDescription, tvExpenseCount, tvTotalSpent;
        private TextView tvType, tvUsageStats;
        private View viewColorIndicator;

        public CategoryViewHolder(@NonNull View itemView, Context context, boolean isSelectionMode) {
            super(itemView);
            this.context = context;
            this.isSelectionMode = isSelectionMode;
            
            cardView = itemView.findViewById(R.id.card_view);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            ivSystemBadge = itemView.findViewById(R.id.iv_system_badge);
            ivActiveBadge = itemView.findViewById(R.id.iv_active_badge);
            tvName = itemView.findViewById(R.id.tv_name);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvExpenseCount = itemView.findViewById(R.id.tv_expense_count);
            tvTotalSpent = itemView.findViewById(R.id.tv_total_spent);
            tvType = itemView.findViewById(R.id.tv_type);
            tvUsageStats = itemView.findViewById(R.id.tv_usage_stats);
            viewColorIndicator = itemView.findViewById(R.id.view_color_indicator);
        }

        public void bind(CategoryModel category, int position, OnCategoryClickListener listener, 
                        boolean isSelectionMode, boolean isSelected) {
            if (category == null) return;

            // Set basic info
            tvName.setText(category.getName());
            
            // Set description
            if (category.getDescription() != null && !category.getDescription().isEmpty()) {
                tvDescription.setText(category.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }
            
            // Set statistics
            tvExpenseCount.setText(String.format("%d chi tiêu", category.getExpenseCount()));
            tvTotalSpent.setText(CurrencyFormatter.formatAmount(context, category.getTotalSpent()));

            // Set icon
            ivIcon.setImageResource(getCategoryIcon(category));
            
            // Set type
            tvType.setText(category.isSystemCategory() ? "System" : "Custom");
            
            // Set badges
            ivSystemBadge.setVisibility(category.isSystemCategory() ? View.VISIBLE : View.GONE);
            ivActiveBadge.setVisibility(category.isActive() ? View.VISIBLE : View.GONE);
            
            // Set usage stats
            if (category.getExpenseCount() > 0) {
                double avgAmount = category.getTotalSpent() / category.getExpenseCount();
                tvUsageStats.setText("Avg: " + CurrencyFormatter.formatAmount(context, avgAmount));
            } else {
                tvUsageStats.setText("No expenses");
            }

            // Update visual state
            updateVisualState(category, isSelected);
            
            // Set click listeners
            setupClickListeners(category, position, listener, isSelectionMode);
        }

        private void updateVisualState(CategoryModel category, boolean isSelected) {
            // Update card appearance based on state
            if (isSelected) {
                cardView.setCardBackgroundColor(context.getColor(R.color.primary_light));
                cardView.setCardElevation(8f);
            } else {
                cardView.setCardBackgroundColor(context.getColor(R.color.surface));
                cardView.setCardElevation(2f);
            }

            // Apply special styling for system categories
            if (category.isSystemCategory()) {
                tvName.setTextColor(context.getColor(R.color.primary));
                viewColorIndicator.setBackgroundColor(context.getColor(R.color.primary));
            } else {
                tvName.setTextColor(context.getColor(R.color.on_surface));
                viewColorIndicator.setBackgroundColor(context.getColor(R.color.secondary));
            }

            // Apply inactive state
            if (!category.isActive()) {
                itemView.setAlpha(0.6f);
            } else {
                itemView.setAlpha(1.0f);
            }
        }

        private void setupClickListeners(CategoryModel category, int position, 
                                       OnCategoryClickListener listener, boolean isSelectionMode) {
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategoryClick(category, position);
                }
            });
            
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onCategoryEdit(category, position);
                }
                return true;
            });
        }

        private int getCategoryIcon(CategoryModel category) {
            String iconName = category.getIconName();
            if (iconName == null || iconName.isEmpty()) {
                return getFallbackIcon(category.getId());
            }

            // Map icon names to drawable resources
            switch (iconName.toLowerCase()) {
                case "food":
                case "restaurant":
                case "dining":
                    return android.R.drawable.ic_menu_gallery;
                case "transport":
                case "transportation":
                case "travel":
                    return android.R.drawable.ic_menu_directions;
                case "education":
                case "school":
                case "learning":
                    return android.R.drawable.ic_menu_edit;
                case "entertainment":
                case "fun":
                case "leisure":
                    return android.R.drawable.ic_menu_camera;
                case "health":
                case "medical":
                case "healthcare":
                    return android.R.drawable.ic_menu_help;
                case "shopping":
                case "retail":
                case "purchase":
                    return android.R.drawable.ic_menu_myplaces;
                case "bills":
                case "utilities":
                case "payments":
                    return android.R.drawable.ic_menu_recent_history;
                case "income":
                case "salary":
                case "earnings":
                    return android.R.drawable.ic_menu_add;
                default:
                    return android.R.drawable.ic_menu_info_details;
            }
        }

        private int getFallbackIcon(int categoryId) {
            // Default icons based on category ID
            switch (categoryId) {
                case 1: return android.R.drawable.ic_menu_gallery; // Food
                case 2: return android.R.drawable.ic_menu_directions; // Transport
                case 3: return android.R.drawable.ic_menu_edit; // Education
                case 4: return android.R.drawable.ic_menu_camera; // Entertainment
                case 5: return android.R.drawable.ic_menu_help; // Health
                case 6: return android.R.drawable.ic_menu_myplaces; // Shopping
                case 7: return android.R.drawable.ic_menu_recent_history; // Bills
                case 8: return android.R.drawable.ic_menu_add; // Income
                default: return android.R.drawable.ic_menu_info_details;
            }
        }
    }

    // Public methods for data manipulation
    public void updateCategories(List<CategoryModel> newCategories) {
        this.categories.clear();
        this.categories.addAll(newCategories);
        this.categoriesFiltered.clear();
        this.categoriesFiltered.addAll(newCategories);
        notifyDataSetChanged();
    }

    public void addCategory(CategoryModel category) {
        this.categories.add(0, category);
        this.categoriesFiltered.add(0, category);
        notifyItemInserted(0);
    }

    public void removeCategory(int position) {
        if (position >= 0 && position < categoriesFiltered.size()) {
            CategoryModel removedCategory = categoriesFiltered.get(position);
            categories.remove(removedCategory);
            categoriesFiltered.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void updateCategory(int position, CategoryModel updatedCategory) {
        if (position >= 0 && position < categoriesFiltered.size()) {
            CategoryModel oldCategory = categoriesFiltered.get(position);
            int originalIndex = categories.indexOf(oldCategory);
            
            if (originalIndex >= 0) {
                categories.set(originalIndex, updatedCategory);
                categoriesFiltered.set(position, updatedCategory);
                notifyItemChanged(position);
            }
        }
    }

    // Selection methods
    public void toggleSelection(int position) {
        if (selectedPositions.contains(position)) {
            selectedPositions.remove(position);
        } else {
            selectedPositions.add(position);
        }
        notifyItemChanged(position);
    }

    public void clearSelections() {
        selectedPositions.clear();
        notifyDataSetChanged();
    }

    public boolean isSelected(int position) {
        return selectedPositions.contains(position);
    }

    public int getSelectedCount() {
        return selectedPositions.size();
    }

    // Filter methods
    public void filter(String text) {
        getFilter().filter(text);
    }

    public void filterByType(String type) {
        List<CategoryModel> filteredList = new ArrayList<>();
        for (CategoryModel category : categories) {
            if (category.getType() != null && category.getType().equalsIgnoreCase(type)) {
                filteredList.add(category);
            }
        }
        categoriesFiltered.clear();
        categoriesFiltered.addAll(filteredList);
        notifyDataSetChanged();
    }

    public void filterByActive(boolean activeOnly) {
        List<CategoryModel> filteredList = new ArrayList<>();
        for (CategoryModel category : categories) {
            if (!activeOnly || category.isActive()) {
                filteredList.add(category);
            }
        }
        categoriesFiltered.clear();
        categoriesFiltered.addAll(filteredList);
        notifyDataSetChanged();
    }

    // Utility methods
    public double getTotalSpent() {
        double total = 0;
        for (CategoryModel category : categoriesFiltered) {
            total += category.getTotalSpent();
        }
        return total;
    }

    public int getTotalExpenseCount() {
        int total = 0;
        for (CategoryModel category : categoriesFiltered) {
            total += category.getExpenseCount();
        }
        return total;
    }

    public List<CategoryModel> getActiveCategories() {
        List<CategoryModel> activeCategories = new ArrayList<>();
        for (CategoryModel category : categoriesFiltered) {
            if (category.isActive()) {
                activeCategories.add(category);
            }
        }
        return activeCategories;
    }

    public List<CategoryModel> getSystemCategories() {
        List<CategoryModel> systemCategories = new ArrayList<>();
        for (CategoryModel category : categoriesFiltered) {
            if (category.isSystemCategory()) {
                systemCategories.add(category);
            }
        }
        return systemCategories;
    }
}

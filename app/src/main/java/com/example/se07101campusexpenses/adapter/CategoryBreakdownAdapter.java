package com.example.se07101campusexpenses.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.model.CategoryBreakdown;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;

import java.util.List;

/**
 * ✅ CATEGORY BREAKDOWN ADAPTER
 * Adapter để hiển thị danh sách phân tích chi tiêu theo danh mục
 */
public class CategoryBreakdownAdapter extends RecyclerView.Adapter<CategoryBreakdownAdapter.ViewHolder> {
    
    private List<CategoryBreakdown> categoryBreakdowns;
    
    public CategoryBreakdownAdapter(List<CategoryBreakdown> categoryBreakdowns) {
        this.categoryBreakdowns = categoryBreakdowns;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_breakdown, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryBreakdown breakdown = categoryBreakdowns.get(position);
        
        holder.tvCategoryName.setText(breakdown.getCategoryName());
        holder.tvAmount.setText(formatCompactAmount(breakdown.getAmount()));
        holder.tvPercentage.setText(String.format("%.1f%%", breakdown.getPercentage()));
        
        // Set progress bar
        holder.progressBar.setProgress((int) breakdown.getPercentage());
    }
    
    @Override
    public int getItemCount() {
        return categoryBreakdowns != null ? categoryBreakdowns.size() : 0;
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        TextView tvAmount;
        TextView tvPercentage;
        ProgressBar progressBar;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
    
    /**
     * ✅ Format amount in compact form without currency symbol
     */
    private static String formatCompactAmount(double amount) {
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
}
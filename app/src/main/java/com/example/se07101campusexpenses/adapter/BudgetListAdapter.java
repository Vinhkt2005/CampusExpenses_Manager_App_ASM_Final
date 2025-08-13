package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.ImageView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.example.se07101campusexpenses.utils.BudgetAlertManager;

import java.util.List;

/**
 * ✅ BUDGET LIST ADAPTER
 * Adapter để hiển thị danh sách budgets trong BudgetsFragment
 */
public class BudgetListAdapter extends RecyclerView.Adapter<BudgetListAdapter.ViewHolder> {
    
    private List<BudgetModel> budgets;
    private Context context;
    private BudgetRepository budgetRepository;
    private OnBudgetClickListener listener;
    
    public interface OnBudgetClickListener {
        void onBudgetClick(BudgetModel budget);
        void onEditBudget(BudgetModel budget);
        void onDeleteBudget(BudgetModel budget);
    }
    
    public BudgetListAdapter(List<BudgetModel> budgets, Context context) {
        this.budgets = budgets;
        this.context = context;
        this.budgetRepository = new BudgetRepository(context);
    }
    
    public void setOnBudgetClickListener(OnBudgetClickListener listener) {
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BudgetModel budget = budgets.get(position);
        
        // Set budget name
        holder.tvBudgetName.setText(budget.getBudgetName());
        
        // Set budget amount - no currency symbol
        holder.tvBudgetAmount.setText(formatCompactAmount(budget.getBudgetAmount()));
        
        // Set description (show/hide based on availability)
        String description = budget.getDescription();
        if (description != null && !description.trim().isEmpty()) {
            holder.tvBudgetDescription.setText(description);
            holder.tvBudgetDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvBudgetDescription.setVisibility(View.GONE);
        }
        
        // Set date & time
        if (budget.getCreatedAt() != null) {
            String dateTime = formatDateTime(budget.getCreatedAt());
            holder.tvBudgetDateTime.setText(dateTime);
        } else {
            holder.tvBudgetDateTime.setText("--/--/---- - --:--");
        }
        
        // Calculate and display budget usage with alerts
        calculateAndDisplayBudgetUsage(holder, budget);
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBudgetClick(budget);
            }
        });
        
        holder.btnEditBudget.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditBudget(budget);
            }
        });
        
        holder.btnDeleteBudget.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteBudget(budget);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return budgets != null ? budgets.size() : 0;
    }
    
    public void updateBudgets(List<BudgetModel> newBudgets) {
        this.budgets = newBudgets;
        notifyDataSetChanged();
    }
    
    private String formatDateTime(java.util.Date date) {
        if (date == null) return "--/--/---- - --:--";
        
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy - HH:mm", java.util.Locale.getDefault());
        return dateFormat.format(date);
    }
    
    private void calculateAndDisplayBudgetUsage(ViewHolder holder, BudgetModel budget) {
        try {
            // Calculate spent amount
            double spentAmount = 0;
            try {
                spentAmount = budgetRepository.getSpentAmountForBudget(budget.getId(), budget.getUserId());
            } catch (Exception e) {
                spentAmount = budget.getSpentAmount(); // Fallback to stored value
            }
            
            double budgetAmount = budget.getBudgetAmount();
            double percentage = budgetAmount > 0 ? (spentAmount / budgetAmount) * 100 : 0;
            
            // Update progress bar
            holder.progressBudgetUsage.setProgress((int) Math.min(percentage, 100));
            
            // Update percentage text
            holder.tvBudgetUsage.setText(String.format("%.0f%%", percentage));
            
            // Set alert status and colors
            String alertStatus = BudgetAlertManager.getAlertStatus(percentage);
            int alertColor = BudgetAlertManager.getAlertColor(context, percentage);
            
            // Update progress bar color
            holder.progressBudgetUsage.setProgressTintList(
                android.content.res.ColorStateList.valueOf(alertColor));
            
            // Update percentage text color
            holder.tvBudgetUsage.setTextColor(alertColor);
            
            // Show/hide alert icon
            if (percentage >= BudgetAlertManager.THRESHOLD_EARLY_WARNING) {
                holder.ivAlertIcon.setVisibility(View.VISIBLE);
                holder.ivAlertIcon.setColorFilter(alertColor);
                
                // Set appropriate icon based on severity
                if (percentage >= BudgetAlertManager.THRESHOLD_EXCEEDED) {
                    holder.ivAlertIcon.setImageResource(R.drawable.error_outline_24dp);
                } else if (percentage >= BudgetAlertManager.THRESHOLD_DANGER) {
                    holder.ivAlertIcon.setImageResource(R.drawable.warning_24dp);
                } else if (percentage >= BudgetAlertManager.THRESHOLD_WARNING) {
                    holder.ivAlertIcon.setImageResource(R.drawable.warning_24dp);
                } else {
                    holder.ivAlertIcon.setImageResource(R.drawable.info_24dp);
                }
            } else {
                holder.ivAlertIcon.setVisibility(View.GONE);
            }
            
        } catch (Exception e) {
            Log.e("BudgetListAdapter", "Error calculating budget usage", e);
            // Set default values on error
            holder.progressBudgetUsage.setProgress(0);
            holder.tvBudgetUsage.setText("0%");
            holder.ivAlertIcon.setVisibility(View.GONE);
        }
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBudgetName;
        TextView tvBudgetAmount;
        TextView tvBudgetDescription;
        TextView tvBudgetDateTime;
        TextView tvBudgetUsage;
        ImageView ivAlertIcon;
        ProgressBar progressBudgetUsage;
        MaterialButton btnEditBudget;
        MaterialButton btnDeleteBudget;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBudgetName = itemView.findViewById(R.id.tvBudgetName);
            tvBudgetAmount = itemView.findViewById(R.id.tvBudgetAmount);
            tvBudgetDescription = itemView.findViewById(R.id.tvBudgetDescription);
            tvBudgetDateTime = itemView.findViewById(R.id.tvBudgetDateTime);
            tvBudgetUsage = itemView.findViewById(R.id.tvBudgetUsage);
            ivAlertIcon = itemView.findViewById(R.id.ivAlertIcon);
            progressBudgetUsage = itemView.findViewById(R.id.progressBudgetUsage);
            btnEditBudget = itemView.findViewById(R.id.btnEditBudget);
            btnDeleteBudget = itemView.findViewById(R.id.btnDeleteBudget);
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

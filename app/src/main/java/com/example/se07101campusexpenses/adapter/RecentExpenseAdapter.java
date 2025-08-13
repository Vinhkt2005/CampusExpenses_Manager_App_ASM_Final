package com.example.se07101campusexpenses.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.database.ExpenseModel;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * ✅ RECENT EXPENSE ADAPTER
 * Adapter cho RecyclerView hiển thị danh sách chi tiêu gần đây
 */
public class RecentExpenseAdapter extends RecyclerView.Adapter<RecentExpenseAdapter.ExpenseViewHolder> {

    private List<ExpenseModel> expenses;
    private final OnExpenseClickListener listener;
    private final SimpleDateFormat dateFormat;

    public interface OnExpenseClickListener {
        void onExpenseClick(ExpenseModel expense);
    }

    public RecentExpenseAdapter(List<ExpenseModel> expenses, OnExpenseClickListener listener) {
        this.expenses = expenses;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        if (expenses != null && position >= 0 && position < expenses.size()) {
            ExpenseModel expense = expenses.get(position);
            holder.bind(expense);
        }
    }

    @Override
    public int getItemCount() {
        return expenses != null ? expenses.size() : 0;
    }

    public void updateExpenses(List<ExpenseModel> newExpenses) {
        this.expenses = newExpenses;
        notifyDataSetChanged();
    }

    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategory;
        private TextView tvTitle;
        private TextView tvCategory;
        private TextView tvDate;
        private TextView tvAmount;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            
            ivCategory = itemView.findViewById(R.id.ivCategory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);

            // Set click listener
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onExpenseClick(expenses.get(getAdapterPosition()));
                }
            });
        }

        public void bind(ExpenseModel expense) {
            if (expense == null) return;
            
            // Set background based on expense type (priority: essential > recurring)
            if (expense.isEssential()) {
                itemView.setBackgroundResource(R.drawable.bg_essential_expense_card);
            } else {
                itemView.setBackgroundResource(0); // Reset to default background
            }
            
            // Set title with null safety
            tvTitle.setText(expense.getTitle() != null ? expense.getTitle() : "Untitled Expense");
            
            // Set amount - no currency symbol
            tvAmount.setText(formatCompactAmount(expense.getAmount()));
            
            // Set date with null safety
            if (expense.getTransactionDate() != null) {
                tvDate.setText(dateFormat.format(expense.getTransactionDate()));
            } else {
                tvDate.setText("No date");
            }
            
            // Set category icon and name
            ivCategory.setImageResource(getCategoryIcon(expense.getCategoryId()));
            tvCategory.setText(getCategoryName(expense.getCategoryId()));
            
            // Color code amount based on expense type
            if (expense.isEssential()) {
                tvAmount.setTextColor(itemView.getContext().getColor(R.color.error));
            } else {
                tvAmount.setTextColor(itemView.getContext().getColor(R.color.on_surface));
            }
        }

        private int getCategoryIcon(int categoryId) {
            // Return appropriate icon based on category
            switch (categoryId) {
                case 1: return R.drawable.restaurant_24dp;
                case 2: return R.drawable.directions_bus_24dp;
                case 3: return R.drawable.school_24dp;
                case 4: return R.drawable.movie_24dp;
                case 5: return R.drawable.fitness_center_24dp;
                case 6: return R.drawable.shopping_bag_24dp;
                case 7: return R.drawable.more_horiz_24dp;
                default: return R.drawable.more_horiz_24dp;
            }
        }

        private String getCategoryName(int categoryId) {
            // Return category name based on ID
            switch (categoryId) {
                case 1: return "Food & Dining";
                case 2: return "Transportation";
                case 3: return "Education";
                case 4: return "Entertainment";
                case 5: return "Health & Fitness";
                case 6: return "Shopping";
                case 7: return "Miscellaneous";
                default: return "Category " + categoryId;
            }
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
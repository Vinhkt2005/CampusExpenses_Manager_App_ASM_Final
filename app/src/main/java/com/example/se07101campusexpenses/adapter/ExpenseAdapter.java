package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.database.ExpenseModel;
import com.example.se07101campusexpenses.database.CategoryModel;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * ✅ EXPENSE ADAPTER
 * Adapter cho RecyclerView hiển thị danh sách chi tiêu với các chức năng edit/delete
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
    
    private List<ExpenseModel> expenses;
    private OnExpenseActionListener listener;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat timeFormat;
    private Map<Integer, CategoryModel> categoryMap;
    private Context context;

    public interface OnExpenseActionListener {
        void onExpenseClick(ExpenseModel expense);
        void onExpenseEdit(ExpenseModel expense);
        void onExpenseDelete(ExpenseModel expense);
    }

    public ExpenseAdapter(Context context, List<ExpenseModel> expenses, OnExpenseActionListener listener) {
        this.context = context;
        this.expenses = expenses;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        this.timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }

    public void setCategoryMap(Map<Integer, CategoryModel> categoryMap) {
        this.categoryMap = categoryMap;
        notifyDataSetChanged();
    }
    
    public void updateCategoryMap(Map<Integer, CategoryModel> categoryMap) {
        this.categoryMap = categoryMap;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense_detailed, parent, false);
        return new ExpenseViewHolder(view, context, dateFormat, timeFormat, categoryMap, expenses, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        ExpenseModel expense = expenses.get(position);
        holder.updateData(categoryMap, expenses, listener);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenses != null ? expenses.size() : 0;
    }

    public void updateExpenses(List<ExpenseModel> newExpenses) {
        this.expenses = newExpenses;
        notifyDataSetChanged();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivCategory, ivMore;
        private TextView tvTitle, tvDescription, tvCategory, tvDate, tvTime, tvAmount;
        private TextView tvPaymentMethod, tvLocation, tvVendor;
        private View indicatorEssential; // indicatorRecurring removed
        private Context context;
        private SimpleDateFormat dateFormat;
        private SimpleDateFormat timeFormat;
        private Map<Integer, CategoryModel> categoryMap;
        private List<ExpenseModel> expenses;
        private OnExpenseActionListener listener;

        public ExpenseViewHolder(@NonNull View itemView, Context context, SimpleDateFormat dateFormat, 
                                 SimpleDateFormat timeFormat, Map<Integer, CategoryModel> categoryMap,
                                 List<ExpenseModel> expenses, OnExpenseActionListener listener) {
            super(itemView);
            this.context = context;
            this.dateFormat = dateFormat;
            this.timeFormat = timeFormat;
            this.categoryMap = categoryMap;
            this.expenses = expenses;
            this.listener = listener;
            
            ivCategory = itemView.findViewById(R.id.ivCategory);
            ivMore = itemView.findViewById(R.id.ivMore);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvVendor = itemView.findViewById(R.id.tvVendor);
            indicatorEssential = itemView.findViewById(R.id.indicatorEssential);
            // indicatorRecurring = itemView.findViewById(R.id.indicatorRecurring); // Removed

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onExpenseClick(expenses.get(getAdapterPosition()));
                }
            });

            if (ivMore != null) {
            ivMore.setOnClickListener(v -> showPopupMenu(v));
            }
        }
        
        public void updateData(Map<Integer, CategoryModel> categoryMap, List<ExpenseModel> expenses, OnExpenseActionListener listener) {
            this.categoryMap = categoryMap;
            this.expenses = expenses;
            this.listener = listener;
        }

        public void bind(ExpenseModel expense) {
            if (expense == null) return;
            
            // Set background based on expense type (priority: essential > recurring)
            if (expense.isEssential()) {
                itemView.setBackgroundResource(R.drawable.bg_essential_expense_card);
            } else {
                itemView.setBackgroundResource(0); // Reset to default background
            }
            
            // Set title and description with null safety
            tvTitle.setText(expense.getTitle() != null ? expense.getTitle() : "Untitled Expense");
            
            if (expense.getDescription() != null && !expense.getDescription().trim().isEmpty()) {
                tvDescription.setText(expense.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }
            
            // Set amount with color coding - no currency symbol
            tvAmount.setText(formatCompactAmount(expense.getAmount()));
            
            // Color code amount based on expense type
            if (expense.isEssential()) {
                tvAmount.setTextColor(context.getColor(R.color.error));
            } else {
                tvAmount.setTextColor(context.getColor(R.color.on_surface));
            }
            
            // Set date and time
            if (expense.getTransactionDate() != null) {
                tvDate.setText(dateFormat.format(expense.getTransactionDate()));
                tvTime.setText(timeFormat.format(expense.getTransactionDate()));
            } else {
                tvDate.setText("No date");
                tvTime.setText("");
            }
            
            // Set category using dynamic data
            CategoryModel category = getCategoryById(expense.getCategoryId());
            if (category != null) {
                tvCategory.setText(category.getName());
                ivCategory.setImageResource(getCategoryIcon(category));
            } else {
                tvCategory.setText(getFallbackCategoryName(expense.getCategoryId()));
                ivCategory.setImageResource(getFallbackCategoryIcon(expense.getCategoryId()));
            }
            
            // Set payment method
            if (expense.getPaymentMethod() != null && !expense.getPaymentMethod().isEmpty()) {
                tvPaymentMethod.setText(formatPaymentMethod(expense.getPaymentMethod()));
                tvPaymentMethod.setVisibility(View.VISIBLE);
            } else {
                tvPaymentMethod.setVisibility(View.GONE);
            }
            
            // Set location
            if (expense.getLocation() != null && !expense.getLocation().trim().isEmpty()) {
                tvLocation.setText(expense.getLocation());
                tvLocation.setVisibility(View.VISIBLE);
            } else {
                tvLocation.setVisibility(View.GONE);
            }
            
            // Set vendor
            if (expense.getVendor() != null && !expense.getVendor().trim().isEmpty()) {
                tvVendor.setText(expense.getVendor());
                tvVendor.setVisibility(View.VISIBLE);
            } else {
                tvVendor.setVisibility(View.GONE);
            }
            
            // Set indicators
            if (indicatorEssential != null) {
            indicatorEssential.setVisibility(expense.isEssential() ? View.VISIBLE : View.GONE);
            }
            // Recurring indicator removed
        }

        private void showPopupMenu(View view) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.getMenuInflater().inflate(R.menu.menu_expense_item, popupMenu.getMenu());
            
            popupMenu.setOnMenuItemClickListener(item -> {
                int position = getAdapterPosition();
                if (position == RecyclerView.NO_POSITION || listener == null) return false;
                
                ExpenseModel expense = expenses.get(position);
                
                int itemId = item.getItemId();
                if (itemId == R.id.action_edit) {
                    listener.onExpenseEdit(expense);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    listener.onExpenseDelete(expense);
                    return true;
                } else {
                    return false;
                }
            });
            
            popupMenu.show();
        }

        private CategoryModel getCategoryById(int categoryId) {
            return categoryMap != null ? categoryMap.get(categoryId) : null;
        }

        private int getCategoryIcon(CategoryModel category) {
            if (category.getIconName() != null && !category.getIconName().isEmpty()) {
                return getIconResourceByName(category.getIconName());
            }
            return getFallbackCategoryIcon(category.getId());
        }

        private int getIconResourceByName(String iconName) {
            String name = iconName.toLowerCase();
            if (name.equals("food") || name.equals("restaurant") || name.equals("dining")) {
                return android.R.drawable.ic_menu_gallery;
            } else if (name.equals("transport") || name.equals("transportation") || name.equals("travel")) {
                return android.R.drawable.ic_menu_directions;
            } else if (name.equals("entertainment") || name.equals("fun") || name.equals("leisure")) {
                return android.R.drawable.ic_menu_camera;
            } else if (name.equals("education") || name.equals("school") || name.equals("learning")) {
                return android.R.drawable.ic_menu_edit;
            } else if (name.equals("health") || name.equals("medical") || name.equals("healthcare")) {
                return android.R.drawable.ic_menu_help;
            } else if (name.equals("shopping") || name.equals("retail") || name.equals("purchase")) {
                return android.R.drawable.ic_menu_gallery;
            } else {
                return android.R.drawable.ic_menu_info_details;
            }
        }

        private String getFallbackCategoryName(int categoryId) {
            // Fallback category names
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

        private int getFallbackCategoryIcon(int categoryId) {
            // Return appropriate icon based on category
            if (categoryId == 1) return android.R.drawable.ic_menu_gallery;
            else if (categoryId == 2) return android.R.drawable.ic_menu_directions;
            else if (categoryId == 3) return android.R.drawable.ic_menu_edit;
            else if (categoryId == 4) return android.R.drawable.ic_menu_camera;
            else if (categoryId == 5) return android.R.drawable.ic_menu_help;
            else if (categoryId == 6) return android.R.drawable.ic_menu_gallery;
            else if (categoryId == 7) return android.R.drawable.ic_menu_info_details;
            else return android.R.drawable.ic_menu_info_details;
        }

        private String formatPaymentMethod(String paymentMethod) {
            if (paymentMethod == null) return "";
            
            switch (paymentMethod.toUpperCase()) {
                case "CASH": return "Cash";
                case "CARD": return "Card";
                case "BANK_TRANSFER": return "Bank Transfer";
                case "DIGITAL_WALLET": return "Digital Wallet";
                case "CHECK": return "Check";
                case "OTHER": return "Other";
                default: return paymentMethod;
            }
        }
    }

    // Helper methods
    public ExpenseModel getExpenseAt(int position) {
        if (position >= 0 && position < expenses.size()) {
            return expenses.get(position);
        }
        return null;
    }

    public void removeExpense(int position) {
        if (position >= 0 && position < expenses.size()) {
            expenses.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void updateExpense(int position, ExpenseModel updatedExpense) {
        if (position >= 0 && position < expenses.size()) {
            expenses.set(position, updatedExpense);
            notifyItemChanged(position);
        }
    }

    public void addExpense(ExpenseModel expense) {
        expenses.add(0, expense);
        notifyItemInserted(0);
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
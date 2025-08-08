package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ProgressBar;

// import com.example.se07101campusexpenses.budget.EditBudgetActivity; // TODO: Create this activity
import com.example.se07101campusexpenses.database.BudgetModel;
import com.example.se07101campusexpenses.database.BudgetRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.example.se07101campusexpenses.utils.CurrencyFormatter;
import com.example.se07101campusexpenses.adapter.BudgetListAdapter;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link BudgetsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class BudgetsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private ArrayList<BudgetModel> budgetModels;
    private BudgetListAdapter budgetAdapter;
    private BudgetModel budgetModel;
    private BudgetRepository budgetRepository;
    private RecyclerView budgetRv;
    private TextView tvTotalBudget;
    private ProgressBar progressOverallBudget;
    private PreferenceManager preferenceManager;


    public BudgetsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment BudgetsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static BudgetsFragment newInstance(String param1, String param2) {
        BudgetsFragment fragment = new BudgetsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_budgets, container, false);
        
        // Initialize views
        Button btnCreateBudget = view.findViewById(R.id.btnCreateBudget);
        Button btnBudgetReport = view.findViewById(R.id.btnBudgetReport);
        budgetRv = view.findViewById(R.id.rvBudget);
        tvTotalBudget = view.findViewById(R.id.tvTotalBudget);

        progressOverallBudget = view.findViewById(R.id.progressOverallBudget);
        
        // Initialize data
        budgetModels = new ArrayList<>();
        budgetRepository = new BudgetRepository(getActivity());
        preferenceManager = new PreferenceManager(getActivity());
        
        // Load budget data
        loadBudgetData();
        
        // Setup RecyclerView
        budgetAdapter = new BudgetListAdapter(budgetModels, getContext());
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false);
        budgetRv.setLayoutManager(linearLayoutManager);
        budgetRv.setAdapter(budgetAdapter);
        
        // Setup budget click listener
        budgetAdapter.setOnBudgetClickListener(new BudgetListAdapter.OnBudgetClickListener() {
            @Override
            public void onBudgetClick(BudgetModel budget) {
                // Show budget details or navigate to details activity
                Toast.makeText(getContext(), "Budget: " + budget.getBudgetName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditBudget(BudgetModel budget) {
                editBudget(budget);
            }

            @Override
            public void onDeleteBudget(BudgetModel budget) {
                showDeleteConfirmation(budget);
            }
        });
        
        // Setup click listeners
        btnCreateBudget.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddBudgetActivity.class);
            startActivity(intent);
        });
        
        btnBudgetReport.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ReportsActivity.class);
            startActivity(intent);
        });
        
        // TODO: Setup item click listener when BudgetRVAdapter is created
        /*
        budgetRVAdapter.setOnItemClickListener(new BudgetRVAdapter.OnItemClickListener() {
            @Override
            public void onClick(int position) {
                BudgetModel model = budgetModels.get(position);
                String name = model.getBudgetName();
                int money = (int) model.getBudgetAmount();
                int id = model.getId();
                String description = model.getDescription();
                
                // Navigate to EditBudgetActivity
                Intent intent = new Intent(getActivity(), EditBudgetActivity.class);
                Bundle bundle = new Bundle();
                bundle.putString("name", name);
                bundle.putInt("money", money);
                bundle.putInt("id", id);
                bundle.putString("description", description);
                intent.putExtras(bundle);
                startActivity(intent);
            }
        });
        */

        // Setup create budget button
        btnCreateBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), AddBudgetActivity.class);
                startActivity(intent);
            }
        });
        
        return view;
    }
    
    private void loadBudgetData() {
        try {
            // ✅ Get current user ID
            int userId = preferenceManager.getUserId();
            Log.d("BudgetsFragment", "Loading budgets for user ID: " + userId);
            
            if (userId <= 0) {
                Log.e("BudgetsFragment", "Invalid user ID: " + userId);
                Toast.makeText(getActivity(), "Please login again", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // ✅ Load budget list for current user only
            budgetModels = budgetRepository.getListBudgetByUserId(userId);
            
            // Calculate and display totals
            updateBudgetOverview();
            
        } catch (Exception e) {
            Log.e("BudgetsFragment", "Error loading budget data", e);
            Toast.makeText(getActivity(), "Error loading budget data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void updateBudgetOverview() {
        if (budgetModels == null || budgetModels.isEmpty()) {
            tvTotalBudget.setText(formatCompactAmount(0));

            progressOverallBudget.setProgress(0);
            return;
        }
        
        double totalBudget = 0;
        double totalUsed = 0;
        
        // Get current user ID
        int userId = preferenceManager.getUserId();
        
        // Calculate total budget
        for (BudgetModel budget : budgetModels) {
            totalBudget += budget.getBudgetAmount();
        }
        
        // Get actual spent amount from expenses
        try {
            budgetRepository.open();
            totalUsed = budgetRepository.getTotalSpentAmount(userId);
            budgetRepository.close();
        } catch (Exception e) {
            Log.e("BudgetsFragment", "Error getting spent amount", e);
            totalUsed = 0;
        }
        
        // Update UI - no currency symbol
        tvTotalBudget.setText(formatCompactAmount(totalBudget));

        
        // Update progress bar
        int progress = totalBudget > 0 ? (int) ((totalUsed / totalBudget) * 100) : 0;
        progressOverallBudget.setProgress(Math.min(progress, 100));
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning from other activities
        loadBudgetData();
        if (budgetAdapter != null) {
            budgetAdapter.updateBudgets(budgetModels);
        }
    }
    
    private void editBudget(BudgetModel budget) {
        Intent intent = new Intent(getActivity(), EditBudgetActivity.class);
        intent.putExtra("budget_id", budget.getId());
        startActivityForResult(intent, 100); // Request code for edit
    }
    
    private void showDeleteConfirmation(BudgetModel budget) {
        new AlertDialog.Builder(getContext())
            .setTitle("Delete Budget")
            .setMessage("Are you sure you want to delete \"" + budget.getBudgetName() + "\"?\n\nThis action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> deleteBudget(budget))
            .setNegativeButton("Cancel", null)
            .setIcon(R.drawable.delete_24dp)
            .show();
    }
    
    private void deleteBudget(BudgetModel budget) {
        new Thread(() -> {
            try {
                boolean success = budgetRepository.deleteBudget(budget.getId());
                
                if (getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> {
                        if (success) {
                            Toast.makeText(getContext(), "Budget deleted successfully", Toast.LENGTH_SHORT).show();
                            loadBudgetData(); // Refresh the list
                            budgetAdapter.updateBudgets(budgetModels);
                        } else {
                            Toast.makeText(getContext(), "Failed to delete budget", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                
            } catch (Exception e) {
                Log.e("BudgetsFragment", "Error deleting budget", e);
                if (getActivity() != null && !getActivity().isFinishing()) {
                    getActivity().runOnUiThread(() -> 
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        }).start();
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == 100 && resultCode == getActivity().RESULT_OK) {
            // Budget was edited successfully, refresh the list
            loadBudgetData();
            budgetAdapter.updateBudgets(budgetModels);
        }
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
    public void onDestroy() {
        super.onDestroy();
        // Clean up resources - BudgetRepository manages its own connections
        // No manual cleanup needed as each method opens and closes its own connection
    }
}


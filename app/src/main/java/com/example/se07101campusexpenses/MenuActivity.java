package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import androidx.appcompat.widget.Toolbar;

public class MenuActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    
    private static final String TAG = "MenuActivity";
    
    BottomNavigationView bottomNavigationView;
    ViewPager2 viewPager2;
    DrawerLayout drawerLayout;
    Toolbar toolbar;
    NavigationView navigationView;
    
    private PreferenceManager preferenceManager;
    private int currentUserId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        
        // Initialize preferences and get user info
        preferenceManager = new PreferenceManager(this);
        currentUserId = preferenceManager.getUserId();
        
        if (currentUserId <= 0) {
            // User not logged in, redirect to login
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        Log.d(TAG, "MenuActivity started for user ID: " + currentUserId);
        
        initializeViews();
        setupToolbar();
        setupViewPager();
        setupBottomNavigation();
        setupDrawerNavigation();
        setupBackPressedCallback();
    }
    
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        viewPager2 = findViewById(R.id.viewPager);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        
        // Verify critical views are found
        if (viewPager2 == null || bottomNavigationView == null || drawerLayout == null) {
            throw new RuntimeException("Failed to initialize critical views - check layout file");
        }
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
            this, drawerLayout, toolbar, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }
    
    private void setupViewPager() {
        MenuFragmentAdapter adapter = new MenuFragmentAdapter(this);
        viewPager2.setAdapter(adapter);
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                Log.d(TAG, "ViewPager page selected: " + position);
                updateBottomNavigationSelection(position);
            }
        });
        
        // Set initial position to Home (position 0)
        viewPager2.setCurrentItem(0, false);
    }
    
    private void setupBottomNavigation() {
        if (bottomNavigationView != null && viewPager2 != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Log.d(TAG, "Bottom navigation item selected: " + itemId);
                
                if (itemId == R.id.nav_home) {
                    viewPager2.setCurrentItem(0);
                    return true;
                } else if (itemId == R.id.nav_expenses) {
                    viewPager2.setCurrentItem(1);
                    return true;
                } else if (itemId == R.id.nav_budgets) {
                    viewPager2.setCurrentItem(2);
                    return true;
                } else if (itemId == R.id.nav_reports) {
                    // Navigate to reports activity but don't change bottom nav selection
                    Intent intent = new Intent(this, ReportsActivity.class);
                    startActivity(intent);
                    return false; // Don't change selection state
                } else {
                    viewPager2.setCurrentItem(0);
                    return true;
                }
            });
            
            // Set initial selection to Home
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }
    
    private void setupDrawerNavigation() {
        navigationView.setNavigationItemSelectedListener(this);
        
        Menu menu = navigationView.getMenu();
        MenuItem logoutItem = menu.findItem(R.id.nav_logout);
        
        if (logoutItem != null) {
            logoutItem.setOnMenuItemClickListener(item -> {
                performLogout();
                return true;
            });
        }
    }
    
    private void updateBottomNavigationSelection(int position) {
        if (bottomNavigationView != null) {
            Log.d(TAG, "Updating bottom navigation selection for position: " + position);
            
            switch (position) {
                case 0:
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);
                    break;
                case 1:
                    bottomNavigationView.setSelectedItemId(R.id.nav_expenses);
                    break;
                case 2:
                    bottomNavigationView.setSelectedItemId(R.id.nav_budgets);
                    break;
                case 3:
                    // Position 3 is Settings fragment, but bottom nav doesn't have settings
                    // Keep the current selection (don't change bottom nav)
                    Log.d(TAG, "Settings fragment - not updating bottom nav selection");
                    break;
                default:
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);
                    break;
            }
        }
    }
    
    private void performLogout() {
        Log.d(TAG, "User logging out");
        
        // Clear user session
        preferenceManager.clearUserSession();
        
        // Close drawer
        drawerLayout.closeDrawer(GravityCompat.START);
        
        // Navigate to login
        Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        if (itemId == R.id.nav_home) {
            viewPager2.setCurrentItem(0);
        } else if (itemId == R.id.nav_expenses) {
            viewPager2.setCurrentItem(1);
        } else if (itemId == R.id.nav_budgets) {
            viewPager2.setCurrentItem(2);
        } else if (itemId == R.id.nav_settings) {
            viewPager2.setCurrentItem(3);
        } else if (itemId == R.id.nav_reports) {
            // Navigate to reports activity
            Intent intent = new Intent(this, ReportsActivity.class);
            startActivity(intent);
        } else if (itemId == R.id.nav_profile) {
            // Navigate to profile activity
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        } else if (itemId == R.id.nav_logout) {
            performLogout();
        }
        
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // ✅ Method to switch to expenses tab from other fragments
    public void switchToExpensesTab() {
        if (viewPager2 != null) {
            viewPager2.setCurrentItem(1);
        }
        if (bottomNavigationView != null) {
            MenuItem item = bottomNavigationView.getMenu().findItem(R.id.nav_expenses);
            if (item != null) item.setChecked(true);
        }
    }
    
    // ✅ Method to switch to budgets tab
    public void switchToBudgetsTab() {
        if (viewPager2 != null) {
            viewPager2.setCurrentItem(2);
        }
        if (bottomNavigationView != null) {
            MenuItem item = bottomNavigationView.getMenu().findItem(R.id.nav_budgets);
            if (item != null) item.setChecked(true);
        }
    }
    
    // ✅ Method to switch to settings tab
    public void switchToSettingsTab() {
        if (viewPager2 != null) {
            viewPager2.setCurrentItem(3);
        }
        // Settings is not in bottom navigation, so no need to update bottom nav
    }

    // ✅ Method to refresh current fragment data
    public void refreshCurrentFragment() {
        if (viewPager2 != null) {
            int currentItem = viewPager2.getCurrentItem();
            Log.d(TAG, "Refreshing fragment at position: " + currentItem);
            
            // Get current fragment and refresh if it implements a refresh interface
            MenuFragmentAdapter adapter = (MenuFragmentAdapter) viewPager2.getAdapter();
            if (adapter != null) {
                Fragment fragment = adapter.getFragment(currentItem);
                if (fragment instanceof RefreshableFragment) {
                    ((RefreshableFragment) fragment).refreshData();
                }
            }
        }
    }
    
    // ✅ Interface for fragments that can be refreshed
    public interface RefreshableFragment {
        void refreshData();
    }
    
    // ✅ Get current user ID
    public int getCurrentUserId() {
        return currentUserId;
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh current fragment when returning to activity
        refreshCurrentFragment();
    }
    
    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Exit app or minimize to background
                    finish();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(MenuActivity.this, callback);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up resources to prevent memory leaks
        if (viewPager2 != null) {
            viewPager2.setAdapter(null);
        }
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(null);
        }
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(null);
        }
    }
    
    // ✅ ViewPager2 Adapter for fragments
    private static class MenuFragmentAdapter extends FragmentStateAdapter {
        
        public MenuFragmentAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }
        
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new HomeFragment();
                case 1:
                    return new ExpenseFragment();
                case 2:
                    return new BudgetsFragment(); // Changed from BudgetFragment to BudgetsFragment
                case 3:
                    return new SettingFragment();
                default:
                    return new HomeFragment();
            }
        }
        
        @Override
        public int getItemCount() {
            return 4; // Home, Expenses, Budgets, Settings
        }
        
        // Method to get fragment at position (for refresh functionality)
        public Fragment getFragment(int position) {
            // This is a simplified approach - in production you might want to track fragments
            return createFragment(position);
        }
    }
}
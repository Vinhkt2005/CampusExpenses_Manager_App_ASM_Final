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
// RecurringExpenseManager import removed
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import androidx.appcompat.widget.Toolbar;

/**
 * 🏗️ MENU ACTIVITY - TRUNG TÂM ĐIỀU KHIỂN NAVIGATION
 * 
 * Activity chính của ứng dụng sau khi user đăng nhập thành công. Quản lý toàn bộ
 * hệ thống navigation bao gồm:
 * 
 * 🎯 Chức năng chính:
 * - ViewPager2: Switch giữa các fragment (Home, Expenses, Budgets, Settings)
 * - Bottom Navigation: Quick access đến các tab chính
 * - Navigation Drawer: Side menu với đầy đủ tùy chọn
 * - Toolbar: App bar với hamburger menu button
 * - Fragment Management: Quản lý lifecycle của các fragment
 * 
 * 📱 Navigation Structure:
 * - Position 0: HomeFragment (Dashboard chính)
 * - Position 1: ExpenseFragment (Quản lý chi tiêu)
 * - Position 2: BudgetsFragment (Quản lý budget)
 * - Position 3: SettingFragment (Cài đặt)
 * 
 * 🔄 Navigation Flow:
 * 1. User có thể swipe ngang để chuyển tab
 * 2. User có thể tap bottom navigation để chuyển tab
 * 3. User có thể mở drawer để truy cập menu đầy đủ
 * 4. Tất cả navigation đều được đồng bộ với nhau
 * 
 * 🔐 Security:
 * - Kiểm tra user authentication khi khởi tạo
 * - Redirect về LoginActivity nếu chưa đăng nhập
 * - Quản lý user session và logout process
 */
public class MenuActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    
    private static final String TAG = "MenuActivity";
    
    // 🎯 Main Navigation Components - Các thành phần điều hướng chính
    private BottomNavigationView bottomNavigationView;    // Bottom navigation bar - Quick access
    private ViewPager2 viewPager2;                        // Content switcher giữa các fragment
    private DrawerLayout drawerLayout;                     // Navigation drawer container - Side menu
    private Toolbar toolbar;                               // App bar với hamburger menu button
    private NavigationView navigationView;                 // Side navigation menu - Full menu access
    
    // 🗄️ Data Components - Các thành phần dữ liệu
    private PreferenceManager preferenceManager;           // Manager để quản lý session và preferences
    // RecurringExpenseManager removed - Đã bỏ chức năng recurring expenses
    private int currentUserId;                             // ID của user hiện tại đang đăng nhập

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        
        // 🔐 Khởi tạo preferences và lấy thông tin user
        preferenceManager = new PreferenceManager(this);
        // RecurringExpenseManager initialization removed
        currentUserId = preferenceManager.getUserId();
        
        // ✅ Kiểm tra user authentication
        if (currentUserId <= 0) {
            // User chưa đăng nhập, redirect về login
            Log.w(TAG, "User not authenticated, redirecting to login");
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        Log.d(TAG, "MenuActivity started for user ID: " + currentUserId);
        
        // 🚀 Khởi tạo các thành phần
        initializeViews();           // Tìm và gán các view từ layout
        setupToolbar();              // Thiết lập toolbar và drawer toggle
        setupViewPager();            // Thiết lập ViewPager2 để switch fragment
        setupBottomNavigation();     // Thiết lập bottom navigation
        setupDrawerNavigation();     // Thiết lập navigation drawer
        setupBackPressedCallback();  // Xử lý nút back
        
        // Recurring expense generation removed - Đã bỏ chức năng này
    }

    /**
     * 🔍 Khởi tạo các view components từ layout
     * Tìm và gán các view elements vào các biến instance
     * Thực hiện validation để đảm bảo tất cả critical views đều được tìm thấy
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);              // Toolbar chính - App bar
        viewPager2 = findViewById(R.id.viewPager);        // ViewPager để switch giữa các fragment
        bottomNavigationView = findViewById(R.id.bottom_navigation);  // Bottom navigation bar
        drawerLayout = findViewById(R.id.drawer_layout);   // Drawer layout container
        navigationView = findViewById(R.id.nav_view);      // Side navigation view
        
        // ✅ Verify critical views are found - Kiểm tra các view quan trọng
        if (viewPager2 == null || bottomNavigationView == null || drawerLayout == null) {
            throw new RuntimeException("Failed to initialize critical views - check layout file");
        }
    }
    
    /**
     * 🎨 Thiết lập Toolbar và Drawer Toggle
     * 
     * Chức năng:
     * - Set toolbar làm action bar chính
     * - Tạo hamburger menu button để mở/đóng navigation drawer
     * - Đồng bộ trạng thái giữa toolbar và drawer
     * - Tạo animation mượt mà khi mở/đóng drawer
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);                      // Set toolbar làm action bar chính
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);  // Ẩn title mặc định
        }
        
        // 🔄 Tạo ActionBarDrawerToggle để đồng bộ toolbar với drawer
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
            this, drawerLayout, toolbar, 
            R.string.open_drawer, R.string.close_drawer);  // Tạo toggle button với text
        drawerLayout.addDrawerListener(toggle);            // Thêm listener cho drawer
        toggle.syncState();                                // Đồng bộ trạng thái giữa toolbar và drawer
    }

    /**
     * 📱 Thiết lập ViewPager2 để switch giữa các fragment
     * 
     * ViewPager2 cho phép:
     * - Swipe ngang để chuyển giữa các tab
     * - Smooth animation khi chuyển tab
     * - Đồng bộ với bottom navigation
     * - Quản lý lifecycle của các fragment
     * 
     * Fragment Mapping:
     * - Position 0: HomeFragment (Dashboard chính)
     * - Position 1: ExpenseFragment (Quản lý chi tiêu)
     * - Position 2: BudgetsFragment (Quản lý budget)
     * - Position 3: SettingFragment (Cài đặt)
     */
    private void setupViewPager() {
        MenuFragmentAdapter adapter = new MenuFragmentAdapter(this);  // Tạo adapter để quản lý fragment
        viewPager2.setAdapter(adapter);                              // Gán adapter vào ViewPager2
        
        // 🔄 Listener để đồng bộ ViewPager2 với bottom navigation
        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                Log.d(TAG, "ViewPager page selected: " + position);
                updateBottomNavigationSelection(position);             // Cập nhật bottom nav selection
            }
        });
        
        // 🏠 Set fragment đầu tiên (Home) làm default
        viewPager2.setCurrentItem(0, false);
    }

    /**
     * 🔽 Thiết lập Bottom Navigation
     * 
     * Bottom navigation cung cấp:
     * - Quick access đến các tab chính
     * - Visual feedback về tab hiện tại
     * - Đồng bộ với ViewPager2
     * - Material Design 3 styling
     * 
     * Navigation Items:
     * - 🏠 Home: Fragment 0 (Dashboard)
     * - 📄 Expenses: Fragment 1 (Chi tiêu)
     * - 💰 Budgets: Fragment 2 (Budget)
     * - 📊 Reports: Chuyển đến ReportsActivity (không thay đổi bottom nav)
     */
    private void setupBottomNavigation() {
        if (bottomNavigationView != null && viewPager2 != null) {
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                Log.d(TAG, "Bottom navigation item selected: " + itemId);
                
                // 🏠 Home tab - Chuyển đến fragment 0
                if (itemId == R.id.nav_home) {
                    viewPager2.setCurrentItem(0);
                    return true;
                } 
                // 📄 Expenses tab - Chuyển đến fragment 1
                else if (itemId == R.id.nav_expenses) {
                    viewPager2.setCurrentItem(1);
                    return true;
                } 
                // 💰 Budgets tab - Chuyển đến fragment 2
                else if (itemId == R.id.nav_budgets) {
                    viewPager2.setCurrentItem(2);
                    return true;
                } 
                // 📊 Reports tab - Chuyển đến ReportsActivity nhưng không thay đổi bottom nav selection
                else if (itemId == R.id.nav_reports) {
                    Intent intent = new Intent(this, ReportsActivity.class);
                    startActivity(intent);
                    return false; // Không thay đổi selection state
                } else {
                    // Fallback: Chuyển về Home
                    viewPager2.setCurrentItem(0);
                    return true;
                }
            });
            
            // 🏠 Set Home làm tab mặc định được chọn
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }

    /**
     * 📋 Thiết lập Navigation Drawer
     * 
     * Navigation drawer cung cấp:
     * - Menu đầy đủ với các tùy chọn bổ sung
     * - Header hiển thị thông tin user
     * - Các tùy chọn account (Settings, Profile, Logout)
     * - Đồng bộ với ViewPager2
     */
    private void setupDrawerNavigation() {
        navigationView.setNavigationItemSelectedListener(this);  // Set listener để xử lý item selection
        
        Menu menu = navigationView.getMenu();
        MenuItem logoutItem = menu.findItem(R.id.nav_logout);
        
        // 🔐 Xử lý logout item riêng biệt để có thể customize behavior
        if (logoutItem != null) {
            logoutItem.setOnMenuItemClickListener(item -> {
                performLogout();  // Thực hiện logout process
                return true;
            });
        }
    }

    /**
     * 🔄 Cập nhật bottom navigation selection dựa trên ViewPager2 position
     * 
     * Đảm bảo bottom navigation luôn hiển thị đúng tab đang được chọn
     * 
     * @param position Position của ViewPager2 (0-3)
     */
    private void updateBottomNavigationSelection(int position) {
        if (bottomNavigationView != null) {
            Log.d(TAG, "Updating bottom navigation selection for position: " + position);
            
            switch (position) {
                case 0:
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);      // 🏠 Home
                    break;
                case 1:
                    bottomNavigationView.setSelectedItemId(R.id.nav_expenses);  // 📄 Expenses
                    break;
                case 2:
                    bottomNavigationView.setSelectedItemId(R.id.nav_budgets);   // 💰 Budgets
                    break;
                case 3:
                    // Position 3 là Settings fragment, nhưng bottom nav không có settings
                    // Giữ nguyên selection hiện tại (không thay đổi bottom nav)
                    Log.d(TAG, "Settings fragment - not updating bottom nav selection");
                    break;
                default:
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);      // 🏠 Fallback to Home
                    break;
            }
        }
    }

    /**
     * 🚪 Thực hiện logout process
     * 
     * Quy trình logout:
     * 1. Clear user session từ SharedPreferences
     * 2. Đóng navigation drawer
     * 3. Chuyển về LoginActivity
     * 4. Clear activity stack để user không thể back
     */
    private void performLogout() {
        Log.d(TAG, "User logging out");
        
        // 🗑️ Clear user session
        preferenceManager.clearUserSession();
        
        // 📋 Đóng drawer
        drawerLayout.closeDrawer(GravityCompat.START);
        
        // 🔄 Chuyển về login với flags để clear activity stack
        Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        // 🎯 Xử lý navigation item selection từ drawer
        // Mỗi item trong drawer sẽ thực hiện action tương ứng
        
        // 🏠 Home - Chuyển đến fragment 0
        if (itemId == R.id.nav_home) {
            viewPager2.setCurrentItem(0);
        } 
        // 📄 Expenses - Chuyển đến fragment 1
        else if (itemId == R.id.nav_expenses) {
            viewPager2.setCurrentItem(1);
        } 
        // 💰 Budgets - Chuyển đến fragment 2
        else if (itemId == R.id.nav_budgets) {
            viewPager2.setCurrentItem(2);
        } 
        // ⚙️ Settings - Chuyển đến fragment 3
        else if (itemId == R.id.nav_settings) {
            viewPager2.setCurrentItem(3);
        } 
        // 📊 Reports - Chuyển đến ReportsActivity
        else if (itemId == R.id.nav_reports) {
            Intent intent = new Intent(this, ReportsActivity.class);
            startActivity(intent);
        } 
        // 👤 Profile - Chuyển đến ProfileActivity
        else if (itemId == R.id.nav_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        } 
        // 🚪 Logout - Thực hiện logout (đã được xử lý riêng)
        else if (itemId == R.id.nav_logout) {
            performLogout();
        }
        
        // 📋 Đóng drawer sau khi chọn item
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    /**
     * 📄 Method để chuyển đến tab Expenses từ fragment khác
     * 
     * Sử dụng khi:
     * - User thêm expense xong muốn xem danh sách
     * - Từ notification chuyển đến expenses
     * - Programmatic navigation
     * 
     * Cập nhật cả:
     * - ViewPager2 position
     * - Bottom Navigation selection
     */
    public void switchToExpensesTab() {
        if (viewPager2 != null) {
            viewPager2.setCurrentItem(1);                // Chuyển đến fragment 1 (Expenses)
        }
        if (bottomNavigationView != null) {
            MenuItem item = bottomNavigationView.getMenu().findItem(R.id.nav_expenses);
            if (item != null) item.setChecked(true);     // Cập nhật bottom nav selection
        }
    }
    
    /**
     * 💰 Method để chuyển đến tab Budgets từ fragment khác
     * 
     * Sử dụng khi:
     * - User tạo budget xong muốn xem danh sách
     * - Từ notification chuyển đến budgets
     * - Programmatic navigation
     * 
     * Cập nhật cả:
     * - ViewPager2 position
     * - Bottom Navigation selection
     */
    public void switchToBudgetsTab() {
        if (viewPager2 != null) {
            viewPager2.setCurrentItem(2);                // Chuyển đến fragment 2 (Budgets)
        }
        if (bottomNavigationView != null) {
            MenuItem item = bottomNavigationView.getMenu().findItem(R.id.nav_budgets);
            if (item != null) item.setChecked(true);     // Cập nhật bottom nav selection
        }
    }
    
    /**
     * ⚙️ Method để chuyển đến tab Settings từ fragment khác
     * 
     * Sử dụng khi:
     * - User muốn vào cài đặt từ fragment khác
     * - Programmatic navigation
     * 
     * Chỉ cập nhật:
     * - ViewPager2 position
     * - Settings không có trong bottom navigation
     */
    public void switchToSettingsTab() {
        if (viewPager2 != null) {
            viewPager2.setCurrentItem(3);                // Chuyển đến fragment 3 (Settings)
        }
        // Settings không có trong bottom navigation, nên không cần cập nhật bottom nav
    }

    /**
     * 🔄 Refresh dữ liệu của fragment hiện tại
     * 
     * Chức năng:
     * - Lấy fragment hiện tại từ ViewPager2
     * - Kiểm tra fragment có implement RefreshableFragment interface không
     * - Nếu có thì gọi method refreshData()
     * 
     * Sử dụng khi:
     * - Quay lại MenuActivity từ activity khác
     * - Cần refresh data sau khi có thay đổi
     * - User pull to refresh
     */
    public void refreshCurrentFragment() {
        if (viewPager2 != null) {
            int currentItem = viewPager2.getCurrentItem();
            Log.d(TAG, "Refreshing fragment at position: " + currentItem);
            
            // Lấy current fragment và refresh nếu implement RefreshableFragment interface
            MenuFragmentAdapter adapter = (MenuFragmentAdapter) viewPager2.getAdapter();
            if (adapter != null) {
                Fragment fragment = adapter.getFragment(currentItem);
                if (fragment instanceof RefreshableFragment) {
                    ((RefreshableFragment) fragment).refreshData();  // Gọi refresh method
                }
            }
        }
    }
    
    /**
     * 🔄 Interface cho các fragment có thể refresh
     * 
     * Các fragment implement interface này sẽ có method refreshData()
     * Cho phép MenuActivity refresh data của fragment hiện tại
     * 
     * Usage:
     * ```java
     * public class HomeFragment extends Fragment implements MenuActivity.RefreshableFragment {
     *     @Override
     *     public void refreshData() {
     *         // Refresh logic here
     *     }
     * }
     * ```
     */
    public interface RefreshableFragment {
        void refreshData();
    }
    
    // Recurring expense generation method removed - Đã bỏ chức năng này
    
    /**
     * 👤 Lấy User ID của user hiện tại
     * 
     * @return User ID nếu đã đăng nhập, -1 nếu chưa đăng nhập
     */
    public int getCurrentUserId() {
        return currentUserId;
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // 🔄 Refresh current fragment khi quay lại activity
        refreshCurrentFragment();
    }

    /**
     * ⬅️ Xử lý nút back
     * 
     * Behavior:
     * - Nếu drawer đang mở: đóng drawer
     * - Nếu drawer đang đóng: thoát khỏi app
     * 
     * Điều này ngăn user vô tình thoát app khi chỉ muốn đóng drawer
     */
    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    // 📋 Nếu drawer đang mở thì đóng drawer
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // 🚪 Nếu drawer đang đóng thì thoát khỏi app
                    finish();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(MenuActivity.this, callback);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 🧹 Clean up resources để tránh memory leaks
        
        if (viewPager2 != null) {
            viewPager2.setAdapter(null);  // Remove adapter
        }
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnItemSelectedListener(null);  // Remove listener
        }
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(null);  // Remove listener
        }
    }
    
    /**
     * 📱 ViewPager2 Adapter để quản lý các fragment
     * 
     * Adapter này:
     * - Tạo và quản lý các fragment dựa trên position
     * - Cho phép swipe ngang giữa các tab
     * - Quản lý lifecycle của các fragment
     * - Cung cấp method để lấy fragment tại position cụ thể
     * 
     * Fragment Mapping:
     * - Position 0: HomeFragment (Dashboard chính)
     * - Position 1: ExpenseFragment (Quản lý chi tiêu)
     * - Position 2: BudgetsFragment (Quản lý budget)
     * - Position 3: SettingFragment (Cài đặt)
     */
    private static class MenuFragmentAdapter extends FragmentStateAdapter {
        
        /**
         * 🚀 Constructor
         * 
         * @param fragmentActivity Activity chứa ViewPager2
         */
        public MenuFragmentAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }
        
        /**
         * 🎯 Tạo fragment dựa trên position
         * 
         * Mỗi position tương ứng với một fragment khác nhau:
         * - Position 0: HomeFragment - Màn hình chính với dashboard
         * - Position 1: ExpenseFragment - Quản lý chi tiêu
         * - Position 2: BudgetsFragment - Quản lý budget
         * - Position 3: SettingFragment - Cài đặt ứng dụng
         * 
         * @param position Position của fragment (0-3)
         * @return Fragment tương ứng với position
         */
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new HomeFragment();           // 🏠 Home - Dashboard chính
                case 1:
                    return new ExpenseFragment();        // 📄 Expenses - Quản lý chi tiêu
                case 2:
                    return new BudgetsFragment();        // 💰 Budgets - Quản lý budget
                case 3:
                    return new SettingFragment();        // ⚙️ Settings - Cài đặt
                default:
                    return new HomeFragment();           // 🏠 Default to Home
            }
        }
        
        /**
         * 📊 Số lượng fragment trong ViewPager2
         * 
         * @return Tổng số fragment: Home, Expenses, Budgets, Settings
         */
        @Override
        public int getItemCount() {
            return 4; // 🎯 Tổng số fragment: Home, Expenses, Budgets, Settings
        }
        
        /**
         * 🔄 Method để lấy fragment tại position (cho refresh functionality)
         * 
         * Lưu ý: Đây là approach đơn giản - trong production nên track fragments
         * để tránh tạo mới fragment mỗi lần gọi
         * 
         * @param position Position của fragment cần lấy
         * @return Fragment tại position
         */
        public Fragment getFragment(int position) {
            // Trong production nên track fragments để tránh tạo mới
            return createFragment(position);
        }
    }
}
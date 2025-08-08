package com.example.se07101campusexpenses.examples;

import android.content.Context;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.se07101campusexpenses.adapter.OnboardingAdapter;
import com.example.se07101campusexpenses.model.OnboardingItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Example class showing how to use OnboardingAdapter correctly
 */
public class OnboardingAdapterExample {

    public static void setupOnboardingViewPager(Context context, ViewPager2 viewPager) {
        // Create onboarding data
        List<OnboardingItem> onboardingItems = createVietnameseOnboardingItems();
        
        // Initialize adapter
        OnboardingAdapter adapter = new OnboardingAdapter(onboardingItems);
        
        // Setup ViewPager2
        viewPager.setAdapter(adapter);
        viewPager.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
        
        // Optional: Add page transformer for smooth transitions
        viewPager.setPageTransformer((page, position) -> {
            if (position < -1 || position > 1) {
                page.setAlpha(0f);
            } else if (position <= 0) {
                page.setAlpha(1f);
                page.setTranslationX(0f);
                page.setScaleX(1f);
                page.setScaleY(1f);
            } else if (position <= 1) {
                page.setAlpha(1 - position);
                page.setTranslationX(-position * page.getWidth());
                float scaleFactor = 0.85f + (1 - Math.abs(position)) * 0.15f;
                page.setScaleX(scaleFactor);
                page.setScaleY(scaleFactor);
            }
        });
    }

    public static void setupOnboardingRecyclerView(Context context, RecyclerView recyclerView) {
        // Create onboarding data
        List<OnboardingItem> onboardingItems = createVietnameseOnboardingItems();
        
        // Initialize adapter
        OnboardingAdapter adapter = new OnboardingAdapter(onboardingItems);
        
        // Setup RecyclerView with horizontal layout
        LinearLayoutManager layoutManager = new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        
        // Enable snap to center
        recyclerView.setOnFlingListener(null);
        // You can add SnapHelper here if needed
    }

    public static void demonstrateDataOperations(OnboardingAdapter adapter) {
        // Get current items
        List<OnboardingItem> currentItems = adapter.getAllItems();
        System.out.println("Current items count: " + currentItems.size());
        
        // Get specific item
        OnboardingItem firstItem = adapter.getItemAt(0);
        if (firstItem != null) {
            System.out.println("First item: " + firstItem.getTitle());
        }
        
        // Update with new items
        List<OnboardingItem> newItems = createEnglishOnboardingItems();
        adapter.updateItems(newItems);
        System.out.println("Updated items count: " + adapter.getItemCount());
        
        // Restore original items
        adapter.updateItems(createVietnameseOnboardingItems());
    }

    private static List<OnboardingItem> createVietnameseOnboardingItems() {
        List<OnboardingItem> items = new ArrayList<>();
        
        // Screen 1: Welcome
        items.add(new OnboardingItem(
            android.R.drawable.ic_dialog_info,
            "Chào mừng đến với Campus Expenses",
            "Ứng dụng quản lý chi tiêu dành riêng cho sinh viên Việt Nam. " +
            "Giúp bạn kiểm soát tài chính cá nhân một cách thông minh và hiệu quả."
        ));
        
        // Screen 2: Expense Tracking
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_edit,
            "Theo dõi chi tiêu thông minh",
            "Ghi lại mọi khoản chi tiêu từ ăn uống, học tập, di chuyển đến giải trí. " +
            "Phân loại tự động và dễ dàng tìm kiếm các giao dịch đã thực hiện."
        ));
        
        // Screen 3: Budget Management
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_manage,
            "Quản lý ngân sách hiệu quả",
            "Đặt ngân sách cho từng danh mục chi tiêu và nhận cảnh báo khi sắp vượt mức. " +
            "Theo dõi tiến độ chi tiêu theo thời gian thực."
        ));
        
        // Screen 4: Reports & Analytics
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_gallery,
            "Báo cáo chi tiết và thống kê",
            "Xem báo cáo chi tiêu theo ngày, tuần, tháng với biểu đồ trực quan. " +
            "Phân tích thói quen chi tiêu để đưa ra quyết định tài chính thông minh."
        ));
        
        // Screen 5: Goals & Savings
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_compass,
            "Mục tiêu tiết kiệm",
            "Đặt mục tiêu tiết kiệm và theo dõi tiến độ đạt được. " +
            "Nhận động lực từ những thành tựu đã đạt được trong việc quản lý tài chính."
        ));
        
        return items;
    }

    private static List<OnboardingItem> createEnglishOnboardingItems() {
        List<OnboardingItem> items = new ArrayList<>();
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_dialog_info,
            "Welcome to Campus Expenses",
            "The ultimate expense management app designed specifically for Vietnamese students. " +
            "Take control of your personal finances smartly and efficiently."
        ));
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_edit,
            "Smart Expense Tracking",
            "Record all your expenses from food, education, transportation to entertainment. " +
            "Automatic categorization and easy search for past transactions."
        ));
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_manage,
            "Effective Budget Management",
            "Set budgets for each spending category and receive alerts when approaching limits. " +
            "Track spending progress in real-time."
        ));
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_gallery,
            "Detailed Reports & Analytics",
            "View spending reports by day, week, month with visual charts. " +
            "Analyze spending habits to make smart financial decisions."
        ));
        
        return items;
    }

    public static void printOnboardingStatistics(OnboardingAdapter adapter) {
        System.out.println("=== Onboarding Statistics ===");
        System.out.println("Total screens: " + adapter.getItemCount());
        
        List<OnboardingItem> items = adapter.getAllItems();
        for (int i = 0; i < items.size(); i++) {
            OnboardingItem item = items.get(i);
            System.out.println(String.format(
                "Screen %d: %s",
                i + 1,
                item.getTitle()
            ));
            System.out.println("  Description: " + 
                (item.getDescription().length() > 50 ? 
                 item.getDescription().substring(0, 50) + "..." : 
                 item.getDescription()));
            System.out.println("  Image Resource: " + item.getImageResource());
            System.out.println();
        }
    }

    public static void demonstrateOnboardingFlow() {
        System.out.println("=== Onboarding Flow Demo ===");
        
        // Create adapter
        OnboardingAdapter adapter = new OnboardingAdapter(createVietnameseOnboardingItems());
        
        System.out.println("1. User opens app for first time");
        System.out.println("2. Onboarding starts with " + adapter.getItemCount() + " screens");
        
        // Simulate user going through screens
        for (int i = 0; i < adapter.getItemCount(); i++) {
            OnboardingItem item = adapter.getItemAt(i);
            System.out.println(String.format(
                "3.%d User sees: \"%s\"",
                i + 1,
                item.getTitle()
            ));
        }
        
        System.out.println("4. User completes onboarding");
        System.out.println("5. Navigate to main app");
    }

    public static void demonstrateCustomization() {
        System.out.println("=== Customization Options ===");
        
        // Different onboarding for different user types
        List<OnboardingItem> studentItems = createVietnameseOnboardingItems();
        List<OnboardingItem> basicItems = createEnglishOnboardingItems();
        
        System.out.println("Vietnamese Students: " + studentItems.size() + " screens");
        System.out.println("International Users: " + basicItems.size() + " screens");
        
        // Dynamic content based on user preferences
        OnboardingItem customItem = new OnboardingItem(
            android.R.drawable.ic_menu_preferences,
            "Tùy chỉnh theo nhu cầu",
            "Ứng dụng sẽ được cá nhân hóa dựa trên thói quen chi tiêu của bạn"
        );
        
        System.out.println("Custom screen: " + customItem.getTitle());
    }

    public static List<OnboardingItem> createMinimalOnboarding() {
        List<OnboardingItem> items = new ArrayList<>();
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_dialog_info,
            "Campus Expenses",
            "Quản lý chi tiêu sinh viên"
        ));
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_edit,
            "Ghi chi tiêu",
            "Theo dõi mọi khoản chi"
        ));
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_manage,
            "Quản lý ngân sách",
            "Kiểm soát tài chính"
        ));
        
        return items;
    }

    public static List<OnboardingItem> createDetailedOnboarding() {
        List<OnboardingItem> items = createVietnameseOnboardingItems();
        
        // Add extra screens for advanced features
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_share,
            "Chia sẻ và đồng bộ",
            "Chia sẻ chi tiêu với bạn cùng phòng và đồng bộ dữ liệu trên nhiều thiết bị. " +
            "Tạo nhóm chi tiêu chung cho các hoạt động tập thể."
        ));
        
        items.add(new OnboardingItem(
            android.R.drawable.ic_menu_help,
            "Hỗ trợ và bảo mật",
            "Dữ liệu của bạn được bảo vệ an toàn với mã hóa end-to-end. " +
            "Đội ngũ hỗ trợ 24/7 sẵn sàng giúp đỡ khi bạn cần."
        ));
        
        return items;
    }
}
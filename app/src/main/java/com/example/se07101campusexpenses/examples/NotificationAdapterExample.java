package com.example.se07101campusexpenses.examples;

import android.content.Context;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.adapter.NotificationAdapter;
import com.example.se07101campusexpenses.database.NotificationModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Example class showing how to use NotificationAdapter correctly
 */
public class NotificationAdapterExample {

    public static void setupNotificationRecyclerView(Context context, RecyclerView recyclerView) {
        // Create sample data
        List<NotificationModel> notifications = createSampleNotifications();
        
        // Initialize adapter with listener
        NotificationAdapter adapter = new NotificationAdapter(context, notifications);
        adapter.setOnNotificationClickListener(new NotificationAdapter.OnNotificationClickListener() {
            @Override
            public void onNotificationClick(NotificationModel notification, int position) {
                Toast.makeText(context, 
                    "Clicked: " + notification.getTitle(), 
                    Toast.LENGTH_SHORT).show();
                // Here you would navigate to notification details or perform action
            }

            @Override
            public void onNotificationMarkAsRead(NotificationModel notification, int position) {
                if (!notification.isRead()) {
                    notification.setRead(true);
                    adapter.updateNotification(notification, position);
                    Toast.makeText(context, 
                        "Marked as read: " + notification.getTitle(), 
                        Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setAdapter(adapter);
    }

    public static void demonstrateFiltering(NotificationAdapter adapter) {
        // Filter by notification type
        adapter.filterByType("BUDGET_ALERT");
        
        // Filter by priority
        adapter.filterByPriority("HIGH");
        
        // Filter by read status (show unread only)
        adapter.filterByReadStatus(true);
        
        // Reset filters
        adapter.filterByType("ALL");
        adapter.filterByPriority("ALL");
        adapter.filterByReadStatus(false);
    }

    public static void demonstrateDataOperations(NotificationAdapter adapter) {
        // Add new notification (appears at top)
        NotificationModel newNotification = createSampleNotification(
            "New Budget Alert", 
            "You've exceeded your daily budget limit",
            "BUDGET_ALERT", 
            "HIGH", 
            false
        );
        adapter.addNotification(newNotification);
        
        // Update existing notification
        NotificationModel updatedNotification = createSampleNotification(
            "Updated Alert", 
            "This notification has been updated",
            "SYSTEM_UPDATE", 
            "MEDIUM", 
            true
        );
        adapter.updateNotification(updatedNotification, 1);
        
        // Remove notification
        adapter.removeNotification(0);
        
        // Update entire list
        List<NotificationModel> newNotifications = createSampleNotifications();
        adapter.updateNotifications(newNotifications);
    }

    private static List<NotificationModel> createSampleNotifications() {
        List<NotificationModel> notifications = new ArrayList<>();
        
        // Budget Alerts
        notifications.add(createSampleNotification(
            "Ngân sách vượt mức", 
            "Bạn đã chi tiêu vượt quá 100% ngân sách tháng này",
            "BUDGET_ALERT", 
            "HIGH", 
            false
        ));
        
        notifications.add(createSampleNotification(
            "Cảnh báo ngân sách", 
            "Bạn đã sử dụng 80% ngân sách tuần này",
            "BUDGET_ALERT", 
            "MEDIUM", 
            false
        ));
        
        // Expense Reminders
        notifications.add(createSampleNotification(
            "Nhắc nhở ghi chi tiêu", 
            "Bạn chưa ghi chi tiêu nào hôm nay. Hãy cập nhật ngay!",
            "EXPENSE_REMINDER", 
            "MEDIUM", 
            false
        ));
        
        notifications.add(createSampleNotification(
            "Nhắc nhở hàng tuần", 
            "Đã đến lúc xem lại chi tiêu tuần này",
            "EXPENSE_REMINDER", 
            "LOW", 
            true
        ));
        
        // Goal Achievements
        notifications.add(createSampleNotification(
            "Chúc mừng! Đạt mục tiêu", 
            "Bạn đã tiết kiệm được 500.000 VND tháng này",
            "GOAL_ACHIEVEMENT", 
            "LOW", 
            false
        ));
        
        notifications.add(createSampleNotification(
            "Mục tiêu hoàn thành", 
            "Bạn đã chi tiêu dưới ngân sách 7 ngày liên tiếp!",
            "GOAL_ACHIEVEMENT", 
            "LOW", 
            true
        ));
        
        // System Updates
        notifications.add(createSampleNotification(
            "Cập nhật ứng dụng", 
            "Phiên bản mới với nhiều tính năng thú vị đã có sẵn",
            "SYSTEM_UPDATE", 
            "MEDIUM", 
            false
        ));
        
        notifications.add(createSampleNotification(
            "Bảo trì hệ thống", 
            "Hệ thống sẽ bảo trì từ 2:00-4:00 sáng ngày mai",
            "SYSTEM_UPDATE", 
            "LOW", 
            true
        ));
        
        // Security Alerts
        notifications.add(createSampleNotification(
            "Cảnh báo bảo mật", 
            "Phát hiện đăng nhập từ thiết bị mới",
            "SECURITY_ALERT", 
            "HIGH", 
            false
        ));
        
        notifications.add(createSampleNotification(
            "Thay đổi mật khẩu", 
            "Mật khẩu của bạn đã được thay đổi thành công",
            "SECURITY_ALERT", 
            "MEDIUM", 
            true
        ));
        
        return notifications;
    }

    private static NotificationModel createSampleNotification(String title, String message, 
                                                             String type, String priority, boolean isRead) {
        NotificationModel notification = new NotificationModel();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setPriority(priority);
        notification.setRead(isRead);
        notification.setCreatedAt(new Date());
        return notification;
    }

    public static void printNotificationStatistics(NotificationAdapter adapter) {
        System.out.println("=== Notification Statistics ===");
        System.out.println("Total notifications: " + adapter.getItemCount());
        System.out.println("Unread notifications: " + adapter.getUnreadCount());
        
        // Test different filters
        adapter.filterByPriority("HIGH");
        System.out.println("High priority notifications: " + adapter.getItemCount());
        
        adapter.filterByPriority("MEDIUM");
        System.out.println("Medium priority notifications: " + adapter.getItemCount());
        
        adapter.filterByPriority("LOW");
        System.out.println("Low priority notifications: " + adapter.getItemCount());
        
        // Reset filter
        adapter.filterByPriority("ALL");
        
        // Test type filters
        adapter.filterByType("BUDGET_ALERT");
        System.out.println("Budget alert notifications: " + adapter.getItemCount());
        
        adapter.filterByType("EXPENSE_REMINDER");
        System.out.println("Expense reminder notifications: " + adapter.getItemCount());
        
        adapter.filterByType("GOAL_ACHIEVEMENT");
        System.out.println("Goal achievement notifications: " + adapter.getItemCount());
        
        adapter.filterByType("SYSTEM_UPDATE");
        System.out.println("System update notifications: " + adapter.getItemCount());
        
        adapter.filterByType("SECURITY_ALERT");
        System.out.println("Security alert notifications: " + adapter.getItemCount());
        
        // Reset to show all
        adapter.filterByType("ALL");
        
        System.out.println("\n=== Recent Notifications ===");
        for (int i = 0; i < Math.min(5, adapter.getItemCount()); i++) {
            NotificationModel notification = adapter.getNotificationAt(i);
            if (notification != null) {
                System.out.println(String.format(
                    "- %s [%s] [%s%s]",
                    notification.getTitle(),
                    notification.getType(),
                    notification.getPriority(),
                    notification.isRead() ? " - Read" : " - Unread"
                ));
            }
        }
    }

    public static void demonstrateNotificationTypes() {
        System.out.println("=== Notification Types ===");
        System.out.println("BUDGET_ALERT: Cảnh báo về ngân sách (vượt mức, gần hết, etc.)");
        System.out.println("EXPENSE_REMINDER: Nhắc nhở ghi chi tiêu hoặc xem lại chi tiêu");
        System.out.println("GOAL_ACHIEVEMENT: Thông báo đạt được mục tiêu tiết kiệm");
        System.out.println("SYSTEM_UPDATE: Cập nhật ứng dụng, bảo trì hệ thống");
        System.out.println("SECURITY_ALERT: Cảnh báo bảo mật, thay đổi mật khẩu");
        
        System.out.println("\n=== Priority Levels ===");
        System.out.println("HIGH: Cần xử lý ngay (màu đỏ)");
        System.out.println("MEDIUM: Quan trọng nhưng không gấp (màu cam)");
        System.out.println("LOW: Thông tin tham khảo (màu xám)");
        
        System.out.println("\n=== Visual Indicators ===");
        System.out.println("• Unread notifications: Bold text, higher elevation, blue border");
        System.out.println("• Read notifications: Normal text, lower elevation, no border");
        System.out.println("• Priority icons: Alert icon with color coding");
        System.out.println("• Type icons: Different icons for each notification type");
        System.out.println("• Color indicator: Left border showing priority/read status");
    }
}
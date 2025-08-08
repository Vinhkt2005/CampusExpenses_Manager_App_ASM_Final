package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.NotificationModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class NotificationAdapterTest {

    private NotificationAdapter adapter;
    private Context context;
    private List<NotificationModel> testNotifications;
    private TestNotificationClickListener testListener;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testNotifications = createTestNotifications();
        testListener = new TestNotificationClickListener();
        adapter = new NotificationAdapter(context, testNotifications);
        adapter.setOnNotificationClickListener(testListener);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(6, adapter.getItemCount());
    }

    @Test
    public void testUpdateNotifications() {
        List<NotificationModel> newNotifications = new ArrayList<>();
        newNotifications.add(createTestNotification("New Alert", "BUDGET_ALERT", "HIGH", false));
        
        adapter.updateNotifications(newNotifications);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddNotification() {
        NotificationModel newNotification = createTestNotification("Added Alert", "SYSTEM_UPDATE", "MEDIUM", false);
        adapter.addNotification(newNotification);
        assertEquals(7, adapter.getItemCount());
        assertEquals(newNotification, adapter.getNotificationAt(0)); // Added at top
    }

    @Test
    public void testRemoveNotification() {
        adapter.removeNotification(0);
        assertEquals(5, adapter.getItemCount());
    }

    @Test
    public void testUpdateNotification() {
        NotificationModel updatedNotification = createTestNotification("Updated Alert", "SECURITY_ALERT", "HIGH", true);
        adapter.updateNotification(updatedNotification, 1);
        assertEquals(updatedNotification, adapter.getNotificationAt(1));
    }

    @Test
    public void testFilterByType() {
        adapter.filterByType("BUDGET_ALERT");
        assertEquals(2, adapter.getItemCount()); // 2 budget alerts
        
        adapter.filterByType("SYSTEM_UPDATE");
        assertEquals(1, adapter.getItemCount()); // 1 system update
        
        adapter.filterByType("ALL");
        assertEquals(6, adapter.getItemCount()); // All notifications
    }

    @Test
    public void testFilterByReadStatus() {
        adapter.filterByReadStatus(true); // Show unread only
        assertEquals(4, adapter.getItemCount()); // 4 unread notifications
        
        adapter.filterByReadStatus(false); // Show all
        assertEquals(6, adapter.getItemCount()); // All notifications
    }

    @Test
    public void testFilterByPriority() {
        adapter.filterByPriority("HIGH");
        assertEquals(2, adapter.getItemCount()); // 2 high priority
        
        adapter.filterByPriority("MEDIUM");
        assertEquals(2, adapter.getItemCount()); // 2 medium priority
        
        adapter.filterByPriority("LOW");
        assertEquals(2, adapter.getItemCount()); // 2 low priority
        
        adapter.filterByPriority("ALL");
        assertEquals(6, adapter.getItemCount()); // All notifications
    }

    @Test
    public void testGetUnreadCount() {
        int unreadCount = adapter.getUnreadCount();
        assertEquals(4, unreadCount); // 4 unread notifications in test data
        
        // Filter to show only read notifications
        adapter.filterByReadStatus(false);
        unreadCount = adapter.getUnreadCount();
        assertEquals(4, unreadCount); // Still 4 unread in filtered list
    }

    @Test
    public void testGetNotificationAt() {
        NotificationModel notification = adapter.getNotificationAt(0);
        assertNotNull(notification);
        assertEquals("Budget Alert: Overspending", notification.getTitle());
        
        assertNull(adapter.getNotificationAt(-1));
        assertNull(adapter.getNotificationAt(100));
    }

    @Test
    public void testNullNotificationsList() {
        NotificationAdapter nullAdapter = new NotificationAdapter(context, null);
        assertEquals(0, nullAdapter.getItemCount());
    }

    private List<NotificationModel> createTestNotifications() {
        List<NotificationModel> notifications = new ArrayList<>();
        
        // High priority notifications
        notifications.add(createTestNotification("Budget Alert: Overspending", "BUDGET_ALERT", "HIGH", false));
        notifications.add(createTestNotification("Security Alert: Unusual Login", "SECURITY_ALERT", "HIGH", false));
        
        // Medium priority notifications
        notifications.add(createTestNotification("Expense Reminder: Add Today's Expenses", "EXPENSE_REMINDER", "MEDIUM", false));
        notifications.add(createTestNotification("System Update Available", "SYSTEM_UPDATE", "MEDIUM", true));
        
        // Low priority notifications
        notifications.add(createTestNotification("Goal Achievement: Monthly Savings", "GOAL_ACHIEVEMENT", "LOW", false));
        notifications.add(createTestNotification("Budget Alert: 80% Spent", "BUDGET_ALERT", "LOW", true));
        
        return notifications;
    }

    private NotificationModel createTestNotification(String title, String type, String priority, boolean isRead) {
        NotificationModel notification = new NotificationModel();
        notification.setTitle(title);
        notification.setMessage("Test notification message for: " + title);
        notification.setType(type);
        notification.setPriority(priority);
        notification.setRead(isRead);
        notification.setCreatedAt(new Date());
        return notification;
    }

    private static class TestNotificationClickListener implements NotificationAdapter.OnNotificationClickListener {
        public NotificationModel lastClickedNotification;
        public NotificationModel lastMarkedAsReadNotification;

        @Override
        public void onNotificationClick(NotificationModel notification, int position) {
            lastClickedNotification = notification;
        }

        @Override
        public void onNotificationMarkAsRead(NotificationModel notification, int position) {
            lastMarkedAsReadNotification = notification;
        }
    }
}

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.database.NotificationModel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class NotificationAdapterTest {

    private NotificationAdapter adapter;
    private Context context;
    private List<NotificationModel> testNotifications;
    private TestNotificationClickListener testListener;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testNotifications = createTestNotifications();
        testListener = new TestNotificationClickListener();
        adapter = new NotificationAdapter(context, testNotifications);
        adapter.setOnNotificationClickListener(testListener);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(6, adapter.getItemCount());
    }

    @Test
    public void testUpdateNotifications() {
        List<NotificationModel> newNotifications = new ArrayList<>();
        newNotifications.add(createTestNotification("New Alert", "BUDGET_ALERT", "HIGH", false));
        
        adapter.updateNotifications(newNotifications);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testAddNotification() {
        NotificationModel newNotification = createTestNotification("Added Alert", "SYSTEM_UPDATE", "MEDIUM", false);
        adapter.addNotification(newNotification);
        assertEquals(7, adapter.getItemCount());
        assertEquals(newNotification, adapter.getNotificationAt(0)); // Added at top
    }

    @Test
    public void testRemoveNotification() {
        adapter.removeNotification(0);
        assertEquals(5, adapter.getItemCount());
    }

    @Test
    public void testUpdateNotification() {
        NotificationModel updatedNotification = createTestNotification("Updated Alert", "SECURITY_ALERT", "HIGH", true);
        adapter.updateNotification(updatedNotification, 1);
        assertEquals(updatedNotification, adapter.getNotificationAt(1));
    }

    @Test
    public void testFilterByType() {
        adapter.filterByType("BUDGET_ALERT");
        assertEquals(2, adapter.getItemCount()); // 2 budget alerts
        
        adapter.filterByType("SYSTEM_UPDATE");
        assertEquals(1, adapter.getItemCount()); // 1 system update
        
        adapter.filterByType("ALL");
        assertEquals(6, adapter.getItemCount()); // All notifications
    }

    @Test
    public void testFilterByReadStatus() {
        adapter.filterByReadStatus(true); // Show unread only
        assertEquals(4, adapter.getItemCount()); // 4 unread notifications
        
        adapter.filterByReadStatus(false); // Show all
        assertEquals(6, adapter.getItemCount()); // All notifications
    }

    @Test
    public void testFilterByPriority() {
        adapter.filterByPriority("HIGH");
        assertEquals(2, adapter.getItemCount()); // 2 high priority
        
        adapter.filterByPriority("MEDIUM");
        assertEquals(2, adapter.getItemCount()); // 2 medium priority
        
        adapter.filterByPriority("LOW");
        assertEquals(2, adapter.getItemCount()); // 2 low priority
        
        adapter.filterByPriority("ALL");
        assertEquals(6, adapter.getItemCount()); // All notifications
    }

    @Test
    public void testGetUnreadCount() {
        int unreadCount = adapter.getUnreadCount();
        assertEquals(4, unreadCount); // 4 unread notifications in test data
        
        // Filter to show only read notifications
        adapter.filterByReadStatus(false);
        unreadCount = adapter.getUnreadCount();
        assertEquals(4, unreadCount); // Still 4 unread in filtered list
    }

    @Test
    public void testGetNotificationAt() {
        NotificationModel notification = adapter.getNotificationAt(0);
        assertNotNull(notification);
        assertEquals("Budget Alert: Overspending", notification.getTitle());
        
        assertNull(adapter.getNotificationAt(-1));
        assertNull(adapter.getNotificationAt(100));
    }

    @Test
    public void testNullNotificationsList() {
        NotificationAdapter nullAdapter = new NotificationAdapter(context, null);
        assertEquals(0, nullAdapter.getItemCount());
    }

    private List<NotificationModel> createTestNotifications() {
        List<NotificationModel> notifications = new ArrayList<>();
        
        // High priority notifications
        notifications.add(createTestNotification("Budget Alert: Overspending", "BUDGET_ALERT", "HIGH", false));
        notifications.add(createTestNotification("Security Alert: Unusual Login", "SECURITY_ALERT", "HIGH", false));
        
        // Medium priority notifications
        notifications.add(createTestNotification("Expense Reminder: Add Today's Expenses", "EXPENSE_REMINDER", "MEDIUM", false));
        notifications.add(createTestNotification("System Update Available", "SYSTEM_UPDATE", "MEDIUM", true));
        
        // Low priority notifications
        notifications.add(createTestNotification("Goal Achievement: Monthly Savings", "GOAL_ACHIEVEMENT", "LOW", false));
        notifications.add(createTestNotification("Budget Alert: 80% Spent", "BUDGET_ALERT", "LOW", true));
        
        return notifications;
    }

    private NotificationModel createTestNotification(String title, String type, String priority, boolean isRead) {
        NotificationModel notification = new NotificationModel();
        notification.setTitle(title);
        notification.setMessage("Test notification message for: " + title);
        notification.setType(type);
        notification.setPriority(priority);
        notification.setRead(isRead);
        notification.setCreatedAt(new Date());
        return notification;
    }

    private static class TestNotificationClickListener implements NotificationAdapter.OnNotificationClickListener {
        public NotificationModel lastClickedNotification;
        public NotificationModel lastMarkedAsReadNotification;

        @Override
        public void onNotificationClick(NotificationModel notification, int position) {
            lastClickedNotification = notification;
        }

        @Override
        public void onNotificationMarkAsRead(NotificationModel notification, int position) {
            lastMarkedAsReadNotification = notification;
        }
    }
}
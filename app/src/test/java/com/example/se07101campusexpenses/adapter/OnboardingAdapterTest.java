package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.model.OnboardingItem;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class OnboardingAdapterTest {

    private OnboardingAdapter adapter;
    private Context context;
    private List<OnboardingItem> testItems;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testItems = createTestOnboardingItems();
        adapter = new OnboardingAdapter(testItems);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testNullItemsList() {
        OnboardingAdapter nullAdapter = new OnboardingAdapter(null);
        assertEquals(0, nullAdapter.getItemCount());
    }

    @Test
    public void testUpdateItems() {
        List<OnboardingItem> newItems = new ArrayList<>();
        newItems.add(createTestItem("New Title", "New Description", android.R.drawable.ic_dialog_info));
        
        adapter.updateItems(newItems);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testUpdateItemsWithNull() {
        adapter.updateItems(null);
        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void testGetItemAt() {
        OnboardingItem item = adapter.getItemAt(0);
        assertNotNull(item);
        assertEquals("Chào mừng đến với Campus Expenses", item.getTitle());
        
        assertNull(adapter.getItemAt(-1));
        assertNull(adapter.getItemAt(100));
    }

    @Test
    public void testGetAllItems() {
        List<OnboardingItem> allItems = adapter.getAllItems();
        assertNotNull(allItems);
        assertEquals(4, allItems.size());
        
        // Verify it's a copy, not the original list
        allItems.clear();
        assertEquals(4, adapter.getItemCount()); // Original should be unchanged
    }

    @Test
    public void testOnboardingItemModel() {
        OnboardingItem item = new OnboardingItem();
        item.setTitle("Test Title");
        item.setDescription("Test Description");
        item.setImageResource(android.R.drawable.ic_dialog_info);
        
        assertEquals("Test Title", item.getTitle());
        assertEquals("Test Description", item.getDescription());
        assertEquals(android.R.drawable.ic_dialog_info, item.getImageResource());
    }

    @Test
    public void testOnboardingItemConstructor() {
        OnboardingItem item = new OnboardingItem(
            android.R.drawable.ic_dialog_alert,
            "Constructor Title",
            "Constructor Description"
        );
        
        assertEquals("Constructor Title", item.getTitle());
        assertEquals("Constructor Description", item.getDescription());
        assertEquals(android.R.drawable.ic_dialog_alert, item.getImageResource());
    }

    @Test
    public void testOnboardingItemToString() {
        OnboardingItem item = new OnboardingItem(
            android.R.drawable.ic_dialog_info,
            "Test",
            "Description"
        );
        
        String toString = item.toString();
        assertTrue(toString.contains("Test"));
        assertTrue(toString.contains("Description"));
        assertTrue(toString.contains("OnboardingItem"));
    }

    private List<OnboardingItem> createTestOnboardingItems() {
        List<OnboardingItem> items = new ArrayList<>();
        
        items.add(createTestItem(
            "Chào mừng đến với Campus Expenses",
            "Ứng dụng quản lý chi tiêu dành riêng cho sinh viên Việt Nam",
            android.R.drawable.ic_dialog_info
        ));
        
        items.add(createTestItem(
            "Theo dõi chi tiêu thông minh",
            "Ghi lại mọi khoản chi tiêu từ ăn uống, học tập đến giải trí một cách dễ dàng",
            android.R.drawable.ic_menu_edit
        ));
        
        items.add(createTestItem(
            "Quản lý ngân sách hiệu quả",
            "Đặt ngân sách cho từng danh mục và nhận cảnh báo khi sắp vượt mức",
            android.R.drawable.ic_menu_manage
        ));
        
        items.add(createTestItem(
            "Báo cáo chi tiết",
            "Xem báo cáo chi tiêu theo ngày, tuần, tháng để hiểu rõ thói quen chi tiêu",
            android.R.drawable.ic_menu_gallery
        ));
        
        return items;
    }

    private OnboardingItem createTestItem(String title, String description, int imageResource) {
        return new OnboardingItem(imageResource, title, description);
    }
}

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import com.example.se07101campusexpenses.model.OnboardingItem;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class OnboardingAdapterTest {

    private OnboardingAdapter adapter;
    private Context context;
    private List<OnboardingItem> testItems;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        testItems = createTestOnboardingItems();
        adapter = new OnboardingAdapter(testItems);
    }

    @Test
    public void testAdapterInitialization() {
        assertNotNull(adapter);
        assertEquals(4, adapter.getItemCount());
    }

    @Test
    public void testNullItemsList() {
        OnboardingAdapter nullAdapter = new OnboardingAdapter(null);
        assertEquals(0, nullAdapter.getItemCount());
    }

    @Test
    public void testUpdateItems() {
        List<OnboardingItem> newItems = new ArrayList<>();
        newItems.add(createTestItem("New Title", "New Description", android.R.drawable.ic_dialog_info));
        
        adapter.updateItems(newItems);
        assertEquals(1, adapter.getItemCount());
    }

    @Test
    public void testUpdateItemsWithNull() {
        adapter.updateItems(null);
        assertEquals(0, adapter.getItemCount());
    }

    @Test
    public void testGetItemAt() {
        OnboardingItem item = adapter.getItemAt(0);
        assertNotNull(item);
        assertEquals("Chào mừng đến với Campus Expenses", item.getTitle());
        
        assertNull(adapter.getItemAt(-1));
        assertNull(adapter.getItemAt(100));
    }

    @Test
    public void testGetAllItems() {
        List<OnboardingItem> allItems = adapter.getAllItems();
        assertNotNull(allItems);
        assertEquals(4, allItems.size());
        
        // Verify it's a copy, not the original list
        allItems.clear();
        assertEquals(4, adapter.getItemCount()); // Original should be unchanged
    }

    @Test
    public void testOnboardingItemModel() {
        OnboardingItem item = new OnboardingItem();
        item.setTitle("Test Title");
        item.setDescription("Test Description");
        item.setImageResource(android.R.drawable.ic_dialog_info);
        
        assertEquals("Test Title", item.getTitle());
        assertEquals("Test Description", item.getDescription());
        assertEquals(android.R.drawable.ic_dialog_info, item.getImageResource());
    }

    @Test
    public void testOnboardingItemConstructor() {
        OnboardingItem item = new OnboardingItem(
            android.R.drawable.ic_dialog_alert,
            "Constructor Title",
            "Constructor Description"
        );
        
        assertEquals("Constructor Title", item.getTitle());
        assertEquals("Constructor Description", item.getDescription());
        assertEquals(android.R.drawable.ic_dialog_alert, item.getImageResource());
    }

    @Test
    public void testOnboardingItemToString() {
        OnboardingItem item = new OnboardingItem(
            android.R.drawable.ic_dialog_info,
            "Test",
            "Description"
        );
        
        String toString = item.toString();
        assertTrue(toString.contains("Test"));
        assertTrue(toString.contains("Description"));
        assertTrue(toString.contains("OnboardingItem"));
    }

    private List<OnboardingItem> createTestOnboardingItems() {
        List<OnboardingItem> items = new ArrayList<>();
        
        items.add(createTestItem(
            "Chào mừng đến với Campus Expenses",
            "Ứng dụng quản lý chi tiêu dành riêng cho sinh viên Việt Nam",
            android.R.drawable.ic_dialog_info
        ));
        
        items.add(createTestItem(
            "Theo dõi chi tiêu thông minh",
            "Ghi lại mọi khoản chi tiêu từ ăn uống, học tập đến giải trí một cách dễ dàng",
            android.R.drawable.ic_menu_edit
        ));
        
        items.add(createTestItem(
            "Quản lý ngân sách hiệu quả",
            "Đặt ngân sách cho từng danh mục và nhận cảnh báo khi sắp vượt mức",
            android.R.drawable.ic_menu_manage
        ));
        
        items.add(createTestItem(
            "Báo cáo chi tiết",
            "Xem báo cáo chi tiêu theo ngày, tuần, tháng để hiểu rõ thói quen chi tiêu",
            android.R.drawable.ic_menu_gallery
        ));
        
        return items;
    }

    private OnboardingItem createTestItem(String title, String description, int imageResource) {
        return new OnboardingItem(imageResource, title, description);
    }
}
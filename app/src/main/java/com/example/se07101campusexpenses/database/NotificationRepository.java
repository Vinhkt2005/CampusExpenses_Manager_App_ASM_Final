package com.example.se07101campusexpenses.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NotificationRepository {
    private DbHelper dbHelper;
    private SQLiteDatabase database;

    public NotificationRepository(Context context) {
        dbHelper = new DbHelper(context);
    }

    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }

    // Create
    public long addNotification(NotificationModel notification) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_NOTIFICATION_USER_ID, notification.getUserId());
        values.put(DbHelper.COL_NOTIFICATION_TITLE, notification.getTitle());
        values.put(DbHelper.COL_NOTIFICATION_MESSAGE, notification.getMessage());
        values.put(DbHelper.COL_NOTIFICATION_TYPE, notification.getType());
        values.put(DbHelper.COL_NOTIFICATION_PRIORITY, notification.getPriority());
        values.put(DbHelper.COL_NOTIFICATION_ACTION_TYPE, notification.getActionType());
        values.put(DbHelper.COL_NOTIFICATION_RELATED_ID, notification.getRelatedId());
        values.put(DbHelper.COL_NOTIFICATION_IS_READ, notification.isRead() ? 1 : 0);
        values.put(DbHelper.COL_NOTIFICATION_IS_ARCHIVED, notification.isArchived() ? 1 : 0);
        values.put(DbHelper.COL_CREATED_AT, notification.getCreatedAt().getTime());
        values.put(DbHelper.COL_UPDATED_AT, notification.getUpdatedAt().getTime());

        return database.insert(DbHelper.DB_TABLE_NOTIFICATION, null, values);
    }

    // Read
    public List<NotificationModel> getAllNotifications(int userId) {
        List<NotificationModel> notifications = new ArrayList<>();
        String selection = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                          DbHelper.COL_NOTIFICATION_IS_DELETED + " != 1";
        String[] selectionArgs = {String.valueOf(userId)};
        String orderBy = DbHelper.COL_CREATED_AT + " DESC";

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, null, selection, 
                                     selectionArgs, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                notifications.add(cursorToNotification(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return notifications;
    }

    public List<NotificationModel> getUnreadNotifications(int userId) {
        List<NotificationModel> notifications = new ArrayList<>();
        String selection = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                          DbHelper.COL_NOTIFICATION_IS_READ + " = 0 AND " +
                          DbHelper.COL_NOTIFICATION_IS_DELETED + " != 1";
        String[] selectionArgs = {String.valueOf(userId)};
        String orderBy = DbHelper.COL_CREATED_AT + " DESC";

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, null, selection, 
                                     selectionArgs, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                notifications.add(cursorToNotification(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return notifications;
    }

    public List<NotificationModel> getNotificationsByType(int userId, String type) {
        List<NotificationModel> notifications = new ArrayList<>();
        String selection = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                          DbHelper.COL_NOTIFICATION_TYPE + " = ? AND " +
                          DbHelper.COL_NOTIFICATION_IS_DELETED + " != 1";
        String[] selectionArgs = {String.valueOf(userId), type};
        String orderBy = DbHelper.COL_CREATED_AT + " DESC";

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, null, selection, 
                                     selectionArgs, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                notifications.add(cursorToNotification(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return notifications;
    }

    public List<NotificationModel> getHighPriorityNotifications(int userId) {
        List<NotificationModel> notifications = new ArrayList<>();
        String selection = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                          "(" + DbHelper.COL_NOTIFICATION_PRIORITY + " = 'HIGH' OR " +
                          DbHelper.COL_NOTIFICATION_PRIORITY + " = 'URGENT') AND " +
                          DbHelper.COL_NOTIFICATION_IS_DELETED + " != 1";
        String[] selectionArgs = {String.valueOf(userId)};
        String orderBy = DbHelper.COL_CREATED_AT + " DESC";

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, null, selection, 
                                     selectionArgs, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                notifications.add(cursorToNotification(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return notifications;
    }

    public NotificationModel getNotificationById(int notificationId) {
        String selection = DbHelper.COL_NOTIFICATION_ID + " = ?";
        String[] selectionArgs = {String.valueOf(notificationId)};

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, null, selection, 
                                     selectionArgs, null, null, null);

        NotificationModel notification = null;
        if (cursor.moveToFirst()) {
            notification = cursorToNotification(cursor);
        }
        cursor.close();
        return notification;
    }

    // Update
    public int markAsRead(int notificationId) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_NOTIFICATION_IS_READ, 1);
        values.put(DbHelper.COL_NOTIFICATION_READ_AT, new Date().getTime());
        values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());

        String whereClause = DbHelper.COL_NOTIFICATION_ID + " = ?";
        String[] whereArgs = {String.valueOf(notificationId)};

        return database.update(DbHelper.DB_TABLE_NOTIFICATION, values, whereClause, whereArgs);
    }

    public int markAllAsRead(int userId) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_NOTIFICATION_IS_READ, 1);
        values.put(DbHelper.COL_NOTIFICATION_READ_AT, new Date().getTime());
        values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());

        String whereClause = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                           DbHelper.COL_NOTIFICATION_IS_READ + " = 0";
        String[] whereArgs = {String.valueOf(userId)};

        return database.update(DbHelper.DB_TABLE_NOTIFICATION, values, whereClause, whereArgs);
    }

    public int archiveNotification(int notificationId) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_NOTIFICATION_IS_ARCHIVED, 1);
        values.put(DbHelper.COL_NOTIFICATION_ARCHIVED_AT, new Date().getTime());
        values.put(DbHelper.COL_UPDATED_AT, new Date().getTime());

        String whereClause = DbHelper.COL_NOTIFICATION_ID + " = ?";
        String[] whereArgs = {String.valueOf(notificationId)};

        return database.update(DbHelper.DB_TABLE_NOTIFICATION, values, whereClause, whereArgs);
    }

    // Delete
    public int deleteNotification(int notificationId) {
        String whereClause = DbHelper.COL_NOTIFICATION_ID + " = ?";
        String[] whereArgs = {String.valueOf(notificationId)};

        return database.delete(DbHelper.DB_TABLE_NOTIFICATION, whereClause, whereArgs);
    }

    public int deleteOldNotifications(int userId, int daysOld) {
        long cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L);
        
        String whereClause = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                           DbHelper.COL_CREATED_AT + " < ?";
        String[] whereArgs = {String.valueOf(userId), String.valueOf(cutoffTime)};

        return database.delete(DbHelper.DB_TABLE_NOTIFICATION, whereClause, whereArgs);
    }

    // Analytics
    public int getUnreadCount(int userId) {
        String selection = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                          DbHelper.COL_NOTIFICATION_IS_READ + " = 0 AND " +
                          DbHelper.COL_NOTIFICATION_IS_DELETED + " != 1";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, 
                                     new String[]{"COUNT(*)"}, 
                                     selection, selectionArgs, null, null, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getHighPriorityUnreadCount(int userId) {
        String selection = DbHelper.COL_NOTIFICATION_USER_ID + " = ? AND " + 
                          DbHelper.COL_NOTIFICATION_IS_READ + " = 0 AND " +
                          "(" + DbHelper.COL_NOTIFICATION_PRIORITY + " = 'HIGH' OR " +
                          DbHelper.COL_NOTIFICATION_PRIORITY + " = 'URGENT') AND " +
                          DbHelper.COL_NOTIFICATION_IS_DELETED + " != 1";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = database.query(DbHelper.DB_TABLE_NOTIFICATION, 
                                     new String[]{"COUNT(*)"}, 
                                     selection, selectionArgs, null, null, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // Helper method to convert cursor to NotificationModel
    @SuppressLint("Range")
    private NotificationModel cursorToNotification(Cursor cursor) {
        NotificationModel notification = new NotificationModel();
        
        notification.setId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_ID)));
        notification.setUserId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_USER_ID)));
        notification.setTitle(cursor.getString(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_TITLE)));
        notification.setMessage(cursor.getString(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_MESSAGE)));
        notification.setType(cursor.getString(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_TYPE)));
        notification.setPriority(cursor.getString(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_PRIORITY)));
        notification.setActionType(cursor.getString(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_ACTION_TYPE)));
        notification.setRelatedId(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_RELATED_ID)));
        notification.setRead(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_IS_READ)) == 1);
        notification.setArchived(cursor.getInt(cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_IS_ARCHIVED)) == 1);
        
        long createdAtLong = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_CREATED_AT));
        long updatedAtLong = cursor.getLong(cursor.getColumnIndex(DbHelper.COL_UPDATED_AT));
        
        notification.setCreatedAt(new Date(createdAtLong));
        notification.setUpdatedAt(new Date(updatedAtLong));
        
        // Handle optional fields
        int readAtIndex = cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_READ_AT);
        if (readAtIndex != -1 && !cursor.isNull(readAtIndex)) {
            notification.setReadAt(new Date(cursor.getLong(readAtIndex)));
        }
        
        int archivedAtIndex = cursor.getColumnIndex(DbHelper.COL_NOTIFICATION_ARCHIVED_AT);
        if (archivedAtIndex != -1 && !cursor.isNull(archivedAtIndex)) {
            notification.setArchivedAt(new Date(cursor.getLong(archivedAtIndex)));
        }

        return notification;
    }
}
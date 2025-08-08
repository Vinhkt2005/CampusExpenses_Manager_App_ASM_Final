package com.example.se07101campusexpenses.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.database.NotificationModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {
    
    private final Context context;
    private final List<NotificationModel> notifications;
    private final List<NotificationModel> notificationsFiltered;
    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationModel notification, int position);
        void onNotificationMarkAsRead(NotificationModel notification, int position);
    }

    public NotificationAdapter(Context context, List<NotificationModel> notifications) {
        this.context = context;
        this.notifications = notifications != null ? notifications : new ArrayList<>();
        this.notificationsFiltered = new ArrayList<>(this.notifications);
    }

    public void setOnNotificationClickListener(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view, context, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationModel notification = notificationsFiltered.get(position);
        holder.bind(notification, position);
    }

    @Override
    public int getItemCount() {
        return notificationsFiltered.size();
    }

    public void updateNotifications(List<NotificationModel> newNotifications) {
        this.notifications.clear();
        this.notifications.addAll(newNotifications);
        this.notificationsFiltered.clear();
        this.notificationsFiltered.addAll(newNotifications);
        notifyDataSetChanged();
    }

    public void addNotification(NotificationModel notification) {
        notifications.add(0, notification);
        notificationsFiltered.add(0, notification);
        notifyItemInserted(0);
    }

    public void updateNotification(NotificationModel notification, int position) {
        if (position >= 0 && position < notificationsFiltered.size()) {
            notificationsFiltered.set(position, notification);
            
            int mainPosition = notifications.indexOf(notification);
            if (mainPosition >= 0) {
                notifications.set(mainPosition, notification);
            }
            
            notifyItemChanged(position);
        }
    }

    public void removeNotification(int position) {
        if (position >= 0 && position < notificationsFiltered.size()) {
            NotificationModel notification = notificationsFiltered.get(position);
            notificationsFiltered.remove(position);
            notifications.remove(notification);
            notifyItemRemoved(position);
        }
    }

    public void filterByType(String type) {
        notificationsFiltered.clear();
        
        if (type == null || type.equals("ALL")) {
            notificationsFiltered.addAll(notifications);
        } else {
            for (NotificationModel notification : notifications) {
                if (type.equals(notification.getType())) {
                    notificationsFiltered.add(notification);
                }
            }
        }
        
        notifyDataSetChanged();
    }

    public void filterByReadStatus(boolean showUnreadOnly) {
        notificationsFiltered.clear();
        
        if (!showUnreadOnly) {
            notificationsFiltered.addAll(notifications);
        } else {
            for (NotificationModel notification : notifications) {
                if (!notification.isRead()) {
                    notificationsFiltered.add(notification);
                }
            }
        }
        
        notifyDataSetChanged();
    }

    public void filterByPriority(String priority) {
        notificationsFiltered.clear();
        
        if (priority == null || priority.equals("ALL")) {
            notificationsFiltered.addAll(notifications);
        } else {
            for (NotificationModel notification : notifications) {
                if (priority.equals(notification.getPriority())) {
                    notificationsFiltered.add(notification);
                }
            }
        }
        
        notifyDataSetChanged();
    }

    public NotificationModel getNotificationAt(int position) {
        if (position >= 0 && position < notificationsFiltered.size()) {
            return notificationsFiltered.get(position);
        }
        return null;
    }

    public int getUnreadCount() {
        int count = 0;
        for (NotificationModel notification : notificationsFiltered) {
            if (!notification.isRead()) {
                count++;
            }
        }
        return count;
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        
        private CardView cardView;
        private ImageView ivIcon, ivPriority, ivUnread;
        private TextView tvTitle, tvMessage, tvTime, tvType;
        private View viewColorIndicator;
        private Context context;
        private OnNotificationClickListener listener;

        public NotificationViewHolder(@NonNull View itemView, Context context, OnNotificationClickListener listener) {
            super(itemView);
            this.context = context;
            this.listener = listener;
            
            cardView = itemView.findViewById(R.id.card_view);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            ivPriority = itemView.findViewById(R.id.iv_priority);
            ivUnread = itemView.findViewById(R.id.iv_unread);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvType = itemView.findViewById(R.id.tv_type);
            viewColorIndicator = itemView.findViewById(R.id.view_color_indicator);
        }

        public void bind(NotificationModel notification, int position) {
            // Set basic info
            tvTitle.setText(notification.getTitle());
            tvMessage.setText(notification.getMessage());
            tvType.setText(formatNotificationType(notification.getType()));
            
            // Set time
            if (notification.getCreatedAt() != null) {
                SimpleDateFormat timeFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
                tvTime.setText(timeFormat.format(notification.getCreatedAt()));
            } else {
                tvTime.setText("");
            }
            
            // Set notification icon
            setNotificationIcon(notification.getType());
            
            // Set priority indicator
            setPriorityIndicator(notification.getPriority());
            
            // Set unread indicator
            ivUnread.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);
            
            // Set color indicator
            setColorIndicator(notification);
            
            // Set card style
            setCardStyle(notification);
            
            // Set click listeners
            setupClickListeners(notification, position);
        }

        private void setupClickListeners(NotificationModel notification, int position) {
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification, position);
                }
            });
            
            cardView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationMarkAsRead(notification, position);
                }
                return true;
            });
        }

        private String formatNotificationType(String type) {
            if (type == null) return "General";
            
            switch (type.toUpperCase()) {
                case "BUDGET_ALERT":
                    return "Budget Alert";
                case "EXPENSE_REMINDER":
                    return "Expense Reminder";
                case "GOAL_ACHIEVEMENT":
                    return "Goal Achievement";
                case "SYSTEM_UPDATE":
                    return "System Update";
                case "SECURITY_ALERT":
                    return "Security Alert";
                default:
                    return type;
            }
        }

        private void setNotificationIcon(String type) {
            int iconResource;
            
            switch (type.toUpperCase()) {
                case "BUDGET_ALERT":
                    iconResource = android.R.drawable.ic_dialog_alert;
                    break;
                case "EXPENSE_REMINDER":
                    iconResource = android.R.drawable.ic_menu_agenda;
                    break;
                case "GOAL_ACHIEVEMENT":
                    iconResource = android.R.drawable.checkbox_on_background;
                    break;
                case "SYSTEM_UPDATE":
                    iconResource = android.R.drawable.ic_menu_info_details;
                    break;
                case "SECURITY_ALERT":
                    iconResource = android.R.drawable.ic_lock_idle_alarm;
                    break;
                default:
                    iconResource = android.R.drawable.ic_dialog_info;
            }
            
            ivIcon.setImageResource(iconResource);
        }

        private void setPriorityIndicator(String priority) {
            if (priority == null) {
                ivPriority.setVisibility(View.GONE);
                return;
            }
            
            switch (priority.toUpperCase()) {
                case "HIGH":
                    ivPriority.setVisibility(View.VISIBLE);
                    ivPriority.setImageResource(android.R.drawable.ic_dialog_alert);
                    ivPriority.setColorFilter(android.graphics.Color.RED);
                    break;
                case "MEDIUM":
                    ivPriority.setVisibility(View.VISIBLE);
                    ivPriority.setImageResource(android.R.drawable.ic_menu_info_details);
                    ivPriority.setColorFilter(android.graphics.Color.parseColor("#FF9800"));
                    break;
                case "LOW":
                    ivPriority.setVisibility(View.VISIBLE);
                    ivPriority.setImageResource(android.R.drawable.ic_menu_info_details);
                    ivPriority.setColorFilter(android.graphics.Color.GRAY);
                    break;
                default:
                    ivPriority.setVisibility(View.GONE);
            }
        }

        private void setColorIndicator(NotificationModel notification) {
            if (notification == null) return;
            
            int color;
            
            if (!notification.isRead()) {
                color = context.getResources().getColor(R.color.notification_unread, null);
            } else if ("HIGH".equals(notification.getPriority())) {
                color = context.getResources().getColor(R.color.notification_high_priority, null);
            } else if ("MEDIUM".equals(notification.getPriority())) {
                color = context.getResources().getColor(R.color.notification_medium_priority, null);
            } else {
                color = context.getResources().getColor(R.color.notification_low_priority, null);
            }
            
            viewColorIndicator.setBackgroundColor(color);
        }

        private void setCardStyle(NotificationModel notification) {
            if (notification == null) return;
            
            if (!notification.isRead()) {
                cardView.setAlpha(1.0f);
                cardView.setCardElevation(6f);
                cardView.setCardBackgroundColor(context.getResources().getColor(R.color.surface, null));
            } else {
                cardView.setAlpha(0.8f);
                cardView.setCardElevation(2f);
                cardView.setCardBackgroundColor(context.getResources().getColor(R.color.surface_variant, null));
            }
        }
    }
}
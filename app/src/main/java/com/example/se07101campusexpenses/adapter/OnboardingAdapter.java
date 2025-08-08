package com.example.se07101campusexpenses.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.se07101campusexpenses.R;
import com.example.se07101campusexpenses.model.OnboardingItem;

import java.util.ArrayList;
import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private final List<OnboardingItem> onboardingItems;

    public OnboardingAdapter(List<OnboardingItem> onboardingItems) {
        this.onboardingItems = onboardingItems != null ? onboardingItems : new ArrayList<>();
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding, parent, false);
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        if (onboardingItems != null && position >= 0 && position < onboardingItems.size()) {
            OnboardingItem item = onboardingItems.get(position);
            holder.bind(item);
        }
    }

    @Override
    public int getItemCount() {
        return onboardingItems != null ? onboardingItems.size() : 0;
    }

    public void updateItems(List<OnboardingItem> newItems) {
        this.onboardingItems.clear();
        if (newItems != null) {
            this.onboardingItems.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public OnboardingItem getItemAt(int position) {
        if (position >= 0 && position < onboardingItems.size()) {
            return onboardingItems.get(position);
        }
        return null;
    }

    public List<OnboardingItem> getAllItems() {
        return new ArrayList<>(onboardingItems);
    }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageView;
        private final TextView titleTextView;
        private final TextView descriptionTextView;

        public OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.iv_onboarding_image);
            titleTextView = itemView.findViewById(R.id.tv_onboarding_title);
            descriptionTextView = itemView.findViewById(R.id.tv_onboarding_description);
        }

        public void bind(OnboardingItem item) {
            if (item == null) return;
            
            imageView.setImageResource(item.getImageResource());
            titleTextView.setText(item.getTitle() != null ? item.getTitle() : "");
            descriptionTextView.setText(item.getDescription() != null ? item.getDescription() : "");
            
            // Set content description for accessibility
            imageView.setContentDescription(item.getTitle() != null ? item.getTitle() : "Onboarding image");
            
            // Apply animations or styling if needed
            itemView.setAlpha(0f);
            itemView.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .start();
        }
    }
}
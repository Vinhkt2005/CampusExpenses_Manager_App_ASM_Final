package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

// import com.example.se07101campusexpenses.adapter.OnboardingAdapter;
import com.example.se07101campusexpenses.utils.PreferenceManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

/**
 * ✅ WELCOME ACTIVITY - Onboarding screens
 * Display introduction screens for new users
 */
public class WelcomeActivity extends AppCompatActivity {
    
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private Button btnNext;
    private Button btnSkip;
    private TextView tvGetStarted;
    
    private SimpleOnboardingAdapter onboardingAdapter;
    private PreferenceManager preferenceManager;
    private int currentPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        
        initializeViews();
        initializeData();
        setupViewPager();
        setupClickListeners();
    }

    private void initializeViews() {
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        btnNext = findViewById(R.id.btn_next);
        btnSkip = findViewById(R.id.btn_skip);
        tvGetStarted = findViewById(R.id.tv_get_started);
        
        // Verify critical views are found
        if (viewPager == null || btnNext == null || btnSkip == null || tvGetStarted == null) {
            throw new RuntimeException("Failed to initialize critical views - check layout file");
        }
        
        preferenceManager = new PreferenceManager(this);
    }

    private void initializeData() {
        // Check if user has already seen onboarding
        if (preferenceManager.hasSeenOnboarding()) {
            // Skip to main activity
            navigateToMain();
        }
        // If not seen onboarding, continue with normal flow
    }

    private void setupViewPager() {
        List<OnboardingItem> onboardingItems = new ArrayList<>();
        
        // Add onboarding screens
        onboardingItems.add(new OnboardingItem(
            getString(R.string.onboarding_title_track_expenses),
            getString(R.string.onboarding_desc_track_expenses),
            android.R.drawable.ic_menu_agenda
        ));
        
        onboardingItems.add(new OnboardingItem(
            getString(R.string.onboarding_title_set_budgets),
            getString(R.string.onboarding_desc_set_budgets),
            android.R.drawable.ic_menu_save
        ));
        
        onboardingItems.add(new OnboardingItem(
            getString(R.string.onboarding_title_view_reports),
            getString(R.string.onboarding_desc_view_reports),
            android.R.drawable.ic_menu_view
        ));
        
        onboardingAdapter = new SimpleOnboardingAdapter(onboardingItems);
        viewPager.setAdapter(onboardingAdapter);
        
        // Setup tab layout with view pager
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Tab configuration is handled automatically
        }).attach();
        
        // Setup page change listener
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPosition = position;
                updateButtonVisibility();
            }
        });
    }

    private void setupClickListeners() {
        if (btnNext != null) {
            btnNext.setOnClickListener(v -> {
                if (onboardingAdapter != null && currentPosition < onboardingAdapter.getItemCount() - 1) {
                    if (viewPager != null) {
                        viewPager.setCurrentItem(currentPosition + 1);
                    }
                } else {
                    finishOnboarding();
                }
            });
        }
        
        if (btnSkip != null) {
            btnSkip.setOnClickListener(v -> finishOnboarding());
        }
        
        if (tvGetStarted != null) {
            tvGetStarted.setOnClickListener(v -> finishOnboarding());
        }
    }

    private void updateButtonVisibility() {
        if (onboardingAdapter == null) return;
        
        if (currentPosition == onboardingAdapter.getItemCount() - 1) {
            // Last page
            if (btnNext != null) btnNext.setVisibility(View.GONE);
            if (btnSkip != null) btnSkip.setVisibility(View.GONE);
            if (tvGetStarted != null) tvGetStarted.setVisibility(View.VISIBLE);
        } else {
            // Other pages
            if (btnNext != null) btnNext.setVisibility(View.VISIBLE);
            if (btnSkip != null) btnSkip.setVisibility(View.VISIBLE);
            if (tvGetStarted != null) tvGetStarted.setVisibility(View.GONE);
        }
    }

    private void finishOnboarding() {
        // Mark onboarding as completed
        preferenceManager.setHasSeenOnboarding(true);
        
        // Navigate to main activity
        navigateToMain();
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
    
    // ✅ Simple OnboardingItem class
    private static class OnboardingItem {
        private String title;
        private String description;
        private int imageResource;
        
        public OnboardingItem(String title, String description, int imageResource) {
            this.title = title;
            this.description = description;
            this.imageResource = imageResource;
        }
        
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public int getImageResource() { return imageResource; }
    }
    
    // ✅ Simple ViewPager2 Adapter for onboarding
    private static class SimpleOnboardingAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<SimpleOnboardingAdapter.OnboardingViewHolder> {
        private List<OnboardingItem> items;
        
        public SimpleOnboardingAdapter(List<OnboardingItem> items) {
            this.items = items;
        }
        
        @androidx.annotation.NonNull
        @Override
        public OnboardingViewHolder onCreateViewHolder(@androidx.annotation.NonNull android.view.ViewGroup parent, int viewType) {
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding, parent, false);
            return new OnboardingViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(@androidx.annotation.NonNull OnboardingViewHolder holder, int position) {
            OnboardingItem item = items.get(position);
            holder.bind(item);
        }
        
        @Override
        public int getItemCount() {
            return items.size();
        }
        
        static class OnboardingViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private android.widget.ImageView imageView;
            private TextView titleTextView;
            private TextView descriptionTextView;
            
            public OnboardingViewHolder(@androidx.annotation.NonNull android.view.View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.iv_onboarding_image);
                titleTextView = itemView.findViewById(R.id.tv_onboarding_title);
                descriptionTextView = itemView.findViewById(R.id.tv_onboarding_description);
            }
            
            public void bind(OnboardingItem item) {
                if (imageView != null) {
                    imageView.setImageResource(item.getImageResource());
                }
                if (titleTextView != null) {
                    titleTextView.setText(item.getTitle());
                }
                if (descriptionTextView != null) {
                    descriptionTextView.setText(item.getDescription());
                }
            }
        }
    }
}
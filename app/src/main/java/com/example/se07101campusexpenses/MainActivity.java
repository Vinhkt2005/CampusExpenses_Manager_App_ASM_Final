package com.example.se07101campusexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.se07101campusexpenses.database.UserRepository;
import com.example.se07101campusexpenses.utils.PreferenceManager;

/**
 * ✅ MAIN ACTIVITY - Splash Screen
 * Entry point của ứng dụng, hiển thị splash screen và điều hướng
 */
public class MainActivity extends AppCompatActivity {
    
    private static final int SPLASH_DURATION = 3000; // 3 seconds
    private ImageView logoImageView;
    private TextView appNameTextView;
    private TextView loadingTextView;
    private PreferenceManager preferenceManager;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Initialize components
        initializeViews();
        initializeRepositories();
        setupWindowInsets();
        startSplashAnimation();
        
        // Navigate after splash duration
        new Handler().postDelayed(this::navigateToNextScreen, SPLASH_DURATION);
    }

    private void initializeViews() {
        logoImageView = findViewById(R.id.logoImageView);
        appNameTextView = findViewById(R.id.appNameTextView);
        loadingTextView = findViewById(R.id.loadingTextView);
        
        // Verify views are found
        if (logoImageView == null || appNameTextView == null || loadingTextView == null) {
            throw new RuntimeException("Failed to initialize views - check layout file");
        }
    }

    private void initializeRepositories() {
        preferenceManager = new PreferenceManager(this);
        userRepository = new UserRepository(this);
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void startSplashAnimation() {
        try {
            // Logo animation
            if (logoImageView != null) {
                Animation logoAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in);
                logoImageView.startAnimation(logoAnimation);
            }
            
            // App name animation
            if (appNameTextView != null) {
                Animation textAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_up);
                appNameTextView.startAnimation(textAnimation);
            }
            
            // Loading text animation
            if (loadingTextView != null) {
                Animation loadingAnimation = AnimationUtils.loadAnimation(this, R.anim.blink);
                loadingTextView.startAnimation(loadingAnimation);
            }
        } catch (Exception e) {
            // If animations fail, continue without them
            android.util.Log.w("MainActivity", "Animation failed: " + e.getMessage());
        }
    }

    private void navigateToNextScreen() {
        try {
            Intent intent;
            
            // Check if user is logged in
            if (preferenceManager != null && preferenceManager.isLoggedIn()) {
                // Check if user still exists in database
                int userId = preferenceManager.getUserId();
                boolean userExists = false;
                
                try {
                    if (userRepository != null) {
                        userRepository.open();
                        userExists = userRepository.getUserById(userId) != null;
                        userRepository.close();
                    }
                } catch (Exception e) {
                    android.util.Log.e("MainActivity", "Error checking user existence", e);
                    // If database check fails, assume user doesn't exist
                    userExists = false;
                }
                
                if (userExists) {
                    // Navigate to MenuActivity
                    intent = new Intent(MainActivity.this, MenuActivity.class);
                } else {
                    // User deleted, clear preferences and go to login
                    if (preferenceManager != null) {
                        preferenceManager.clearUserSession();
                    }
                    intent = new Intent(MainActivity.this, LoginActivity.class);
                }
            } else {
                // Check if this is first time opening the app
                if (preferenceManager != null && preferenceManager.hasSeenOnboarding()) {
                    // Navigate to login
                    intent = new Intent(MainActivity.this, LoginActivity.class);
                } else {
                    // Navigate to onboarding/welcome screen
                    intent = new Intent(MainActivity.this, WelcomeActivity.class);
                }
            }
            
            startActivity(intent);
            finish();
            
            // Add transition animation
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error navigating to next screen", e);
            // Fallback to login activity
            Intent fallbackIntent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(fallbackIntent);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (userRepository != null) {
                userRepository.close();
            }
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error closing repository", e);
        }
    }
}
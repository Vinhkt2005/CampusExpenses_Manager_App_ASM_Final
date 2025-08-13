package com.example.se07101campusexpenses.utils;

import android.content.Context;
import android.util.Log;

public class AuthTestHelper {
    private static final String TAG = "AuthTestHelper";

    public static void logAuthDebugInfo(Context context, String username, String email) {
        Log.d(TAG, "Auth debug info - Username: " + username + ", Email: " + email);
        // Placeholder for auth testing
    }
}

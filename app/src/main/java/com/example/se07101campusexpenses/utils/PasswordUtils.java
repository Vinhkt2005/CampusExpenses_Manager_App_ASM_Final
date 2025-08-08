package com.example.se07101campusexpenses.utils;

import android.util.Log;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * ✅ PASSWORD SECURITY UTILITIES
 * Utilities for password hashing, validation, and security
 */
public class PasswordUtils {
    
    private static final String TAG = "PasswordUtils";
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;
    
    /**
     * Generate a random salt for password hashing
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * Hash password with salt using SHA-256
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            
            // Combine password and salt
            String saltedPassword = password + salt;
            
            // Hash the salted password
            byte[] hashedBytes = md.digest(saltedPassword.getBytes());
            
            // Convert to Base64 string
            return Base64.getEncoder().encodeToString(hashedBytes);
            
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            throw new RuntimeException("Password hashing failed", e);
        }
    }
    
    /**
     * Hash password with auto-generated salt
     * Returns: "hashedPassword:salt"
     */
    public static String hashPasswordWithSalt(String password) {
        String salt = generateSalt();
        String hashedPassword = hashPassword(password, salt);
        return hashedPassword + ":" + salt;
    }
    
    /**
     * Verify password against stored hash
     * storedHash format: "hashedPassword:salt"
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            if (storedHash == null || storedHash.trim().isEmpty()) {
                return false;
            }
            
            // Check for plain text password (legacy)
            if (!storedHash.contains(":")) {
                Log.w(TAG, "Plain text password detected - should be migrated");
                return password.equals(storedHash);
            }
            
            String[] parts = storedHash.split(":", 2);
            if (parts.length != 2) {
                return false;
            }
            
            // Try new format first: "hashedPassword:salt"
            try {
                String storedHashedPassword = parts[0];
                String salt = parts[1];
                
                // Hash the provided password with the stored salt
                String hashedInputPassword = hashPassword(password, salt);
                
                if (storedHashedPassword.equals(hashedInputPassword)) {
                    return true;
                }
            } catch (Exception e) {
                Log.d(TAG, "New format verification failed, trying legacy format");
            }
            
            // Try legacy format: "salt:hashedPassword" (UserRepository format)
            try {
                String saltHex = parts[0];
                String storedHashedPassword = parts[1];
                
                // Convert hex salt to bytes
                if (saltHex.length() == 32) { // 16 bytes = 32 hex chars
                    byte[] salt = new byte[16];
                    for (int i = 0; i < salt.length; i++) {
                        salt[i] = (byte) Integer.parseInt(saltHex.substring(i * 2, i * 2 + 2), 16);
                    }
                    
                    // Hash password with legacy method
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    md.update(salt);
                    byte[] hashedBytes = md.digest(password.getBytes());
                    
                    // Convert to hex
                    StringBuilder sb = new StringBuilder();
                    for (byte b : hashedBytes) {
                        sb.append(String.format("%02x", b));
                    }
                    
                    return storedHashedPassword.equals(sb.toString());
                }
            } catch (Exception e) {
                Log.d(TAG, "Legacy format verification failed");
            }
            
            return false;
            
        } catch (Exception e) {
            Log.e(TAG, "Error verifying password", e);
            return false;
        }
    }
    
    /**
     * Check password strength and return score (0-100)
     */
    public static int getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        
        int score = 0;
        
        // Length scoring
        if (password.length() >= 8) score += 25;
        else if (password.length() >= 6) score += 15;
        else if (password.length() >= 4) score += 5;
        
        // Character variety scoring
        if (password.matches(".*[a-z].*")) score += 15; // lowercase
        if (password.matches(".*[A-Z].*")) score += 15; // uppercase
        if (password.matches(".*\\d.*")) score += 15; // numbers
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) score += 20; // special chars
        
        // Bonus for length
        if (password.length() >= 12) score += 10;
        
        return Math.min(score, 100);
    }
    
    /**
     * Get password strength description
     */
    public static String getPasswordStrengthDescription(int strength) {
        if (strength >= 80) return "Very Strong";
        else if (strength >= 60) return "Strong";
        else if (strength >= 40) return "Medium";
        else if (strength >= 20) return "Weak";
        else return "Very Weak";
    }
    
    /**
     * Get password strength color resource
     */
    public static int getPasswordStrengthColor(int strength) {
        if (strength >= 80) return android.R.color.holo_green_dark;
        else if (strength >= 60) return android.R.color.holo_green_light;
        else if (strength >= 40) return android.R.color.holo_orange_light;
        else if (strength >= 20) return android.R.color.holo_red_light;
        else return android.R.color.holo_red_dark;
    }
    
    /**
     * Generate password suggestions
     */
    public static String[] getPasswordSuggestions() {
        return new String[] {
            "Use at least 8 characters",
            "Include uppercase letters (A-Z)",
            "Include lowercase letters (a-z)", 
            "Include numbers (0-9)",
            "Include special characters (!@#$%^&*)",
            "Avoid common words or personal info",
            "Use a unique password for this account"
        };
    }
    
    /**
     * Check if password meets minimum security requirements
     */
    public static boolean meetsSecurityRequirements(String password) {
        return ValidationUtils.isStrongPassword(password);
    }
    
    /**
     * Get detailed password requirements
     */
    public static String getPasswordRequirements() {
        return "Password must contain:\n" +
               "• At least 8 characters\n" +
               "• At least one uppercase letter (A-Z)\n" +
               "• At least one lowercase letter (a-z)\n" +
               "• At least one number (0-9)\n" +
               "• At least one special character (!@#$%^&*)";
    }
    
    /**
     * Sanitize password input (remove dangerous characters)
     */
    public static String sanitizePassword(String password) {
        if (password == null) return "";
        
        // Remove null bytes and control characters but keep printable special chars
        return password.replaceAll("[\\x00-\\x1F\\x7F]", "");
    }
    
    /**
     * Check for common weak passwords
     */
    public static boolean isCommonWeakPassword(String password) {
        if (password == null) return true;
        
        String lowerPassword = password.toLowerCase();
        
        String[] commonPasswords = {
            "password", "123456", "123456789", "qwerty", "abc123",
            "password123", "admin", "letmein", "welcome", "monkey",
            "dragon", "master", "shadow", "12345678", "football",
            "baseball", "superman", "access", "trustno1", "iloveyou"
        };
        
        for (String common : commonPasswords) {
            if (lowerPassword.contains(common)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Generate a secure random password
     */
    public static String generateSecurePassword(int length) {
        if (length < 8) length = 8;
        
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String special = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        
        String allChars = uppercase + lowercase + numbers + special;
        
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        
        // Ensure at least one character from each category
        password.append(uppercase.charAt(random.nextInt(uppercase.length())));
        password.append(lowercase.charAt(random.nextInt(lowercase.length())));
        password.append(numbers.charAt(random.nextInt(numbers.length())));
        password.append(special.charAt(random.nextInt(special.length())));
        
        // Fill the rest randomly
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }
        
        // Shuffle the password
        char[] passwordArray = password.toString().toCharArray();
        for (int i = passwordArray.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char temp = passwordArray[i];
            passwordArray[i] = passwordArray[j];
            passwordArray[j] = temp;
        }
        
        return new String(passwordArray);
    }
}

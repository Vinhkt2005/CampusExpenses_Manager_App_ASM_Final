package com.example.se07101campusexpenses.utils;

import android.util.Patterns;
import java.util.regex.Pattern;

public class ValidationUtils {
    
    // Email validation
    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() && 
               Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    // Phone validation
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        
        // Remove all non-digit characters
        String cleanPhone = phone.replaceAll("[^\\d]", "");
        
        // Check if it's exactly 10 digits (Vietnamese phone number format)
        return cleanPhone.length() == 10;
    }

    // Password validation
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) return false;
        
        // At least 6 characters, contains at least one letter and one number
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasNumber = password.matches(".*\\d.*");
        
        return hasLetter && hasNumber;
    }

    // Strong password validation
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        
        // At least 8 characters, contains uppercase, lowercase, number, and special character
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasNumber = password.matches(".*\\d.*");
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        
        return hasLowercase && hasUppercase && hasNumber && hasSpecialChar;
    }

    // Username validation
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        
        String trimmed = username.trim();
        
        // 3-20 characters, alphanumeric and underscore only
        return trimmed.length() >= 3 && trimmed.length() <= 20 && 
               trimmed.matches("^[a-zA-Z0-9_]+$");
    }

    // Name validation - only letters, spaces, hyphens, and apostrophes
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        
        String trimmed = name.trim();
        
        // 2-50 characters, letters, spaces, hyphens, and apostrophes only
        // Must start and end with a letter, no consecutive spaces
        return trimmed.length() >= 2 && trimmed.length() <= 50 && 
               trimmed.matches("^[a-zA-Z]+([\\s\\-'][a-zA-Z]+)*$");
    }

    // Amount validation
    public static boolean isValidAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) return false;
        
        try {
            double amount = Double.parseDouble(amountStr.trim());
            return amount > 0 && amount <= 999999999.99; // Max amount limit for VND
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    // Parse amount from string (removes commas and currency symbols)
    public static double parseAmount(String amountStr) throws NumberFormatException {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            throw new NumberFormatException("Amount string is empty");
        }
        
        // Remove currency symbols, commas, and spaces
        String cleanAmount = amountStr.trim()
            .replace("₫", "")
            .replace("đ", "")
            .replace("VND", "")
            .replace(",", "")
            .replace(".", "")
            .replace(" ", "");
        
        if (cleanAmount.isEmpty()) {
            throw new NumberFormatException("No numeric value found");
        }
        
        return Double.parseDouble(cleanAmount);
    }

    // Amount validation with double input
    public static boolean isValidAmount(double amount) {
        return amount > 0 && amount <= 999999999.99;
    }

    // Budget name validation
    public static boolean isValidBudgetName(String budgetName) {
        if (budgetName == null || budgetName.trim().isEmpty()) return false;
        
        String trimmed = budgetName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    // Category name validation
    public static boolean isValidCategoryName(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) return false;
        
        String trimmed = categoryName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50;
    }

    // Expense title validation
    public static boolean isValidExpenseTitle(String title) {
        if (title == null || title.trim().isEmpty()) return false;
        
        String trimmed = title.trim();
        return trimmed.length() >= 1 && trimmed.length() <= 200;
    }

    // Description validation
    public static boolean isValidDescription(String description) {
        if (description == null) return true; // Description is optional
        
        return description.length() <= 1000; // Max length limit
    }

    // Student ID validation
    public static boolean isValidStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) return false;
        
        String trimmed = studentId.trim();
        
        // 5-20 characters, alphanumeric only
        return trimmed.length() >= 5 && trimmed.length() <= 20 && 
               trimmed.matches("^[a-zA-Z0-9]+$");
    }

    // University name validation
    public static boolean isValidUniversityName(String universityName) {
        if (universityName == null || universityName.trim().isEmpty()) return false;
        
        String trimmed = universityName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    // Major validation
    public static boolean isValidMajor(String major) {
        if (major == null || major.trim().isEmpty()) return false;
        
        String trimmed = major.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    // Year of study validation
    public static boolean isValidYearOfStudy(int year) {
        return year >= 1 && year <= 8; // Support up to PhD level
    }

    // Alert threshold validation
    public static boolean isValidAlertThreshold(int threshold) {
        return threshold >= 50 && threshold <= 100; // 50% to 100%
    }

    // Priority validation
    public static boolean isValidPriority(int priority) {
        return priority >= 1 && priority <= 5;
    }

    // Currency code validation
    public static boolean isValidCurrencyCode(String currencyCode) {
        if (currencyCode == null || currencyCode.trim().isEmpty()) return false;
        
        // ISO 4217 currency codes are 3 characters
        return currencyCode.trim().length() == 3 && 
               currencyCode.trim().matches("^[A-Z]{3}$");
    }

    // Language code validation
    public static boolean isValidLanguageCode(String languageCode) {
        if (languageCode == null || languageCode.trim().isEmpty()) return false;
        
        // ISO 639-1 language codes are 2 characters
        return languageCode.trim().length() == 2 && 
               languageCode.trim().matches("^[a-z]{2}$");
    }

    // Color hex code validation
    public static boolean isValidHexColor(String hexColor) {
        if (hexColor == null || hexColor.trim().isEmpty()) return false;
        
        String trimmed = hexColor.trim();
        
        // Valid hex color format: #RRGGBB or #RGB
        return trimmed.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$");
    }

    // Tag validation
    public static boolean isValidTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) return false;
        
        String trimmed = tag.trim();
        
        // 1-30 characters, alphanumeric, spaces, and hyphens only
        return trimmed.length() >= 1 && trimmed.length() <= 30 && 
               trimmed.matches("^[a-zA-Z0-9\\s\\-]+$");
    }

    // Location validation
    public static boolean isValidLocation(String location) {
        if (location == null) return true; // Location is optional
        
        String trimmed = location.trim();
        return trimmed.length() <= 200;
    }

    // Vendor validation
    public static boolean isValidVendor(String vendor) {
        if (vendor == null) return true; // Vendor is optional
        
        String trimmed = vendor.trim();
        return trimmed.length() <= 200;
    }

    // Notes validation
    public static boolean isValidNotes(String notes) {
        if (notes == null) return true; // Notes are optional
        
        return notes.length() <= 2000; // Max length limit
    }

    // Payment method validation
    public static boolean isValidPaymentMethod(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) return false;
        
        String[] validMethods = {"CASH", "CARD", "BANK_TRANSFER", "DIGITAL_WALLET", "CHECK", "OTHER"};
        
        for (String method : validMethods) {
            if (method.equals(paymentMethod.trim().toUpperCase())) {
                return true;
            }
        }
        
        return false;
    }

    // Budget period validation
    public static boolean isValidBudgetPeriod(String period) {
        if (period == null || period.trim().isEmpty()) return false;
        
        String[] validPeriods = {"WEEKLY", "MONTHLY", "YEARLY"};
        
        for (String validPeriod : validPeriods) {
            if (validPeriod.equals(period.trim().toUpperCase())) {
                return true;
            }
        }
        
        return false;
    }

    // Recurring type validation
    public static boolean isValidRecurringType(String recurringType) {
        if (recurringType == null || recurringType.trim().isEmpty()) return false;
        
        String[] validTypes = {"DAILY", "WEEKLY", "MONTHLY", "YEARLY"};
        
        for (String type : validTypes) {
            if (type.equals(recurringType.trim().toUpperCase())) {
                return true;
            }
        }
        
        return false;
    }

    // Notification type validation
    public static boolean isValidNotificationType(String notificationType) {
        if (notificationType == null || notificationType.trim().isEmpty()) return false;
        
        String[] validTypes = {"BUDGET_ALERT", "EXPENSE_REMINDER", "SYSTEM", "PROMOTION"};
        
        for (String type : validTypes) {
            if (type.equals(notificationType.trim().toUpperCase())) {
                return true;
            }
        }
        
        return false;
    }

    // Notification priority validation
    public static boolean isValidNotificationPriority(String priority) {
        if (priority == null || priority.trim().isEmpty()) return false;
        
        String[] validPriorities = {"LOW", "MEDIUM", "HIGH", "URGENT"};
        
        for (String validPriority : validPriorities) {
            if (validPriority.equals(priority.trim().toUpperCase())) {
                return true;
            }
        }
        
        return false;
    }

    // Generic string length validation
    public static boolean isValidLength(String text, int minLength, int maxLength) {
        if (text == null) return minLength == 0;
        
        int length = text.trim().length();
        return length >= minLength && length <= maxLength;
    }

    // Generic number range validation
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    // Generic integer range validation
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    // Check if string contains only digits
    public static boolean isNumeric(String str) {
        if (str == null || str.trim().isEmpty()) return false;
        
        return str.trim().matches("^\\d+$");
    }

    // Check if string contains only letters
    public static boolean isAlphabetic(String str) {
        if (str == null || str.trim().isEmpty()) return false;
        
        return str.trim().matches("^[a-zA-Z]+$");
    }

    // Check if string is alphanumeric
    public static boolean isAlphanumeric(String str) {
        if (str == null || str.trim().isEmpty()) return false;
        
        return str.trim().matches("^[a-zA-Z0-9]+$");
    }

    // Sanitize input string
    public static String sanitizeInput(String input) {
        if (input == null) return "";
        
        return input.trim().replaceAll("[<>\"'&]", "");
    }

    // Get validation error message
    public static String getValidationErrorMessage(String fieldName, String validationType) {
        switch (validationType.toLowerCase()) {
            case "required":
                return fieldName + " is required";
            case "email":
                return "Please enter a valid email address";
            case "phone":
                return "Phone number must be exactly 10 digits";
            case "password":
                return "Password must be at least 6 characters with letters and numbers";
            case "strong_password":
                return "Password must be at least 8 characters with uppercase, lowercase, number, and special character";
            case "username":
                return "Username must be 3-20 characters, alphanumeric and underscore only";
            case "amount":
                return "Please enter a valid amount greater than 0";
            case "length":
                return fieldName + " length is invalid";
            default:
                return fieldName + " is invalid";
        }
    }
}
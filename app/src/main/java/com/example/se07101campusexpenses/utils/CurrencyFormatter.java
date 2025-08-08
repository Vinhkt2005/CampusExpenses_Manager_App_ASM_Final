package com.example.se07101campusexpenses.utils;

import android.content.Context;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/**
 * ✅ CURRENCY FORMATTER
 * Utility class for formatting currency values
 */
public class CurrencyFormatter {
    
    private static final String DEFAULT_CURRENCY = "VND";
    
    public static String formatAmount(Context context, double amount) {
        if (context == null) {
            return String.format("₫%.0f", amount);
        }
        
        try {
            PreferenceManager preferenceManager = new PreferenceManager(context);
            String currencyCode = preferenceManager.getCurrency();
            
            if (currencyCode == null || currencyCode.isEmpty()) {
                currencyCode = DEFAULT_CURRENCY;
            }
            
            return formatAmount(amount, currencyCode);
            
        } catch (Exception e) {
            // Fallback to default formatting
            return String.format("₫%.0f", amount);
        }
    }
    
    /**
     * Format amount without currency symbol (for compact display)
     */
    public static String formatAmountCompact(Context context, double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            amount = 0.0;
        }
        
        try {
            // Format with thousand separators but no currency symbol
            NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
            formatter.setMaximumFractionDigits(0);
            formatter.setMinimumFractionDigits(0);
            return formatter.format(amount);
            
        } catch (Exception e) {
            // Fallback to simple formatting
            return String.format("%.0f", amount);
        }
    }
    
    public static String formatAmount(double amount, String currencyCode) {
        if (currencyCode == null || currencyCode.trim().isEmpty()) {
            currencyCode = DEFAULT_CURRENCY;
        }
        
        // Validate amount
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            amount = 0.0;
        }
        
        try {
            Currency currency = Currency.getInstance(currencyCode.trim().toUpperCase());
            NumberFormat formatter = NumberFormat.getCurrencyInstance();
            formatter.setCurrency(currency);
            return formatter.format(amount);
            
        } catch (Exception e) {
            // Fallback formatting based on currency code
            String code = currencyCode.trim().toUpperCase();
            switch (code) {
                case "USD":
                    return String.format("$%.2f", amount);
                case "EUR":
                    return String.format("€%.2f", amount);
                case "GBP":
                    return String.format("£%.2f", amount);
                case "JPY":
                    return String.format("¥%.0f", amount);
                case "VND":
                    return String.format("₫%.0f", amount);
                default:
                    return String.format("%.2f %s", amount, code);
            }
        }
    }
    
    public static String getCurrencySymbol(String currencyCode) {
        if (currencyCode == null || currencyCode.trim().isEmpty()) {
            return "₫";
        }
        
        try {
            Currency currency = Currency.getInstance(currencyCode.trim().toUpperCase());
            return currency.getSymbol();
        } catch (Exception e) {
            String code = currencyCode.trim().toUpperCase();
            switch (code) {
                case "USD": return "$";
                case "EUR": return "€";
                case "GBP": return "£";
                case "JPY": return "¥";
                case "VND": return "₫";
                default: return code;
            }
        }
    }
    
    public static String getCurrencyDisplayName(String currencyCode) {
        if (currencyCode == null || currencyCode.trim().isEmpty()) {
            return "VND (₫)";
        }
        
        String code = currencyCode.trim().toUpperCase();
        switch (code) {
            case "USD": return "USD ($)";
            case "EUR": return "EUR (€)";
            case "GBP": return "GBP (£)";
            case "JPY": return "JPY (¥)";
            case "VND": return "VND (₫)";
            default: return code;
        }
    }
}
package com.example.se07101campusexpenses.utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * ✅ CURRENCY TEXT WATCHER
 * TextWatcher để format số tiền với dấu phân cách hàng nghìn
 * Ví dụ: 1000 → 1.000, 100000 → 100.000
 */
public class CurrencyTextWatcher implements TextWatcher {
    
    private EditText editText;
    private String previousText = "";
    private boolean isFormatting = false;
    
    // Formatter với dấu chấm làm phân cách hàng nghìn
    private DecimalFormat decimalFormat;
    
    public CurrencyTextWatcher(EditText editText) {
        this.editText = editText;
        
        // Tạo formatter với dấu chấm cho hàng nghìn
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.getDefault());
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(','); // Nếu cần dùng số thập phân
        
        decimalFormat = new DecimalFormat("#,###", symbols);
        decimalFormat.setGroupingUsed(true);
    }
    
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        if (!isFormatting) {
            previousText = s.toString();
        }
    }
    
    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Không cần xử lý gì ở đây
    }
    
    @Override
    public void afterTextChanged(Editable s) {
        if (isFormatting) {
            return;
        }
        
        isFormatting = true;
        
        String input = s.toString();
        
        // Loại bỏ tất cả ký tự không phải số
        String cleanString = input.replaceAll("[^\\d]", "");
        
        if (cleanString.isEmpty()) {
            editText.setText("");
            editText.setSelection(0);
            isFormatting = false;
            return;
        }
        
        try {
            // Chuyển thành số
            long number = Long.parseLong(cleanString);
            
            // Format với dấu phân cách
            String formatted = decimalFormat.format(number);
            
            // Tính toán vị trí cursor
            int cursorPosition = calculateCursorPosition(previousText, input, formatted);
            
            // Set text đã format
            editText.setText(formatted);
            
            // Set cursor position
            if (cursorPosition <= formatted.length()) {
                editText.setSelection(cursorPosition);
            } else {
                editText.setSelection(formatted.length());
            }
            
        } catch (NumberFormatException e) {
            // Nếu số quá lớn, giữ nguyên text trước đó
            editText.setText(previousText);
            editText.setSelection(previousText.length());
        }
        
        isFormatting = false;
    }
    
    /**
     * Tính toán vị trí cursor sau khi format
     */
    private int calculateCursorPosition(String previousText, String currentText, String formattedText) {
        // Đếm số ký tự số trước cursor trong text hiện tại
        int digitCount = 0;
        for (int i = 0; i < currentText.length() && i < editText.getSelectionStart(); i++) {
            if (Character.isDigit(currentText.charAt(i))) {
                digitCount++;
            }
        }
        
        // Tìm vị trí tương ứng trong formatted text
        int position = 0;
        int currentDigitCount = 0;
        
        for (int i = 0; i < formattedText.length(); i++) {
            if (Character.isDigit(formattedText.charAt(i))) {
                currentDigitCount++;
                if (currentDigitCount >= digitCount) {
                    position = i + 1;
                    break;
                }
            }
        }
        
        return Math.min(position, formattedText.length());
    }
    
    /**
     * Lấy giá trị số nguyên từ text đã format
     */
    public static long getNumericValue(String formattedText) {
        if (formattedText == null || formattedText.trim().isEmpty()) {
            return 0;
        }
        
        String cleanString = formattedText.replaceAll("[^\\d]", "");
        
        if (cleanString.isEmpty()) {
            return 0;
        }
        
        try {
            return Long.parseLong(cleanString);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    /**
     * Format một số thành chuỗi có dấu phân cách
     */
    public static String formatNumber(long number) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.getDefault());
        symbols.setGroupingSeparator('.');
        
        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        formatter.setGroupingUsed(true);
        
        return formatter.format(number);
    }
}

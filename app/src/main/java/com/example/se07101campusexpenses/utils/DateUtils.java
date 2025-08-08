package com.example.se07101campusexpenses.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * ✅ DATE UTILS
 * Utility class for date and time operations
 */
public class DateUtils {
    
    public static final String DATE_FORMAT_DISPLAY = "MMM dd, yyyy";
    public static final String DATE_FORMAT_SHORT = "MM/dd/yyyy";
    public static final String DATE_FORMAT_FULL = "EEEE, MMMM dd, yyyy";
    public static final String TIME_FORMAT_12H = "hh:mm a";
    public static final String TIME_FORMAT_24H = "HH:mm";
    public static final String DATETIME_FORMAT = "MMM dd, yyyy hh:mm a";

    // Get start of current month
    public static Date getStartOfCurrentMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // Get end of current month
    public static Date getEndOfCurrentMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    // Get start of current week
    public static Date getStartOfCurrentWeek() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // Get end of current week
    public static Date getEndOfCurrentWeek() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    // Get start of current year
    public static Date getStartOfCurrentYear() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // Get end of current year
    public static Date getEndOfCurrentYear() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMaximum(Calendar.DAY_OF_YEAR));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    // Format date for display
    public static String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_FORMAT_DISPLAY, Locale.getDefault());
        return formatter.format(date);
    }

    // Format date with custom format
    public static String formatDate(Date date, String format) {
        if (date == null) return "";
        if (format == null || format.trim().isEmpty()) {
            format = DATE_FORMAT_DISPLAY;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(format, Locale.getDefault());
        return formatter.format(date);
    }

    // Format time
    public static String formatTime(Date date) {
        if (date == null) return "";
        SimpleDateFormat formatter = new SimpleDateFormat(TIME_FORMAT_12H, Locale.getDefault());
        return formatter.format(date);
    }

    // Format datetime
    public static String formatDateTime(Date date) {
        if (date == null) return "";
        SimpleDateFormat formatter = new SimpleDateFormat(DATETIME_FORMAT, Locale.getDefault());
        return formatter.format(date);
    }

    // Get relative time string (e.g., "2 hours ago", "Yesterday")
    public static String getRelativeTimeString(Date date) {
        if (date == null) return "";
        
        long now = System.currentTimeMillis();
        long time = date.getTime();
        long diff = now - time;
        
        if (diff < 0) {
            return "In the future";
        }
        
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;
        
        if (seconds < 60) {
            return "Just now";
        } else if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        } else if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        } else if (days == 1) {
            return "Yesterday";
        } else if (days < 7) {
            return days + " days ago";
        } else if (weeks < 4) {
            return weeks + (weeks == 1 ? " week ago" : " weeks ago");
        } else if (months < 12) {
            return months + (months == 1 ? " month ago" : " months ago");
        } else {
            return years + (years == 1 ? " year ago" : " years ago");
        }
    }

    // Check if date is today
    public static boolean isToday(Date date) {
        if (date == null) return false;
        
        Calendar today = Calendar.getInstance();
        Calendar dateCalendar = Calendar.getInstance();
        dateCalendar.setTime(date);
        
        return today.get(Calendar.YEAR) == dateCalendar.get(Calendar.YEAR) &&
               today.get(Calendar.DAY_OF_YEAR) == dateCalendar.get(Calendar.DAY_OF_YEAR);
    }

    // Check if date is this week
    public static boolean isThisWeek(Date date) {
        if (date == null) return false;
        
        Date startOfWeek = getStartOfCurrentWeek();
        Date endOfWeek = getEndOfCurrentWeek();
        
        return date.compareTo(startOfWeek) >= 0 && date.compareTo(endOfWeek) <= 0;
    }

    // Check if date is this month
    public static boolean isThisMonth(Date date) {
        if (date == null) return false;
        
        Calendar today = Calendar.getInstance();
        Calendar dateCalendar = Calendar.getInstance();
        dateCalendar.setTime(date);
        
        return today.get(Calendar.YEAR) == dateCalendar.get(Calendar.YEAR) &&
               today.get(Calendar.MONTH) == dateCalendar.get(Calendar.MONTH);
    }

    // Check if date is this year
    public static boolean isThisYear(Date date) {
        if (date == null) return false;
        
        Calendar today = Calendar.getInstance();
        Calendar dateCalendar = Calendar.getInstance();
        dateCalendar.setTime(date);
        
        return today.get(Calendar.YEAR) == dateCalendar.get(Calendar.YEAR);
    }

    // Add days to date
    public static Date addDays(Date date, int days) {
        if (date == null) return null;
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    // Add months to date
    public static Date addMonths(Date date, int months) {
        if (date == null) return null;
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, months);
        return calendar.getTime();
    }

    // Add years to date
    public static Date addYears(Date date, int years) {
        if (date == null) return null;
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.YEAR, years);
        return calendar.getTime();
    }

    // Get days between two dates
    public static int getDaysBetween(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) return 0;
        
        long diff = endDate.getTime() - startDate.getTime();
        return (int) (diff / (24 * 60 * 60 * 1000));
    }

    // Get start of day
    public static Date getStartOfDay(Date date) {
        if (date == null) return null;
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // Get end of day
    public static Date getEndOfDay(Date date) {
        if (date == null) return null;
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    // Parse date from string
    public static Date parseDate(String dateString, String format) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        if (format == null || format.trim().isEmpty()) return null;
        
        try {
            SimpleDateFormat formatter = new SimpleDateFormat(format, Locale.getDefault());
            return formatter.parse(dateString.trim());
        } catch (Exception e) {
            return null;
        }
    }

    // Get month name
    public static String getMonthName(Date date) {
        if (date == null) return "";
        
        SimpleDateFormat formatter = new SimpleDateFormat("MMMM", Locale.getDefault());
        return formatter.format(date);
    }

    // Get day name
    public static String getDayName(Date date) {
        if (date == null) return "";
        
        SimpleDateFormat formatter = new SimpleDateFormat("EEEE", Locale.getDefault());
        return formatter.format(date);
    }

    // Get age from birth date
    public static int getAge(Date birthDate) {
        if (birthDate == null) return 0;
        
        Calendar birth = Calendar.getInstance();
        birth.setTime(birthDate);
        
        Calendar now = Calendar.getInstance();
        
        int age = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
        
        if (now.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        
        return Math.max(0, age); // Ensure non-negative age
    }

    // Get date range for specific period
    public static Date[] getDateRangeForPeriod(String period) {
        if (period == null) return new Date[]{new Date(), new Date()};
        
        Calendar calendar = Calendar.getInstance();
        Date endDate = calendar.getTime();
        Date startDate;
        
        switch (period.toUpperCase()) {
            case "TODAY":
                startDate = getStartOfDay(endDate);
                endDate = getEndOfDay(endDate);
                break;
            case "WEEK":
                startDate = getStartOfCurrentWeek();
                endDate = getEndOfCurrentWeek();
                break;
            case "MONTH":
                startDate = getStartOfCurrentMonth();
                endDate = getEndOfCurrentMonth();
                break;
            case "YEAR":
                startDate = getStartOfCurrentYear();
                endDate = getEndOfCurrentYear();
                break;
            case "LAST_7_DAYS":
                calendar.add(Calendar.DAY_OF_MONTH, -7);
                startDate = getStartOfDay(calendar.getTime());
                break;
            case "LAST_30_DAYS":
                calendar.add(Calendar.DAY_OF_MONTH, -30);
                startDate = getStartOfDay(calendar.getTime());
                break;
            default:
                startDate = getStartOfCurrentMonth();
                endDate = getEndOfCurrentMonth();
        }
        
        return new Date[]{startDate, endDate};
    }

    // Validate date range
    public static boolean isValidDateRange(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) return false;
        return startDate.compareTo(endDate) <= 0;
    }

    // Get current timestamp
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    // Convert timestamp to date
    public static Date timestampToDate(long timestamp) {
        return new Date(timestamp);
    }

    // Convert date to timestamp
    public static long dateToTimestamp(Date date) {
        return date != null ? date.getTime() : 0;
    }
}
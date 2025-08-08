package com.example.se07101campusexpenses.database;

import java.util.Date;

public class UserModel {
    // Basic fields
    private int id;
    private String username;
    private String email;
    private String password; // Hashed password
    private String phone;
    private int role; // 0 = Student, 1 = Admin
    
    // Profile information
    private String firstName;
    private String lastName;
    private String fullName;
    private String avatarPath;
    private Date dateOfBirth;
    private String gender;
    
    // Student specific fields
    private String studentId;
    private String university;
    private String major;
    private int yearOfStudy;
    private String campus;
    
    // Preferences
    private String currency;
    private String language;
    private String timezone;
    private boolean notificationsEnabled;
    private boolean budgetAlertsEnabled;
    private boolean emailNotifications;
    private boolean pushNotifications;
    
    // Security
    private String lastLoginIP;
    private Date lastLoginAt;
    private boolean isEmailVerified;
    private boolean isPhoneVerified;
    private boolean twoFactorEnabled;
    private String resetToken;
    private Date resetTokenExpiry;
    
    // Account status
    private boolean isActive;
    private boolean isBlocked;
    private String blockReason;
    private Date blockedUntil;
    
    // Statistics
    private double totalExpenses;
    private double monthlyExpenses;
    private int expenseCount;
    private double totalBudgets;
    private int budgetCount;
    private Date lastActivityDate;
    
    // Timestamps
    private Date createdAt;
    private Date updatedAt;
    
    // Constructors
    public UserModel() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.role = 0; // Default to student
        this.isActive = true;
        this.isBlocked = false;
        this.notificationsEnabled = true;
        this.budgetAlertsEnabled = true;
        this.emailNotifications = true;
        this.pushNotifications = true;
        this.currency = "USD";
        this.language = "en";
        this.timezone = "UTC";
        this.isEmailVerified = false;
        this.isPhoneVerified = false;
        this.twoFactorEnabled = false;
        this.yearOfStudy = 1;
        this.totalExpenses = 0.0;
        this.monthlyExpenses = 0.0;
        this.expenseCount = 0;
        this.totalBudgets = 0.0;
        this.budgetCount = 0;
    }
    
    public UserModel(int id, String username, String email, String password) {
        this();
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    public UserModel(String username, String email, String password, String firstName, 
                    String lastName, String phone) {
        this();
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        updateFullName();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
        this.updatedAt = new Date();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.updatedAt = new Date();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
        this.updatedAt = new Date();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
        this.updatedAt = new Date();
    }

    public int getRole() {
        return role;
    }

    public void setRole(int role) {
        this.role = role;
        this.updatedAt = new Date();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        updateFullName();
        this.updatedAt = new Date();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        updateFullName();
        this.updatedAt = new Date();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
        this.updatedAt = new Date();
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
        this.updatedAt = new Date();
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
        this.updatedAt = new Date();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
        this.updatedAt = new Date();
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
        this.updatedAt = new Date();
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
        this.updatedAt = new Date();
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(int yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
        this.updatedAt = new Date();
    }

    public String getCampus() {
        return campus;
    }

    public void setCampus(String campus) {
        this.campus = campus;
        this.updatedAt = new Date();
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
        this.updatedAt = new Date();
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
        this.updatedAt = new Date();
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
        this.updatedAt = new Date();
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
        this.updatedAt = new Date();
    }

    public boolean isBudgetAlertsEnabled() {
        return budgetAlertsEnabled;
    }

    public void setBudgetAlertsEnabled(boolean budgetAlertsEnabled) {
        this.budgetAlertsEnabled = budgetAlertsEnabled;
        this.updatedAt = new Date();
    }

    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
        this.updatedAt = new Date();
    }

    public boolean isPushNotifications() {
        return pushNotifications;
    }

    public void setPushNotifications(boolean pushNotifications) {
        this.pushNotifications = pushNotifications;
        this.updatedAt = new Date();
    }

    public String getLastLoginIP() {
        return lastLoginIP;
    }

    public void setLastLoginIP(String lastLoginIP) {
        this.lastLoginIP = lastLoginIP;
    }

    public Date getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Date lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public boolean isEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        isEmailVerified = emailVerified;
        this.updatedAt = new Date();
    }

    public boolean isPhoneVerified() {
        return isPhoneVerified;
    }

    public void setPhoneVerified(boolean phoneVerified) {
        isPhoneVerified = phoneVerified;
        this.updatedAt = new Date();
    }

    public boolean isTwoFactorEnabled() {
        return twoFactorEnabled;
    }

    public void setTwoFactorEnabled(boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
        this.updatedAt = new Date();
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public Date getResetTokenExpiry() {
        return resetTokenExpiry;
    }

    public void setResetTokenExpiry(Date resetTokenExpiry) {
        this.resetTokenExpiry = resetTokenExpiry;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
        this.updatedAt = new Date();
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
        this.updatedAt = new Date();
    }

    public String getBlockReason() {
        return blockReason;
    }

    public void setBlockReason(String blockReason) {
        this.blockReason = blockReason;
    }

    public Date getBlockedUntil() {
        return blockedUntil;
    }

    public void setBlockedUntil(Date blockedUntil) {
        this.blockedUntil = blockedUntil;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(double totalExpenses) {
        this.totalExpenses = totalExpenses;
        this.updatedAt = new Date();
    }

    public double getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public void setMonthlyExpenses(double monthlyExpenses) {
        this.monthlyExpenses = monthlyExpenses;
        this.updatedAt = new Date();
    }

    public int getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(int expenseCount) {
        this.expenseCount = expenseCount;
        this.updatedAt = new Date();
    }

    public double getTotalBudgets() {
        return totalBudgets;
    }

    public void setTotalBudgets(double totalBudgets) {
        this.totalBudgets = totalBudgets;
        this.updatedAt = new Date();
    }

    public int getBudgetCount() {
        return budgetCount;
    }

    public void setBudgetCount(int budgetCount) {
        this.budgetCount = budgetCount;
        this.updatedAt = new Date();
    }

    public Date getLastActivityDate() {
        return lastActivityDate;
    }

    public void setLastActivityDate(Date lastActivityDate) {
        this.lastActivityDate = lastActivityDate;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Utility methods
    public void updateFullName() {
        if (firstName != null && lastName != null) {
            this.fullName = (firstName + " " + lastName).trim();
        } else if (firstName != null) {
            this.fullName = firstName.trim();
        } else if (lastName != null) {
            this.fullName = lastName.trim();
        } else {
            this.fullName = username;
        }
    }
    
    public String getDisplayName() {
        if (fullName != null && !fullName.trim().isEmpty()) {
            return fullName;
        } else if (firstName != null && !firstName.trim().isEmpty()) {
            return firstName;
        } else {
        return username;
        }
    }
    
    public String getInitials() {
        String name = getDisplayName();
        if (name == null || name.trim().isEmpty()) {
        return "U";
    }
    
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        } else {
            return name.substring(0, Math.min(2, name.length())).toUpperCase();
        }
    }
    
    public boolean isStudent() {
        return role == 0;
    }
    
    public boolean isAdmin() {
        return role == 1;
    }
    
    public String getRoleString() {
        return isAdmin() ? "Admin" : "Student";
    }
    
    public boolean hasAvatar() {
        return avatarPath != null && !avatarPath.trim().isEmpty();
    }
    
    public boolean isProfileComplete() {
        return username != null && email != null && 
               firstName != null && lastName != null &&
               !username.trim().isEmpty() && !email.trim().isEmpty() &&
               !firstName.trim().isEmpty() && !lastName.trim().isEmpty();
    }
    
    public int getAge() {
        if (dateOfBirth == null) return 0;
        
        Date now = new Date();
        long diffInMillis = now.getTime() - dateOfBirth.getTime();
        long diffInYears = diffInMillis / (365L * 24 * 60 * 60 * 1000);
        
        return (int) diffInYears;
    }
    
    public void addExpense(double amount) {
        this.totalExpenses += amount;
        this.monthlyExpenses += amount;
        this.expenseCount++;
        this.lastActivityDate = new Date();
        this.updatedAt = new Date();
    }
    
    public void removeExpense(double amount) {
        this.totalExpenses = Math.max(0, this.totalExpenses - amount);
        this.monthlyExpenses = Math.max(0, this.monthlyExpenses - amount);
        this.expenseCount = Math.max(0, this.expenseCount - 1);
            this.updatedAt = new Date();
    }
    
    public void addBudget(double amount) {
        this.totalBudgets += amount;
        this.budgetCount++;
        this.lastActivityDate = new Date();
        this.updatedAt = new Date();
    }
    
    public void removeBudget(double amount) {
        this.totalBudgets = Math.max(0, this.totalBudgets - amount);
        this.budgetCount = Math.max(0, this.budgetCount - 1);
        this.updatedAt = new Date();
    }
    
    public String getFormattedTotalExpenses() {
        return String.format("%.2f %s", totalExpenses, currency);
    }
    
    public String getFormattedMonthlyExpenses() {
        return String.format("%.2f %s", monthlyExpenses, currency);
    }
    
    public String getFormattedTotalBudgets() {
        return String.format("%.2f %s", totalBudgets, currency);
    }
    
    @Override
    public String toString() {
        return "UserModel{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        UserModel userModel = (UserModel) obj;
        return id == userModel.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
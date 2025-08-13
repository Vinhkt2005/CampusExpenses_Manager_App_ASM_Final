package com.example.se07101campusexpenses.database;

import java.util.Date;

/**
 * 👤 USER MODEL
 * 
 * Model class đại diện cho một user trong hệ thống. Chứa tất cả thông tin liên quan đến user
 * bao gồm thông tin cơ bản, profile, học tập, preferences, security và statistics.
 * 
 * Cấu trúc dữ liệu:
 * 
 * 🔐 Basic Information (Thông tin cơ bản):
 * - id: Unique identifier của user
 * - username: Tên đăng nhập (unique)
 * - email: Email address (unique)
 * - password: Mật khẩu đã được hash
 * - phone: Số điện thoại
 * - role: Vai trò (0 = Student, 1 = Admin)
 * 
 * 👤 Profile Information (Thông tin cá nhân):
 * - firstName, lastName, fullName: Tên đầy đủ
 * - avatarPath: Đường dẫn đến avatar
 * - dateOfBirth: Ngày sinh
 * - gender: Giới tính
 * 
 * 🎓 Student Information (Thông tin sinh viên):
 * - studentId: Mã sinh viên
 * - university: Trường đại học
 * - major: Ngành học
 * - yearOfStudy: Năm học
 * - campus: Campus
 * 
 * ⚙️ Preferences (Tùy chọn):
 * - currency: Đơn vị tiền tệ
 * - language: Ngôn ngữ
 * - timezone: Múi giờ
 * - notificationsEnabled: Bật/tắt thông báo
 * - budgetAlertsEnabled: Bật/tắt cảnh báo budget
 * 
 * 🔒 Security (Bảo mật):
 * - lastLoginIP: IP lần đăng nhập cuối
 * - lastLoginAt: Thời gian đăng nhập cuối
 * - isEmailVerified: Email đã xác thực chưa
 * - isPhoneVerified: Phone đã xác thực chưa
 * - twoFactorEnabled: Bật 2FA chưa
 * - resetToken: Token reset password
 * - resetTokenExpiry: Thời hạn token
 * 
 * 📊 Statistics (Thống kê):
 * - totalExpenses: Tổng chi tiêu
 * - monthlyExpenses: Chi tiêu tháng hiện tại
 * - expenseCount: Số lượng giao dịch
 * - totalBudgets: Tổng budget
 * - budgetCount: Số lượng budget
 * - lastActivityDate: Ngày hoạt động cuối
 * 
 * ⏰ Timestamps (Thời gian):
 * - createdAt: Ngày tạo tài khoản
 * - updatedAt: Ngày cập nhật cuối
 * 
 * Database mapping:
 * - Tương ứng với bảng 'users' trong SQLite database
 * - Sử dụng ContentValues để insert/update
 * - Sử dụng Cursor để read từ database
 */
public class UserModel {
    // 🔐 Basic fields - Thông tin cơ bản
    private int id;                  // Unique identifier
    private String username;         // Tên đăng nhập (unique)
    private String email;            // Email address (unique)
    private String password;         // Mật khẩu đã được hash với SHA-256
    private String phone;            // Số điện thoại
    private int role;                // Vai trò: 0 = Student, 1 = Admin
    
    // 👤 Profile information - Thông tin cá nhân
    private String firstName;        // Tên
    private String lastName;         // Họ
    private String fullName;         // Họ và tên đầy đủ
    private String avatarPath;       // Đường dẫn đến avatar image
    private Date dateOfBirth;        // Ngày sinh
    private String gender;           // Giới tính (Male/Female/Other)
    
    // 🎓 Student specific fields - Thông tin sinh viên
    private String studentId;        // Mã sinh viên
    private String university;       // Tên trường đại học
    private String major;            // Ngành học
    private int yearOfStudy;         // Năm học (1, 2, 3, 4)
    private String campus;           // Campus/Chi nhánh
    
    // ⚙️ Preferences - Tùy chọn cá nhân
    private String currency;         // Đơn vị tiền tệ (VND, USD, EUR...)
    private String language;         // Ngôn ngữ (vi, en...)
    private String timezone;         // Múi giờ (UTC, GMT+7...)
    private boolean notificationsEnabled;    // Bật/tắt thông báo chung
    private boolean budgetAlertsEnabled;     // Bật/tắt cảnh báo budget
    private boolean emailNotifications;      // Bật/tắt thông báo email
    private boolean pushNotifications;       // Bật/tắt push notification
    
    // 🔒 Security - Bảo mật
    private String lastLoginIP;      // IP address lần đăng nhập cuối
    private Date lastLoginAt;        // Thời gian đăng nhập cuối
    private boolean isEmailVerified; // Email đã được xác thực chưa
    private boolean isPhoneVerified; // Số điện thoại đã được xác thực chưa
    private boolean twoFactorEnabled; // Bật two-factor authentication chưa
    private String resetToken;       // Token để reset password
    private Date resetTokenExpiry;   // Thời hạn của reset token
    
    // 🔐 Account status - Trạng thái tài khoản
    private boolean isActive;        // Tài khoản có đang hoạt động không
    private boolean isBlocked;       // Tài khoản có bị khóa không
    private String blockReason;      // Lý do khóa tài khoản
    private Date blockedUntil;       // Thời gian khóa đến khi nào
    
    // 📊 Statistics - Thống kê
    private double totalExpenses;    // Tổng chi tiêu từ khi tạo tài khoản
    private double monthlyExpenses;  // Chi tiêu trong tháng hiện tại
    private int expenseCount;        // Số lượng giao dịch đã thực hiện
    private double totalBudgets;     // Tổng budget đã tạo
    private int budgetCount;         // Số lượng budget đã tạo
    private Date lastActivityDate;   // Ngày hoạt động cuối cùng
    
    // ⏰ Timestamps - Thời gian
    private Date createdAt;          // Ngày tạo tài khoản
    private Date updatedAt;          // Ngày cập nhật thông tin cuối
    
    /**
     * 🚀 Default constructor - Khởi tạo với giá trị mặc định
     * 
     * Thiết lập các giá trị mặc định cho:
     * - Timestamps: Ngày hiện tại
     * - Role: Student (0)
     * - Account status: Active
     * - Notifications: Enabled
     * - Currency: USD
     * - Language: English
     * - Security: Disabled
     * - Statistics: 0
     */
    public UserModel() {
        this.createdAt = new Date();                     // Ngày tạo = hiện tại
        this.updatedAt = new Date();                     // Ngày cập nhật = hiện tại
        this.role = 0;                                   // Mặc định là Student
        this.isActive = true;                            // Tài khoản hoạt động
        this.isBlocked = false;                          // Không bị khóa
        this.notificationsEnabled = true;                // Bật thông báo
        this.budgetAlertsEnabled = true;                 // Bật cảnh báo budget
        this.emailNotifications = true;                  // Bật thông báo email
        this.pushNotifications = true;                   // Bật push notification
        this.currency = "USD";                           // Đơn vị tiền tệ mặc định
        this.language = "en";                            // Ngôn ngữ mặc định
        this.timezone = "UTC";                           // Múi giờ mặc định
        this.isEmailVerified = false;                    // Email chưa xác thực
        this.isPhoneVerified = false;                    // Phone chưa xác thực
        this.twoFactorEnabled = false;                   // Chưa bật 2FA
        this.yearOfStudy = 1;                            // Năm học đầu tiên
        this.totalExpenses = 0.0;                        // Chưa có chi tiêu
        this.monthlyExpenses = 0.0;                      // Chưa có chi tiêu tháng
        this.expenseCount = 0;                           // Chưa có giao dịch
        this.totalBudgets = 0.0;                         // Chưa có budget
        this.budgetCount = 0;                            // Chưa có budget
    }
    
    /**
     * 🔐 Constructor với thông tin cơ bản
     * 
     * @param id Unique identifier
     * @param username Tên đăng nhập
     * @param email Email address
     * @param password Mật khẩu đã hash
     */
    public UserModel(int id, String username, String email, String password) {
        this();                     // Gọi default constructor để set default values
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    /**
     * 👤 Constructor với thông tin đầy đủ
     * 
     * @param username Tên đăng nhập
     * @param email Email address
     * @param password Mật khẩu đã hash
     * @param firstName Tên
     * @param lastName Họ
     * @param phone Số điện thoại
     */
    public UserModel(String username, String email, String password, String firstName, 
                    String lastName, String phone) {
        this();                     // Gọi default constructor để set default values
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        
        // Tự động tạo fullName từ firstName và lastName
        if (firstName != null && lastName != null) {
            this.fullName = (firstName.trim() + " " + lastName.trim()).trim();
        }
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
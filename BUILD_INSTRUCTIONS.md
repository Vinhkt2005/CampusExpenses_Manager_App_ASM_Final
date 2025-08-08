# Campus Expenses - Build Instructions

## Yêu cầu hệ thống

### Android Studio
- **Android Studio**: Hedgehog (2023.1.1) hoặc mới hơn
- **Gradle**: 8.12 (đã cấu hình trong wrapper)
- **Android Gradle Plugin**: 8.10.1
- **Java**: JDK 11 hoặc mới hơn
- **Android SDK**: API 34 (compileSdk)
- **Min SDK**: API 24

### Dependencies chính
- **AndroidX**: Các thư viện mới nhất
- **Material Design**: 1.11.0
- **MPAndroidChart**: v3.1.0 (cho biểu đồ)
- **Gson**: 2.13.1 (cho JSON parsing)

## Hướng dẫn build

### 1. Clone và mở project
```bash
git clone <repository-url>
cd SE07101-7439
```

### 2. Mở trong Android Studio
- Mở Android Studio
- Chọn "Open an existing project"
- Chọn thư mục dự án
- Đợi Gradle sync hoàn thành

### 3. Build project

#### Sử dụng Android Studio:
- Chọn **Build > Make Project** (Ctrl+F9)
- Hoặc chọn **Build > Rebuild Project**

#### Sử dụng Command Line:
```bash
# Windows
gradlew assembleDebug

# Linux/Mac
./gradlew assembleDebug
```

### 4. Chạy ứng dụng
- Kết nối thiết bị Android hoặc khởi động emulator
- Chọn **Run > Run 'app'** (Shift+F10)

## Kiểm tra build

### Sử dụng script tự động:
```bash
# Windows
build_test.bat

# Linux/Mac
chmod +x build_test.sh
./build_test.sh
```

### Kiểm tra thủ công:
```bash
# Clean project
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Run lint checks
./gradlew lint

# Run unit tests
./gradlew test
```

## Cấu hình đặc biệt

### 1. Proguard Rules
- Đã cấu hình rules cho MPAndroidChart, Gson, và AndroidX
- File: `app/proguard-rules.pro`

### 2. Dependency Resolution
- Đã cấu hình force resolution cho AndroidX conflicts
- File: `app/build.gradle`

### 3. Packaging Options
- Đã cấu hình excludes cho META-INF conflicts
- Đã cấu hình pickFirsts cho native libraries

## Troubleshooting

### Lỗi thường gặp:

#### 1. Gradle sync failed
```bash
# Xóa cache và rebuild
./gradlew clean
./gradlew --refresh-dependencies
```

#### 2. Dependency conflicts
- Kiểm tra `app/build.gradle` - đã có resolution strategy
- Xóa `.gradle` folder và sync lại

#### 3. Build tools version
- Đảm bảo Android SDK Build Tools 34.0.0 đã được cài đặt
- Kiểm tra trong SDK Manager

#### 4. Java version
- Đảm bảo sử dụng JDK 11 hoặc mới hơn
- Kiểm tra trong **File > Project Structure > SDK Location**

### Kiểm tra version:
```bash
# Kiểm tra Gradle version
./gradlew --version

# Kiểm tra Java version
java -version
```

## Cấu trúc project

```
app/
├── src/main/
│   ├── java/com/example/se07101campusexpenses/
│   │   ├── activities/
│   │   ├── fragments/
│   │   ├── adapters/
│   │   ├── models/
│   │   ├── database/
│   │   ├── utils/
│   │   └── managers/
│   ├── res/
│   │   ├── layout/
│   │   ├── values/
│   │   ├── drawable/
│   │   ├── menu/
│   │   └── xml/
│   └── AndroidManifest.xml
├── build.gradle
└── proguard-rules.pro
```

## Lưu ý quan trọng

1. **Không giảm version**: Gradle 8.12 và Java 11 là yêu cầu tối thiểu
2. **Currency**: Ứng dụng đã được cấu hình sử dụng VND làm mặc định
3. **Testing**: Chạy tests trước khi commit code
4. **Lint**: Sửa các warning từ lint trước khi release

## Liên hệ

Nếu gặp vấn đề trong quá trình build, vui lòng:
1. Kiểm tra log chi tiết trong Android Studio
2. Chạy `./gradlew build --stacktrace` để xem lỗi chi tiết
3. Đảm bảo tất cả dependencies đã được download
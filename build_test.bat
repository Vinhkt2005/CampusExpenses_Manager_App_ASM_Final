@echo off
echo ========================================
echo Testing Android Studio Build
echo ========================================

echo.
echo 1. Cleaning project...
call gradlew clean

echo.
echo 2. Building debug APK...
call gradlew assembleDebug

echo.
echo 3. Running lint checks...
call gradlew lint

echo.
echo 4. Running unit tests...
call gradlew test

echo.
echo ========================================
echo Build test completed!
echo ========================================

if %ERRORLEVEL% EQU 0 (
    echo SUCCESS: Project builds without errors
) else (
    echo ERROR: Build failed with error code %ERRORLEVEL%
)

pause
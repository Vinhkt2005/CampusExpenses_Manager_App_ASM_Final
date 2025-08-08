#!/bin/bash

echo "========================================"
echo "Testing Android Studio Build"
echo "========================================"

echo ""
echo "1. Cleaning project..."
./gradlew clean

echo ""
echo "2. Building debug APK..."
./gradlew assembleDebug

echo ""
echo "3. Running lint checks..."
./gradlew lint

echo ""
echo "4. Running unit tests..."
./gradlew test

echo ""
echo "========================================"
echo "Build test completed!"
echo "========================================"

if [ $? -eq 0 ]; then
    echo "SUCCESS: Project builds without errors"
else
    echo "ERROR: Build failed with error code $?"
fi
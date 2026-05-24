#!/bin/bash
# ============================================
#  Library Management System - Build Script
# ============================================

echo "================================================"
echo "   Library Management System - Build & Run"
echo "================================================"

# Check Java installation
if ! command -v javac &> /dev/null; then
    echo "ERROR: Java JDK not found."
    echo "Please install Java 11 or later:"
    echo "  Ubuntu/Debian: sudo apt install default-jdk"
    echo "  Windows: Download from https://adoptium.net"
    echo "  macOS:   brew install openjdk"
    exit 1
fi

echo "[1/3] Java found: $(java -version 2>&1 | head -1)"

# Create output directory
mkdir -p out

# Compile
echo "[2/3] Compiling source files..."
find src -name "*.java" > sources.txt
javac -d out -sourcepath src @sources.txt

if [ $? -ne 0 ]; then
    echo "ERROR: Compilation failed."
    exit 1
fi
echo "      Compilation successful!"

# Create manifest
echo "Main-Class: library.Main" > manifest.txt

# Package into JAR
echo "[3/3] Packaging into JAR..."
cd out
jar cfm ../LibraryMS.jar ../manifest.txt .
cd ..

echo ""
echo "Build complete! Running application..."
echo "================================================"
java -jar LibraryMS.jar

@echo off
echo ================================================
echo    Library Management System - Build ^& Run
echo ================================================

where javac >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Java JDK not found.
    echo Please install Java 11+ from https://adoptium.net
    pause
    exit /b 1
)

echo [1/3] Java found.
mkdir out 2>nul

echo [2/3] Compiling...
dir /s /b src\*.java > sources.txt
javac -d out -sourcepath src @sources.txt
if %errorlevel% neq 0 ( echo Compilation failed. & pause & exit /b 1 )

echo [3/3] Packaging JAR...
echo Main-Class: library.Main > manifest.txt
cd out
jar cfm ..\LibraryMS.jar ..\manifest.txt .
cd ..

echo.
echo Build complete! Launching...
echo ================================================
java -jar LibraryMS.jar
pause

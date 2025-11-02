@echo off
title Java Quiz Application
echo =================================
echo      Java Quiz Application
echo =================================
echo.

:: Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed or not in system PATH
    echo.
    echo Please install Java JDK 8 or higher from:
    echo https://www.oracle.com/java/technologies/javase-downloads.html
    echo OR
    echo https://openjdk.org/
    echo.
    pause
    exit /b 1
)

echo Checking Java version...
java -version 2>&1 | find "version"
echo.

:: Clean previous compiled classes
if exist *.class (
    echo Cleaning previous class files...
    del *.class
)

:: Compile Java files
echo Compiling Java source files...
javac -encoding UTF-8 *.java

if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed!
    echo Please check your Java installation and try again.
    echo.
    pause
    exit /b 1
)

echo.
echo =================================
echo Starting Quiz Application...
echo =================================
echo.
java -Dfile.encoding=UTF-8 QuizApplication

echo.
echo Quiz completed!
pause
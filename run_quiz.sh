#!/bin/bash

# Java Quiz Application Runner
echo "================================="
echo "      Java Quiz Application"
echo "================================="
echo

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo
    echo "Please install Java JDK 8 or higher:"
    echo "Ubuntu/Debian: sudo apt install openjdk-11-jdk"
    echo "CentOS/RHEL: sudo yum install java-11-openjdk-devel"
    echo "macOS: brew install openjdk"
    echo
    exit 1
fi

echo "Java version:"
java -version
echo

# Clean previous compiled classes
if [ -f *.class ]; then
    echo "Cleaning previous class files..."
    rm *.class
fi

# Compile Java files
echo "Compiling Java source files..."
javac -encoding UTF-8 *.java

if [ $? -ne 0 ]; then
    echo
    echo "ERROR: Compilation failed!"
    echo "Please check your Java installation and try again."
    echo
    exit 1
fi

echo
echo "================================="
echo "Starting Quiz Application..."
echo "================================="
echo
java -Dfile.encoding=UTF-8 QuizApplication

echo
echo "Quiz completed!"
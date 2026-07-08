#!/bin/bash

echo "Cleaning previous builds..."
rm -rf bin/
mkdir -p bin/

echo "Compiling Java source files..."
# Find all .java files in the src directory and compile them
find src -name "*.java" > sources.txt
javac -d bin -cp "lib/*" @sources.txt
rm sources.txt

echo "Build complete! Compiled classes are in the bin/ directory."
echo ""
echo "To run the Server:"
echo "java -cp \"bin:lib/*\" com.sms.server.StudentServer"
echo ""
echo "To run the Client UI:"
echo "java -cp \"bin:lib/*\" com.sms.gui.StudentManagementGUI"

#!/bin/bash

echo "========================================="
echo "  Connection Pool Library - Build & Run"
echo "========================================="
echo ""

# Navigate to source directory
cd src

# Compile
echo "📦 Compiling Java files..."
javac *.java

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"
    echo ""
    echo "🚀 Running demo..."
    echo ""
    java ConnectionPoolDemo
    echo ""
    echo "✅ Demo completed!"
else
    echo "❌ Compilation failed!"
    exit 1
fi


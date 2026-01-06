#!/bin/zsh

# Compile and run the task scheduler demo plus tests.

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src"

echo "Compiling task scheduler sources..."
javac "$SRC_DIR"/*.java

echo "Running TaskSchedulerDemo..."
cd "$SRC_DIR"
java TaskSchedulerDemo

echo "Running TaskSchedulerTest..."
java TaskSchedulerTest


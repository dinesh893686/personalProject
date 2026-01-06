#!/bin/zsh

# Compile the rate limiter library and execute demo plus tests.

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src"

echo "Compiling rate limiter sources..."
javac "$SRC_DIR"/*.java

echo "Running RateLimiterDemo..."
cd "$SRC_DIR"
java RateLimiterDemo

echo "Running RateLimiterTest..."
java RateLimiterTest


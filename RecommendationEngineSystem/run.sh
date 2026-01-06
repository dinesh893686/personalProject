#!/bin/zsh

# Convenience script to compile sources and execute demo plus tests.

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src"

echo "Compiling recommendation engine sources..."
javac "$SRC_DIR"/*.java

echo "Running RecommendationEngineDemo..."
cd "$SRC_DIR"
java RecommendationEngineDemo

echo "Running RecommendationEngineTest..."
java RecommendationEngineTest


#!/bin/zsh

# Convenience script to compile and run the Parking Lot demo scenarios.

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src"

echo "Compiling Parking Lot sources..."
javac "$SRC_DIR"/*.java

echo "Running ParkingLotDemo..."
cd "$SRC_DIR"
java ParkingLotDemo


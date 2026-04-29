#!/bin/bash
# =====================================================
# RTEMS v2.0 — Build & Run Script
# =====================================================

set -e
cd "$(dirname "$0")"

SRC_DIR="src/main/java"
OUT_DIR="build/classes"
JAR_FILE="build/RTEMS.jar"
MANIFEST="build/MANIFEST.MF"

echo "============================================"
echo "  RTEMS v2.0 — Build Script"
echo "============================================"

# Clean
rm -rf build
mkdir -p "$OUT_DIR"

# Compile
echo "[1/3] Compiling Java sources..."
find "$SRC_DIR" -name "*.java" > build/sources.txt
javac -d "$OUT_DIR" @build/sources.txt

echo "[2/3] Creating JAR..."
mkdir -p build
cat > "$MANIFEST" << EOF
Manifest-Version: 1.0
Main-Class: com.project.Main
EOF

jar cfm "$JAR_FILE" "$MANIFEST" -C "$OUT_DIR" .

echo "[3/3] Done! Running RTEMS..."
echo "============================================"
java -jar "$JAR_FILE"

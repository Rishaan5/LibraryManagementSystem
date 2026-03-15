#!/bin/bash
# ============================================================
#  LibraryPro – Build Script  (Linux / macOS)
#  NO external JARs required – pure JDK only
# ============================================================
SRC_DIR="src"
BIN_DIR="bin"
echo "============================================"
echo "  LibraryPro - Library Management System"
echo "============================================"
if ! command -v javac &> /dev/null; then
    echo "[ERROR] javac not found. Install JDK 11+."
    echo "  Ubuntu/Debian: sudo apt install default-jdk"
    echo "  macOS (Homebrew): brew install openjdk"
    exit 1
fi
echo "[INFO] JDK: $(javac -version 2>&1)"
mkdir -p "$BIN_DIR"
echo "[INFO] Compiling..."
find "$SRC_DIR" -name "*.java" > sources.txt
javac -d "$BIN_DIR" @sources.txt 2>&1
if [ $? -eq 0 ]; then
    rm -f sources.txt
    echo ""
    echo "  BUILD SUCCESSFUL!  Run: ./run.sh"
    echo "============================================"
else
    rm -f sources.txt
    echo "[FAILED] See errors above."
    exit 1
fi

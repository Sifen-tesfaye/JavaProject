#!/bin/bash
# ─────────────────────────────────────────────────────────────────────────────
# RealChat — Compile & Run Script (Linux / macOS)
# ─────────────────────────────────────────────────────────────────────────────
# Usage:
#   chmod +x compile_and_run.sh
#   ./compile_and_run.sh server    → Start the server
#   ./compile_and_run.sh client    → Start a client (in a new terminal)
# ─────────────────────────────────────────────────────────────────────────────

SRC_DIR="src"
OUT_DIR="out"

echo "══════════════════════════════════════"
echo "  RealChat Build & Launch Tool"
echo "══════════════════════════════════════"

# Create output directories
mkdir -p "$OUT_DIR"
mkdir -p data/users data/chats

# Compile all Java files
echo "▶ Compiling Java sources..."
javac -d "$OUT_DIR" "$SRC_DIR"/*.java

if [ $? -ne 0 ]; then
    echo "✗ Compilation failed. Check errors above."
    exit 1
fi
echo "✓ Compilation successful!"
echo ""

# Launch based on argument
if [ "$1" == "server" ]; then
    echo "▶ Starting Server..."
    cd "$OUT_DIR"
    java -cp . Server

elif [ "$1" == "client" ]; then
    echo "▶ Starting Client..."
    cd "$OUT_DIR"
    java -cp . ClientLauncher

else
    echo "Usage:"
    echo "  ./compile_and_run.sh server   → Start the server"
    echo "  ./compile_and_run.sh client   → Start a client"
    echo ""
    echo "Open multiple terminals and run 'client' in each for multiple users."
fi

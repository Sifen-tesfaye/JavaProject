@echo off
REM ─────────────────────────────────────────────────────────────────────────
REM RealChat — Compile & Run Script (Windows)
REM ─────────────────────────────────────────────────────────────────────────
REM Usage:
REM   compile_and_run.bat server    → Start the server
REM   compile_and_run.bat client    → Start a client
REM ─────────────────────────────────────────────────────────────────────────

echo ══════════════════════════════════════
echo   RealChat Build and Launch Tool
echo ══════════════════════════════════════

REM Create output directories
if not exist "out" mkdir out
if not exist "data\users" mkdir data\users
if not exist "data\chats" mkdir data\chats

REM Compile all Java files
echo Compiling Java sources...
javac -d out src\*.java

if %errorlevel% neq 0 (
    echo FAILED: Compilation errors. Check output above.
    pause
    exit /b 1
)
echo SUCCESS: Compilation complete!
echo.

REM Launch based on argument
if "%1"=="server" (
    echo Starting Server...
    cd out
    java -cp . Server
) else if "%1"=="client" (
    echo Starting Client...
    cd out
    java -cp . ClientLauncher
) else (
    echo Usage:
    echo   compile_and_run.bat server   - Start the server
    echo   compile_and_run.bat client   - Start a client
    echo.
    echo Open multiple Command Prompt windows for multiple clients.
    pause
)

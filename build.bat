@echo off
echo ============================================
echo   LibraryPro - Library Management System
echo ============================================
where javac >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] javac not found. Install JDK 11+
    echo   https://adoptium.net/
    pause & exit /b 1
)
if not exist bin mkdir bin
echo [INFO] Compiling...
for /r src %%f in (*.java) do echo %%f >> sources.txt
javac -d bin @sources.txt
if %ERRORLEVEL% EQU 0 (
    del sources.txt
    echo BUILD SUCCESSFUL!  Run: run.bat
) else (
    del sources.txt
    echo [FAILED]
)
pause

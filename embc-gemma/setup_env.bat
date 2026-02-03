@echo off
:: EMBC Gemma Setup Script for Windows
:: This script sets up the development environment for EMBC Gemma

echo ========================================
echo    EMBC Gemma - Environment Setup
echo ========================================

echo [*] Checking Python installation...
python --version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Python is not installed or not in PATH
    echo Please install Python 3.8-3.11 and try again
    pause
    exit /b 1
)

:: Check Python version
for /f "tokens=2 del= ." %%a in ('python -c "import sys; print('%d.%d' % (sys.version_info.major, sys.version_info.minor))" 2^>^&1') do set PY_VER=%%a

if %PY_VER% LSS 38 (
    echo [ERROR] Python 3.8 or higher is required. Found Python %PY_VER:~0,1%.%PY_VER:~1%
    pause
    exit /b 1
) else if %PY_VER% GEQ 40 (
    echo [WARNING] Python 3.12+ is not fully supported. Some dependencies might not work correctly.
    echo Press any key to continue or Ctrl+C to abort...
    pause >nul
)

echo [*] Setting up virtual environment...
if not exist ".venv\" (
    python -m venv .venv
    if %ERRORLEVEL% NEQ 0 (
        echo [ERROR] Failed to create virtual environment
        pause
        exit /b 1
    )
    echo [*] Virtual environment created
) else (
    echo [*] Virtual environment already exists
)

:: Activate the virtual environment
call .venv\Scripts\activate.bat
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to activate virtual environment
    pause
    exit /b 1
)

echo [*] Upgrading pip...
python -m pip install --upgrade pip
if %ERRORLEVEL% NEQ 0 (
    echo [WARNING] Failed to upgrade pip, continuing anyway...
)

echo [*] Installing requirements...
python -m pip install -r requirements.txt
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to install requirements
    pause
    exit /b 1
)

:: Check if requirements-dev.txt exists and install dev dependencies
if exist "requirements-dev.txt" (
    echo [*] Installing development requirements...
    python -m pip install -r requirements-dev.txt
    if %ERRORLEVEL% NEQ 0 (
        echo [WARNING] Failed to install development requirements
    )
)

:: Check for GPU and install GPU requirements if needed
echo [*] Checking for GPU...
python -c "import torch; print('CUDA available:', torch.cuda.is_available())" 2>nul
if %ERRORLEVEL% EQU 0 (
    if exist "requirements-gpu.txt" (
        echo [*] Installing GPU-specific requirements...
        python -m pip install -r requirements-gpu.txt
        if %ERRORLEVEL% NEQ 0 (
            echo [WARNING] Failed to install GPU-specific requirements
        )
    )
)

echo [*] Installing EMBC Gemma in development mode...
python -m pip install -e .
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Failed to install EMBC Gemma
    pause
    exit /b 1
)

echo ========================================
echo    Setup completed successfully!
echo ========================================
echo.
echo To activate the virtual environment, run:
echo    .\.venv\Scripts\activate

echo.
echo To verify the installation, run:
echo    python -c "import embc_gemma; print('EMBC Gemma version:', embc_gemma.__version__)"

echo.
pause

@echo off
:: ========================================
::  EMBC Gemma - Enhanced Setup Script (Windows)
::  Version: 1.2.0
::  Last Updated: 2025-06-13
:: ========================================

:: Configuration
set PYTHON_MIN_VERSION=38
set PYTHON_MAX_VERSION=312
set VENV_DIR=.venv
set LOG_FILE=setup.log
set REQUIREMENTS_FILES=requirements.txt,requirements-dev.txt,requirements-gpu.txt

:: Initialize logging
call :log_init
call :log_info "=== Starting EMBC Gemma Setup ==="

:: Check for admin rights
call :check_admin

:: Parse command line arguments
set FORCE=0
set SKIP_GPU=0
set DEV_MODE=0

:parse_args
if "%~1"=="" goto :parse_args_done
if "%~1"=="--force" set FORCE=1
if "%~1"=="--skip-gpu" set SKIP_GPU=1
if "%~1"=="--dev" set DEV_MODE=1
shift
goto :parse_args
:parse_args_done

call :log_info "Checking system requirements..."

:: Check Python installation
call :check_python
if %ERRORLEVEL% NEQ 0 (
    call :log_error "Python check failed"
    exit /b 1
)

:: Create virtual environment
call :create_virtualenv
if %ERRORLEVEL% NEQ 0 (
    call :log_error "Virtual environment creation failed"
    exit /b 1
)

:: Install dependencies
call :install_dependencies
if %ERRORLEVEL% NEQ 0 (
    call :log_error "Dependency installation failed"
    exit /b 1
)

:: Install in development mode if requested
if %DEV_MODE%==1 (
    call :log_info "Installing in development mode..."
    call :run_command "%PYTHON_EXE%" "-m" "pip" "install" "-e" "."
    if %ERRORLEVEL% NEQ 0 (
        call :log_warning "Failed to install in development mode"
    )
)

:: Run post-installation checks
call :post_install_checks

call :log_success "Setup completed successfully!"
echo.
echo ========================================
echo    EMBC Gemma - Setup Complete
echo ========================================
echo.
echo Next steps:
echo 1. Activate the virtual environment:
echo       %VENV_DIR%\Scripts\activate
if %DEV_MODE%==1 (
echo 2. Run tests:
echo       python -m pytest tests/
)
echo.
pause
exit /b 0

:: ========================================
::  Functions
:: ========================================

:log_init
    if exist "%LOG_FILE%" (
        echo. >> "%LOG_FILE%"
        echo ======================================== >> "%LOG_FILE%"
    )
    echo [%DATE% %TIME%] Starting setup... >> "%LOG_FILE%"
    goto :eof

:log_info
    echo [INFO] %~1
    echo [%DATE% %TIME%] [INFO] %~1 >> "%LOG_FILE%"
    goto :eof

:log_warning
    echo [WARNING] %~1
    echo [%DATE% %TIME%] [WARNING] %~1 >> "%LOG_FILE%"
    goto :eof

:log_error
    echo [ERROR] %~1
    echo [%DATE% %TIME%] [ERROR] %~1 >> "%LOG_FILE%"
    goto :eof

:log_success
    echo [SUCCESS] %~1
    echo [%DATE% %TIME%] [SUCCESS] %~1 >> "%LOG_FILE%"
    goto :eof

:check_admin
    net session >nul 2>&1
    if %ERRORLEVEL% == 0 (
        call :log_info "Running with administrator privileges"
    ) else (
        call :log_warning "Not running as administrator (some operations might require elevation)"
    )
    goto :eof

:check_python
    call :log_info "Checking Python installation..."
    python --version >nul 2>&1
    if %ERRORLEVEL% NEQ 0 (
        call :log_error "Python is not installed or not in PATH"
        exit /b 1
    )

    for /f "tokens=2 del= ." %%a in ('python -c "import sys; print('{}{:02d}'.format(sys.version_info.major, sys.version_info.minor))" 2^>^&1') do set PY_VER=%%a
    
    if %PY_VER% LSS %PYTHON_MIN_VERSION% (
        call :log_error "Python 3.8 or higher is required. Found Python %PY_VER:~0,1%.%PY_VER:~1%"
        exit /b 1
    )
    
    if %PY_VER% GEQ %PYTHON_MAX_VERSION% (
        call :log_warning "Python 3.12+ is not fully supported. Some dependencies might not work correctly."
    )
    
    set PYTHON_EXE=python
    call :log_info "Found Python %PY_VER:~0,1%.%PY_VER:~1%"
    goto :eof

:create_virtualenv
    call :log_info "Setting up virtual environment..."
    if exist "%VENV_DIR%" (
        if %FORCE%==1 (
            call :log_info "Removing existing virtual environment..."
            rmdir /s /q "%VENV_DIR%"
            if %ERRORLEVEL% NEQ 0 (
                call :log_error "Failed to remove existing virtual environment"
                exit /b 1
            )
        ) else (
            call :log_info "Virtual environment already exists"
            set PYTHON_EXE=%VENV_DIR%\Scripts\python.exe
            goto :eof
        )
    )
    
    call :log_info "Creating virtual environment in %VENV_DIR%..."
    "%PYTHON_EXE%" -m venv "%VENV_DIR%"
    if %ERRORLEVEL% NEQ 0 (
        call :log_error "Failed to create virtual environment"
        exit /b 1
    )
    
    set PYTHON_EXE=%VENV_DIR%\Scripts\python.exe
    call :log_info "Virtual environment created successfully"
    goto :eof

:install_dependencies
    call :log_info "Upgrading pip..."
    call :run_command "%PYTHON_EXE%" "-m" "pip" "install" "--upgrade" "pip"
    
    for %%f in (%REQUIREMENTS_FILES%) do (
        if exist "%%f" (
            call :log_info "Installing dependencies from %%~nxf..."
            if "%%~nxf"=="requirements-gpu.txt" (
                if %SKIP_GPU%==1 (
                    call :log_info "Skipping GPU requirements as requested"
                ) else (
                    call :run_command "%PYTHON_EXE%" "-m" "pip" "install" "-r" "%%f"
                )
            ) else (
                call :run_command "%PYTHON_EXE%" "-m" "pip" "install" "-r" "%%f"
            )
        )
    )
    goto :eof

:post_install_checks
    call :log_info "Running post-installation checks..."
    
    :: Check if embc_gemma can be imported
    call :run_command "%PYTHON_EXE%" "-c" "import embc_gemma; print('EMBC Gemma version:', getattr(embc_gemma, '__version__', 'unknown'))"
    if %ERRORLEVEL% NEQ 0 (
        call :log_warning "Failed to import embc_gemma"
    )
    
    :: Check GPU availability
    if %SKIP_GPU%==0 (
        call :run_command "%PYTHON_EXE%" "-c" "import torch; print('CUDA available:', torch.cuda.is_available() if 'torch' in globals() else 'PyTorch not installed')"
    )
    
    goto :eof

:run_command
    echo Executing: %*
    echo [%DATE% %TIME%] Executing: %* >> "%LOG_FILE%"
    %* >> "%LOG_FILE%" 2>&1
    set CMD_EXIT_CODE=%ERRORLEVEL%
    if %CMD_EXIT_CODE% NEQ 0 (
        echo [ERROR] Command failed with exit code %CMD_EXIT_CODE%
        echo [%DATE% %TIME%] [ERROR] Command failed with exit code %CMD_EXIT_CODE% >> "%LOG_FILE%"
    )
    exit /b %CMD_EXIT_CODE%

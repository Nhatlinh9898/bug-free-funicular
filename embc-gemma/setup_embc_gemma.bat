@echo off
:: ========================================
::  EMBC Gemma - Advanced Setup Script (Windows)
::  Version: 2.0.0
::  Last Updated: 2025-06-13
:: ========================================

:: Configuration
set CONFIG_FILE=.embc_setup.conf
set VENV_DIR=.venv
set LOG_FILE=setup.log
set PYTHON_MIN_VERSION=38
set PYTHON_MAX_VERSION=312
set DOWNLOAD_MODELS=0
set INTERACTIVE=1
set FORCE=0
set SKIP_GPU=0
set DEV_MODE=0
set VERBOSE=0

:: Colors
if "%COMSPEC%"=="%COMSPEC%" (
    for /F "tokens=1,2 delims=#" %%a in ('"prompt #$H#$E# & echo on & for %%b in (1) do rem"') do (
        set "DEL=%%a"
    )
    call :colorEcho 0A ""
)

:: Parse command line arguments
:parse_args
if "%~1"=="" goto :args_parsed

if /i "%~1"=="--force" set FORCE=1
if /i "%~1"=="--skip-gpu" set SKIP_GPU=1
if /i "%~1"=="--dev" set DEV_MODE=1
if /i "%~1"=="--non-interactive" set INTERACTIVE=0
if /i "%~1"=="--download-models" set DOWNLOAD_MODELS=1
if /i "%~1"=="--verbose" set VERBOSE=1
if /i "%~1"=="--config" (
    set CONFIG_FILE=%~2
    shift
)
if /i "%~1"=="--help" (
    call :show_usage
    exit /b 0
)

shift
goto :parse_args

:args_parsed

:: Initialize logging
call :log_init
call :log_info "=== Starting EMBC Gemma Setup ==="
call :log_info "Date: %DATE% %TIME%"
call :log_info "System: %OS% %PROCESSOR_ARCHITECTURE%"
call :log_info "Arguments: %*"

:: Check for admin rights
net session >nul 2>&1
if %ERRORLEVEL% == 0 (
    call :log_info "Running with administrator privileges"
) else (
    call :log_warning "Not running as administrator (some operations might require elevation)"
)

:: Check Python installation
call :check_python
if %ERRORLEVEL% NEQ 0 (
    call :log_error "Python check failed"
    exit /b 1
)

:: Create virtual environment
call :setup_virtualenv
if %ERRORLEVEL% NEQ 0 (
    call :log_error "Virtual environment setup failed"
    exit /b 1
)

:: Install dependencies
call :install_dependencies
if %ERRORLEVEL% NEQ 0 (
    call :log_error "Dependency installation failed"
    exit /b 1
)

:: Download models if requested
if %DOWNLOAD_MODELS%==1 (
    call :download_models
)

:: Run post-installation checks
call :post_install_checks

:: Show completion message
call :log_success "Setup completed successfully!"
echo.
echo ========================================
echo    EMBC Gemma - Setup Complete
echo ========================================
echo.
echo Next steps:
echo 1. Activate the virtual environment:
echo       %VENV_DIR%\Scripts\activate.bat
echo.

if %DEV_MODE%==1 (
    echo 2. Run tests:
    echo        python -m pytest tests/
    echo.
)

echo For more information, check the documentation at:
echo https://github.com/your-org/embc-gemma
echo.

exit /b 0

:: ========================================
::  Functions
:: ========================================

:log_init
    if not exist "%LOG_FILE%" (
        echo. > "%LOG_FILE%"
    )
    echo [%DATE% %TIME%] Starting setup... >> "%LOG_FILE%"
    goto :eof

:log_info
    echo [INFO] %~1
    echo [%DATE% %TIME%] [INFO] %~1 >> "%LOG_FILE%"
    goto :eof

:log_warning
    call :colorEcho 0E "[WARNING] %~1"
    echo [%DATE% %TIME%] [WARNING] %~1 >> "%LOG_FILE%"
    goto :eof

:log_error
    call :colorEcho 0C "[ERROR] %~1"
    echo [%DATE% %TIME%] [ERROR] %~1 >> "%LOG_FILE%"
    exit /b 1

:log_success
    call :colorEcho 0A "[SUCCESS] %~1"
    echo [%DATE% %TIME%] [SUCCESS] %~1 >> "%LOG_FILE%"
    goto :eof

:colorEcho
    echo %~2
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
        if %INTERACTIVE%==1 (
            set /p CONTINUE="Continue anyway? [y/N]: "
            if /i not "%CONTINUE%"=="y" if /i not "%CONTINUE%"=="yes" (
                exit /b 1
            )
        )
    )
    
    set PYTHON_EXE=python
    call :log_info "Found Python %PY_VER:~0,1%.%PY_VER:~1%"
    goto :eof

:setup_virtualenv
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
            goto :eof
        )
    )
    
    call :log_info "Creating virtual environment in %VENV_DIR%..."
    "%PYTHON_EXE%" -m venv "%VENV_DIR%"
    if %ERRORLEVEL% NEQ 0 (
        call :log_error "Failed to create virtual environment"
        exit /b 1
    )
    
    call :log_info "Upgrading pip and setuptools..."
    call "%VENV_DIR%\Scripts\activate.bat" && python -m pip install --upgrade pip setuptools wheel
    if %ERRORLEVEL% NEQ 0 (
        call :log_warning "Failed to upgrade pip and setuptools"
    )
    
    call :log_success "Virtual environment created successfully"
    goto :eof

:install_dependencies
    call :log_info "Installing Python dependencies..."
    
    set PIP_CMD="%VENV_DIR%\Scripts\pip" install
    
    :: Install base requirements
    if exist "requirements.txt" (
        call :log_info "Installing from requirements.txt..."
        %PIP_CMD% -r requirements.txt
        if %ERRORLEVEL% NEQ 0 (
            call :log_warning "Failed to install some dependencies from requirements.txt"
        )
    )
    
    :: Install dev requirements if in dev mode
    if %DEV_MODE%==1 if exist "requirements-dev.txt" (
        call :log_info "Installing development requirements..."
        %PIP_CMD% -r requirements-dev.txt
        if %ERRORLEVEL% NEQ 0 (
            call :log_warning "Failed to install some development dependencies"
        )
    )
    
    :: Install GPU requirements if not skipped
    if %SKIP_GPU%==0 if exist "requirements-gpu.txt" (
        call :log_info "Installing GPU requirements..."
        %PIP_CMD% -r requirements-gpu.txt
        if %ERRORLEVEL% NEQ 0 (
            call :log_warning "Failed to install some GPU dependencies"
        )
    )
    
    :: Install in development mode if requested
    if %DEV_MODE%==1 (
        call :log_info "Installing in development mode..."
        %PIP_CMD% -e .
        if %ERRORLEVEL% NEQ 0 (
            call :log_warning "Failed to install in development mode"
        )
    )
    
    call :log_success "Dependencies installed successfully"
    goto :eof

:download_models
    call :log_info "Downloading pre-trained models..."
    
    if not exist "models" mkdir models
    
    :: Example model URLs (replace with actual model URLs)
    set "MODEL_URLS=https://storage.googleapis.com/embc-gemma/models/gemma-2b-it https://storage.googleapis.com/embc-gemma/models/gemma-7b-it"
    
    for %%m in (%MODEL_URLS%) do (
        set "model_url=%%m"
        for /f "delims=" %%i in ('powershell -command "[System.IO.Path]::GetFileName('%%m')"') do set "model_name=%%i"
        set "model_path=models\!model_name!"
        
        if exist "!model_path!" (
            call :log_info "Model !model_name! already exists, skipping..."
        ) else (
            call :log_info "Downloading !model_name!..."
            if exist "C:\Windows\System32\curl.exe" (
                curl -L -o "!model_path!" "!model_url!"
            ) else (
                powershell -Command "Invoke-WebRequest -Uri '!model_url!' -OutFile '!model_path!'"
            )
            if %ERRORLEVEL% NEQ 0 (
                call :log_warning "Failed to download !model_name!"
            )
        )
    )
    
    call :log_success "Models downloaded successfully"
    goto :eof

:post_install_checks
    call :log_info "Running post-installation checks..."
    
    call "%VENV_DIR%\Scripts\activate.bat" && python -c "import embc_gemma; print('EMBC Gemma version:', getattr(embc_gemma, '__version__', 'unknown'))"
    if %ERRORLEVEL% NEQ 0 (
        call :log_warning "Failed to import embc_gemma"
    )
    
    if %SKIP_GPU%==0 (
        call "%VENV_DIR%\Scripts\activate.bat" && python -c "import torch; print('CUDA available:', torch.cuda.is_available() if 'torch' in globals() else 'PyTorch not installed')"
    )
    
    goto :eof

:show_usage
    echo.
    echo Usage: %~n0 [options]
    echo.
    echo Options:
    echo   --force            Force recreation of virtual environment
    echo   --skip-gpu         Skip GPU-specific installations
    echo   --dev              Install in development mode
    echo   --non-interactive  Run without user interaction
    echo   --download-models  Download pre-trained models
    echo   --config FILE      Use custom config file
    echo   --verbose          Show detailed output
    echo   --help             Show this help message
    echo.
    echo Examples:
    echo   %~n0 --dev --download-models  ^> Install in dev mode with models
    echo   %~n0 --non-interactive       ^> Run without prompts
    echo.
    goto :eof

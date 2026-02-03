<#
.SYNOPSIS
    Setup script for EMBC Gemma Content Management System
.DESCRIPTION
    This script helps set up the Python environment and installs all required dependencies.
    It checks for Python installation, creates a virtual environment, and installs packages.
#>

# Error handling
$ErrorActionPreference = "Stop"

# Console colors
$successColor = "Green"
$warningColor = "Yellow"
$errorColor = "Red"
$infoColor = "Cyan"

function Write-Info {
    param([string]$Message)
    Write-Host "[INFO] $Message" -ForegroundColor $infoColor
}

function Write-Success {
    param([string]$Message)
    Write-Host "[SUCCESS] $Message" -ForegroundColor $successColor
}

function Write-Warning {
    param([string]$Message)
    Write-Host "[WARNING] $Message" -ForegroundColor $warningColor
}

function Write-Error {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor $errorColor
}

function Test-CommandExists {
    param([string]$command)
    $exists = $null -ne (Get-Command $command -ErrorAction SilentlyContinue)
    return $exists
}

function Test-PythonInstalled {
    try {
        $pythonVersion = & python --version 2>&1
        if ($pythonVersion -match "Python 3\.(1[1-9]|[2-9][0-9])") {
            Write-Success "Found compatible Python version: $pythonVersion"
            return $true
        } elseif ($pythonVersion) {
            Write-Warning "Found Python but version is too old: $pythonVersion"
            return $false
        }
    } catch {
        return $false
    }
    return $false
}

function Install-Python {
    Write-Info "Python 3.11+ is required but not found."
    $installPython = Read-Host "Do you want to open the Python download page? (Y/N)"
    
    if ($installPython -eq "Y" -or $installPython -eq "y") {
        Write-Info "Opening Python download page..."
        Start-Process "https://www.python.org/downloads/"
        
        Write-Host ""
        Write-Host "Please install Python 3.11 or later and make sure to check 'Add Python to PATH' during installation."
        Write-Host "After installation, close and reopen your terminal, then run this script again."
        exit 1
    } else {
        Write-Error "Python installation is required to continue."
        exit 1
    }
}

function Initialize-VirtualEnvironment {
    param([string]$venvPath = ".venv")
    
    if (Test-Path $venvPath) {
        Write-Info "Virtual environment already exists at $venvPath"
        return $true
    }
    
    Write-Info "Creating virtual environment at $venvPath..."
    try {
        & python -m venv $venvPath
        if ($LASTEXITCODE -ne 0) {
            throw "Failed to create virtual environment"
        }
        Write-Success "Virtual environment created successfully"
        return $true
    } catch {
        Write-Error "Failed to create virtual environment: $_"
        return $false
    }
}

function Install-Dependencies {
    param([string]$venvPath = ".venv")
    
    $pipPath = Join-Path $venvPath "Scripts\pip.exe"
    $requirementsFile = "requirements.txt"
    
    if (-not (Test-Path $requirementsFile)) {
        Write-Error "$requirementsFile not found in the current directory"
        return $false
    }
    
    Write-Info "Installing dependencies from $requirementsFile..."
    try {
        & $pipPath install --upgrade pip
        & $pipPath install -r $requirementsFile
        
        if ($LASTEXITCODE -ne 0) {
            throw "Failed to install dependencies"
        }
        
        Write-Success "Dependencies installed successfully"
        return $true
    } catch {
        Write-Error "Failed to install dependencies: $_"
        return $false
    }
}

function Set-Environment {
    Write-Host "`n"
    Write-Host "=" * 60 -ForegroundColor $infoColor
    Write-Host "EMBC GEMMA - CONTENT MANAGEMENT SYSTEM SETUP" -ForegroundColor $infoColor
    Write-Host "=" * 60 -ForegroundColor $infoColor
    
    # Check Python installation
    Write-Info "Checking Python installation..."
    if (-not (Test-PythonInstalled)) {
        Install-Python
        return
    }
    
    # Create virtual environment
    if (-not (Initialize-VirtualEnvironment)) {
        exit 1
    }
    
    # Activate virtual environment and install dependencies
    $activateScript = Join-Path ".venv" "Scripts\Activate.ps1"
    if (Test-Path $activateScript) {
        Write-Info "Activating virtual environment..."
        try {
            & $activateScript
            
            # Install dependencies
            if (Install-Dependencies) {
                Write-Host "`n"
                Write-Host "=" * 60 -ForegroundColor $successColor
                Write-Host "SETUP COMPLETED SUCCESSFULLY!" -ForegroundColor $successColor
                Write-Host "=" * 60 -ForegroundColor $successColor
                Write-Host "`nTo activate the virtual environment in a new terminal, run:"
                Write-Host "    .\.venv\Scripts\Activate.ps1" -ForegroundColor $infoColor
                Write-Host "`nTo run the content management system, use:"
                Write-Host "    python -m gemma.gm.content.api" -ForegroundColor $infoColor
            }
        } catch {
            Write-Error "Failed to activate virtual environment: $_"
        }
    } else {
        Write-Error "Failed to find virtual environment activation script"
    }
}

# Main execution
Set-Environment

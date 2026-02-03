#!/bin/bash
# EMBC Gemma Setup Script for Linux/macOS
# This script sets up the development environment for EMBC Gemma

echo "========================================"
echo "   EMBC Gemma - Environment Setup"
echo "========================================"

# Function to check if a command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

echo "[*] Checking Python installation..."
if ! command_exists python3; then
    echo "[ERROR] Python 3 is not installed"
    echo "Please install Python 3.8-3.11 and try again"
    exit 1
fi

# Check Python version
PY_VERSION=$(python3 -c "import sys; print('{}{}'.format(sys.version_info.major, sys.version_info.minor))")
PY_MAJOR=${PY_VERSION:0:1}
PY_MINOR=${PY_VERSION:1:2}

if [ "$PY_MAJOR" -lt 3 ] || { [ "$PY_MAJOR" -eq 3 ] && [ "$PY_MINOR" -lt 8 ]; }; then
    echo "[ERROR] Python 3.8 or higher is required. Found Python $PY_MAJOR.$PY_MINOR"
    exit 1
elif [ "$PY_MAJOR" -eq 3 ] && [ "$PY_MINOR" -ge 12 ]; then
    echo "[WARNING] Python 3.12+ is not fully supported. Some dependencies might not work correctly."
    read -p "Press Enter to continue or Ctrl+C to abort..."
fi

echo "[*] Setting up virtual environment..."
if [ ! -d ".venv" ]; then
    python3 -m venv .venv
    if [ $? -ne 0 ]; then
        echo "[ERROR] Failed to create virtual environment"
        exit 1
    fi
    echo "[*] Virtual environment created"
else
    echo "[*] Virtual environment already exists"
fi

# Activate the virtual environment
source .venv/bin/activate
if [ $? -ne 0 ]; then
    echo "[ERROR] Failed to activate virtual environment"
    exit 1
fi

echo "[*] Upgrading pip..."
python -m pip install --upgrade pip
if [ $? -ne 0 ]; then
    echo "[WARNING] Failed to upgrade pip, continuing anyway..."
fi

echo "[*] Installing requirements..."
python -m pip install -r requirements.txt
if [ $? -ne 0 ]; then
    echo "[ERROR] Failed to install requirements"
    exit 1
fi

# Check if requirements-dev.txt exists and install dev dependencies
if [ -f "requirements-dev.txt" ]; then
    echo "[*] Installing development requirements..."
    python -m pip install -r requirements-dev.txt
    if [ $? -ne 0 ]; then
        echo "[WARNING] Failed to install development requirements"
    fi
fi

# Check for GPU and install GPU requirements if needed
echo "[*] Checking for GPU..."
python -c "import torch; print('CUDA available:', torch.cuda.is_available())" 2>/dev/null
if [ $? -eq 0 ] && [ -f "requirements-gpu.txt" ]; then
    echo "[*] Installing GPU-specific requirements..."
    python -m pip install -r requirements-gpu.txt
    if [ $? -ne 0 ]; then
        echo "[WARNING] Failed to install GPU-specific requirements"
    fi
fi

echo "[*] Installing EMBC Gemma in development mode..."
python -m pip install -e .
if [ $? -ne 0 ]; then
    echo "[ERROR] Failed to install EMBC Gemma"
    exit 1
fi

echo "========================================"
echo "   Setup completed successfully!"
echo "========================================"
echo ""
echo "To activate the virtual environment, run:"
echo "    source .venv/bin/activate"

echo ""
echo "To verify the installation, run:"
echo "    python -c \"import embc_gemma; print('EMBC Gemma version:', embc_gemma.__version__)\""

exit 0

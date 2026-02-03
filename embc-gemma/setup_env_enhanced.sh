#!/bin/bash
# ========================================
#  EMBC Gemma - Enhanced Setup Script (Linux/macOS)
#  Version: 1.2.0
#  Last Updated: 2025-06-13
# ========================================

# Configuration
PYTHON_MIN_VERSION=38
PYTHON_MAX_VERSION=312
VENV_DIR=".venv"
LOG_FILE="setup.log"
REQUIREMENT_FILES=("requirements.txt" "requirements-dev.txt" "requirements-gpu.txt")

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Initialize logging
log_init() {
    echo -e "\n=== Starting EMBC Gemma Setup ===" | tee -a "$LOG_FILE"
    echo "Date: $(date)" | tee -a "$LOG_FILE"
    echo "System: $(uname -a)" | tee -a "$LOG_FILE"
}

# Log functions
log_info() {
    echo -e "[INFO] $1" | tee -a "$LOG_FILE"
}

log_warning() {
    echo -e "${YELLOW}[WARNING] $1${NC}" | tee -a "$LOG_FILE"
}

log_error() {
    echo -e "${RED}[ERROR] $1${NC}" | tee -a "$LOG_FILE"
    exit 1
}

log_success() {
    echo -e "${GREEN}[SUCCESS] $1${NC}" | tee -a "$LOG_FILE"
}

# Check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Run command with logging
run_command() {
    echo -e "\nExecuting: $*" | tee -a "$LOG_FILE"
    "$@" 2>&1 | tee -a "$LOG_FILE"
    return ${PIPESTATUS[0]}
}

# Check for admin rights
check_admin() {
    if [ "$(id -u)" -eq 0 ]; then
        log_info "Running with administrator privileges"
    else
        log_warning "Not running as root (some operations might require elevation)"
    fi
}

# Check Python installation
check_python() {
    log_info "Checking Python installation..."
    
    if ! command_exists python3; then
        log_error "Python 3 is not installed. Please install Python 3.8 or higher."
    fi

    PYTHON_VERSION=$(python3 -c "import sys; print('{}{:02d}'.format(sys.version_info.major, sys.version_info.minor))")
    PYTHON_EXE=python3

    if [ "$PYTHON_VERSION" -lt "$PYTHON_MIN_VERSION" ]; then
        log_error "Python 3.8 or higher is required. Found Python ${PYTHON_VERSION:0:1}.${PYTHON_VERSION:1}."
    fi

    if [ "$PYTHON_VERSION" -ge "$PYTHON_MAX_VERSION" ]; then
        log_warning "Python 3.12+ is not fully supported. Some dependencies might not work correctly."
        read -p "Continue anyway? [y/N] " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            exit 1
        fi
    fi

    log_info "Found Python ${PYTHON_VERSION:0:1}.${PYTHON_VERSION:1}"
}

# Create virtual environment
create_virtualenv() {
    log_info "Setting up virtual environment..."
    
    if [ -d "$VENV_DIR" ]; then
        if [ "$FORCE" -eq 1 ]; then
            log_info "Removing existing virtual environment..."
            rm -rf "$VENV_DIR" || log_error "Failed to remove existing virtual environment"
        else
            log_info "Virtual environment already exists"
            PYTHON_EXE="$VENV_DIR/bin/python"
            return 0
        fi
    fi

    log_info "Creating virtual environment in $VENV_DIR..."
    run_command "$PYTHON_EXE" -m venv "$VENV_DIR" || log_error "Failed to create virtual environment"
    PYTHON_EXE="$VENV_DIR/bin/python"
    log_success "Virtual environment created successfully"
}

# Install dependencies
install_dependencies() {
    log_info "Upgrading pip..."
    run_command "$PYTHON_EXE" -m pip install --upgrade pip

    for req_file in "${REQUIREMENT_FILES[@]}"; do
        if [ -f "$req_file" ]; then
            if [ "$(basename "$req_file")" = "requirements-gpu.txt" ] && [ "$SKIP_GPU" -eq 1 ]; then
                log_info "Skipping GPU requirements as requested"
                continue
            fi
            log_info "Installing dependencies from $req_file..."
            run_command "$PYTHON_EXE" -m pip install -r "$req_file" || log_warning "Failed to install some dependencies from $req_file"
        fi
    done
}

# Run post-installation checks
post_install_checks() {
    log_info "Running post-installation checks..."
    
    # Check if embc_gemma can be imported
    if run_command "$PYTHON_EXE" -c "import embc_gemma; print('EMBC Gemma version:', getattr(embc_gemma, '__version__', 'unknown'))"; then
        log_success "EMBC Gemma is properly installed"
    else
        log_warning "Failed to import embc_gemma"
    fi
    
    # Check GPU availability if not skipped
    if [ "$SKIP_GPU" -eq 0 ]; then
        if run_command "$PYTHON_EXE" -c "import torch; print('CUDA available:', torch.cuda.is_available() if 'torch' in globals() else 'PyTorch not installed')"; then
            log_info "GPU check completed"
        else
            log_warning "Failed to check GPU availability"
        fi
    fi
}

# Show usage information
show_usage() {
    echo "Usage: $0 [options]"
    echo "Options:"
    echo "  --force      Force recreation of virtual environment"
    echo "  --skip-gpu   Skip GPU-specific installations"
    echo "  --dev        Install in development mode"
    echo "  --help       Show this help message"
}

# Parse command line arguments
FORCE=0
SKIP_GPU=0
DEV_MODE=0

while [[ $# -gt 0 ]]; do
    case "$1" in
        --force)
            FORCE=1
            shift
            ;;
        --skip-gpu)
            SKIP_GPU=1
            shift
            ;;
        --dev)
            DEV_MODE=1
            shift
            ;;
        --help)
            show_usage
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            show_usage
            exit 1
            ;;
    esac
done

# Main execution
log_init
check_admin
check_python
create_virtualenv
install_dependencies

# Install in development mode if requested
if [ "$DEV_MODE" -eq 1 ]; then
    log_info "Installing in development mode..."
    run_command "$PYTHON_EXE" -m pip install -e . || log_warning "Failed to install in development mode"
fi

post_install_checks

# Show completion message
log_success "Setup completed successfully!"
echo -e "\n${GREEN}========================================"
echo "   EMBC Gemma - Setup Complete"
echo "========================================${NC}"
echo -e "\nNext steps:"
echo "1. Activate the virtual environment:"
echo "      source $VENV_DIR/bin/activate"

if [ "$DEV_MODE" -eq 1 ]; then
    echo "2. Run tests:"
    echo "      python -m pytest tests/"
fi

echo -e "\nFor more information, check the documentation at:"
echo "https://github.com/your-org/embc-gemma"

exit 0

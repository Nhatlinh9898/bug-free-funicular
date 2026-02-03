#!/bin/bash
# ========================================
#  EMBC Gemma - Advanced Setup Script (Linux/macOS)
#  Version: 2.0.0
#  Last Updated: 2025-06-13
# ========================================

# Configuration
CONFIG_FILE=".embc_setup.conf"
DEFAULT_CONFIG=(
    "PYTHON_MIN_VERSION=38"
    "PYTHON_MAX_VERSION=312"
    "VENV_DIR=.venv"
    "LOG_FILE=setup.log"
    "REQUIREMENT_FILES=(requirements.txt requirements-dev.txt requirements-gpu.txt)"
    "MODEL_CACHE_DIR=models"
    "DOWNLOAD_MODELS=false"
    "INTERACTIVE=true"
    "PARALLEL_INSTALL=true"
    "USE_MIRROR=false"
    "MIRROR_URL=https://mirror.example.com/embc-gemma"
    "TELEMETRY_OPT_IN=false"
    "TELEMETRY_URL=https://telemetry.example.com/api/v1/event"
)

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Global variables
declare -A CONFIG
FORCE=0
SKIP_GPU=0
DEV_MODE=0
INTERACTIVE=0
PARALLEL=0
VERBOSE=0
TELEMETRY_ID=""
START_TIME=$(date +%s)

# Load configuration
get_config() {
    # Set default values
    for line in "${DEFAULT_CONFIG[@]}"; do
        key="${line%%=*}"
        value="${line#*=}"
        CONFIG["$key"]="$value"
    done
    
    # Load from config file if exists
    if [ -f "$CONFIG_FILE" ]; then
        while IFS='=' read -r key value; do
            [[ $key =~ ^#.*$ || -z $key || -z $value ]] && continue
            CONFIG["$key"]="${value//\"/}"
        done < "$CONFIG_FILE"
    fi
    
    # Apply command line overrides
    [ "$INTERACTIVE" -eq 1 ] && CONFIG["INTERACTIVE"]=true
    [ "$PARALLEL" -eq 1 ] && CONFIG["PARALLEL_INSTALL"]=true
}

# Initialize logging
log_init() {
    exec 3>&1 4>&2
    trap 'cleanup' EXIT
    
    if [ "${CONFIG[VERBOSE]}" = "true" ]; then
        exec 1> >(tee -a "${CONFIG[LOG_FILE]}" >&3)
        exec 2> >(tee -a "${CONFIG[LOG_FILE]}" >&4)
    else
        exec 1> >(tee -a "${CONFIG[LOG_FILE]}" >/dev/null)
        exec 2> >(tee -a "${CONFIG[LOG_FILE]}" >/dev/null)
    fi
    
    echo -e "\n=== Starting EMBC Gemma Setup ===" | tee -a "${CONFIG[LOG_FILE]}"
    echo "Date: $(date)" | tee -a "${CONFIG[LOG_FILE]}"
    echo "System: $(uname -a)" | tee -a "${CONFIG[LOG_FILE]}"
    echo "Arguments: $*" | tee -a "${CONFIG[LOG_FILE]}"
}

# Log functions
log() {
    local level=$1
    local message=$2
    local timestamp
    timestamp=$(date '+%Y-%m-%d %H:%M:%S')
    
    case $level in
        INFO)    color=$BLUE ;;
        SUCCESS) color=$GREEN ;;
        WARNING) color=$YELLOW ;;
        ERROR)   color=$RED ;;
        *)       color=$NC ;;
    esac
    
    echo -e "${color}[${timestamp}] [${level}] ${message}${NC}" | tee -a "${CONFIG[LOG_FILE]}" >&3
}

log_info() { log "INFO" "$1"; }
log_success() { log "SUCCESS" "$1"; }
log_warning() { log "WARNING" "$1"; }
log_error() { log "ERROR" "$1"; exit 1; }

# Interactive prompts
prompt_confirm() {
    if [ "${CONFIG[INTERACTIVE]}" = "false" ]; then
        return 0
    fi
    
    while true; do
        read -rp "${1:-Continue?} [y/n]: " reply
        case $reply in
            [yY]) return 0 ;;
            [nN]) return 1 ;;
            *) echo "Please answer yes or no." ;;
        esac
    done
}

# System checks
check_requirements() {
    log_info "Checking system requirements..."
    
    # Check for required commands
    local required_commands=("curl" "wget" "git" "tar" "unzip")
    for cmd in "${required_commands[@]}"; do
        if ! command -v "$cmd" >/dev/null 2>&1; then
            log_warning "$cmd is not installed. Attempting to install..."
            install_system_package "$cmd"
        fi
    done
    
    # Check Python
    check_python
    
    # Check disk space (at least 5GB free)
    local required_space=5000
    local available_space
    available_space=$(df -k . | tail -1 | awk '{print $4}' | awk '{print $1/1024/1024}' | cut -d. -f1)
    
    if [ "$available_space" -lt $required_space ]; then
        log_warning "Low disk space (${available_space}GB available, ${required_space}GB recommended)"
        prompt_confirm "Continue with limited disk space?" || log_error "Setup aborted by user"
    fi
}

install_system_package() {
    local pkg=$1
    
    if command -v apt-get >/dev/null 2>&1; then
        sudo apt-get update && sudo apt-get install -y "$pkg"
    elif command -v yum >/dev/null 2>&1; then
        sudo yum install -y "$pkg"
    elif command -v dnf >/dev/null 2>&1; then
        sudo dnf install -y "$pkg"
    elif command -v pacman >/dev/null 2>&1; then
        sudo pacman -S --noconfirm "$pkg"
    elif command -v zypper >/dev/null 2>&1; then
        sudo zypper --non-interactive install "$pkg"
    else
        log_warning "Could not install $pkg: package manager not found"
        return 1
    fi
}

# Python environment setup
setup_virtualenv() {
    log_info "Setting up Python virtual environment..."
    
    if [ -d "${CONFIG[VENV_DIR]}" ]; then
        if [ "$FORCE" -eq 1 ]; then
            log_info "Removing existing virtual environment..."
            rm -rf "${CONFIG[VENV_DIR]}" || log_error "Failed to remove existing virtual environment"
        else
            log_info "Virtual environment already exists"
            return 0
        fi
    fi
    
    log_info "Creating virtual environment in ${CONFIG[VENV_DIR]}..."
    "${PYTHON_EXE}" -m venv "${CONFIG[VENV_DIR]}" || log_error "Failed to create virtual environment"
    
    # Update pip and setuptools
    "${CONFIG[VENV_DIR]}/bin/pip" install --upgrade pip setuptools wheel || 
        log_warning "Failed to update pip and setuptools"
    
    log_success "Virtual environment created successfully"
}

# Install dependencies
install_dependencies() {
    log_info "Installing Python dependencies..."
    
    local pip_cmd=("${CONFIG[VENV_DIR]}/bin/pip" "install")
    
    if [ "${CONFIG[PARALLEL_INSTALL]}" = "true" ]; then
        pip_cmd+=("--use-feature=fast-deps")
    fi
    
    # Install base requirements
    for req_file in "${CONFIG[REQUIREMENT_FILES]}"; do
        if [ -f "$req_file" ]; then
            if [[ "$req_file" == *"gpu"* && "$SKIP_GPU" -eq 1 ]]; then
                log_info "Skipping GPU requirements as requested"
                continue
            fi
            
            log_info "Installing from $req_file..."
            "${pip_cmd[@]}" -r "$req_file" || log_warning "Some dependencies from $req_file failed to install"
        fi
    done
    
    # Install in development mode if requested
    if [ "$DEV_MODE" -eq 1 ]; then
        log_info "Installing in development mode..."
        "${pip_cmd[@]}" -e . || log_warning "Failed to install in development mode"
    fi
    
    log_success "Dependencies installed successfully"
}

# Download models if needed
download_models() {
    if [ "${CONFIG[DOWNLOAD_MODELS]}" != "true" ]; then
        return 0
    fi
    
    log_info "Downloading pre-trained models..."
    
    mkdir -p "${CONFIG[MODEL_CACHE_DIR]}"
    
    # Example model URLs (replace with actual model URLs)
    local models=(
        "https://storage.googleapis.com/embc-gemma/models/gemma-2b-it"
        "https://storage.googleapis.com/embc-gemma/models/gemma-7b-it"
    )
    
    for model_url in "${models[@]}"; do
        local model_name
        model_name=$(basename "$model_url")
        local model_path="${CONFIG[MODEL_CACHE_DIR]}/$model_name"
        
        if [ -f "$model_path" ]; then
            log_info "Model $model_name already exists, skipping..."
            continue
        fi
        
        log_info "Downloading $model_name..."
        if command -v aria2c >/dev/null 2>&1; then
            aria2c -x 16 -s 16 -d "${CONFIG[MODEL_CACHE_DIR]}" "$model_url" || 
                log_warning "Failed to download $model_name"
        else
            wget -P "${CONFIG[MODEL_CACHE_DIR]}" "$model_url" || 
                log_warning "Failed to download $model_name"
        fi
    done
    
    log_success "Models downloaded successfully"
}

# Post-installation checks
post_install_checks() {
    log_info "Running post-installation checks..."
    
    # Check if embc_gemma can be imported
    if "${CONFIG[VENV_DIR]}/bin/python" -c "import embc_gemma; print('EMBC Gemma version:', getattr(embc_gemma, '__version__', 'unknown'))"; then
        log_success "EMBC Gemma is properly installed"
    else
        log_warning "Failed to import embc_gemma"
    fi
    
    # Check GPU availability if not skipped
    if [ "$SKIP_GPU" -eq 0 ]; then
        if "${CONFIG[VENV_DIR]}/bin/python" -c "import torch; print('CUDA available:', torch.cuda.is_available() if 'torch' in globals() else 'PyTorch not installed')"; then
            log_info "GPU check completed"
        else
            log_warning "Failed to check GPU availability"
        fi
    fi
}

# Cleanup function
cleanup() {
    local exit_code=$?
    local end_time
    end_time=$(date +%s)
    local duration=$((end_time - START_TIME))
    
    log_info "Setup completed in ${duration} seconds"
    
    # Send telemetry if opted in
    if [ "${CONFIG[TELEMETRY_OPT_IN]}" = "true" ] && [ -n "$TELEMETRY_ID" ]; then
        send_telemetry "setup_complete" "$exit_code" "$duration"
    fi
    
    # Reset terminal colors
    echo -e "${NC}"
    
    exit $exit_code
}

# Telemetry functions
init_telemetry() {
    if [ "${CONFIG[TELEMETRY_OPT_IN]}" != "true" ]; then
        return 0
    fi
    
    TELEMETRY_ID=$(uuidgen 2>/dev/null || echo "anonymous-$(date +%s)")
    send_telemetry "setup_started"
}

send_telemetry() {
    local event_type=$1
    local status=${2:-0}
    local duration=${3:-0}
    
    local data
    data=$(cat <<EOF
{
    "event": "$event_type",
    "timestamp": "$(date -u +"%Y-%m-%dT%H:%M:%SZ")",
    "session_id": "$TELEMETRY_ID",
    "status": $status,
    "duration": $duration,
    "system": {
        "os": "$(uname -s)",
        "arch": "$(uname -m)",
        "python_version": "$(${PYTHON_EXE:-python3} -c 'import sys; print(".".join(map(str, sys.version_info[:3])))' 2>/dev/null || echo "unknown")",
        "gpu_available": $("${CONFIG[VENV_DIR]}/bin/python" -c "import torch; print('true' if torch.cuda.is_available() else 'false')" 2>/dev/null || echo "false")
    },
    "config": {
        "version": "2.0.0",
        "interactive": ${CONFIG[INTERACTIVE]},
        "dev_mode": $DEV_MODE,
        "skip_gpu": $SKIP_GPU
    }
}
EOF
    )
    
    # Send asynchronously to not block the main process
    (curl -s -X POST -H "Content-Type: application/json" -d "$data" "${CONFIG[TELEMETRY_URL]}" >/dev/null 2>&1 &)
}

# Show usage information
show_usage() {
    echo "Usage: $0 [options]"
    echo "Options:"
    echo "  --force      Force recreation of virtual environment"
    echo "  --skip-gpu   Skip GPU-specific installations"
    echo "  --dev        Install in development mode"
    echo "  --non-interactive  Run without user interaction"
    echo "  --config FILE     Use custom config file"
    echo "  --download-models  Download pre-trained models"
    echo "  --help            Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 --dev --download-models  # Install in dev mode with models"
    echo "  $0 --non-interactive       # Run without prompts"
}

# Parse command line arguments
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
        --non-interactive)
            INTERACTIVE=0
            shift
            ;;
        --parallel)
            PARALLEL=1
            shift
            ;;
        --verbose)
            VERBOSE=1
            shift
            ;;
        --config)
            CONFIG_FILE="$2"
            shift 2
            ;;
        --download-models)
            DOWNLOAD_MODELS=1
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
main() {
    get_config
    log_init "$@"
    init_telemetry
    
    # Show welcome message
    echo -e "\n${GREEN}========================================"
    echo "   EMBC Gemma - Advanced Setup"
    echo "   Version: 2.0.0"
    echo "========================================${NC}"
    
    # Check system requirements
    check_requirements
    
    # Setup virtual environment
    setup_virtualenv
    
    # Install dependencies
    install_dependencies
    
    # Download models if requested
    if [ "$DOWNLOAD_MODELS" -eq 1 ]; then
        download_models
    fi
    
    # Run post-installation checks
    post_install_checks
    
    # Show completion message
    log_success "Setup completed successfully!"
    
    echo -e "\n${GREEN}========================================"
    echo "   EMBC Gemma - Setup Complete"
    echo "========================================${NC}"
    
    echo -e "\n${BLUE}Next steps:${NC}"
    echo "1. Activate the virtual environment:"
    echo "      source ${CONFIG[VENV_DIR]}/bin/activate"
    
    if [ "$DEV_MODE" -eq 1 ]; then
        echo "2. Run tests:"
        echo "      python -m pytest tests/"
    fi
    
    if [ "$DOWNLOAD_MODELS" -eq 1 ]; then
        echo -e "\n${BLUE}Downloaded models:${NC}"
        find "${CONFIG[MODEL_CACHE_DIR]}" -type f -exec ls -lh {} \;
    fi
    
    echo -e "\n${BLUE}For more information, check the documentation:${NC}"
    echo "https://github.com/your-org/embc-gemma"
    
    if [ "${CONFIG[TELEMETRY_OPT_IN]}" = "true" ]; then
        echo -e "\n${YELLOW}Note: Anonymous usage statistics are enabled. To opt out, set TELEMETRY_OPT_IN=false in $CONFIG_FILE${NC}"
    fi
}

# Run main function
main "$@"

exit 0

"""
Setup and Installation Manager for EMBC Gemma Project

This script handles the installation of all required dependencies
and sets up the environment for the EMBC Gemma project.
"""

import os
import sys
import platform
import subprocess
import shutil
import venv
import json
from pathlib import Path
from typing import Dict, List, Optional, Tuple

# Constants
REQUIREMENTS_FILES = {
    'base': 'requirements.txt',
    'dev': 'requirements-dev.txt',
    'gpu': 'requirements-gpu.txt',
    'docs': 'docs/requirements.txt'
}

PYTHON_MIN_VERSION = (3, 8)
PYTHON_MAX_VERSION = (3, 11)  # Excluding Python 3.12+ for JAX compatibility

class SetupManager:
    """Manager for setting up the EMBC Gemma project environment."""
    
    def __init__(self, root_dir: Optional[str] = None):
        """Initialize the setup manager.
        
        Args:
            root_dir: Root directory of the project. If None, uses the current directory.
        """
        self.root_dir = Path(root_dir) if root_dir else Path(__file__).parent.absolute()
        self.platform = platform.system().lower()
        self.python_executable = sys.executable
        self.venv_dir = self.root_dir / '.venv'
        self.venv_python = self.venv_dir / ('Scripts' if self.platform == 'windows' else 'bin') / 'python'
        self.is_venv = sys.prefix != sys.base_prefix
        
        # Platform-specific configurations
        self.platform_config = {
            'windows': {
                'pip_install': [str(self.venv_python), '-m', 'pip', 'install'],
                'clear_command': 'cls',
                'shell': True,
            },
            'linux': {
                'pip_install': [str(self.venv_python), '-m', 'pip', 'install'],
                'clear_command': 'clear',
                'shell': False,
            },
            'darwin': {
                'pip_install': [str(self.venv_python), '-m', 'pip', 'install'],
                'clear_command': 'clear',
                'shell': False,
            }
        }
    
    def clear_screen(self) -> None:
        """Clear the terminal screen."""
        os.system(self.platform_config.get(self.platform, {}).get('clear_command', 'clear'))
    
    def print_header(self, title: str) -> None:
        """Print a formatted header."""
        self.clear_screen()
        print("=" * 80)
        print(f"{title:^80}")
        print("=" * 80)
    
    def check_python_version(self) -> bool:
        """Check if Python version is compatible."""
        version = sys.version_info
        if version < PYTHON_MIN_VERSION or version >= PYTHON_MAX_VERSION:
            print(f"Error: Python {PYTHON_MIN_VERSION[0]}.{PYTHON_MIN_VERSION[1]} - "
                  f"{PYTHON_MAX_VERSION[0]}.{PYTHON_MAX_VERSION[1]-1} is required. "
                  f"Found Python {version.major}.{version.minor}.{version.micro}")
            return False
        return True
    
    def create_virtualenv(self) -> bool:
        """Create a Python virtual environment if it doesn't exist."""
        if self.venv_dir.exists():
            print(f"Virtual environment already exists at: {self.venv_dir}")
            return True
        
        print(f"Creating virtual environment at: {self.venv_dir}")
        try:
            venv.create(self.venv_dir, with_pip=True)
            print("Virtual environment created successfully.")
            return True
        except Exception as e:
            print(f"Failed to create virtual environment: {e}")
            return False
    
    def install_requirements(self, *requirement_files: str, upgrade_pip: bool = True) -> bool:
        """Install requirements from the specified files."""
        if upgrade_pip:
            self._run_command([*self.platform_config[self.platform]['pip_install'], '--upgrade', 'pip'])
        
        success = True
        for req_file in requirement_files:
            req_path = self.root_dir / req_file
            if not req_path.exists():
                print(f"Warning: Requirements file not found: {req_path}")
                continue
                
            print(f"\nInstalling requirements from: {req_path}")
            cmd = [*self.platform_config[self.platform]['pip_install'], '-r', str(req_path)]
            if not self._run_command(cmd):
                print(f"Failed to install requirements from {req_path}")
                success = False
        
        return success
    
    def install_package(self, package: str, editable: bool = False) -> bool:
        """Install a Python package."""
        cmd = [*self.platform_config[self.platform]['pip_install']]
        if editable:
            cmd.append('-e')
        cmd.append(package)
        return self._run_command(cmd)
    
    def _run_command(self, cmd: List[str]) -> bool:
        """Run a shell command and return success status."""
        try:
            print(f"Running: {' '.join(str(c) for c in cmd)}")
            result = subprocess.run(
                cmd,
                cwd=str(self.root_dir),
                shell=self.platform_config[self.platform]['shell'],
                check=True,
                text=True,
                capture_output=True
            )
            if result.stdout:
                print(result.stdout)
            return True
        except subprocess.CalledProcessError as e:
            print(f"Command failed with exit code {e.returncode}:")
            if e.stdout:
                print("\nSTDOUT:")
                print(e.stdout)
            if e.stderr:
                print("\nSTDERR:")
                print(e.stderr)
            return False
    
    def check_gpu_available(self) -> bool:
        """Check if GPU is available and CUDA is properly installed."""
        try:
            import torch
            return torch.cuda.is_available()
        except ImportError:
            return False
    
    def setup_environment(self) -> bool:
        """Set up the complete development environment."""
        self.print_header("EMBC Gemma - Environment Setup")
        
        # Check Python version
        if not self.check_python_version():
            return False
        
        # Create virtual environment
        if not self.is_venv and not self.create_virtualenv():
            return False
        
        # Install base requirements
        base_reqs = REQUIREMENTS_FILES['base']
        if not self.install_requirements(base_reqs):
            return False
        
        # Check for GPU and install GPU-specific requirements if available
        if self.check_gpu_available():
            print("\nGPU is available. Installing GPU-specific requirements...")
            gpu_reqs = REQUIREMENTS_FILES.get('gpu')
            if gpu_reqs and (self.root_dir / gpu_reqs).exists():
                if not self.install_requirements(gpu_reqs, upgrade_pip=False):
                    print("Warning: Failed to install GPU-specific requirements")
        
        # Install the package in development mode
        if not self.install_package('.', editable=True):
            return False
        
        # Install development requirements if the file exists
        dev_reqs = REQUIREMENTS_FILES['dev']
        if (self.root_dir / dev_reqs).exists():
            print("\nInstalling development requirements...")
            if not self.install_requirements(dev_reqs, upgrade_pip=False):
                print("Warning: Failed to install development requirements")
        
        print("\n" + "=" * 80)
        print("Setup completed successfully!")
        print("=" * 80)
        
        if not self.is_venv and self.venv_dir.exists():
            print("\nTo activate the virtual environment, run:")
            if self.platform == 'windows':
                print(f"  {self.venv_dir}\\Scripts\\activate")
            else:
                print(f"  source {self.venv_dir}/bin/activate")
        
        return True


def main():
    """Main entry point for the setup script."""
    try:
        setup = SetupManager()
        if not setup.setup_environment():
            print("\nSetup failed. Please check the error messages above.")
            sys.exit(1)
    except KeyboardInterrupt:
        print("\nSetup was interrupted by the user.")
        sys.exit(1)
    except Exception as e:
        print(f"\nAn unexpected error occurred: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)


if __name__ == "__main__":
    main()

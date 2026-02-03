"""
Script to check the Python environment and dependencies.
"""
import sys
import platform
import subprocess
from pathlib import Path

def print_header(text):
    """Print a formatted header."""
    print("\n" + "=" * 50)
    print(f" {text} ".center(50, "="))
    print("=" * 50)

def check_python_version():
    """Check if Python version is 3.11 or higher."""
    print_header("PYTHON VERSION")
    version = platform.python_version()
    print(f"Python version: {version}")
    
    major, minor, _ = map(int, version.split('.')[:3])
    if major < 3 or (major == 3 and minor < 11):
        print("❌ Python 3.11 or higher is required")
        return False
    print("✓ Python version is compatible")
    return True

def check_venv():
    """Check if running in a virtual environment."""
    print_header("VIRTUAL ENVIRONMENT")
    in_venv = hasattr(sys, 'real_prefix') or (hasattr(sys, 'base_prefix') and sys.base_prefix != sys.prefix)
    
    if in_venv:
        print("✓ Running in a virtual environment")
        print(f"Virtual environment path: {sys.prefix}")
    else:
        print("⚠️  Not running in a virtual environment")
        print("Recommendation: Create and activate a virtual environment")
    
    return in_venv

def check_requirements():
    """Check if requirements.txt exists and install dependencies."""
    print_header("DEPENDENCIES")
    requirements_file = Path("requirements.txt")
    
    if not requirements_file.exists():
        print(f"❌ {requirements_file} not found")
        return False
    
    print(f"Found {requirements_file}")
    print("Checking installed packages...")
    
    try:
        # Try to use pip list
        result = subprocess.run(
            [sys.executable, "-m", "pip", "list", "--format=freeze"],
            capture_output=True,
            text=True,
            check=True
        )
        installed_packages = {pkg.split('==')[0].lower() for pkg in result.stdout.splitlines()}
        print(f"Found {len(installed_packages)} installed packages")
        
        # Read requirements
        with open(requirements_file, 'r', encoding='utf-8') as f:
            required_packages = []
            for line in f:
                line = line.strip()
                if line and not line.startswith('#'):
                    pkg_name = line.split('==')[0].lower()
                    required_packages.append((pkg_name, line))
        
        # Check each required package
        missing = []
        for pkg_name, pkg_spec in required_packages:
            if pkg_name not in installed_packages:
                missing.append(pkg_spec)
        
        if missing:
            print(f"❌ Missing {len(missing)} packages:")
            for pkg in missing:
                print(f"  - {pkg}")
            
            # Ask to install missing packages
            install = input("\nDo you want to install missing packages? (y/n): ").strip().lower()
            if install == 'y':
                print("Installing missing packages...")
                try:
                    subprocess.run(
                        [sys.executable, "-m", "pip", "install", "-r", str(requirements_file)],
                        check=True
                    )
                    print("✓ Successfully installed packages")
                    return True
                except subprocess.CalledProcessError as e:
                    print(f"❌ Failed to install packages: {e}")
                    return False
            return False
        else:
            print("✓ All required packages are installed")
            return True
            
    except subprocess.CalledProcessError as e:
        print(f"❌ Error checking packages: {e}")
        print("Please make sure pip is installed and in your PATH")
        return False

def main():
    """Main function to check environment."""
    print_header("EMBC GEMMA ENVIRONMENT CHECK")
    
    # Check Python version
    if not check_python_version():
        return False
    
    # Check virtual environment
    check_venv()
    
    # Check dependencies
    if not check_requirements():
        print("\n❌ Please resolve the dependency issues and try again.")
        return False
    
    print("\n✅ Environment check passed! You're ready to run the application.")
    return True

if __name__ == "__main__":
    main()

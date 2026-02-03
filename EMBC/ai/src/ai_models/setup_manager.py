"""Setup manager for EMBC AI models."""
import os
import sys
import subprocess
import platform
import shutil
import logging
from pathlib import Path
from typing import Optional, Dict, Any, List, Tuple
import torch

logger = logging.getLogger(__name__)

class SetupManager:
    """Manages the setup and initialization of AI models and dependencies."""
    
    def __init__(self, root_dir: Optional[str] = None):
        """Initialize the setup manager.
        
        Args:
            root_dir: Root directory of the project. If None, uses current working directory.
        """
        self.root_dir = Path(root_dir) if root_dir else Path.cwd()
        self.models_dir = self.root_dir / "models"
        self.cache_dir = self.root_dir / ".cache"
        self.logs_dir = self.root_dir / "logs"
        self.config = self._load_config()
        
        # Create necessary directories
        self._create_directories()
        
        # Setup logging
        self._setup_logging()
    
    def _load_config(self) -> Dict[str, Any]:
        """Load configuration from file or use defaults."""
        # In a real implementation, this would load from a config file
        return {
            "model": {
                "default_device": "cuda" if torch.cuda.is_available() else "cpu",
                "download_models": True,
                "model_cache_dir": str(self.cache_dir / "models"),
            },
            "logging": {
                "level": "INFO",
                "file": str(self.logs_dir / "ai_models.log"),
            },
            "paths": {
                "models": str(self.models_dir),
                "cache": str(self.cache_dir),
                "logs": str(self.logs_dir),
            }
        }
    
    def _create_directories(self) -> None:
        """Create necessary directories if they don't exist."""
        directories = [self.models_dir, self.cache_dir, self.logs_dir]
        for directory in directories:
            directory.mkdir(parents=True, exist_ok=True)
    
    def _setup_logging(self) -> None:
        """Configure logging for the application."""
        log_level = getattr(logging, self.config["logging"]["level"])
        log_file = self.config["logging"]["file"]
        
        logging.basicConfig(
            level=log_level,
            format='%(asctime)s - %(name)s - %(levelname)s - %(message)s',
            handlers=[
                logging.FileHandler(log_file),
                logging.StreamHandler(sys.stdout)
            ]
        )
        
        # Set log level for external libraries
        logging.getLogger("transformers").setLevel(logging.WARNING)
        logging.getLogger("torch").setLevel(logging.WARNING)
    
    def check_system_requirements(self) -> Dict[str, Any]:
        """Check if the system meets all requirements.
        
        Returns:
            Dictionary with system information and requirements status.
        """
        requirements = {
            "python_version": {
                "required": "3.8+",
                "installed": platform.python_version(),
                "status": sys.version_info >= (3, 8)
            },
            "pytorch": {
                "required": "2.0.0+",
                "installed": torch.__version__ if hasattr(torch, '__version__') else "Not installed",
                "status": hasattr(torch, '__version__') and torch.__version__ >= '2.0.0'
            },
            "cuda_available": {
                "required": "Recommended for GPU acceleration",
                "installed": torch.cuda.is_available(),
                "status": torch.cuda.is_available()
            },
            "models_dir": {
                "required": "Directory for model storage",
                "path": str(self.models_dir),
                "writable": os.access(self.models_dir, os.W_OK)
            }
        }
        
        # Check all requirements
        all_ok = all(info.get("status", False) for _, info in requirements.items() 
                    if not isinstance(info.get("status"), bool) or info["status"] is not False)
        
        return {
            "system": platform.system(),
            "machine": platform.machine(),
            "requirements": requirements,
            "all_requirements_met": all_ok
        }
    
    def install_dependencies(self, upgrade: bool = False) -> bool:
        """Install required Python dependencies.
        
        Args:
            upgrade: Whether to upgrade existing packages.
            
        Returns:
            True if installation was successful, False otherwise.
        """
        logger.info("Installing required dependencies...")
        
        requirements = [
            "torch>=2.0.0",
            "numpy>=1.20.0",
            "tqdm>=4.65.0",
            "transformers>=4.30.0",
            "sentencepiece>=0.1.99",
            "accelerate>=0.20.0",
            "bitsandbytes>=0.40.0",  # For 4-bit/8-bit quantization
        ]
        
        try:
            cmd = [sys.executable, "-m", "pip", "install"]
            if upgrade:
                cmd.append("--upgrade")
            cmd.extend(requirements)
            
            subprocess.check_call(cmd)
            logger.info("✅ Dependencies installed successfully")
            return True
            
        except subprocess.CalledProcessError as e:
            logger.error(f"❌ Failed to install dependencies: {e}")
            return False
    
    def download_models(self, model_names: Optional[List[str]] = None) -> bool:
        """Download required AI models.
        
        Args:
            model_names: List of model names to download. If None, downloads all required models.
            
        Returns:
            True if all models were downloaded successfully, False otherwise.
        """
        if not self.config["model"]["download_models"]:
            logger.info("Automatic model downloading is disabled in config")
            return True
            
        # Default models to download
        if model_names is None:
            model_names = [
                "embc/text-generator",
                "embc/embedding-model"
            ]
        
        logger.info(f"Downloading models: {', '.join(model_names)}")
        
        try:
            from transformers import AutoModelForCausalLM, AutoTokenizer, AutoModel
            from huggingface_hub import snapshot_download
            
            for model_name in model_names:
                model_path = self.models_dir / model_name.split('/')[-1]
                
                if model_path.exists():
                    logger.info(f"Model {model_name} already exists at {model_path}")
                    continue
                
                logger.info(f"Downloading {model_name}...")
                
                try:
                    # Download using huggingface_hub
                    snapshot_download(
                        repo_id=model_name,
                        local_dir=model_path,
                        cache_dir=self.config["model"]["model_cache_dir"],
                        ignore_patterns=["*.h5", "*.ot", "*.msgpack"],
                        local_files_only=False
                    )
                    logger.info(f"✅ Successfully downloaded {model_name} to {model_path}")
                    
                except Exception as e:
                    logger.error(f"❌ Failed to download {model_name}: {e}")
                    return False
                    
            return True
            
        except ImportError:
            logger.error("Required packages not found. Please install with: pip install transformers huggingface-hub")
            return False
    
    def setup_environment(self) -> bool:
        """Set up the complete environment.
        
        Returns:
            True if setup was successful, False otherwise.
        """
        logger.info("🚀 Starting environment setup...")
        
        # Check system requirements
        logger.info("\n=== Checking System Requirements ===")
        sys_info = self.check_system_requirements()
        
        # Print system information
        logger.info(f"\nSystem: {sys_info['system']} {sys_info['machine']}")
        logger.info(f"Python: {sys_info['requirements']['python_version']['installed']}")
        logger.info(f"PyTorch: {sys_info['requirements']['pytorch']['installed']}")
        logger.info(f"CUDA Available: {sys_info['requirements']['cuda_available']['installed']}")
        
        if not sys_info['all_requirements_met']:
            logger.warning("⚠️  Some system requirements are not met")
            
            # Try to fix common issues
            if not sys_info['requirements']['pytorch']['status']:
                logger.info("Installing PyTorch...")
                self.install_dependencies()
        
        # Install dependencies
        logger.info("\n=== Installing Dependencies ===")
        if not self.install_dependencies():
            return False
        
        # Download models
        logger.info("\n=== Downloading Models ===")
        if not self.download_models():
            logger.warning("⚠️  Some models could not be downloaded")
        
        logger.info("\n✨ Setup completed successfully!")
        return True
    
    def cleanup(self) -> None:
        """Clean up temporary files and caches."""
        logger.info("Cleaning up temporary files...")
        
        # Clean PyTorch cache
        torch.cuda.empty_cache()
        
        # Clean HuggingFace cache
        hf_cache = Path.home() / ".cache" / "huggingface"
        if hf_cache.exists():
            logger.info(f"Cleaning HuggingFace cache at {hf_cache}")
            # In a real implementation, you might want to be more selective
            # about what to delete
            for item in hf_cache.glob("*"):
                if item.is_dir():
                    shutil.rmtree(item, ignore_errors=True)
                else:
                    try:
                        item.unlink()
                    except OSError:
                        pass
        
        logger.info("✅ Cleanup completed")


def setup_ai_environment() -> bool:
    """Convenience function to set up the AI environment.
    
    Returns:
        bool: True if setup was successful, False otherwise.
    """
    try:
        setup = SetupManager()
        return setup.setup_environment()
    except Exception as e:
        logger.error(f"Failed to set up AI environment: {e}")
        return False


if __name__ == "__main__":
    # Example usage
    setup = SetupManager()
    
    print("=== EMBC AI Setup Utility ===\n")
    print("1. Check system requirements")
    print("2. Install dependencies")
    print("3. Download models")
    print("4. Full setup")
    print("5. Cleanup")
    print("0. Exit\n")
    
    choice = input("Enter your choice (0-5): ").strip()
    
    if choice == "1":
        info = setup.check_system_requirements()
        print("\n=== System Information ===")
        print(f"System: {info['system']} {info['machine']}")
        print(f"Python: {info['requirements']['python_version']['installed']}")
        print(f"PyTorch: {info['requirements']['pytorch']['installed']}")
        print(f"CUDA Available: {info['requirements']['cuda_available']['installed']}")
        
    elif choice == "2":
        setup.install_dependencies(upgrade=True)
        
    elif choice == "3":
        setup.download_models()
        
    elif choice == "4":
        setup.setup_environment()
        
    elif choice == "5":
        setup.cleanup()
        
    print("\nDone!")

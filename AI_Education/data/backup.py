import os
import shutil
import json
import gzip
import tarfile
from datetime import datetime
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataBackup:
    def __init__(self, backup_dir: str = None):
        self.backup_dir = backup_dir or PROCESSING_CONFIG['backup']['directory']
        if not os.path.exists(self.backup_dir):
            os.makedirs(self.backup_dir)

    def create_backup(self, source_dir: str, backup_name: str = None) -> str:
        """Create a compressed backup of the data directory"""
        if not backup_name:
            backup_name = f"backup_{datetime.now().strftime('%Y%m%d_%H%M%S')}"
        
        backup_path = os.path.join(self.backup_dir, backup_name)
        
        # Create tar.gz archive
        with tarfile.open(f"{backup_path}.tar.gz", "w:gz") as tar:
            tar.add(source_dir, arcname=os.path.basename(source_dir))
        
        return f"{backup_path}.tar.gz"

    def restore_backup(self, backup_path: str, target_dir: str) -> None:
        """Restore data from a backup"""
        with tarfile.open(backup_path, "r:gz") as tar:
            tar.extractall(path=target_dir)

    def list_backups(self) -> List[str]:
        """List all available backups"""
        return [f for f in os.listdir(self.backup_dir) 
               if f.endswith('.tar.gz')]

    def delete_backup(self, backup_name: str) -> None:
        """Delete a specific backup"""
        backup_path = os.path.join(self.backup_dir, backup_name)
        if os.path.exists(backup_path):
            os.remove(backup_path)

    def verify_backup(self, backup_path: str) -> bool:
        """Verify the integrity of a backup"""
        try:
            with tarfile.open(backup_path, "r:gz") as tar:
                tar.getmembers()
            return True
        except tarfile.TarError:
            return False

    def create_versioned_backup(self, source_dir: str, version: str) -> str:
        """Create a versioned backup with metadata"""
        backup_name = f"version_{version}_{datetime.now().strftime('%Y%m%d_%H%M%S')}"
        backup_path = self.create_backup(source_dir, backup_name)
        
        # Create metadata
        metadata = {
            'version': version,
            'backup_date': datetime.now().isoformat(),
            'source_directory': source_dir,
            'backup_size': os.path.getsize(backup_path)
        }
        
        # Save metadata
        metadata_path = f"{backup_path}.json"
        with open(metadata_path, 'w') as f:
            json.dump(metadata, f, indent=4)
        
        return backup_path

    def get_backup_metadata(self, backup_path: str) -> Dict[str, Any]:
        """Get metadata for a backup"""
        metadata_path = f"{backup_path}.json"
        if os.path.exists(metadata_path):
            with open(metadata_path, 'r') as f:
                return json.load(f)
        return None

    def rotate_backups(self, max_versions: int = 10) -> None:
        """Rotate backups, keeping only the latest versions"""
        backups = sorted(self.list_backups(), reverse=True)
        if len(backups) > max_versions:
            for backup in backups[max_versions:]:
                self.delete_backup(backup)

    def create_incremental_backup(self, source_dir: str, last_backup: str = None) -> str:
        """Create an incremental backup"""
        backup_name = f"incremental_{datetime.now().strftime('%Y%m%d_%H%M%S')}"
        backup_path = os.path.join(self.backup_dir, backup_name)
        
        # Create a temporary directory for new files
        temp_dir = os.path.join(self.backup_dir, 'temp')
        os.makedirs(temp_dir, exist_ok=True)
        
        # Copy only new or modified files
        for root, dirs, files in os.walk(source_dir):
            rel_path = os.path.relpath(root, source_dir)
            dest_dir = os.path.join(temp_dir, rel_path)
            os.makedirs(dest_dir, exist_ok=True)
            
            for file in files:
                src_file = os.path.join(root, file)
                dest_file = os.path.join(dest_dir, file)
                
                if not last_backup or self._is_file_modified(src_file, last_backup):
                    shutil.copy2(src_file, dest_file)
        
        # Create backup of changed files
        return self.create_backup(temp_dir, backup_name)

    def _is_file_modified(self, file_path: str, last_backup: str) -> bool:
        """Check if a file has been modified since last backup"""
        try:
            with tarfile.open(last_backup, "r:gz") as tar:
                for member in tar.getmembers():
                    if member.name == os.path.relpath(file_path, os.path.dirname(last_backup)):
                        return os.path.getmtime(file_path) > member.mtime
            return True
        except Exception:
            return True

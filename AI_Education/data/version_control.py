import os
import json
import hashlib
import datetime
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from backup import DataBackup

class DataVersionControl:
    def __init__(self, version_dir: str = None):
        self.version_dir = version_dir or PROCESSING_CONFIG['version_control']['directory']
        if not os.path.exists(self.version_dir):
            os.makedirs(self.version_dir)
        
        self.backup_manager = DataBackup()
        self.versions = self._load_versions()

    def _load_versions(self) -> Dict[str, Any]:
        """Load existing versions from file"""
        versions_file = os.path.join(self.version_dir, 'versions.json')
        if os.path.exists(versions_file):
            with open(versions_file, 'r') as f:
                return json.load(f)
        return {}

    def _save_versions(self) -> None:
        """Save versions to file"""
        versions_file = os.path.join(self.version_dir, 'versions.json')
        with open(versions_file, 'w') as f:
            json.dump(self.versions, f, indent=4)

    def create_version(self, data: Dict[str, Any], version: str, 
                      description: str = None) -> str:
        """Create a new version of the data"""
        version_info = {
            'version': version,
            'description': description or f"Version {version} created",
            'timestamp': datetime.datetime.now().isoformat(),
            'data_hash': self._calculate_hash(data),
            'dependencies': []
        }
        
        # Create backup
        backup_path = self.backup_manager.create_versioned_backup(
            data['directory'],
            version
        )
        
        version_info['backup_path'] = backup_path
        self.versions[version] = version_info
        self._save_versions()
        
        return version

    def _calculate_hash(self, data: Dict[str, Any]) -> str:
        """Calculate hash of the data"""
        json_str = json.dumps(data, sort_keys=True)
        return hashlib.sha256(json_str.encode()).hexdigest()

    def get_version(self, version: str) -> Dict[str, Any]:
        """Get information about a specific version"""
        return self.versions.get(version)

    def list_versions(self) -> List[str]:
        """List all available versions"""
        return sorted(self.versions.keys(), reverse=True)

    def compare_versions(self, version1: str, version2: str) -> Dict[str, Any]:
        """Compare two versions"""
        v1 = self.versions[version1]
        v2 = self.versions[version2]
        
        return {
            'version1': version1,
            'version2': version2,
            'timestamp_diff': datetime.datetime.fromisoformat(v2['timestamp']) - 
                           datetime.datetime.fromisoformat(v1['timestamp']),
            'hash_diff': v1['data_hash'] != v2['data_hash'],
            'description_diff': v1['description'] != v2['description']
        }

    def revert_to_version(self, version: str, target_dir: str) -> None:
        """Revert data to a specific version"""
        version_info = self.versions[version]
        self.backup_manager.restore_backup(
            version_info['backup_path'],
            target_dir
        )

    def create_tag(self, version: str, tag: str, description: str = None) -> None:
        """Create a tag for a version"""
        if 'tags' not in self.versions[version]:
            self.versions[version]['tags'] = {}
        
        self.versions[version]['tags'][tag] = {
            'description': description or f"Tag {tag} created",
            'timestamp': datetime.datetime.now().isoformat()
        }
        self._save_versions()

    def get_tags(self, version: str) -> Dict[str, Any]:
        """Get tags for a version"""
        return self.versions.get(version, {}).get('tags', {})

    def create_branch(self, version: str, branch_name: str, 
                     description: str = None) -> str:
        """Create a new branch from a version"""
        branch_version = f"branch_{branch_name}_{version}"
        
        # Create new version as branch
        version_info = self.versions[version].copy()
        version_info.update({
            'version': branch_version,
            'description': description or f"Branch {branch_name} created from version {version}",
            'parent_version': version
        })
        
        self.versions[branch_version] = version_info
        self._save_versions()
        
        return branch_version

    def merge_branch(self, source_branch: str, target_version: str) -> None:
        """Merge a branch into a version"""
        source_info = self.versions[source_branch]
        target_info = self.versions[target_version]
        
        # Create new version as merge
        merge_version = f"merge_{source_branch}_{target_version}"
        
        merge_info = {
            'version': merge_version,
            'description': f"Merge of {source_branch} into {target_version}",
            'timestamp': datetime.datetime.now().isoformat(),
            'source_version': source_branch,
            'target_version': target_version,
            'data_hash': self._calculate_hash({
                **self.versions[source_branch]['data'],
                **self.versions[target_version]['data']
            }),
            'dependencies': [
                source_branch,
                target_version
            ]
        }
        
        self.versions[merge_version] = merge_info
        self._save_versions()

    def get_version_history(self, version: str = None) -> List[Dict[str, Any]]:
        """Get version history"""
        if version:
            history = [self.versions[version]]
            current = version
            while 'parent_version' in self.versions[current]:
                parent = self.versions[current]['parent_version']
                history.append(self.versions[parent])
                current = parent
            return history[::-1]
        
        return sorted(self.versions.values(), 
                     key=lambda x: x['timestamp'],
                     reverse=True)
